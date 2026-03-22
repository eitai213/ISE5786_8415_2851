package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for {@link geometries.impl.Triangle} class.
 */
class TriangleTests {

    /** Default constructor to satisfy JavaDoc generator */
    TriangleTests() {}

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /** Error message for missing exception */
    private static final String ERROR_EXCEPTION = "ERROR: Expected exception was not thrown";
    /** Error message for normal calculation */
    private static final String ERROR_NORMAL = "ERROR: getNormal() wrong result";

    /** First vertex for a valid triangle */
    private static final Point P1 = new Point(0, 0, 1);
    /** Second vertex for a valid triangle */
    private static final Point P2 = new Point(1, 0, 0);
    /** Third vertex for a valid triangle */
    private static final Point P3 = new Point(0, 1, 0);

    /**
     * Test method for {@link geometries.impl.Triangle#Triangle(Point, Point, Point)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Correct triangle with three non-collinear vertices
        assertDoesNotThrow(() -> new Triangle(P1, P2, P3), "ERROR: Failed constructing a correct triangle");

        // =============== Boundary Values Tests ==================
        // BV01: Two coincident points
        assertThrows(IllegalArgumentException.class, () -> new Triangle(P1, P1, P3), ERROR_EXCEPTION);

        // BV02: Three coincident points
        assertThrows(IllegalArgumentException.class, () -> new Triangle(P1, P1, P1), ERROR_EXCEPTION);

        // BV03: Three collinear points
        assertThrows(IllegalArgumentException.class,
                () -> new Triangle(new Point(1, 0, 0), new Point(2, 0, 0), new Point(3, 0, 0)),
                ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link geometries.impl.Triangle#getNormal(Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        Triangle triangle = new Triangle(P1, P2, P3);

        // EP01: Normal on a point inside the triangle
        assertDoesNotThrow(() -> triangle.getNormal(P1), "ERROR: getNormal() threw an unexpected exception");
        Vector result = triangle.getNormal(P1);

        // Ensure the normal is a unit vector (|n| = 1)
        assertEquals(1d, result.length(), DELTA, "ERROR: Triangle normal is not a unit vector");

        // Ensure normal is orthogonal to the triangle's edges
        Vector edge1 = P2.subtract(P1);
        Vector edge2 = P3.subtract(P1);
        assertEquals(0d, result.dotProduct(edge1), DELTA, ERROR_NORMAL);
        assertEquals(0d, result.dotProduct(edge2), DELTA, ERROR_NORMAL);
    }
}