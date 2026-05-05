package renderer;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.MissingResourceException;

import static primitives.Util.isZero;

/**
 * Camera class represents a camera in 3D space that views a scene through a view plane.
 * Uses the Builder design pattern for construction.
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

        if (!isZero(yI)) {
            pIJ = pIJ.add(vUp.scale(yI));
        }
        if (!isZero(xJ)) {
            pIJ = pIJ.add(vRight.scale(xJ));
        }

        Vector direction = pIJ.subtract(location);
        return new Ray(location, direction);
    }

    // ==========================================================
    // ====================== Builder Class =====================
    // ==========================================================

    public static class Builder {

        private final Camera camera;

        // Auxiliary field to store the target point if provided instead of vTo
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
            this.targetPoint = target; // Store in auxiliary field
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

        private void checkResolution() {
            if (camera.nX <= 0 || camera.nY <= 0) {
                throw new IllegalArgumentException("Resolution dimensions must be strictly positive");
            }
        }

        private void checkLocationAndDirection() {
            if (camera.location == null) {
                throw new MissingResourceException("Camera location is missing", "Camera", "location");
            }

            // Calculate vTo from targetPoint if vTo is missing[cite: 12]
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

            try {
                return (Camera) camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }
    }
}