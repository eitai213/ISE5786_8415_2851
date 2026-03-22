package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import primitives.*;

/**
 * Unit tests for {@link geometries.impl.Cylinder} class.
 */
class CylinderTests {
    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link geometries.impl.Cylinder#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        Cylinder cylinder = new Cylinder(1d, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)), 2d);

        // ============ Equivalence Partitions Tests ==============
        // EP01: Point on the side surface of the cylinder
        assertEquals(new Vector(1, 0, 0), cylinder.getNormal(new Point(1, 0, 1)),
                "Normal on the side surface is incorrect");

        // EP02: Point on the top base of the cylinder
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(new Point(0.5, 0, 2)),
                "Normal on the top base is incorrect");

        // EP03: Point on the bottom base of the cylinder
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(new Point(0.5, 0, 0)),
                "Normal on the bottom base is incorrect");

        // =============== Boundary Values Tests ==================
        // BV01: Point is exactly at the center of the top base
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(new Point(0, 0, 2)),
                "Normal at the center of the top base is incorrect");

        // BV02: Point is exactly at the center of the bottom base (origin)
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(new Point(0, 0, 0)),
                "Normal at the center of the bottom base is incorrect");

        // BV03: Point on the edge between the side surface and the top base
        assertEquals(new Vector(0, 0, 1), cylinder.getNormal(new Point(1, 0, 2)),
                "Normal on the top edge is incorrect");

        // BV04: Point on the edge between the side surface and the bottom base
        assertEquals(new Vector(0, 0, -1), cylinder.getNormal(new Point(1, 0, 0)),
                "Normal on the bottom edge is incorrect");
    }
}