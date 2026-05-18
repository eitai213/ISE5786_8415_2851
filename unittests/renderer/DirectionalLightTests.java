package lighting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for {@link DirectionalLight}.
 */
class DirectionalLightTests {

    /** A non-trivial direction used in the tests. */
    private static final Vector DIRECTION = new Vector(1, 1, 1);

    /** The light intensity used in the tests. */
    private static final Color  INTENSITY = new Color(200, 100, 50);

    /** Light under test. */
    private final DirectionalLight light = new DirectionalLight(INTENSITY, DIRECTION);

    // ==================================================================
    // getL
    // ==================================================================

    /** Test the {@link DirectionalLight#getL(Point)} method. */
    @Test
    void testGetL() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: For any point the direction must be the normalized constant direction.
        Vector expected = DIRECTION.normalize();
        assertEquals(expected, light.getL(new Point(10, -5, 3)),
                "Directional light must return its constant normalized direction");

        // TC02: The returned vector must indeed be normalized (length == 1).
        assertEquals(1d, light.getL(Point.ZERO).length(), 1e-10,
                "Directional light direction must be normalized");
    }

    // ==================================================================
    // getIntensity
    // ==================================================================

    /** Test the {@link DirectionalLight#getIntensity(Point)} method. */
    @Test
    void testGetIntensity() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: A directional light has no distance attenuation - the intensity
        //       is the original intensity, regardless of the point.
        assertEquals(INTENSITY, light.getIntensity(new Point(0, 0, 0)),
                "Directional light intensity must not depend on the point (origin)");
        assertEquals(INTENSITY, light.getIntensity(new Point(1000, -500, 250)),
                "Directional light intensity must not depend on the point (far point)");

        // TC02: The accessor of the original intensity must match.
        assertNotNull(light.getIntensity(), "Original intensity must not be null");
        assertEquals(INTENSITY, light.getIntensity(),
                "Original intensity accessor must return the constructor value");
    }
}