package geometries.impl;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Vector;

/**
 * Plane represents a 2D plane in 3D Cartesian coordinate system.
 */
public final class Plane extends Geometry {

    /** A reference point on the plane */
    private final Point _point;

    /** The normal vector to the plane */
    private final Vector _normal;

    /**
     * Constructor for Plane using three points.
     * According to stage 1 instructions, the normal is temporarily set to null.
     *
     * @param p1 first point on the plane
     * @param p2 second point on the plane
     * @param p3 third point on the plane
     */
    public Plane(Point p1, Point p2, Point p3) {
        this._point = p1;
        this._normal = null; // Will be implemented fully in the next stage
    }

    /**
     * Constructor for Plane using a reference point and a normal vector.
     * The normal vector is normalized before being saved.
     *
     * @param point  a reference point on the plane
     * @param normal the normal vector to the plane
     */
    public Plane(Point point, Vector normal) {
        this._point = point;
        this._normal = normal.normalize();
    }

    @Override
    public Vector getNormal(Point point) {
        return _normal;
    }
}