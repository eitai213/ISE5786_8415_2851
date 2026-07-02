package geometries.api;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents an Axis-Aligned Bounding Box (AABB) used for Ray Tracing acceleration.
 * The box is defined by its minimum and maximum coordinates on the X, Y, and Z axes.
 */
public class BoundingBox {
    public final double minX, maxX;
    public final double minY, maxY;
    public final double minZ, maxZ;

    /**
     * Constructs a Bounding Box with specific boundaries.
     *
     * @param minX Minimum X value
     * @param maxX Maximum X value
     * @param minY Minimum Y value
     * @param maxY Maximum Y value
     * @param minZ Minimum Z value
     * @param maxZ Maximum Z value
     */
    public BoundingBox(double minX, double maxX, double minY, double maxY, double minZ, double maxZ) {
        this.minX = minX; this.maxX = maxX;
        this.minY = minY; this.maxY = maxY;
        this.minZ = minZ; this.maxZ = maxZ;
    }

    /**
     * Checks if a given ray intersects with this bounding box using the Slab method.
     * This method safely handles edge cases (like division by zero) when rays are parallel to axes.
     *
     * @param ray The ray to check against the bounding box.
     * @return true if the ray intersects the box, false otherwise.
     */
    public boolean intersect(Ray ray) {
        Point origin = ray.origin();
        Vector dir = ray.direction();

        double dirX = dir.getX();
        double dirY = dir.getY();
        double dirZ = dir.getZ();

        double tMinX, tMaxX;

        // --- X Axis ---
        if (primitives.Util.isZero(dirX)) {
            // If the ray is parallel to the YZ plane and outside the X bounds, it misses
            if (origin.getX() < minX || origin.getX() > maxX) return false;
            tMinX = Double.NEGATIVE_INFINITY;
            tMaxX = Double.POSITIVE_INFINITY;
        } else {
            tMinX = (minX - origin.getX()) / dirX;
            tMaxX = (maxX - origin.getX()) / dirX;
            if (dirX < 0) { double temp = tMinX; tMinX = tMaxX; tMaxX = temp; }
        }

        // --- Y Axis ---
        double tMinY, tMaxY;
        if (primitives.Util.isZero(dirY)) {
            // If the ray is parallel to the XZ plane and outside the Y bounds, it misses
            if (origin.getY() < minY || origin.getY() > maxY) return false;
            tMinY = Double.NEGATIVE_INFINITY;
            tMaxY = Double.POSITIVE_INFINITY;
        } else {
            tMinY = (minY - origin.getY()) / dirY;
            tMaxY = (maxY - origin.getY()) / dirY;
            if (dirY < 0) { double temp = tMinY; tMinY = tMaxY; tMaxY = temp; }
        }

        // Check for miss on the XY plane
        if ((tMinX > tMaxY) || (tMinY > tMaxX)) return false;

        // Find the intersection segment for X and Y combined
        double tMin = Math.max(tMinX, tMinY);
        double tMax = Math.min(tMaxX, tMaxY);

        // --- Z Axis ---
        double tMinZ, tMaxZ;
        if (primitives.Util.isZero(dirZ)) {
            // If the ray is parallel to the XY plane and outside the Z bounds, it misses
            if (origin.getZ() < minZ || origin.getZ() > maxZ) return false;
            tMinZ = Double.NEGATIVE_INFINITY;
            tMaxZ = Double.POSITIVE_INFINITY;
        } else {
            tMinZ = (minZ - origin.getZ()) / dirZ;
            tMaxZ = (maxZ - origin.getZ()) / dirZ;
            if (dirZ < 0) { double temp = tMinZ; tMinZ = tMaxZ; tMaxZ = temp; }
        }

        // Check for miss with the Z axis
        if ((tMin > tMaxZ) || (tMinZ > tMax)) return false;

        // If the bounding box is entirely behind the camera (max t is negative), it's a miss
        if (Math.min(tMax, tMaxZ) < 0) return false;

        return true;
    }
}