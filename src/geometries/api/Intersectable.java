package geometries.api;

import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

/**
 * Abstract base for everything that can be intersected by a ray.
 * <p>
 * Implementations expose a {@code calcIntersections(Ray)} entry point via the
 * NVI pattern; concrete subclasses only need to override the protected
 * {@link #calcIntersectionsHelper(Ray)} method.
 */
public abstract class Intersectable {

    /**
     * PDS describing a single ray-geometry intersection and a small cache of
     * values that the ray tracer needs while shading the point.
     * <p>
     * The cached fields are populated by
     * {@code RayTracerBase.preprocessIntersection(...)} and
     * {@code RayTracerBase.preprocessLightSource(...)} so that the Phong
     * computations can reuse them without recomputing dot products and
     * normals from scratch.
     */
    public static final class Intersection {

        /** The geometry that was hit. */
        public final Geometry geometry;

        /** The intersection point in world coordinates. */
        public final Point point;

        /** The material of {@link #geometry} (cached for convenience). */
        public final Material material;

        // ------------------------------------------------------------------
        // Cache populated by RayTracerBase.preprocessIntersection(...)
        // ------------------------------------------------------------------

        /** Direction of the ray that produced this intersection. */
        public Vector v;

        /** Surface normal at {@link #point}. */
        public Vector normal;

        /** Dot product {@code v . normal} at this intersection. */
        public double vNormal;

        // ------------------------------------------------------------------
        // Cache populated by RayTracerBase.preprocessLightSource(...)
        // ------------------------------------------------------------------

        /** The light source currently being processed. */
        public LightSource light;

        /** Direction from the light source to {@link #point} (normalized). */
        public Vector l;

        /** Dot product {@code l . normal} for the current light source. */
        public double lNormal;

        /**
         * Constructs an intersection record.
         * <p>
         * If {@code geometry} is {@code null} (e.g. when this record is built
         * by helpers such as {@code findClosestPoint}), a default
         * {@link Material} is used so that {@link #material} is never
         * {@code null}.
         * @param geometry the geometry that was hit (may be {@code null})
         * @param point    the intersection point
         */
        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point    = point;
            this.material = geometry == null ? new Material() : geometry.getMaterial();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj instanceof Intersection other) {
                // Compare geometries by reference (==) and points by equals()
                return this.geometry == other.geometry && this.point.equals(other.point);
            }
            return false;
        }

        @Override
        public String toString() {
            return "Intersection: Point=" + point + ", Geometry=" + geometry;
        }
    }

    /**
     * NVI hook: concrete geometries implement the actual intersection logic
     * here.
     * @param  ray the ray to intersect
     * @return     a list of intersections or {@code null}/empty if none
     */
    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray);

    /**
     * NVI entry point. Returns the intersections of the given ray with this
     * geometry/collection.
     * @param  ray the ray to intersect
     * @return     a list of intersections or {@code null} if none
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        return calcIntersectionsHelper(ray);
    }

    /**
     * Convenience helper that returns just the points of the intersections.
     * @param  ray the ray to intersect
     * @return     a list of intersection points or {@code null} if none
     */
    public final List<Point> findIntersections(Ray ray) {
        var intersections = calcIntersections(ray);
        return intersections == null ? null : intersections.stream()
                .map(intersection -> intersection.point)
                .toList();
    }
}