package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

/**
 * Cylinder represents a finite 3D cylinder in space.
 */
public final class Cylinder extends Tube {

    /**
     * The height of the cylinder
     */
    private final double _height;

    /**
     * Constructor for Cylinder.
     *
     * @param radius the radius of the cylinder
     * @param axis   the central axis ray
     * @param height the height of the cylinder
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        this._height = height;
    }

// ... (Inside the Cylinder class, which extends Tube)

    /**
     * Calculates the normal vector to the cylinder at a given point on its surface.
     * The point can reside on the bottom base, the top base, or the round surface.
     * The method assumes the point is strictly on the cylinder's surface[cite: 2].
     *
     * @param point a point on the surface of the cylinder
     * @return the normalized normal vector to the cylinder at the given point
     */
    @Override
    public Vector getNormal(Point point) {
        Point p0 = _axis.origin();
        Vector v = _axis.direction();

        // Edge case: The given point is exactly the center of the bottom base.
        // We check this to avoid creating a ZERO vector in the next step.
        if (point.equals(p0)) {
            return v.scale(-1);
        }

        // Vector from the bottom center to the given point
        Vector p0ToPoint = point.subtract(p0);

        // The projection (t) of p0ToPoint on the axis direction
        double t = v.dotProduct(p0ToPoint);

        // Check if the point is on the bottom base.
        // If t is 0, the vectors are orthogonal, meaning the point is on the flat bottom base.
        if (Util.isZero(t)) {
            return v.scale(-1);
        }

        // Check if the point is on the top base.
        // If t is equal to the height, the point is on the flat top base.
        if (Util.isZero(t - _height)) {
            return v;
        }

        // Otherwise, the point is on the cylindrical side (the "tube" part).
        // We safely delegate the calculation to the Tube superclass.
        return super.getNormal(point);
    }

    /**
     * Calculates the intersections of a ray with the finite cylinder.
     * Implements the protected helper method as part of the NVI pattern.
     * Checks intersections with the tube's surface and the two flat bases.
     *
     * @param ray the ray intersecting the cylinder
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected java.util.List<Intersection> calcIntersectionsHelper(primitives.Ray ray) {
        java.util.List<Intersection> result = new java.util.LinkedList<>();

        // 1. Check intersections with the infinite tube (the side surface)
        java.util.List<Intersection> tubeIntersections = super.calcIntersectionsHelper(ray);
        if (tubeIntersections != null) {
            for (Intersection inter : tubeIntersections) {
                // Determine the projection (t) on the cylinder's axis
                double t;
                try {
                    t = primitives.Util.alignZero(inter.point.subtract(_axis.origin()).dotProduct(_axis.direction()));
                } catch (IllegalArgumentException e) {
                    t = 0; // The point is exactly at the origin
                }

                // Only keep points strictly within the cylinder's height
                if (t > 0 && t < _height) {
                    // Make sure the geometry returned is 'this' Cylinder, not the base Tube
                    result.add(new Intersection(this, inter.point));
                }
            }
        }

        // 2. Check intersections with the bases (caps)
        primitives.Point p0 = _axis.origin();
        primitives.Vector v = _axis.direction();
        primitives.Point p1 = p0.add(v.scale(_height));

        // Intersection with the bases is basically intersecting planes limited by the radius
        double vDotRayDir = primitives.Util.alignZero(v.dotProduct(ray.direction()));
        if (!primitives.Util.isZero(vDotRayDir)) { // Ray is not parallel to the bases

            // Bottom base (at p0)
            if (!ray.origin().equals(p0)) {
                double t0 = primitives.Util.alignZero(v.dotProduct(p0.subtract(ray.origin())) / vDotRayDir);
                if (t0 > 0) {
                    primitives.Point bottomPoint = ray.getPoint(t0);
                    // Check if the point falls within the circular bounds of the radius
                    if (primitives.Util.alignZero(bottomPoint.distanceSquared(p0) - _radiusSquared) <= 0) {
                        result.add(new Intersection(this, bottomPoint));
                    }
                }
            }

            // Top base (at p1)
            if (!ray.origin().equals(p1)) {
                double t1 = primitives.Util.alignZero(v.dotProduct(p1.subtract(ray.origin())) / vDotRayDir);
                if (t1 > 0) {
                    primitives.Point topPoint = ray.getPoint(t1);
                    // Check if the point falls within the circular bounds of the radius
                    if (primitives.Util.alignZero(topPoint.distanceSquared(p1) - _radiusSquared) <= 0) {
                        result.add(new Intersection(this, topPoint));
                    }
                }
            }
        }

        return result.isEmpty() ? null : result;
    }

}