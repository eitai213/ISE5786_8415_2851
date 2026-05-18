package lighting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for {@link SpotLight}.
 */
class SpotLightTests {

    /** Position of the spot used in the tests. */
    private static final Point  POSITION  = new Point(0, 0, 0);

    /** Direction the spot is pointing in (along the +X axis). */
    private static final Vector DIRECTION = new Vector(1, 0, 0);

    /** Spot light intensity used in the tests. */
    private static final Color  INTENSITY = new Color(400, 200, 100);

    // ==================================================================
    // getL
    // ==================================================================

    /** Test the {@link SpotLight#getL(Point)} method. */
    @Test
    void testGetL() {
        SpotLight light = new SpotLight(INTENSITY, POSITION, DIRECTION);

        // ============ Equivalence Partitions Tests ==============

        // TC01: The L vector for a spot light is identical to the one of a
        //       point light at the same position.
        Point  p        = new Point(2, 1, 0);
        Vector expected = p.subtract(POSITION).normalize();
        assertEquals(expected, light.getL(p),
                "Spot light L must point from the source to the illuminated point");

        // TC02: The returned vector must be normalized.
        assertEquals(1d, light.getL(new Point(5, 4, -3)).length(), 1e-10,
                "Spot light L must be normalized");
    }

    // ==================================================================
    // getIntensity
    // ==================================================================

    /** Test the {@link SpotLight#getIntensity(Point)} method. */
    @Test
    void testGetIntensity() {
        SpotLight light = new SpotLight(INTENSITY, POSITION, DIRECTION);

        // ============ Equivalence Partitions Tests ==============

        // TC01: When the illuminated point is exactly on the spot axis
        //       (l . direction == 1), the spot factor is 1 and the intensity
        //       equals the point light intensity (no attenuation by default).
        Color onAxis = light.getIntensity(new Point(10, 0, 0));
        assertEquals(INTENSITY, onAxis,
                "Point exactly on the spot axis must receive the full point-light intensity");

        // TC02: For a point that is inside the cone but off-axis, the
        //       intensity must be scaled by max(0, dir . l).
        Point pOff = new Point(1, 1, 0); // 45 deg off-axis -> cos = sqrt(2)/2
        Color offAxis = light.getIntensity(pOff);
        double cos = DIRECTION.dotProduct(pOff.subtract(POSITION).normalize());
        Color expectedOff = INTENSITY.scale(cos);
        assertEquals(expectedOff, offAxis,
                "Off-axis point must be scaled by the dot product factor");

        // ============ Boundary Values Tests ==============

        // TC11: Points "behind" the spot must receive zero intensity.
        Color behind = light.getIntensity(new Point(-5, 0, 0));
        assertEquals(Color.BLACK, behind,
                "Points behind the spot must not be illuminated");

        // TC12: A 90 degree off-axis point must also receive zero intensity.
        Color perpendicular = light.getIntensity(new Point(0, 1, 0));
        assertEquals(Color.BLACK, perpendicular,
                "A point perpendicular to the spot direction must not be illuminated");
    }
}