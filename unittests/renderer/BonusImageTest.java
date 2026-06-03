package renderer;

import geometries.impl.*;
import lighting.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Stage 8 - Bonus 1: Impressive Image Generation
 * Demonstrating all geometries, materials, lighting, and global effects (shadows, reflection, refraction).
 */
public class BonusImageTest {

    @Test
    public void testFuturisticMuseum() {
        // 1. Create the Scene
        Scene scene = new Scene("Futuristic Museum Bonus")
                .setBackground(new Color(5, 5, 15)) // Dark night blue background
                .setAmbientLight(new AmbientLight(new Color(20, 20, 30))); // Weak ambient light

        // 2. Define reusable materials
        Material mirrorMat = new Material().setKR(0.8).setKS(0.5).setShininess(60);
        Material glassMat = new Material().setKT(0.9).setKR(0.1).setKS(0.8).setShininess(100).setKD(0.1);
        Material goldMat = new Material().setKD(0.4).setKS(0.8).setShininess(80).setKR(0.3);
        Material matteWoodMat = new Material().setKD(0.7).setKS(0.1).setShininess(10);
        Material metalMat = new Material().setKD(0.3).setKS(0.7).setShininess(50).setKR(0.4);

        // 3. Add Geometries (Total: 12 objects, all 6 types)
        scene.geometries.add(
                // 1. Plane: Mirror Floor
                new Plane(new Point(0, 0, -20), new Vector(0, 0, 1))
                        .setEmission(new Color(10, 10, 10))
                        .setMaterial(mirrorMat),

                // 2. Polygon: Back Wall (partially reflective like polished stone)
                new Polygon(
                        new Point(-120, 120, -20),
                        new Point(120, 120, -20),
                        new Point(120, 120, 100),
                        new Point(-120, 120, 100))
                        .setEmission(new Color(15, 15, 25))
                        .setMaterial(new Material().setKD(0.5).setKR(0.2)),

                // 3. Cylinder: Pedestal Base
                new Cylinder(15, new Ray(new Point(0, 0, -20), new Vector(0, 0, 1)), 25)
                        .setEmission(new Color(30, 15, 10))
                        .setMaterial(matteWoodMat),

                // 4. Sphere: Outer Glass/Crystal Ball (sitting on pedestal)
                new Sphere(new Point(0, 0, 25), 20)
                        .setEmission(new Color(0, 0, 10)) // Slight blue tint
                        .setMaterial(glassMat),

                // 5. Sphere: Inner Glowing Core (inside the glass ball)
                new Sphere(new Point(0, 0, 25), 8)
                        .setEmission(new Color(0, 255, 255)) // Glowing Cyan
                        .setMaterial(new Material().setKD(0.1).setKT(0.5)),

                // 6. Tube: Metallic pipe passing diagonally in the background
                new Tube(3, new Ray(new Point(-100, 80, 70), new Vector(1, -0.2, -0.2)))
                        .setEmission(new Color(30, 30, 30))
                        .setMaterial(metalMat),

                // 7. Sphere: Floating metallic purple sphere (Left)
                new Sphere(new Point(-45, 0, 10), 12)
                        .setEmission(new Color(30, 0, 60))
                        .setMaterial(metalMat),

                // 8. Sphere: Floating matte orange sphere (Right)
                new Sphere(new Point(50, -20, 5), 10)
                        .setEmission(new Color(100, 40, 0))
                        .setMaterial(new Material().setKD(0.8).setKS(0.2).setShininess(20)),

                // 9-12. Triangles: A Gold Pyramid (Tetrahedron) placed on the floor
                // Vertices for the pyramid
                // p1, p2, p3 are the base, top is the apex
                new Triangle(new Point(30, -50, -20), new Point(60, -50, -20), new Point(45, -20, -20)) // Base
                        .setEmission(new Color(40, 30, 0)).setMaterial(goldMat),
                new Triangle(new Point(30, -50, -20), new Point(60, -50, -20), new Point(45, -40, 10)) // Side 1
                        .setEmission(new Color(40, 30, 0)).setMaterial(goldMat),
                new Triangle(new Point(60, -50, -20), new Point(45, -20, -20), new Point(45, -40, 10)) // Side 2
                        .setEmission(new Color(40, 30, 0)).setMaterial(goldMat),
                new Triangle(new Point(45, -20, -20), new Point(30, -50, -20), new Point(45, -40, 10)) // Side 3
                        .setEmission(new Color(40, 30, 0)).setMaterial(goldMat)
        );

        // 4. Add Lights
        scene.lights.add(
                // SpotLight focused directly on the crystal ball to create strong specular highlights and shadows
                new SpotLight(new Color(700, 500, 500), new Point(0, -150, 150), new Vector(0, 1, -0.7))
                        .setKl(0.00001).setKq(0.000005)
        );
        scene.lights.add(
                // PointLight to illuminate the dark corners (gives a green/blue atmosphere)
                new PointLight(new Color(0, 100, 255), new Point(60, 60, 80))
                        .setKl(0.001).setKq(0.0001)
        );
        scene.lights.add(
                // DirectionalLight acting as weak moonlight
                new DirectionalLight(new Color(20, 20, 20), new Vector(1, -1, -1))
        );

        // 5. Configure Camera and Render
        Camera camera = Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, -180, 60)) // Looking slightly down from afar
                .setDirection(new Point(0, 0, 15)) // Target is near the crystal ball
                .setVpDistance(150)
                .setVpSize(200, 200)
                .setResolution(800, 800) // High resolution for the final impressive image
                .build();

        camera.renderImage();
        camera.writeToImage("bonus_impressive_scene");
    }
}