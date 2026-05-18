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
    /**
     * Calculates the intersections of a ray with the triangle.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the triangle
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // First, check if there is an intersection with the plane of the triangle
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

        // The intersection point is exactly on one of the edges or vertices
        if (isZero(s1) || isZero(s2) || isZero(s3)) {
            return null;
        }

        // The point is inside the triangle only if all dot products have the same sign
        if ((s1 > 0 && s2 > 0 && s3 > 0) || (s1 < 0 && s2 < 0 && s3 < 0)) {
            // Wrap the point found by the plane with an Intersection object containing 'this' triangle
            return List.of(new Intersection(this, planeIntersections.get(0)));
        }

        return null;
    }
}