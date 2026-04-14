package geometries.api;

import primitives.Point;
import primitives.Ray;
import java.util.List;

/**
 * Interface/Abstract class for geometries that can be intersected by a ray.
 */
public abstract class Intersectable {
    /**
     * Finds intersections of a ray with the geometry.
     *
     * @param ray the intersecting ray
     * @return a list of intersection points, or null if no intersections are found
     */
    public abstract List<Point> findIntersections(Ray ray);
}