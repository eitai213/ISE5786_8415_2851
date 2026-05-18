package renderer;

import geometries.api.Intersectable;
import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;
import java.util.List;

class SimpleRayTracer extends RayTracerBase {

    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        // Use the new NVI method calcIntersections instead of findIntersections
        var intersections = _scene.geometries.calcIntersections(ray);

        if (intersections == null || intersections.isEmpty()) {
            return _scene.background;
        }

        // Find the closest Intersection object
        Intersectable.Intersection closest = ray.findClosestIntersection(intersections);
        return calcColor(closest);
    }

    /**
     * Calculates the color at a specific intersection point.
     * * @param intersection the intersection containing the geometry and point
     * @return the calculated color
     */
    private Color calcColor(Intersectable.Intersection intersection) {
        // Calculated color = Ambient * kA + Emission
        return _scene.ambientLight.getIntensity()
                .scale(intersection.material.kA)
                .add(intersection.geometry.getEmission());
    }

}