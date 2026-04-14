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

    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = null;

        for (Intersectable geo : _geometries) {
            List<Point> geoIntersections = geo.findIntersections(ray);
            if (geoIntersections != null) {
                // יוצרים את הרשימה רק אם מצאנו חיתוך בפועל (כדי לחסוך בהקצאות זיכרון)
                if (result == null) {
                    result = new LinkedList<>();
                }
                result.addAll(geoIntersections);
            }
        }

        return result;
    }
}