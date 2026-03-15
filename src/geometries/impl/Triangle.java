package geometries.impl;

import primitives.Point;

/**
 * Triangle represents a 2D triangle in 3D space.
 * It is a specific case of a Polygon with exactly 3 vertices.
 */
public final class Triangle extends Polygon {

    /**
     * Constructor for Triangle using three points.
     * Calls the constructor of the superclass (Polygon).
     *
     * @param p1 first vertex of the triangle
     * @param p2 second vertex of the triangle
     * @param p3 third vertex of the triangle
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }
}