package geometries.impl;

import geometries.api.Intersectable;
import primitives.Point;
import primitives.Ray;
import java.util.LinkedList;
import java.util.List;

/**
 * Composite class containing a collection of intersectable geometries.
 */
public class Geometries extends Intersectable {

    private final List<Intersectable> _geometries = new LinkedList<>();

    /**
     * Default constructor creating an empty collection of geometries.
     */
    public Geometries() {
    }

    /**
     * Constructor initializing the collection with the provided geometries.
     *
     * @param geometries an array of geometries to add
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds a list of geometries to the collection.
     *
     * @param geometries an array of geometries to add
     */
    public void add(Intersectable... geometries) {
        this._geometries.addAll(List.of(geometries));
    }

    /**
     * Calculates the intersections of a ray with all geometries in the collection.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the geometries
     * @return a list of intersections (each containing the geometry and the point),
     * or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        List<Intersection> result = null;

        for (Intersectable geo : _geometries) {
            // Call the public method that returns a list of Intersections
            List<Intersection> geoIntersections = geo.calcIntersections(ray);

            if (geoIntersections != null) {
                // Initialize the result list only when an intersection is actually found.
                // This prevents unnecessary memory allocations for rays that don't intersect anything.
                if (result == null) {
                    result = new LinkedList<>();
                }
                result.addAll(geoIntersections);
            }
        }

        return result;
    }
}