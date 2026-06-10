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
 * Basic ray tracer that combines emission, ambient light, local Phong
 * reflection model, and global effects (reflection and refraction).
 * Supports partial shadows through transparency mapping and Glossy surfaces.
 */
class SimpleRayTracer extends RayTracerBase {

    /** Maximum recursion level for color calculation */
    private static final int MAX_CALC_COLOR_LEVEL = 10;

    /** Minimum attenuation coefficient threshold to stop recursion */
    private static final double MIN_CALC_COLOR_K = 0.001;

    /** Initial attenuation coefficient for the primary ray */
    private static final Double3 INITIAL_K = Double3.ONE;

    /** Number of rays for glossy reflection/refraction (e.g. 9 means 3x3 grid) */
    private static final int GLOSSY_BEAM_SIZE = 9;

    /**
     * Constructs a simple ray tracer for the given scene.
     * @param scene the scene to be rendered
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        Intersection closest = findClosestIntersection(ray);
        if (closest == null) {
            return _scene.background;
        }

        // Fill the view-independent part of the intersection cache
        if (!preprocessIntersection(closest, ray.direction())) {
            return _scene.background;
        }

        return calcColor(closest);
    }

    /**
     * Helper method to find the closest intersection of a ray with the scene.
     * @param ray the intersecting ray
     * @return the closest intersection, or null if no intersections are found
     */
    private Intersection findClosestIntersection(Ray ray) {
        var intersections = _scene.geometries.calcIntersections(ray);
        return ray.findClosestIntersection(intersections);
    }

    /**
     * Initiates the color calculation for a given intersection.
     * Adds the ambient light base color to the recursive color calculation.
     * @param intersection the intersection point and geometry
     * @return the fully calculated color
     */
    private Color calcColor(Intersection intersection) {
        Color color = calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K);
        color = color.add(_scene.ambientLight.getIntensity().scale(intersection.material.kA));
        return color;
    }

    /**
     * Recursive method to calculate the color including local and global effects.
     * @param intersection the intersection point and geometry
     * @param level        the current recursion level
     * @param k            the cumulative attenuation factor
     * @return the calculated color
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        Color color = intersection.geometry.getEmission();
        color = color.add(calcColorLocalEffects(intersection));

        return 1 == level ? color : color.add(calcGlobalEffects(intersection, level, k));
    }

    /**
     * Calculates the global effects (reflection and refraction/transparency)
     * for a given intersection by casting secondary rays.
     * Supports Glossy Surfaces (Blur) by casting a beam of rays.
     * * @param intersection the intersection record
     * @param level        the current recursion level
     * @param k            the cumulative attenuation factor
     * @return the combined color of reflection and refraction
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        Color color = Color.BLACK;

        // Calculate reflection
        Double3 kR = intersection.material.kR;
        if (kR.product(k).isGreaterThan(MIN_CALC_COLOR_K)) {
            Vector r = intersection.v.subtract(intersection.normal.scale(2 * intersection.vNormal));
            java.util.List<Ray> reflectedBeam = constructBeam(intersection.point, r, intersection.normal, intersection.material.blurRadius);
            Color avgColor = Color.BLACK;
            for (Ray ray : reflectedBeam) {
                avgColor = avgColor.add(calcGlobalEffect(ray, level, kR, k));
            }
            color = color.add(avgColor.reduce(reflectedBeam.size()));
        }

        // Calculate refraction (transparency)
        Double3 kT = intersection.material.kT;
        if (kT.product(k).isGreaterThan(MIN_CALC_COLOR_K)) {
            Vector t = intersection.v;
            java.util.List<Ray> refractedBeam = constructBeam(intersection.point, t, intersection.normal, intersection.material.blurRadius);
            Color avgColor = Color.BLACK;
            for (Ray ray : refractedBeam) {
                avgColor = avgColor.add(calcGlobalEffect(ray, level, kT, k));
            }
            color = color.add(avgColor.reduce(refractedBeam.size()));
        }

        return color;
    }

    /**
     * Helper method to process a single global effect (reflection or refraction ray).
     * @param ray   the secondary ray to trace
     * @param level the current recursion level
     * @param kx    the material attenuation factor (kR or kT)
     * @param k     the cumulative attenuation factor
     * @return the color contribution of the ray
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 kx, Double3 k) {
        Double3 kkx = kx.product(k);
        if (kkx.isLowerThan(MIN_CALC_COLOR_K)) {
            return Color.BLACK;
        }

        Intersection closest = findClosestIntersection(ray);
        if (closest == null) {
            return _scene.background.scale(kx);
        }
        if (!preprocessIntersection(closest, ray.direction())) {
            return _scene.background.scale(kx);
        }

        return calcColor(closest, level - 1, kkx).scale(kx);
    }

    /**
     * Constructs a scattered beam of rays around a central direction vector for glossy surfaces.
     * Uses Jittered Super-Sampling on a virtual target plane.
     * * @param p          the origin point
     * @param dir        the central ideal direction vector
     * @param normal     the normal vector at the origin point
     * @param blurRadius the radius of the blur target area (0 means perfect reflection)
     * @return a list of rays representing the beam
     */
    private java.util.List<Ray> constructBeam(Point p, Vector dir, Vector normal, double blurRadius) {
        // Perfect mirror/glass, no scatter needed (saves performance)
        if (primitives.Util.isZero(blurRadius)) {
            return java.util.List.of(new Ray(p, dir, normal));
        }

        java.util.List<Ray> beam = new java.util.LinkedList<>();
        Point pc = p.add(dir); // Virtual target plane at distance 1.0

        // Find two orthogonal vectors to the direction to build the grid
        Vector vUp;
        try {
            // Attempt cross product with X-Axis. Throws exception if parallel.
            vUp = dir.crossProduct(Vector.AXIS_X).normalize();
        } catch (IllegalArgumentException e) {
            // If dir is parallel to X-Axis, safely use Y-Axis.
            vUp = dir.crossProduct(Vector.AXIS_Y).normalize();
        }
        Vector vRight = dir.crossProduct(vUp).normalize();

        int gridSize = (int) Math.sqrt(GLOSSY_BEAM_SIZE);
        double subGridSize = (blurRadius * 2) / gridSize;

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                double dy = -(row - (gridSize - 1) / 2d) * subGridSize;
                double dx = (col - (gridSize - 1) / 2d) * subGridSize;

                // Jittering for glossy rays
                double jitterX = (Math.random() - 0.5) * subGridSize;
                double jitterY = (Math.random() - 0.5) * subGridSize;

                Point target = pc;
                if (!primitives.Util.isZero(dx + jitterX)) target = target.add(vRight.scale(dx + jitterX));
                if (!primitives.Util.isZero(dy + jitterY)) target = target.add(vUp.scale(dy + jitterY));

                beam.add(new Ray(p, target.subtract(p), normal));
            }
        }
        return beam;
    }

    /**
     * Sums the diffuse and specular contributions of every external light source.
     * Multiplies the light intensity by the calculated transparency/shadow factor.
     * @param intersection the intersection record
     * @return the combined local-effects color
     */
    private Color calcColorLocalEffects(Intersection intersection) {
        Color color = Color.BLACK;
        for (LightSource lightSource : _scene.lights) {
            if (!preprocessLightSource(intersection, lightSource)) {
                continue;
            }

            // Calculate the accumulated transparency factor from the light source to the point
            Double3 ktr = transparency(intersection);
            if (ktr.isGreaterThan(MIN_CALC_COLOR_K)) {
                Color lightIntensity = lightSource.getIntensity(intersection.point).scale(ktr);
                Double3 diffuse = calcDiffuse(intersection);
                Double3 specular = calcSpecular(intersection);
                color = color.add(lightIntensity.scale(diffuse.add(specular)));
            }
        }
        return color;
    }

    /**
     * Calculates the cumulative light attenuation (transparency factor)
     * between the intersection point and the light source.
     * @param intersection the intersection record
     * @return the cumulative transparency multiplier triad (Double3)
     */
    private Double3 transparency(Intersection intersection) {
        Vector lightDirection = intersection.l.scale(-1);
        Ray lightRay = new Ray(intersection.point, lightDirection, intersection.normal);

        var intersections = _scene.geometries.calcIntersections(lightRay);
        if (intersections == null || intersections.isEmpty()) {
            return Double3.ONE; // Fully unshaded
        }

        double lightDistance = intersection.light.getDistance(intersection.point);
        Double3 ktr = Double3.ONE;

        for (Intersection geoIntersection : intersections) {
            if (alignZero(geoIntersection.point.distance(intersection.point) - lightDistance) <= 0) {
                ktr = ktr.product(geoIntersection.material.kT);
                // Early stop if light is completely absorbed/attenuated
                if (ktr.isLowerThan(MIN_CALC_COLOR_K)) {
                    return Double3.ZERO;
                }
            }
        }
        return ktr;
    }

    /**
     * Computes the diffuse coefficient for the current light source.
     * @param intersection the intersection record
     * @return the diffuse coefficient triad
     */
    private Double3 calcDiffuse(Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Computes the specular coefficient for the current light source.
     * @param intersection the intersection record
     * @return the specular coefficient triad
     */
    private Double3 calcSpecular(Intersection intersection) {
        var r = intersection.l.subtract(intersection.normal.scale(2d * intersection.lNormal));
        double minusVR = -intersection.v.dotProduct(r);
        if (minusVR <= 0d) {
            return Double3.ZERO;
        }
        double factor = Math.pow(minusVR, intersection.material.nShininess);
        return intersection.material.kS.scale(factor);
    }
}