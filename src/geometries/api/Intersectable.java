package geometries.api;

import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import java.util.List;

public abstract class Intersectable {

    /** The bounding box (AABB) of the geometry, used for acceleration. */
    public BoundingBox box = null;

    /** Toggle to enable/disable BVH acceleration from the tests */
    public static boolean bvhIsOn = false;

    public static final class Intersection {
        public final Geometry geometry;
        public final Point point;
        public final Material material;
        public LightSource light;
        public Vector l;
        public double lNormal;
        public Vector normal;
        public Vector v;
        public double vNormal;

        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            this.material = geometry.getMaterial();
        }
        // ... (Keep the rest of your Intersection methods: equals, toString)
    }

    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray);

    /**
     * NVI entry point. Returns the intersections of the given ray with this geometry/collection.
     * Uses AABB (Axis-Aligned Bounding Box) filtering if BVH is turned on.
     * * @param  ray the ray to intersect
     * @return a list of intersections or {@code null} if none
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        // PERFORMANCE ACCELERATION (Stage 10):
        // If BVH is ON, and this geometry has a bounding box, check box intersection first!
        if (bvhIsOn && box != null && !box.intersect(ray)) {
            return null; // Ray missed the box, skip complex geometry intersection!
        }

        return calcIntersectionsHelper(ray);
    }

    public final List<Point> findIntersections(Ray ray) {
        var intersections = calcIntersections(ray);
        return intersections == null ? null : intersections.stream()
                .map(intersection -> intersection.point)
                .toList();
    }
}