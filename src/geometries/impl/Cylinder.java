package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Cylinder represents a finite 3D cylinder in space.
 */
public final class Cylinder extends Tube {

    /** The height of the cylinder */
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

    @Override
    public Vector getNormal(Point point) {
        // According to stage 1 instructions, return null for now
        return null;
    }
}