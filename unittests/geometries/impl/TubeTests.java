package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import primitives.*;

/**
 * Unit tests for {@link geometries.impl.Tube} class.
 */
class TubeTests {
    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link geometries.impl.Tube#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // Constructor order: double radius, Ray axis
        Tube tube = new Tube(1d, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));

        // ============ Equivalence Partitions Tests ==============
        // EP01: Point on the tube surface in front of the ray's origin
        // The ray starts at (0,0,0) and goes towards Z.
        // We pick a point at Z=1 (in front of origin) on the surface (X=1).
        assertEquals(new Vector(1, 0, 0),
                tube.getNormal(new Point(1, 0, 1)),
                "Normal on the tube surface (in front of the ray) is incorrect");

        // EP02: Point on the tube surface behind the ray's origin
        // We pick a point at Z=-1 (behind the origin) on the surface (X=1).
        assertEquals(new Vector(1, 0, 0), tube.getNormal(new Point(1, 0, -1)),
                "Normal on the tube surface (behind the ray) is incorrect");

        // =============== Boundary Values Tests ==================
        // BV01: Point on the tube surface exactly opposite the ray's origin
        // We pick a point at Z=0 (exactly opposite the origin) on the surface (X=1).
        assertEquals(new Vector(1, 0, 0), tube.getNormal(new Point(1, 0, 0)),
                "Normal on the tube surface exactly opposite the ray's origin is incorrect");
    }
}