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
        // AABB (Bounding Box)
        this.box = new geometries.api.BoundingBox(
                _center.getX() - radius, _center.getX() + radius,
                _center.getY() - radius, _center.getY() + radius,
                _center.getZ() - radius, _center.getZ() + radius
        );
    }


    @Override
    public Vector getNormal(Point point) {
        Vector n = point.subtract(_center);
        return n.normalize();
    }

    /**
     * Calculates the intersections of a ray with the sphere.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the sphere
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Point P0 = ray.origin();
        Vector v = ray.direction();

        if (P0.equals(_center)) {
            return List.of(new Intersection(this, ray.getPoint(_radius)));
        }

        Vector U = _center.subtract(P0);
        double tm = alignZero(v.dotProduct(U));
        double d = alignZero(Math.sqrt(U.lengthSquared() - tm * tm));

        // The ray is outside the sphere or tangent to it
        if (d >= _radius) {
            return null;
        }

        double th = alignZero(Math.sqrt(_radiusSquared - d * d));
        double t1 = alignZero(tm - th);
        double t2 = alignZero(tm + th);

        // Return only positive t values (in the direction of the ray)
        if (t1 > 0 && t2 > 0) {
            return List.of(new Intersection(this, ray.getPoint(t1)), new Intersection(this, ray.getPoint(t2)));
        }
        if (t1 > 0) {
            return List.of(new Intersection(this, ray.getPoint(t1)));
        }
        if (t2 > 0) {
            return List.of(new Intersection(this, ray.getPoint(t2)));
        }

        return null;
    }
}