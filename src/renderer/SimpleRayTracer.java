package renderer;

import geometries.api.Intersectable.Intersection;
import lighting.LightSource;
import primitives.Color;
import primitives.Double3;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

import static primitives.Util.alignZero;

/**
 * Basic ray tracer that combines emission, ambient light and the local Phong
 * reflection model (diffuse + specular contributions of every external light
 * source). Includes support for hard shadows.
 */
class SimpleRayTracer extends RayTracerBase {

    /**
     * Delta constant for shifting the shadow ray origin slightly
     * to avoid self-shadowing (acne effect) caused by floating-point inaccuracies.
     */
    private static final double DELTA = 0.1;

    /**
     * Constructs a simple ray tracer for the given scene.
     * @param scene the scene to be rendered
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null || intersections.isEmpty()) {
            return _scene.background;
        }

        Intersection closest = ray.findClosestIntersection(intersections);

        // Fill the view-independent part of the intersection cache; if the
        // ray is grazing the surface there is no meaningful shading to do.
        if (!preprocessIntersection(closest, ray.direction())) {
            return _scene.background;
        }
        return calcColor(closest);
    }

    /**
     * Computes the color visible at the given (already preprocessed)
     * intersection: emission + ambient + the sum of local effects produced
     * by every external light source.
     * @param  intersection the intersection record (with the view-independent
     *                      cache already populated)
     * @return              the calculated color
     */
    private Color calcColor(Intersection intersection) {
        Color ambient   = _scene.ambientLight.getIntensity().scale(intersection.material.kA);
        Color emission  = intersection.geometry.getEmission();
        Color local     = calcColorLocalEffects(intersection);
        return ambient.add(emission, local);
    }

    /**
     * Sums the diffuse and specular contributions of every external light
     * source for the given intersection.
     * @param  intersection the intersection record (with the view-independent
     *                      cache already populated)
     * @return              the combined local-effects color (black if no
     *                      light contributes)
     */
    private Color calcColorLocalEffects(Intersection intersection) {
        Color color = Color.BLACK;
        for (LightSource lightSource : _scene.lights) {
            if (!preprocessLightSource(intersection, lightSource)) {
                continue;
            }

            // --- Stage 8: Check for shadows before adding light contribution ---
            if (unshaded(intersection)) {
                Color    lightIntensity = lightSource.getIntensity(intersection.point);
                Double3  diffuse        = calcDiffuse(intersection);
                Double3  specular       = calcSpecular(intersection);
                color = color.add(lightIntensity.scale(diffuse.add(specular)));
            }
        }
        return color;
    }

    /**
     * Checks whether the current intersection point is unshaded by other geometries
     * from the current light source.
     *
     * @param intersection the intersection record (cache populated with light data)
     * @return true if the point has a clear line of sight to the light, false if shaded
     */
    private boolean unshaded(Intersection intersection) {
        // The direction from the point to the light source is opposite to 'l'
        Vector lightDirection = intersection.l.scale(-1);

        // We shift the point by a small DELTA along the normal to avoid self-intersection
        double nDotL = intersection.normal.dotProduct(lightDirection);
        Vector deltaVector = intersection.normal.scale(nDotL > 0 ? DELTA : -DELTA);
        Point point = intersection.point.add(deltaVector);

        // Create the secondary shadow ray
        Ray lightRay = new Ray(point, lightDirection);

        // Calculate intersections with the shadow ray
        var intersections = _scene.geometries.calcIntersections(lightRay);
        if (intersections == null || intersections.isEmpty()) {
            return true;
        }

        // Get the actual distance from the point to the light source
        double lightDistance = intersection.light.getDistance(intersection.point);

        // Filter intersections: if an intersection is closer to the point than the light, it casts a shadow
        for (Intersection geoIntersection : intersections) {
            // Use alignZero to avoid floating-point inaccuracies
            if (alignZero(geoIntersection.point.distance(intersection.point) - lightDistance) <= 0) {
                return false;
            }
        }

        return true;
    }

    /**
     * Computes the diffuse coefficient for the current light source.
     * <p>
     * Implements the Lambertian term {@code k_D * |l . n|} of the Phong
     * reflection model. The intersection cache is assumed to be already
     * populated by {@link #preprocessLightSource}.
     * @param  intersection the intersection record
     * @return              the diffuse coefficient triad
     */
    private Double3 calcDiffuse(Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Computes the specular coefficient for the current light source.
     * <p>
     * Implements the term {@code k_S * max(0, -v . r) ^ n_sh} of the Phong
     * model, where {@code r = l - 2 * (l . n) * n} is the reflection of the
     * light direction about the surface normal. The intersection cache is
     * assumed to be already populated by {@link #preprocessLightSource}.
     * @param  intersection the intersection record
     * @return              the specular coefficient triad (zero if the
     *                      reflection points away from the viewer)
     */
    private Double3 calcSpecular(Intersection intersection) {
        // r = l - 2 * (l . n) * n
        var r          = intersection.l.subtract(intersection.normal.scale(2d * intersection.lNormal));
        double minusVR = -intersection.v.dotProduct(r);
        if (minusVR <= 0d) {
            return Double3.ZERO;
        }
        double factor = Math.pow(minusVR, intersection.material.nShininess);
        return intersection.material.kS.scale(factor);
    }
}