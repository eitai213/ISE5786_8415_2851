package renderer;

import geometries.api.Intersectable;
import geometries.impl.*;
import lighting.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Stage 10 - Performance testing and time comparison (Acceleration & Multi-threading)
 * The scene is identical to Stage 9 to show the exact same image.
 */
public class Stage10PerformanceTest {

    /**
     * Helper method to create the scene.
     * Ensures all 4 tests run on the exact same scene.
     */
    /**
     * Helper method to create the scene.
     * Ensures all 4 tests run on the exact same scene from Stage 9.
     */
    /**
     * Helper method to create the scene.
     * Ensures all 4 tests run on the exact same scene from Stage 9.
     */
    private Scene createSharedScene() {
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

        return scene;
    }

    /**
     * Helper method to build the camera base with common properties.
     */
    private Camera.Builder createBaseCameraBuilder(Scene scene) {
        int width = 1024;
        int height = 1024;

        return Camera.getBuilder()
                .setLocation(new Point(0, 40, 180))
                .setDirection(new Point(0, 10, -20))
                .setVpDistance(180)
                .setVpSize(200, 200)
                .setResolution(width, height)
                .setRayTracer(new SimpleRayTracer(scene))
                .setImageWriter(new ImageWriter(width, height)); // Fixed: ImageWriter receives only dimensions
    }

    // =========================================================================
    // Test 1: Acceleration OFF ; Threads OFF
    // =========================================================================
    @Test
    public void test1_AccelerationOff_ThreadingOff() {
        Scene scene = createSharedScene();
        Intersectable.bvhIsOn = false; // Disable BVH acceleration

        Camera camera = createBaseCameraBuilder(scene)
                .setMultithreading(1) // 1 thread = Multithreading is OFF. Change name if needed (e.g. setThreads)
                .build();

        long startTime = System.currentTimeMillis();
        camera.renderImage();
        long endTime = System.currentTimeMillis();

        System.out.println(">>> [Test 1] BVH: OFF | Threads: 1 -> Time: " + (endTime - startTime) + " ms");
        camera.writeToImage("Stage10_1_AccOFF_ThreadsOFF"); // Fixed: writeToImage receives the file name
    }

    // =========================================================================
    // Test 2: Acceleration OFF ; Threads ON
    // =========================================================================
    @Test
    public void test2_AccelerationOff_ThreadingOn() {
        Scene scene = createSharedScene();
        Intersectable.bvhIsOn = false; // Disable BVH acceleration

        Camera camera = createBaseCameraBuilder(scene)
                .setMultithreading(4) // 4 threads = Multithreading is ON
                .build();

        long startTime = System.currentTimeMillis();
        camera.renderImage();
        long endTime = System.currentTimeMillis();

        System.out.println(">>> [Test 2] BVH: OFF | Threads: 4 -> Time: " + (endTime - startTime) + " ms");
        camera.writeToImage("Stage10_2_AccOFF_ThreadsON");
    }

    // =========================================================================
    // Test 3: Acceleration ON ; Threads OFF
    // =========================================================================
    @Test
    public void test3_AccelerationOn_ThreadingOff() {
        Scene scene = createSharedScene();

        // Enable BVH Acceleration!
        Intersectable.bvhIsOn = true;
        scene.geometries.buildBVHTree();

        Camera camera = createBaseCameraBuilder(scene)
                .setMultithreading(1) // 1 thread = Multithreading is OFF
                .build();

        long startTime = System.currentTimeMillis();
        camera.renderImage();
        long endTime = System.currentTimeMillis();

        System.out.println(">>> [Test 3] BVH: ON  | Threads: 1 -> Time: " + (endTime - startTime) + " ms");
        camera.writeToImage("Stage10_3_AccON_ThreadsOFF");
    }

    // =========================================================================
    // Test 4: Acceleration ON ; Threads ON
    // =========================================================================
    @Test
    public void test4_AccelerationOn_ThreadingOn() {
        Scene scene = createSharedScene();

        // Enable BVH Acceleration!
        Intersectable.bvhIsOn = true;
        scene.geometries.buildBVHTree();

        Camera camera = createBaseCameraBuilder(scene)
                .setMultithreading(4) // 4 threads = Multithreading is ON
                .build();

        long startTime = System.currentTimeMillis();
        camera.renderImage();
        long endTime = System.currentTimeMillis();

        System.out.println(">>> [Test 4] BVH: ON  | Threads: 4 -> Time: " + (endTime - startTime) + " ms");
        camera.writeToImage("Stage10_4_AccON_ThreadsON");
    }
}