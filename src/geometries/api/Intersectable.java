package geometries.api;

import primitives.Material;
import primitives.Point;
import primitives.Ray;
import java.util.List;

/**
 * Interface/Abstract class for geometries that can be intersected by a ray.
 */
public abstract class Intersectable {


    /**
     * PDS class representing an intersection point and its associated geometry.
     */
    public static final class Intersection {
        public final Geometry geometry;
        public final Point point;
        public final Material material;

        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            // If geometry is null (e.g., from findClosestPoint), use default material
            this.material = geometry == null ? new Material() : geometry.getMaterial();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj instanceof Intersection other) {
                // Compare geometries by reference (==) and points by equals()
                return this.geometry == other.geometry && this.point.equals(other.point);
            }
            return false;
        }

        @Override
        public String toString() {
            return "Intersection: Point=" + point + ", Geometry=" + geometry;
        }
    }

    /**
     * NVI pattern: protected helper method to be implemented by derived classes.
     * * @param ray the intersecting ray
     *
     * @return a list of intersections
     */
    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray);

    /**
     * NVI pattern: public final method that calls the protected helper method.
     * * @param ray the intersecting ray
     *
     * @return a list of intersections
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        return calcIntersectionsHelper(ray);
    }

    /**
     * Re-implementation using Stream to extract points from intersections.
     * * @param ray the intersecting ray
     *
     * @return a list of intersection points
     */
    public final List<Point> findIntersections(Ray ray) {
        var intersections = calcIntersections(ray);
        return intersections == null ? null : intersections.stream()
                .map(intersection -> intersection.point)
                .toList();
    }

}