package geometries.impl;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;
import static primitives.Util.alignZero;
import static primitives.Util.isZero;

public final class Plane extends Geometry {

    private final Point _point;
    private final Vector _normal;

    public Plane(Point p1, Point p2, Point p3) {
        this._point = p1;
        Vector U = p2.subtract(p1);
        Vector V = p3.subtract(p1);
        Vector N = U.crossProduct(V);
        this._normal = N.normalize();
    }

    public Plane(Point point, Vector normal) {
        this._point = point;
        this._normal = normal.normalize();
    }

    @Override
    public Vector getNormal(Point point) {
        return _normal;
    }

    /**
     * Calculates the intersections of a ray with the plane.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the plane
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Point P0 = ray.origin();
        Vector v = ray.direction();
        Vector n = _normal;

        if (_point.equals(P0)) {
            return null; // The ray starts exactly at the plane's reference point
        }

        double nv = alignZero(n.dotProduct(v));
        // The ray is parallel to or contained within the plane
        if (isZero(nv)) {
            return null;
        }

        double nQMinusP0 = alignZero(n.dotProduct(_point.subtract(P0)));
        double t = alignZero(nQMinusP0 / nv);

        // There is an intersection only if it is strictly in the direction of the ray
        if (t > 0) {
            return List.of(new Intersection(this, ray.getPoint(t)));
        }

        return null;
    }
}