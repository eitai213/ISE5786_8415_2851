package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import geometries.api.Intersectable;
import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import primitives.Point;
import primitives.Vector;
import java.util.List;

/**
 * Integration tests for Camera ray construction and geometries intersection.
 */
class CameraIntersectionIntegration {

    /**
     * Helper method to calculate and assert the total number of intersections
     * from all rays sent through a 3x3 view plane.
     *
     * @param camera   the camera to shoot rays from
     * @param geometry the 3D geometry to intersect with
     * @param expected the expected total number of intersections
     * @param testName the name of the test for the assertion message
     */
    private void assertIntersectionsCount(Camera camera, Intersectable geometry, int expected, String testName) {
        int count = 0;
        // Loop through all pixels of a 3x3 resolution view plane
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 3; ++j) {
                List<Point> intersections = geometry.findIntersections(camera.constructRay(j, i));
                if (intersections != null) {
                    count += intersections.size();
                }
            }
        }
        assertEquals(expected, count, testName);
    }

    @Test
    void testCameraRaySphereIntegration() {
        // Camera positioned at the origin
        Camera camera1 = Camera.getBuilder()
                .setLocation(Point.ZERO)
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1).setVpSize(3, 3).setResolution(3, 3).build();

        // Camera moved slightly back on the Z axis
        Camera camera2 = Camera.getBuilder()
                .setLocation(new Point(0, 0, 0.5))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1).setVpSize(3, 3).setResolution(3, 3).build();

        // TC01: Sphere is small and directly in front. Only the center ray intersects (2 points).
        assertIntersectionsCount(camera1, new Sphere(new Point(0, 0, -3), 1), 2, "TC01: Small sphere");

        // TC02: Sphere is huge. All 9 rays intersect the sphere twice (18 points).
        assertIntersectionsCount(camera2, new Sphere(new Point(0, 0, -2.5), 2.5), 18, "TC02: Huge sphere");

        // TC03: Medium sphere. Center ray and 4 edge rays intersect (10 points).
        assertIntersectionsCount(camera2, new Sphere(new Point(0, 0, -2), 2), 10, "TC03: Medium sphere");

        // TC04: Camera is inside a huge sphere. All 9 rays intersect the sphere once (9 points).
        assertIntersectionsCount(camera1, new Sphere(new Point(0, 0, -1), 4), 9, "TC04: Inside sphere");

        // TC05: Sphere is behind the camera. 0 intersections.
        assertIntersectionsCount(camera1, new Sphere(new Point(0, 0, 1), 0.5), 0, "TC05: Sphere behind camera");
    }

    @Test
    void testCameraRayPlaneIntegration() {
        Camera camera = Camera.getBuilder()
                .setLocation(Point.ZERO)
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1).setVpSize(3, 3).setResolution(3, 3).build();

        // TC01: Plane is completely parallel to the view plane. All 9 rays intersect (9 points).
        assertIntersectionsCount(camera, new Plane(new Point(0, 0, -5), new Vector(0, 0, 1)), 9, "TC01: Parallel plane");

        // TC02: Plane is slightly tilted but still covers the entire view plane. All 9 rays intersect (9 points).
        assertIntersectionsCount(camera, new Plane(new Point(0, 0, -5), new Vector(0, 1, 2)), 9, "TC02: Slightly tilted plane");

        // TC03: Plane is highly tilted. Only the middle and bottom rows of rays intersect it (6 points).
        assertIntersectionsCount(camera, new Plane(new Point(0, 0, -5), new Vector(0, 1, 1)), 6, "TC03: Highly tilted plane");
    }

    @Test
    void testCameraRayTriangleIntegration() {
        Camera camera = Camera.getBuilder()
                .setLocation(Point.ZERO)
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1).setVpSize(3, 3).setResolution(3, 3).build();

        // TC01: Small triangle. Only the center ray intersects (1 point).
        assertIntersectionsCount(camera, new Triangle(
                new Point(0, 1, -2), new Point(1, -1, -2), new Point(-1, -1, -2)), 1, "TC01: Small triangle");

        // TC02: Tall and narrow triangle. The center ray and top-center ray intersect (2 points).
        assertIntersectionsCount(camera, new Triangle(
                new Point(0, 20, -2), new Point(1, -1, -2), new Point(-1, -1, -2)), 2, "TC02: Tall triangle");
    }
}