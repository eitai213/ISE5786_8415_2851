package renderer;

import geometries.api.Intersectable.Intersection;
import lighting.LightSource;
import primitives.Color;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

import static primitives.Util.alignZero;
import static primitives.Util.compareSign;
import static primitives.Util.isZero;

/**
 * Base class for every ray tracer.
 * <p>
 * Concrete subclasses implement {@link #traceRay(Ray)}. This class only holds
 * the {@link Scene} reference and a small set of {@code preprocess*} helpers
 * that populate the {@link Intersection} cache before shading computations.
 */
abstract class RayTracerBase {

    /** The scene this ray tracer is rendering. */
    protected Scene _scene;

    /**
     * Constructs a ray tracer for the given scene.
     * @param scene the scene to be rendered
     */
    public RayTracerBase(Scene scene) {
        this._scene = scene;
    }

    /**
     * Returns the color seen along the given ray.
     * @param  ray the primary ray
     * @return     the calculated color
     */
    abstract Color traceRay(Ray ray);

    /**
     * Populates the intersection cache that is independent of any specific
     * light source: the ray direction, the surface normal and their dot
     * product.
     * @param  intersection the intersection record to populate
     * @param  rayDir       the (normalized) direction of the intersecting ray
     * @return              {@code true} if the surface is meaningfully oriented
     *                      with respect to the ray (i.e. {@code v . normal} is
     *                      not effectively zero — a grazing intersection),
     *                      {@code false} otherwise
     */
    protected boolean preprocessIntersection(Intersection intersection, Vector rayDir) {
        intersection.v       = rayDir;
        intersection.normal  = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return !isZero(intersection.vNormal);
    }

    /**
     * Populates the intersection cache that depends on a particular light
     * source: the light reference, the direction from the source to the
     * intersection point, and the {@code l . normal} dot product.
     * <p>
     * Returns {@code true} only when the camera-to-point direction
     * ({@code v}) and the light-to-point direction ({@code l}) hit the
     * surface from the same side. Equivalently, {@code v . normal} and
     * {@code l . normal} must have the same sign — otherwise the light is
     * coming from "behind" the surface as seen from the camera and should
     * not contribute (this prevents the spurious "butterfly" highlight that
     * the spec warns about).
     * @param  intersection the intersection record to populate
     * @param  light        the light source to process
     * @return              {@code true} if the light may contribute to the
     *                      shading of this intersection
     */
    protected boolean preprocessLightSource(Intersection intersection, LightSource light) {
        intersection.light   = light;
        intersection.l       = light.getL(intersection.point);
        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        // The light must hit the surface from the same side as the viewer.
        return compareSign(intersection.lNormal, intersection.vNormal);
    }
}