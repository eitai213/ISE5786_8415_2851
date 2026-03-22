package geometries.impl;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import primitives.*;

/**
 * Unit tests for {@link geometries.impl.Sphere} class.
 */
class SphereTests {
    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link geometries.impl.Sphere#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        Sphere sphere = new Sphere(new Point(0, 0, 0), 1d);

        // ============ Equivalence Partitions Tests ==============
        // EP01: Point on the surface of the sphere
        Vector normal = sphere.getNormal(new Point(0, 0, 1));
        assertEquals(new Vector(0, 0, 1), normal, "Normal on sphere surface is incorrect");
        assertEquals(1d, normal.length(), DELTA, "Sphere normal is not a unit vector");
    }
}