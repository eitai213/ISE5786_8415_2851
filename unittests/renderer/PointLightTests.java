package lighting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for {@link PointLight}.
 */
class PointLightTests {

    /** Position of the light source used in the tests. */
    private static final Point POSITION  = new Point(0, 0, 0);

    /** The light intensity used in the tests. */
    private static final Color INTENSITY = new Color(300, 150, 75);

    // ==================================================================
    // getL
    // ==================================================================

    /** Test the {@link PointLight#getL(Point)} method. */
    @Test
    void testGetL() {
        PointLight light = new PointLight(INTENSITY, POSITION);

        // ============ Equivalence Partitions Tests ==============

        // TC01: The returned vector must point from the source to the point.
        Point  p        = new Point(3, 0, 0);
        Vector expected = p.subtract(POSITION).normalize();
        assertEquals(expected, light.getL(p),
                "Point light L must point from the source to the illuminated point");

        // TC02: The returned vector must be normalized.
        assertEquals(1d, light.getL(new Point(1, 2, 3)).length(), 1e-10,
                "Point light L must be normalized");
    }

    // ==================================================================
    // getIntensity
    // ==================================================================

    /** Test the {@link PointLight#getIntensity(Point)} method. */
    @Test
    void testGetIntensity() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: With default attenuation (kC=1, kL=0, kQ=0) the intensity must
        //       equal the original intensity regardless of distance.
        PointLight noAttenuation = new PointLight(INTENSITY, POSITION);
        assertEquals(INTENSITY, noAttenuation.getIntensity(new Point(10, 0, 0)),
                "Without attenuation, intensity must equal the original intensity");

        // TC02: With linear attenuation, the intensity must decrease with distance.
        PointLight linear = new PointLight(INTENSITY, POSITION).setKc(1).setKl(0.5).setKq(0);
        Color c1 = linear.getIntensity(new Point(2, 0, 0)); // d = 2 -> 1 + 1 = 2
        Color expectedLinear = INTENSITY.scale(1d / 2d);
        assertEquals(expectedLinear, c1,
                "Linear attenuation must reduce the intensity by 1 / (kC + kL * d)");

        // TC03: With quadratic attenuation, the intensity drops with d^2.
        PointLight quadratic = new PointLight(INTENSITY, POSITION).setKc(1).setKl(0).setKq(0.25);
        Color c2 = quadratic.getIntensity(new Point(2, 0, 0)); // d = 2 -> 1 + 0.25*4 = 2
        Color expectedQuadratic = INTENSITY.scale(1d / 2d);
        assertEquals(expectedQuadratic, c2,
                "Quadratic attenuation must reduce the intensity by 1 / (kC + kQ * d^2)");

        // ============ Boundary Values Tests ==============

        // TC11: When d -> infinity the intensity must approach zero.
        PointLight strong = new PointLight(INTENSITY, POSITION).setKc(1).setKl(0).setKq(1);
        Color far = strong.getIntensity(new Point(1000, 0, 0));
        assertTrue(far.equals(Color.BLACK)
                        || far.getColor().getRed() + far.getColor().getGreen() + far.getColor().getBlue() <= 1,
                "At very large distances the intensity must be approximately black");
    }
}