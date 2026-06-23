package renderer;

import geometries.impl.*;
import lighting.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Stage 9 - Part 5: AFTER Improvements
 * Geometries in a row, matte floor, glossy HIGHLY reflective mirror wall.
 * Generated WITH Anti-Aliasing, Multithreading, and Glossy Surfaces.
 */
public class Stage9PostTest {

    @Test
    public void testRowShowcaseAfter() {
        Scene scene = new Scene("Shapes Row - After")
                .setBackground(new Color(15, 15, 20))
                .setAmbientLight(new AmbientLight(new Color(5, 5, 5)));

        // --- Materials WITH Stage 9 Enhancements ---
        Material matteFloor = new Material().setKD(0.7).setKS(0.2).setShininess(10);

        // Mirror wall gets a SMALL blur radius (0.4) for a premium brushed metal / glossy mirror look!
        // Highly reflective (KR = 0.85) so it behaves like a real mirror.
        Material mirrorWall = new Material().setKD(0.0).setKS(0.5).setShininess(100).setKR(0.85).setBlurRadius(0.05);

        Material shapeMat = new Material().setKD(0.8).setKS(0.4).setShininess(50);

        Material transparentGlass = new Material().setKD(0.0).setKS(0.5).setShininess(100).setKT(0.85).setKR(0.1).setBlurRadius(0.3);
        Material reflectiveMirror = new Material().setKD(0.0).setKS(0.8).setShininess(100).setKR(0.85).setBlurRadius(0.2);

        // --- Geometries ---
        scene.geometries.add(new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                .setEmission(new Color(35, 35, 35))
                .setMaterial(matteFloor));

        scene.geometries.add(new Plane(new Point(0, 0, -80), new Vector(0, 0, 1))
                .setEmission(new Color(5, 5, 5))
                .setMaterial(mirrorWall));

        scene.geometries.add(new Tube(4, new Ray(new Point(-60, 0.1, -20), new Vector(0, 1, 0)))
                .setEmission(new Color(20, 180, 20))
                .setMaterial(shapeMat));

        scene.geometries.add(new Cylinder(6, new Ray(new Point(-40, 0.1, -20), new Vector(0, 1, 0)), 20)
                .setEmission(new Color(160, 30, 160))
                .setMaterial(shapeMat));

        scene.geometries.add(new Polygon(
                new Point(-25, 0.1, -20), new Point(-10, 0.1, -20),
                new Point(-10, 20, -20), new Point(-25, 20, -20))
                .setEmission(new Color(30, 80, 200))
                .setMaterial(shapeMat));

        scene.geometries.add(new Triangle(new Point(-5, 0.1, -20), new Point(15, 0.1, -20), new Point(5, 20, -20))
                .setEmission(new Color(200, 50, 30))
                .setMaterial(shapeMat));

        scene.geometries.add(new Sphere(new Point(30, 8, -20), 8)
                .setEmission(new Color(0, 0, 0))
                .setMaterial(transparentGlass));

        scene.geometries.add(new Sphere(new Point(55, 8, -20), 8)
                .setEmission(new Color(0, 0, 0))
                .setMaterial(reflectiveMirror));

        // --- 3 Light Sources ---
        scene.lights.add(new SpotLight(new Color(500, 500, 500), new Point(80, 120, 80), new Vector(-1, -1, -1)).setKl(0.0001).setKq(0.00005));
        scene.lights.add(new PointLight(new Color(300, 300, 300), new Point(-80, 100, 80)).setKl(0.001).setKq(0.0001));
        scene.lights.add(new DirectionalLight(new Color(40, 40, 40), new Vector(0, -1, -0.5)));

        // --- Camera WITH STAGE 9 ENHANCEMENTS ---
        Camera camera = Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 40, 180))
                .setDirection(new Point(0, 10, -20))
                .setVpDistance(180)
                .setVpSize(200, 200)
                .setResolution(800, 800)

                // STAGE 9 Enhancements:
                .setAntiAliasing(3)       // Super-Sampling (9 rays per pixel)
                .setMultithreading(4)     // Parallel execution
                .setDebugPrint(0.1)       // Progress tracker

                .build();

        camera.renderImage();
        camera.writeToImage("Stage9_Row_AFTER");
    }
}