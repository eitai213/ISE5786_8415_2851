package renderer;

import static java.awt.Color.BLUE;

import org.junit.jupiter.api.Test;

import geometries.api.Geometry;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

/**
 * Tests that render the sphere and triangle scenes from {@link LightsTests}
 * but with <b>all three</b> external light source types active at the same
 * time.
 * <p>
 * The geometric data of the sphere and the triangles is duplicated from
 * {@code LightsTests} on purpose: per the spec the materials are tweaked per
 * test, so the geometries are stored as instance fields (not static) to
 * avoid cross-test interference.
 */
class MultiLightsTests {

    /** Default constructor to satisfy JavaDoc generator. */
    MultiLightsTests() { /* to satisfy JavaDoc generator */ }

    /** Constant for tests resolution. */
    private static final int     RESOLUTION = 500;

    /** Shared shininess exponent for the test materials. */
    private static final int     SHININESS  = 301;

    // ------------------------------------------------------------------
    // Scenes and cameras
    // ------------------------------------------------------------------

    /** Scene used by the sphere test. */
    private final Scene          _scene1   = new Scene("Multi-light sphere");

    /** Scene used by the triangles test. */
    private final Scene          _scene2   = new Scene("Multi-light triangles")
            .setAmbientLight(new AmbientLight(new Color(38, 38, 38)));

    /** Camera builder shared by the sphere test. */
    private final Camera.Builder _camera1 = Camera.getBuilder()
            .setRayTracer(_scene1, RayTracerType.SIMPLE)
            .setLocation(new Point(0, 0, 1000))
            .setDirection(Point.ZERO, Vector.AXIS_Y)
            .setVpSize(150, 150).setVpDistance(1000);

    /** Camera builder shared by the triangles test. */
    private final Camera.Builder _camera2 = Camera.getBuilder()
            .setRayTracer(_scene2, RayTracerType.SIMPLE)
            .setLocation(new Point(0, 0, 1000))
            .setDirection(Point.ZERO, Vector.AXIS_Y)
            .setVpSize(200, 200).setVpDistance(1000);

    // ------------------------------------------------------------------
    // Geometric data (copied from LightsTests, non-static on purpose)
    // ------------------------------------------------------------------

    /** Center of the sphere. */
    private final Point   _sphereCenter   = new Point(0, 0, -50);
    /** Radius of the sphere. */
    private final double  _sphereRadius   = 50d;
    /** Triangle vertices, shared by the two test triangles. */
    private final Point[] _vertices       = {
            new Point(-110, -110, -150),
            new Point( 95,  100, -150),
            new Point( 110, -110, -150),
            new Point(-75,   78,  100)
    };

    // ------------------------------------------------------------------
    // Tests
    // ------------------------------------------------------------------

    /**
     * Sphere illuminated by a directional, a point and a spot light - each
     * with a different color and direction/position.
     */
    @Test
    void testSphereMultiLight() {
        Geometry sphere = new Sphere(_sphereCenter, _sphereRadius)
                .setEmission(new Color(BLUE).reduce(2))
                .setMaterial(new Material().setKD(0.5).setKS(0.5).setShininess(SHININESS));

        _scene1.geometries.add(sphere);

        // Cool blue directional light from the right.
        _scene1.lights.add(new DirectionalLight(new Color(200, 200, 500),
                new Vector(-1, -1, -1)));

        // Warm point light from above-left.
        _scene1.lights.add(new PointLight(new Color(500, 200, 100),
                new Point(-60, 60, 50)).setKl(0.0005).setKq(0.0005));

        // Greenish spot light aimed at the sphere from the front-right.
        _scene1.lights.add(new SpotLight(new Color(200, 600, 200),
                new Point(60, -30, 100), new Vector(-1, 0.5, -1.5))
                .setKl(0.0005).setKq(0.0001));

        _camera1.setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("lightSphereMulti");
    }

    /**
     * Two-triangle scene illuminated by all three light source types at the
     * same time, each painted in a different color and aimed/positioned from
     * a different angle.
     */
    @Test
    void testTrianglesMultiLight() {
        Material mat = new Material()
                .setKD(new Double3(0.2, 0.6, 0.4))
                .setKS(new Double3(0.2, 0.4, 0.3))
                .setShininess(SHININESS);

        Geometry t1 = new Triangle(_vertices[0], _vertices[1], _vertices[2]).setMaterial(mat);
        Geometry t2 = new Triangle(_vertices[0], _vertices[1], _vertices[3]).setMaterial(mat);

        _scene2.geometries.add(t1, t2);

        // Soft red directional light from the upper-left.
        _scene2.lights.add(new DirectionalLight(new Color(300, 100, 100),
                new Vector(1, -1, -1)));

        // Cyan point light placed close to the scene.
        _scene2.lights.add(new PointLight(new Color(100, 300, 300),
                new Point(-50, 50, -80)).setKl(0.0007).setKq(0.0002));

        // Yellow spot light aimed at the triangles from the right.
        _scene2.lights.add(new SpotLight(new Color(600, 500, 100),
                new Point(40, 40, -70), new Vector(-1, -1, -1))
                .setKl(0.0005).setKq(0.0001));

        _camera2.setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("lightTrianglesMulti");
    }
}