package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import geometries.impl.Plane;
import primitives.*;
import java.util.List;

/**
 * Unit tests for {@link geometries.impl.Plane} class.
 */
class PlaneTests {
    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for constructors of {@link geometries.impl.Plane}.
     */
    @Test
    void testConstructors() {
        Point p1 = new Point(0, 0, 1);
        Point p2 = new Point(1, 0, 0);
        Point p3 = new Point(0, 1, 0);

        // ============ Equivalence Partitions Tests ==============
        // EP01: Three points that do not lie on the same line
        assertDoesNotThrow(() -> new Plane(p1, p2, p3),
                "Failed constructing a correct plane");

        // EP02: Check if normal is normalized in Plane(Point, Vector) constructor
        Plane plane = new Plane(new Point(0, 0, 1), new Vector(0, 0, 2));
        assertEquals(1d, plane.getNormal(new Point(0, 0, 1)).length(), DELTA,
                "Normal is not normalized in constructor");

        // =============== Boundary Values Tests ==================
        // BV01: Two points are coincident
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(p1, p1, p3),
                "Constructed a plane with two coincident points");

        // BV02: Three points are coincident
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(p1, p1, p1),
                "Constructed a plane with three coincident points");

        // BV03: Three points lie on the same line
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(new Point(1, 1, 1), new Point(2, 2, 2), new Point(3, 3, 3)),
                "Constructed a plane with three collinear points");
    }

    /**
     * Test method for {@link geometries.impl.Plane#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        Plane plane = new Plane(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0));

        // ============ Equivalence Partitions Tests ==============
        // EP01: Point is on the plane but not the reference point
        Vector normal = plane.getNormal(new Point(0.5, 0.5, 0));
        assertEquals(1d, normal.length(), DELTA, "Plane's normal is not a unit vector");

        // =============== Boundary Values Tests ==================
        // BV01: Point is the reference point of the plane
        Plane planeWithRef = new Plane(new Point(0, 0, 1), new Vector(0, 0, 1));
        assertEquals(new Vector(0, 0, 1), planeWithRef.getNormal(new Point(0, 0, 1)),
                "Plane's normal at reference point is incorrect");
    }

    /**
     * Test method for {@link geometries.impl.Plane#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {
        Plane plane = new Plane(new Point(0, 0, 1), new Vector(0, 0, 1)); // Plane Z=1

        // ============ Equivalence Partitions Tests ==============
        // EP01: Ray intersects the plane at one point
        List<Point> result1 = plane.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 1, 1)));
        assertNotNull(result1, "ERROR: Ray should intersect the plane");
        assertEquals(1, result1.size(), "ERROR: Wrong number of points");
        assertEquals(List.of(new Point(1, 1, 1)), result1, "ERROR: Wrong intersection point");

        // EP02: Ray does not intersect the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 1, -1))),
                "ERROR: Ray should not intersect the plane");

        // =============== Boundary Values Tests ==================
        // **** Group 1: Ray is parallel to the plane
        // BV01: Ray is included in the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(1, 0, 0))),
                "ERROR: Ray included in the plane should return null");

        // BV02: Ray is not included in the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 2), new Vector(1, 0, 0))),
                "ERROR: Ray parallel to the plane should return null");

        // **** Group 2: Ray is orthogonal to the plane
        // BV03: Ray starts before the plane
        List<Point> result3 = plane.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertEquals(List.of(new Point(0, 0, 1)), result3,
                "ERROR: Ray orthogonal starting before plane should return 1 point");

        // BV04: Ray starts in the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(0, 0, 1))),
                "ERROR: Ray orthogonal starting in plane should return null");

        // BV05: Ray starts after the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 2), new Vector(0, 0, 1))),
                "ERROR: Ray orthogonal starting after plane should return null");

        // **** Group 3: Ray begins on the plane (but is not parallel or orthogonal)
        // BV06: Ray begins on the plane
        assertNull(plane.findIntersections(new Ray(new Point(1, 1, 1), new Vector(1, 1, 1))),
                "ERROR: Ray starting on the plane should return null");

        // BV07: Ray begins at the reference point of the plane
        assertNull(plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(1, 1, 1))),
                "ERROR: Ray starting at reference point should return null");
    }
}