package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;
import static primitives.Util.alignZero;

public final class Sphere extends RadialGeometry {

    private final Point _center;

    public Sphere(Point center, double radius) {
        super(radius);
        this._center = center;
    }

    @Override
    public Vector getNormal(Point point) {
        Vector n = point.subtract(_center);
        return n.normalize();
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Point P0 = ray.origin();
        Vector v = ray.direction();

        if (P0.equals(_center)) {
            return List.of(ray.getPoint(_radius));
        }

        Vector U = _center.subtract(P0);
        double tm = alignZero(v.dotProduct(U));
        double d = alignZero(Math.sqrt(U.lengthSquared() - tm * tm));

        // הקרן מחוץ לכדור או משיקה לו
        if (d >= _radius) {
            return null;
        }

        double th = alignZero(Math.sqrt(_radiusSquared - d * d));
        double t1 = alignZero(tm - th);
        double t2 = alignZero(tm + th);

        // מחזירים רק t חיובי (בכיוון הקרן)
        if (t1 > 0 && t2 > 0) {
            return List.of(ray.getPoint(t1), ray.getPoint(t2));
        }
        if (t1 > 0) {
            return List.of(ray.getPoint(t1));
        }
        if (t2 > 0) {
            return List.of(ray.getPoint(t2));
        }

        return null;
    }
}