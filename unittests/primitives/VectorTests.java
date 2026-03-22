package primitives;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link primitives.Vector} class.
 */
class VectorTests {

    /** Default constructor to satisfy JavaDoc generator */
    VectorTests() {}

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /** Base vector used in tests */
    private static final Vector V1 = new Vector(1, 2, 3);
    /** Vector orthogonal to V1 */
    private static final Vector V2 = new Vector(0, 3, -2);
    /** Vector parallel to V1 but in opposite direction */
    private static final Vector V3 = new Vector(-2, -4, -6);

    /** Error message for general vector operation failures */
    private static final String ERROR_RESULT = "ERROR: operation wrong result";
    /** Error message for missing exception */
    private static final String ERROR_EXCEPTION = "ERROR: Expected exception was not thrown";

    /**
     * Test method for constructor.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Correct vector construction
        assertDoesNotThrow(() -> new Vector(1, 1, 1), "ERROR: Failed constructing a correct vector");

        // =============== Boundary Values Tests ==================
        // BV01: Zero vector construction using coordinate values
        assertThrows(IllegalArgumentException.class, () -> new Vector(0, 0, 0), ERROR_EXCEPTION);

        // BV02: Zero vector construction using Double3 object
        assertThrows(IllegalArgumentException.class, () -> new Vector(Double3.ZERO), ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link primitives.Vector#add(primitives.Vector)}.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Proper addition of two vectors
        assertEquals(new Vector(1, 5, 1), V1.add(V2), ERROR_RESULT);

        // =============== Boundary Values Tests ==================
        // BV01: Addition yielding a zero vector
        assertThrows(IllegalArgumentException.class, () -> V1.add(new Vector(-1, -2, -3)), ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link primitives.Point#subtract(primitives.Point)} as applied to Vectors.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Proper subtraction of two vectors
        assertEquals(new Vector(1, -1, 5), V1.subtract(V2), ERROR_RESULT);

        // =============== Boundary Values Tests ==================
        // BV01: Subtracting a vector from itself (yielding zero vector)
        assertThrows(IllegalArgumentException.class, () -> V1.subtract(V1), ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link primitives.Vector#scale(double)}.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Scaling by a positive scalar
        assertEquals(new Vector(2, 4, 6), V1.scale(2), ERROR_RESULT);
        // EP02: Scaling by a negative scalar
        assertEquals(new Vector(-1, -2, -3), V1.scale(-1), ERROR_RESULT);

        // =============== Boundary Values Tests ==================
        // BV01: Scaling by zero
        assertThrows(IllegalArgumentException.class, () -> V1.scale(0), ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link primitives.Vector#dotProduct(primitives.Vector)}.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Dot product of vectors with acute/obtuse angle
        assertEquals(-28d, V1.dotProduct(V3), DELTA, ERROR_RESULT);

        // =============== Boundary Values Tests ==================
        // BV01: Dot product of orthogonal vectors
        assertEquals(0d, V1.dotProduct(V2), DELTA, ERROR_RESULT);
    }

    /**
     * Test method for {@link primitives.Vector#crossProduct(primitives.Vector)}.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Cross product of two general vectors
        Vector vr = V1.crossProduct(V2);
        // Test that result is orthogonal to operands
        assertEquals(0d, vr.dotProduct(V1), DELTA, "ERROR: crossProduct() result is not orthogonal to 1st operand");
        assertEquals(0d, vr.dotProduct(V2), DELTA, "ERROR: crossProduct() result is not orthogonal to 2nd operand");
        // Check actual cross product result
        assertEquals(new Vector(-13, 2, 3), vr, ERROR_RESULT);

        // =============== Boundary Values Tests ==================
        // BV01: Cross product of parallel vectors
        assertThrows(IllegalArgumentException.class, () -> V1.crossProduct(V3), ERROR_EXCEPTION);
    }

    /**
     * Test method for {@link primitives.Vector#lengthSquared()}.
     */
    @Test
    void testLengthSquared() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Length squared of a vector
        assertEquals(14d, V1.lengthSquared(), DELTA, ERROR_RESULT);
    }

    /**
     * Test method for {@link primitives.Vector#length()}.
     */
    @Test
    void testLength() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Length of a vector
        assertEquals(Math.sqrt(14), V1.length(), DELTA, ERROR_RESULT);
    }

    /**
     * Test method for {@link primitives.Vector#normalize()}.
     */
    @Test
    void testNormalize() {
        // ============ Equivalence Partitions Tests ==============
        // EP01: Normalization of a vector
        Vector n = V1.normalize();
        assertEquals(1d, n.length(), DELTA, "ERROR: normalize() result is not a unit vector");
        // Ensure the normalized vector has the same direction
        assertThrows(IllegalArgumentException.class, () -> V1.crossProduct(n), "ERROR: normalized vector is not in the same direction");
        assertTrue(V1.dotProduct(n) > 0, "ERROR: normalized vector is in the opposite direction");
    }
}