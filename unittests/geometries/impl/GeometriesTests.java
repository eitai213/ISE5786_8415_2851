package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import geometries.impl.Geometries;
import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;

/**
 * Unit tests for {@link geometries.impl.Geometries} class.
 */
class GeometriesTests {

    /**
     * Test method for {@link geometries.impl.Geometries#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {
        Geometries geometries = new Geometries(
                new Plane(
                        new Point(0, 0, 1),
                        new Vector(0, 0, 1)
                ),
                new Sphere(
                        new Point(0, 0, 2), 0.5
                ),
                new Triangle(
                        new Point(0, 1, 3),
                        new Point(1, 0, 3),
                        new Point(-1, -1, 3)
                )
        );

        // ============ Equivalence Partitions Tests ==============
        // EP01: Some (but not all) shapes are intersected
        List<Point> result1 = geometries.findIntersections(new Ray(new Point(0, 0.9, 0), new Vector(0, 0, 1)));
        assertNotNull(result1, "ERROR: Should intersect some geometries");
        assertEquals(2, result1.size(), "ERROR: Should intersect only the plane");

        // =============== Boundary Values Tests ==================
        // BV01: Empty collection
        Geometries emptyGeometries = new Geometries();
        assertNull(emptyGeometries.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1))),
                "ERROR: Empty geometries should return null");

        // BV02: No shapes are intersected
        assertNull(geometries.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, -1, 0))),
                "ERROR: Ray missing all geometries should return null");

        // BV03: Only one shape is intersected
        List<Point> result3 = geometries.findIntersections(new Ray(new Point(2, 0, 0), new Vector(0, 0, 1)));
        assertNotNull(result3, "ERROR: Should intersect one geometry");
        assertEquals(1, result3.size(), "ERROR: Should intersect exactly one geometry (Plane)");

        // BV04: All shapes are intersected
        List<Point> result4 = geometries.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertNotNull(result4, "ERROR: Should intersect all geometries");
        assertEquals(4, result4.size(), "ERROR: Should intersect plane (1), sphere (2), and triangle (1)");

    }
}