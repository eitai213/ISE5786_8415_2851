package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

/**
 * Tube represents an infinite 3D tube (cylinder) in space.
 */
public class Tube extends RadialGeometry {

    /** The central axis ray of the tube */
    protected final Ray _axis;

    /**
     * Constructor for Tube.
     *
     * @param radius the radius of the tube
     * @param axis   the central axis ray of the tube
     */
    public Tube(double radius, Ray axis) {
        super(radius);
        this._axis = axis;
    }

    @Override
    public Vector getNormal(Point point) {
        // According to stage 1 instructions, return null for now
        return null;
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        return List.of();
    }
}