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
}