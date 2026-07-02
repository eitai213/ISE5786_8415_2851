package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;

import geometries.api.Geometry;
import primitives.*;

/**
 * Represents a convex polygon in a 3D Cartesian coordinate system.
 * <p>
 * The polygon is defined by an ordered sequence of vertices.
 * All vertices must lie in the same plane and be arranged along the
 * polygon edge path.
 * </p>
 * <p>
 * The polygon must be convex.
 * </p>
 * @author Dan Zilberstein
 */
public class Polygon extends Geometry {
    /** Ordered list of polygon vertices */
    protected final List<Point> _vertices;
    /** Plane containing the polygon */
    protected final geometries.impl.Plane _plane;
    /** Number of vertices */
    private final int           _size;

    /**
     * Constructs a convex polygon from ordered vertices.
     * <p>
     * The vertices must:
     * </p>
     * <ul>
     * <li>Contain at least three points</li>
     * <li>Be ordered along the polygon edge path</li>
     * <li>Lie in the same plane</li>
     * <li>Form a convex polygon</li>
     * </ul>
     * @param  vertices                 polygon vertices in edge order
     * @throws IllegalArgumentException if the vertices do not form a valid convex
     *                                  polygon
     */
    public Polygon(Point... vertices) {
        if (vertices.length < 3)
            throw new IllegalArgumentException("A polygon can't have less than 3 vertices");
        _vertices = List.of(vertices);
        _size     = vertices.length;

        // Create the supporting plane using the first three vertices.
        // The plane stores the constant normal of the polygon.
        _plane    = new geometries.impl.Plane(vertices[0], vertices[1], vertices[2]);
        if (_size == 3) return; // no need for more tests for a Triangle

        Vector  n        = _plane.getNormal(vertices[0]);
        // Subtracting identical vertices would create a zero vector (illegal)
        Vector  edge1    = vertices[_size - 1].subtract(vertices[_size - 2]);
        Vector  edge2    = vertices[0].subtract(vertices[_size - 1]);

        // Cross product of consecutive edges determines orientation.
        // All edge pairs must produce the same sign relative to the normal,
        // otherwise the polygon is concave or vertices are unordered.
        boolean positive = (edge1.crossProduct(edge2)).dotProduct(n) > 0;
        for (var i = 1; i < _size; ++i) {
            // Test that the point is in the same plane as calculated originally
            if (!isZero(vertices[i].subtract(vertices[0]).dotProduct(n)))
                throw new IllegalArgumentException("All vertices of a polygon must lay in the same plane");
            // Test the consequent edges have
            edge1 = edge2;
            edge2 = vertices[i].subtract(vertices[i - 1]);
            if (positive != (edge1.crossProduct(edge2).dotProduct(n) > 0))
                throw new IllegalArgumentException("All vertices must be ordered and the polygon must be convex");


            // AABB (Bounding Box)
            double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
            double minZ = Double.POSITIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;

            for (primitives.Point p : vertices) {
                minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
                minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
                minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
            }
            this.box = new geometries.api.BoundingBox(minX, maxX, minY, maxY, minZ, maxZ);
        }
    }

    @Override
    public Vector getNormal(Point point) { return _plane.getNormal(point); }


    /**
     * Calculates the intersections of a ray with the polygon.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the polygon
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // Find intersection with the containing plane
        List<Point> planeIntersections = _plane.findIntersections(ray);
        if (planeIntersections == null) {
            return null;
        }

        Point P0 = ray.origin();
        Vector v = ray.direction();

        boolean positive = false;
        boolean negative = false;

        for (int i = 0; i < _size; i++) {
            Point p1 = _vertices.get(i);
            Point p2 = _vertices.get((i + 1) % _size);

            Vector v1 = p1.subtract(P0);
            Vector v2 = p2.subtract(P0);
            Vector n = v1.crossProduct(v2).normalize();

            double sign = alignZero(v.dotProduct(n));

            // A hit exactly on the edge of the polygon
            if (isZero(sign)) {
                return null;
            }

            if (sign > 0) positive = true;
            else negative = true;

            // If signs have changed, the point is outside the polygon
            if (positive && negative) {
                return null;
            }
        }

        // Wrap the point found by the plane with an Intersection object containing 'this' polygon
        return List.of(new Intersection(this, planeIntersections.get(0)));
    }

}