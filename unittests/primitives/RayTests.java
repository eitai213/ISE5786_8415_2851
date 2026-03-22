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
}