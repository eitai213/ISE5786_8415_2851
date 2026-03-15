package geometries.impl;

import primitives.Point;
import primitives.Vector;

/**
 * Sphere represents a 3D sphere in space.
 */
public final class Sphere extends RadialGeometry {

    /** The center point of the sphere */
    private final Point _center;

    /**
     * Constructor for Sphere.
     *
     * @param center the center point of the sphere
     * @param radius the radius of the sphere
     */
    public Sphere(Point center, double radius) {
        super(radius);
        this._center = center;
    }

    @Override
    public Vector getNormal(Point point) {
        // According to stage 1 instructions, return null for now
        return null;
    }
}