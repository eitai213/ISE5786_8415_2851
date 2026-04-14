package primitives;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link primitives.Ray} class.
 */
class RayTests {

    /** Default constructor to satisfy JavaDoc generator */
    RayTests() {}

    /**
     * Test method for {@link primitives.Ray#Ray(Point, Vector)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Constructor properly normalizes the direction vector
        Point p = new Point(1, 1, 1);
        Vector unnormalizedDir = new Vector(2, 0, 0);
        Ray ray = new Ray(p, unnormalizedDir);

        assertEquals(new Vector(1, 0, 0), ray.direction(), "ERROR: Ray constructor does not normalize the direction vector");
    }

    /**
     * Test method for {@link primitives.Ray#getPoint(double)}.
     */
    @Test
    void testGetPoint() {
        Ray ray = new Ray(new Point(1, 2, 3), new Vector(1, 0, 0));

        // ============ Equivalence Partitions Tests ==============
        // EP01: Positive t (t > 0)
        assertEquals(new Point(3, 2, 3), ray.getPoint(2),
                "ERROR: getPoint() with positive t is incorrect");

        // EP02: Negative t (t < 0)
        assertEquals(new Point(-1, 2, 3), ray.getPoint(-2),
                "ERROR: getPoint() with negative t is incorrect");

        // =============== Boundary Values Tests ==================
        // BV01: t equals exactly 0
        assertEquals(new Point(1, 2, 3), ray.getPoint(0),
                "ERROR: getPoint() with t=0 should return the origin point");
    }
}