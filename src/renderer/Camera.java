package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

import java.util.MissingResourceException;

import static primitives.Util.isZero;

/**
 * Camera class represents a camera in 3D space that views a scene through a view plane.
 * Uses the Builder design pattern for construction.
 * Supports Anti-Aliasing (Jittered Super-Sampling) and Multithreading.
 */
public class Camera implements Cloneable {

    private Point location;
    private Vector vTo;
    private Vector vUp;
    private Vector vRight;

    private double width = 0.0;
    private double height = 0.0;
    private double distance = 0.0;

    private int nX = 1;
    private int nY = 1;

    private Point viewPlaneCenter;
    private double pixelWidth;
    private double pixelHeight;

    private ImageWriter imageWriter;
    private RayTracerBase rayTracer;

    /** Anti-aliasing factor (default 1 means no anti-aliasing). */
    private int antiAliasingFactor = 1;

    /** Number of threads for multithreading (default 1 means no multithreading). */
    private int threadsCount = 1;

    /** Interval for printing progress using PixelManager (default 0 means no printing). */
    private double printInterval = 0;

    private Camera() {}

    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray passing through the center of a specific pixel on the view plane.
     *
     * @param j The column index of the pixel (0 to nX - 1).
     * @param i The row index of the pixel (0 to nY - 1).
     * @return A Ray starting from the camera location and going through the pixel center.
     */
    public Ray constructRay(int j, int i) {
        Point pIJ = viewPlaneCenter;

        double yI = -1 * ((i - (nY - 1) / 2.0) * pixelHeight);
        double xJ = (j - (nX - 1) / 2.0) * pixelWidth;

        if (!isZero(yI)) pIJ = pIJ.add(vUp.scale(yI));
        if (!isZero(xJ)) pIJ = pIJ.add(vRight.scale(xJ));

        Vector direction = pIJ.subtract(location);
        return new Ray(location, direction);
    }
    /**
     * Renders the image by casting rays for every pixel.
     * Supports multi-threading using PixelManager for improved performance.
     * @return the camera instance
     */
    public Camera renderImage() {
        // If multithreading is disabled (threadsCount == 1), run sequentially
        if (threadsCount == 1) {
            for (int i = 0; i < nY; i++) {
                for (int j = 0; j < nX; j++) {
                    castRay(j, i);
                }
            }
        } else {
            // Stage 9: Multithreading Implementation using PixelManager
            PixelManager pixelManager = new PixelManager(nY, nX, printInterval);
            Thread[] threads = new Thread[threadsCount];

            for (int i = 0; i < threadsCount; i++) {
                threads[i] = new Thread(() -> {
                    // Each thread asks the manager for the next available pixel
                    for (PixelManager.Pixel pixel = pixelManager.nextPixel(); pixel != null; pixel = pixelManager.nextPixel()) {
                        castRay(pixel.col(), pixel.row());
                        pixelManager.pixelDone(); // Fix: Notify manager that the pixel processing is completed
                    }
                });
            }

            // Start all threads
            for (Thread thread : threads) {
                thread.start();
            }

            // Wait for all threads to finish
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException ignore) {
                    // Ignore interruption
                }
            }
        }
        return this;
    }

    /**
     * Casts a beam of rays (or a single ray) for a specific pixel and writes the color.
     * Incorporates Jittered Super-Sampling for anti-aliasing.
     * @param j pixel X coordinate
     * @param i pixel Y coordinate
     */
    private void castRay(int j, int i) {
        // If anti-aliasing is disabled, use the standard single ray for performance
        if (antiAliasingFactor == 1) {
            Ray ray = constructRay(j, i);
            Color color = rayTracer.traceRay(ray);
            imageWriter.writePixel(j, i, color);
            return;
        }

        Point pIJ = viewPlaneCenter;
        double yI = -1 * ((i - (nY - 1) / 2.0) * pixelHeight);
        double xJ = (j - (nX - 1) / 2.0) * pixelWidth;

        if (!isZero(yI)) pIJ = pIJ.add(vUp.scale(yI));
        if (!isZero(xJ)) pIJ = pIJ.add(vRight.scale(xJ));

        Color color = Color.BLACK;
        double subPixelWidth = pixelWidth / antiAliasingFactor;
        double subPixelHeight = pixelHeight / antiAliasingFactor;

        // Generate a jittered grid of rays
        for (int row = 0; row < antiAliasingFactor; row++) {
            for (int col = 0; col < antiAliasingFactor; col++) {
                double dy = -(row - (antiAliasingFactor - 1) / 2d) * subPixelHeight;
                double dx = (col - (antiAliasingFactor - 1) / 2d) * subPixelWidth;

                // Jittering: random shift within the sub-pixel bounds
                double jitterX = (Math.random() - 0.5) * subPixelWidth;
                double jitterY = (Math.random() - 0.5) * subPixelHeight;

                Point target = pIJ;
                if (!isZero(dx + jitterX)) target = target.add(vRight.scale(dx + jitterX));
                if (!isZero(dy + jitterY)) target = target.add(vUp.scale(dy + jitterY));

                Ray ray = new Ray(location, target.subtract(location));
                color = color.add(rayTracer.traceRay(ray));
            }
        }

        // Calculate the average color of the beam
        color = color.reduce(antiAliasingFactor * antiAliasingFactor);
        imageWriter.writePixel(j, i, color);
    }

    public Camera printGrid(int interval, Color color) {
        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                if (i % interval == 0 || j % interval == 0) {
                    imageWriter.writePixel(j, i, color);
                }
            }
        }
        return this;
    }

    public Camera writeToImage(String imageName) {
        imageWriter.writeToImage(imageName);
        return this;
    }

    // ===========================================================
    // ====================== Builder Class ======================
    // ===========================================================

    public static class Builder {

        private final Camera camera;
        private Point targetPoint = null;

        public Builder() {
            this.camera = new Camera();
        }

        public Builder setLocation(Point location) {
            camera.location = location;
            return this;
        }

        public Builder setDirection(Vector to, Vector up) {
            camera.vTo = to;
            camera.vUp = up;
            return this;
        }

        public Builder setDirection(Point target, Vector up) {
            this.targetPoint = target;
            camera.vUp = up;
            return this;
        }

        public Builder setDirection(Point target) {
            return setDirection(target, Vector.AXIS_Y);
        }

        public Builder setVpSize(double width, double height) {
            camera.width = width;
            camera.height = height;
            return this;
        }

        public Builder setVpDistance(double distance) {
            camera.distance = distance;
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            camera.nX = nX;
            camera.nY = nY;
            return this;
        }

        /**
         * Sets the anti-aliasing factor (grid size for super-sampling).
         */
        public Builder setAntiAliasing(int factor) {
            if (factor < 1) throw new IllegalArgumentException("Anti-aliasing factor must be at least 1");
            camera.antiAliasingFactor = factor;
            return this;
        }

        /**
         * Sets the number of threads to be used for rendering.
         * @param threads number of threads (1 means no multithreading)
         */
        public Builder setMultithreading(int threads) {
            if (threads < 1) throw new IllegalArgumentException("Number of threads must be at least 1");
            camera.threadsCount = threads;
            return this;
        }

        /**
         * Sets the interval for printing the progress percentage (for debug and tracking).
         * @param interval the print interval in seconds/percentage
         */
        public Builder setDebugPrint(double interval) {
            camera.printInterval = interval;
            return this;
        }

        private void checkResolution() {
            if (camera.nX <= 0 || camera.nY <= 0) {
                throw new IllegalArgumentException("Resolution dimensions must be strictly positive");
            }
            camera.imageWriter = new ImageWriter(camera.nX, camera.nY);
        }

        private void checkLocationAndDirection() {
            if (camera.location == null) {
                throw new MissingResourceException("Camera location is missing", "Camera", "location");
            }

            if (camera.vTo == null) {
                if (targetPoint == null) {
                    throw new MissingResourceException("Camera direction vectors are missing", "Camera", "direction");
                }
                camera.vTo = targetPoint.subtract(camera.location);
            }

            if (camera.vUp == null) {
                throw new MissingResourceException("Camera up vector is missing", "Camera", "direction");
            }

            camera.vTo = camera.vTo.normalize();

            try {
                camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("vTo and vUp vectors cannot be parallel");
            }

            camera.vUp = camera.vRight.crossProduct(camera.vTo).normalize();
        }

        private void checkViewPlane() {
            if (camera.width <= 0 || camera.height <= 0) {
                throw new IllegalArgumentException("View plane width and height must be strictly positive");
            }
            if (camera.distance <= 0) {
                throw new IllegalArgumentException("View plane distance must be strictly positive");
            }

            camera.viewPlaneCenter = camera.location.add(camera.vTo.scale(camera.distance));
            camera.pixelWidth = camera.width / camera.nX;
            camera.pixelHeight = camera.height / camera.nY;
        }

        public Camera build() {
            checkResolution();
            checkLocationAndDirection();
            checkViewPlane();

            if (camera.rayTracer == null) {
                this.setRayTracer(new Scene("test"), RayTracerType.SIMPLE);
            }

            try {
                return (Camera) camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }

        public Builder setRayTracer(Scene scene, RayTracerType type) {
            if (type == RayTracerType.SIMPLE) {
                camera.rayTracer = new SimpleRayTracer(scene);
            } else {
                throw new IllegalArgumentException("Unsupported ray tracer type");
            }
            return this;
        }
    }
}