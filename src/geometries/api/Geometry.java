package geometries.api;

import primitives.Point;
import primitives.Vector;

/**
 * Geometry is the base abstract class for all geometric objects.
 */
public abstract class Geometry extends Intersectable{

    /**
     * Calculates the normal vector to the geometry shape at a given point.
     *
     * @param point the point on the geometry surface
     * @return the normal vector to the geometry at the given point
     */
    public abstract Vector getNormal(Point point);
}