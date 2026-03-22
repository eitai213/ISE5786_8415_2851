package primitives;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link primitives.Point} class.
 */
class PointTests {

    /** Default constructor to satisfy JavaDoc generator */
    PointTests() {}

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /** First point used in tests */
    private static final Point P1 = new Point(1, 2, 3);
    /** Second point used in tests */
    private static final Point P2 = new Point(2, 4, 6);
    /** Vector used for addition tests */
    private static final Vector V1 = new Vector(1, 2, 3);

    /** Error message for wrong subtraction result */
    private static final String ERROR_SUBTRACT = "ERROR: subtract() wrong result";
    /** Error message for wrong addition result */
    private static final String ERROR_ADD = "ERROR: add() wrong result";
    /** Error message for wrong distance result */
    private static final String ERROR_DISTANCE = "ERROR: distance calculation wrong result";

    /**
     * Test method for {@link primitives.Point#subtract(primitives.Point)}.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Proper subtraction of two points
        assertEquals(new Vector(1, 2, 3), P2.subtract(P1), ERROR_SUBTRACT);

        // =============== Boundary Values Tests ==================
        // BV01: Subtracting a point from itself (must throw exception due to zero vector)
        assertThrows(IllegalArgumentException.class, () -> P1.subtract(P1),
                "ERROR: subtract() from itself must throw exception");
    }

    /**
     * Test method for {@link primitives.Point#add(primitives.Vector)}.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Proper addition of a point and a vector
        assertEquals(P2, P1.add(V1), ERROR_ADD);

        // =============== Boundary Values Tests ==================
        // BV01: Adding a vector that results in the center of coordinates (0,0,0)
        assertEquals(new Point(0, 0, 0), P1.add(new Vector(-1, -2, -3)), ERROR_ADD);
    }

    /**
     * Test method for {@link primitives.Point#distanceSquared(primitives.Point)}.
     */
    @Test
    void testDistanceSquared() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Distance squared between two distinct points
        assertEquals(14d, P1.distanceSquared(P2), DELTA, ERROR_DISTANCE);

        // =============== Boundary Values Tests ==================
        // BV01: Distance squared between a point and itself
        assertEquals(0d, P1.distanceSquared(P1), DELTA, ERROR_DISTANCE);
    }

    /**
     * Test method for {@link primitives.Point#distance(primitives.Point)}.
     */
    @Test
    void testDistance() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Distance between two distinct points
        assertEquals(Math.sqrt(14), P1.distance(P2), DELTA, ERROR_DISTANCE);

        // =============== Boundary Values Tests ==================
        // BV01: Distance between a point and itself
        assertEquals(0d, P1.distance(P1), DELTA, ERROR_DISTANCE);
    }
}