package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;
import static primitives.Util.alignZero;
import static primitives.Util.isZero;

public final class Triangle extends Polygon {

    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        // קודם בודקים אם יש חיתוך עם המישור של המשולש
        List<Point> planeIntersections = _plane.findIntersections(ray);
        if (planeIntersections == null) {
            return null;
        }

        Point P0 = ray.origin();
        Vector v = ray.direction();

        Vector v1 = _vertices.get(0).subtract(P0);
        Vector v2 = _vertices.get(1).subtract(P0);
        Vector v3 = _vertices.get(2).subtract(P0);

        Vector n1 = v1.crossProduct(v2).normalize();
        Vector n2 = v2.crossProduct(v3).normalize();
        Vector n3 = v3.crossProduct(v1).normalize();

        double s1 = alignZero(v.dotProduct(n1));
        double s2 = alignZero(v.dotProduct(n2));
        double s3 = alignZero(v.dotProduct(n3));

        // נקודת החיתוך נמצאת בדיוק על אחת הצלעות או הקודקודים
        if (isZero(s1) || isZero(s2) || isZero(s3)) {
            return null;
        }

        // נמצא בתוך המשולש רק אם לכל המכפלות יש אותו סימן
        if ((s1 > 0 && s2 > 0 && s3 > 0) || (s1 < 0 && s2 < 0 && s3 < 0)) {
            return planeIntersections;
        }

        return null;
    }
}