package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

import java.util.LinkedList;
import java.util.MissingResourceException;
import java.util.stream.IntStream;

import static primitives.Util.isZero;

/**
 * Camera class represents a camera in 3D space that views a scene through a view plane.
 * Uses the Builder design pattern for construction.
 * Supports Anti-Aliasing, Adaptive Super-Sampling, and dual-mode Multithreading.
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

    /** Anti-aliasing factor (grid size for standard super-sampling). */
    private int antiAliasingFactor = 1;

    /** Toggle for Adaptive Super-Sampling strategy. */
    private boolean adaptiveSampling = false;

    /** Maximum recursion depth for adaptive super-sampling. */
    private int maxAdaptiveDepth = 3;

    /** Number of threads for multithreading: 0=none, -1=stream, -2=auto, >=1=count. */
    private int threadsCount = 0;

    /** Spare threads constant when using auto calculation. */
    private static final int SPARE_THREADS = 2;

    /** Interval for printing progress using PixelManager (0 means no printing). */
    private double printInterval = 0;

    /** Global pixel manager instance for the current rendering session. */
    private PixelManager pixelManager;

    private Camera() {}

    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray passing through a specific point on the view plane.
     */
    private Ray constructRayAtPoint(Point point) {
        return new Ray(location, point.subtract(location));
    }

    /**
     * Constructs a ray passing through the center of a specific pixel on the view plane.
     *
     * @param j The column index of the pixel (0 to nX - 1).
     * @param i The row index of the pixel (0 to nY - 1).
     * @return A Ray starting from the camera location and going through the pixel center.
     */
    public Ray constructRay(int j, int i) {
        Point pIJ = getPixelCenter(j, i);
        Vector direction = pIJ.subtract(location);
        return new Ray(location, direction);
    }

    /**
     * Helper to compute the absolute center point of a given pixel coordinate.
     */
    private Point getPixelCenter(int j, int i) {
        Point pIJ = viewPlaneCenter;
        double yI = -1 * ((i - (nY - 1) / 2.0) * pixelHeight);
        double xJ = (j - (nX - 1) / 2.0) * pixelWidth;

        if (!isZero(yI)) pIJ = pIJ.add(vUp.scale(yI));
        if (!isZero(xJ)) pIJ = pIJ.add(vRight.scale(xJ));
        return pIJ;
    }

    /**
     * Renders the image by routing to the selected multi-threading mode.
     * @return the camera instance
     */
    public Camera renderImage() {
        // Initialize the shared resource pixel manager
        this.pixelManager = new PixelManager(nY, nX, printInterval);

        return switch (threadsCount) {
            case 0  -> renderImageNoThreads();
            case -1 -> renderImageStream();
            default -> renderImageRawThreads();
        };
    }

    /**
     * Standard sequential rendering loop (No Multi-threading).
     */
    private Camera renderImageNoThreads() {
        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                castRay(j, i);
            }
        }
        return this;
    }

    /**
     * Multi-threaded rendering using Java Parallel Streams mechanism.
     */
    private Camera renderImageStream() {
        IntStream.range(0, nY).parallel().forEach(i ->
                IntStream.range(0, nX).parallel().forEach(j ->
                        castRay(j, i)
                )
        );
        return this;
    }

    /**
     * Multi-threaded rendering using a managed pool of fixed/clever raw threads.
     */
    private Camera renderImageRawThreads() {
        var threads = new LinkedList<Thread>();
        int count = threadsCount;

        while (count > 0) {
            threads.add(new Thread(() -> {
                PixelManager.Pixel pixel;
                while ((pixel = pixelManager.nextPixel()) != null) {
                    castRay(pixel.col(), pixel.row());
                }
            }));
            count--;
        }

        // Fire all raw threads
        for (Thread thread : threads) {
            thread.start();
        }

        // Await synchronization barrier
        try {
            for (Thread thread : threads) {
                thread.join();
            }
        } catch (InterruptedException ignore) {}

        return this;
    }

    /**
     * Casts a beam of rays (standard, jittered, or adaptive) for a specific pixel coordinate.
     * @param j pixel X coordinate
     * @param i pixel Y coordinate
     */
    private void castRay(int j, int i) {
        Color finalColor;
        Point pIJ = getPixelCenter(j, i);

        if (adaptiveSampling && antiAliasingFactor > 1) {
            // Execute Adaptive Super-Sampling implementation
            finalColor = castRayAdaptive(pIJ);
        } else if (antiAliasingFactor > 1) {
            // Execute standard Jittered Super-Sampling from Stage 9
            finalColor = castRayJittered(pIJ);
        } else {
            // Standard single ray path
            Ray ray = constructRay(j, i);
            finalColor = rayTracer.traceRay(ray);
        }

        imageWriter.writePixel(j, i, finalColor);
        pixelManager.pixelDone(); // Must be called exactly once per pixel
    }

    /**
     * Refactored classic Jittered Super-Sampling loop.
     */
    private Color castRayJittered(Point pIJ) {
        Color color = Color.BLACK;
        double subPixelWidth = pixelWidth / antiAliasingFactor;
        double subPixelHeight = pixelHeight / antiAliasingFactor;

        for (int row = 0; row < antiAliasingFactor; row++) {
            for (int col = 0; col < antiAliasingFactor; col++) {
                double dy = -(row - (antiAliasingFactor - 1) / 2d) * subPixelHeight;
                double dx = (col - (antiAliasingFactor - 1) / 2d) * subPixelWidth;

                double jitterX = (Math.random() - 0.5) * subPixelWidth;
                double jitterY = (Math.random() - 0.5) * subPixelHeight;

                Point target = pIJ;
                if (!isZero(dx + jitterX)) target = target.add(vRight.scale(dx + jitterX));
                if (!isZero(dy + jitterY)) target = target.add(vUp.scale(dy + jitterY));

                color = color.add(rayTracer.traceRay(constructRayAtPoint(target)));
            }
        }
        return color.reduce(antiAliasingFactor * antiAliasingFactor);
    }

    /**
     * Adaptive Super-Sampling entry logic. Sets up the primary corner positions and samples.
     */
    private Color castRayAdaptive(Point pIJ) {
        double halfWidth = pixelWidth / 2d;
        double halfHeight = pixelHeight / 2d;

        // Determine 4 main corners of the current pixel area
        Point pTL = pIJ.add(vUp.scale(halfHeight)).add(vRight.scale(-halfWidth));
        Point pTR = pIJ.add(vUp.scale(halfHeight)).add(vRight.scale(halfWidth));
        Point pBL = pIJ.add(vUp.scale(-halfHeight)).add(vRight.scale(-halfWidth));
        Point pBR = pIJ.add(vUp.scale(-halfHeight)).add(vRight.scale(halfWidth));

        Color cTL = rayTracer.traceRay(constructRayAtPoint(pTL));
        Color cTR = rayTracer.traceRay(constructRayAtPoint(pTR));
        Color cBL = rayTracer.traceRay(constructRayAtPoint(pBL));
        Color cBR = rayTracer.traceRay(constructRayAtPoint(pBR));

        // Delegate to the optimized recursive subdivision method
        return adaptiveSamplingRecursive(1, pIJ, pixelWidth, pixelHeight, cTL, cTR, cBL, cBR);
    }

    /**
     * Recursive quad-tree adaptive sampler. Avoids recalculating shared edge and center samples.
     */
    private Color adaptiveSamplingRecursive(int depth, Point center, double w, double h,
                                            Color cTL, Color cTR, Color cBL, Color cBR) {
        // Base Condition: stop if maximum depth achieved or corner colors match threshold tolerance
        if (depth == maxAdaptiveDepth || cTL.equalColors(cTR, cBL, cBR)) {
            return cTL.add(cTR, cBL, cBR).reduce(4);
        }

        double nextW = w / 2d;
        double nextH = h / 2d;
        double quarterW = w / 4d;
        double quarterH = h / 4d;

        // Generate positions for cross-sections (mid-points and exact center)
        Point pTop    = center.add(vUp.scale(nextH));
        Point pBottom = center.add(vUp.scale(-nextH));
        Point pLeft   = center.add(vRight.scale(-nextW));
        Point pRight  = center.add(vRight.scale(nextW));
        Point pCenter = center;

        // Sample colors for new cross-sections
        Color cTop    = rayTracer.traceRay(constructRayAtPoint(pTop));
        Color cBottom = rayTracer.traceRay(constructRayAtPoint(pBottom));
        Color cLeft   = rayTracer.traceRay(constructRayAtPoint(pLeft));
        Color cRight  = rayTracer.traceRay(constructRayAtPoint(pRight));
        Color cCenter = rayTracer.traceRay(constructRayAtPoint(pCenter));

        // Subdivide recursively into 4 separate quad-cells, reusing current edge colors
        Color topLeftQuadrant = adaptiveSamplingRecursive(depth + 1,
                center.add(vUp.scale(quarterH)).add(vRight.scale(-quarterW)), nextW, nextH,
                cTL, cTop, cLeft, cCenter);

        Color topRightQuadrant = adaptiveSamplingRecursive(depth + 1,
                center.add(vUp.scale(quarterH)).add(vRight.scale(quarterW)), nextW, nextH,
                cTop, cTR, cCenter, cRight);

        Color bottomLeftQuadrant = adaptiveSamplingRecursive(depth + 1,
                center.add(vUp.scale(-quarterH)).add(vRight.scale(-quarterW)), nextW, nextH,
                cLeft, cCenter, cBL, cBottom);

        Color bottomRightQuadrant = adaptiveSamplingRecursive(depth + 1,
                center.add(vUp.scale(-quarterH)).add(vRight.scale(quarterW)), nextW, nextH,
                cCenter, cRight, cBottom, cBR);

        // Compute combined normalized sub-quadrant averages
        return topLeftQuadrant.add(topRightQuadrant, bottomLeftQuadrant, bottomRightQuadrant).reduce(4);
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
         * Sets the anti-aliasing factor (grid size for standard super-sampling).
         */
        public Builder setAntiAliasing(int factor) {
            if (factor < 1) throw new IllegalArgumentException("Anti-aliasing factor must be at least 1");
            camera.antiAliasingFactor = factor;
            return this;
        }

        /**
         * Enables or disables Adaptive Super-Sampling strategy.
         */
        public Builder setAdaptiveSampling(boolean enable) {
            camera.adaptiveSampling = enable;
            return this;
        }

        /**
         * Sets the maximum recursion depth limit for the adaptive quad-tree.
         */
        public Builder setMaxAdaptiveDepth(int depth) {
            if (depth < 1) throw new IllegalArgumentException("Max adaptive depth must be at least 1");
            camera.maxAdaptiveDepth = depth;
            return this;
        }

        /**
         * Sets the multi-threading configuration seamlessly from the tests.
         *
         * @param threads: 0=none, -1=parallel streams, -2=auto raw threads, >=1=explicit count.
         */
        public Builder setMultithreading(int threads) {
            if (threads < -2) throw new IllegalArgumentException("Multithreading must be -2 or higher");
            if (threads >= -1) {
                camera.threadsCount = threads;
            } else { // Case: -2 (Automatic selection)
                int cores = Runtime.getRuntime().availableProcessors();
                camera.threadsCount = cores <= 2 ? 1 : cores - SPARE_THREADS;
            }
            return this;
        }

        /**
         * Sets the interval for printing the progress percentage.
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

        public Builder setRayTracer(SimpleRayTracer simpleRayTracer) {
            camera.rayTracer = simpleRayTracer;
            return this;
        }

        public Builder setImageWriter(ImageWriter imageWriter) {
            camera.imageWriter = imageWriter;
            return this;
        }
    }
}