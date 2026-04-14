package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import geometries.impl.Sphere;
import primitives.*;
import java.util.List;

/**
 * Unit tests for {@link geometries.impl.Sphere} class.
 */
class SphereTests {
    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link geometries.impl.Sphere#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        Sphere sphere = new Sphere(new Point(0, 0, 0), 1d);

        // ============ Equivalence Partitions Tests ==============
        // EP01: Point on the surface of the sphere
        Vector normal = sphere.getNormal(new Point(0, 0, 1));
        assertEquals(new Vector(0, 0, 1), normal, "Normal on sphere surface is incorrect");
        assertEquals(1d, normal.length(), DELTA, "Sphere normal is not a unit vector");
    }

    /**
     * Test method for {@link geometries.impl.Sphere#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {
        Sphere sphere = new Sphere(new Point(0, 0, 0), 2d); // Center (0,0,0), Radius 2

        // ============ Equivalence Partitions Tests ==============
        // EP01: Ray's line is outside the sphere (0 points)
        assertNull(sphere.findIntersections(new Ray(new Point(0, 0, 3), new Vector(0, 0, 1))),
                "ERROR: Ray outside sphere should return null");

        // EP02: Ray starts before and crosses the sphere (2 points)
        Point p1 = new Point(-Math.sqrt(3), 0, 1);
        Point p2 = new Point(Math.sqrt(3), 0, 1);
        List<Point> result = sphere.findIntersections(new Ray(new Point(-3, 0, 1), new Vector(1, 0, 0)));
        assertNotNull(result, "ERROR: Should find intersections");
        assertEquals(2, result.size(), "ERROR: Wrong number of points");
        assertEquals(List.of(p1, p2), result, "ERROR: Wrong points returned");

        // EP03: Ray starts inside the sphere (1 point)
        assertEquals(List.of(p2), sphere.findIntersections(new Ray(new Point(0.5, 0, 1), new Vector(1, 0, 0))),
                "ERROR: Ray starting inside sphere should return 1 point");

        // EP04: Ray starts after the sphere (0 points)
        assertNull(sphere.findIntersections(new Ray(new Point(3, 0, 1), new Vector(1, 0, 0))),
                "ERROR: Ray starting after sphere should return null");

        // =============== Boundary Values Tests ==================
        // **** Group 1: Ray's line crosses the sphere (but not the center)
        // BV11: Ray starts at sphere and goes inside (1 point)
        assertEquals(List.of(p2), sphere.findIntersections(new Ray(p1, new Vector(1, 0, 0))),
                "ERROR: Ray starting on sphere going inside should return 1 point");

        // BV12: Ray starts at sphere and goes outside (0 points)
        assertNull(sphere.findIntersections(new Ray(p2, new Vector(1, 0, 0))),
                "ERROR: Ray starting on sphere going outside should return null");

        // **** Group 2: Ray's line goes through the center
        // BV21: Ray starts before the sphere (2 points)
        assertEquals(List.of(new Point(-2, 0, 0), new Point(2, 0, 0)),
                sphere.findIntersections(new Ray(new Point(-3, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray through center from outside should return 2 points");

        // BV22: Ray starts at sphere and goes inside (1 point)
        assertEquals(List.of(new Point(2, 0, 0)),
                sphere.findIntersections(new Ray(new Point(-2, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray through center from sphere going in should return 1 point");

        // BV23: Ray starts inside (1 point)
        assertEquals(List.of(new Point(2, 0, 0)),
                sphere.findIntersections(new Ray(new Point(-1, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray through center from inside should return 1 point");

        // BV24: Ray starts at the center (1 point)
        assertEquals(List.of(new Point(2, 0, 0)),
                sphere.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray starting at center should return 1 point");

        // BV25: Ray starts at sphere and goes outside (0 points)
        assertNull(sphere.findIntersections(new Ray(new Point(2, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray through center from sphere going out should return null");

        // BV26: Ray starts after sphere (0 points)
        assertNull(sphere.findIntersections(new Ray(new Point(3, 0, 0), new Vector(1, 0, 0))),
                "ERROR: Ray through center starting after should return null");

        // **** Group 3: Ray's line is tangent to the sphere (all tests 0 points)
        // BV31: Ray starts before the tangent point
        assertNull(sphere.findIntersections(new Ray(new Point(-3, 0, 2), new Vector(1, 0, 0))),
                "ERROR: Tangent ray starting before point should return null");

        // BV32: Ray starts at the tangent point
        assertNull(sphere.findIntersections(new Ray(new Point(0, 0, 2), new Vector(1, 0, 0))),
                "ERROR: Tangent ray starting at point should return null");

        // BV33: Ray starts after the tangent point
        assertNull(sphere.findIntersections(new Ray(new Point(3, 0, 2), new Vector(1, 0, 0))),
                "ERROR: Tangent ray starting after point should return null");

        // **** Group 4: Special cases
        // BV41: Ray's line is outside, ray is orthogonal to ray start to sphere's center line
        assertNull(sphere.findIntersections(new Ray(new Point(0, 0, 3), new Vector(1, 0, 0))),
                "ERROR: Special case outside should return null");

        // BV42: Ray starts inside, ray is orthogonal to ray start to sphere's center line
        assertEquals(List.of(new Point(Math.sqrt(3), 0, 1)),
                sphere.findIntersections(new Ray(new Point(0, 0, 1), new Vector(1, 0, 0))),
                "ERROR: Special case inside should return 1 point");
    }
}