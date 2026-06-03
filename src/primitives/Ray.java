package primitives;

import geometries.api.Intersectable;

import java.util.List;
import java.util.Objects;

/**
 * Class Ray represents a semi-line in 3D space, defined by a starting point and a direction vector.
 */
public final class Ray {
    /** The starting point of the ray */
    private final Point _origin;
    /** The normalized direction vector of the ray */
    private final Vector _direction;

    /**
     * Delta constant for shifting the ray origin slightly along the normal
     * to avoid self-intersection (acne effect) caused by floating-point inaccuracies.
     */
    private static final double DELTA = 0.1;


    /**
     * Constructor to initialize Ray with a given origin point and direction vector.
     * The direction vector is normalized before being saved.
     *
     * @param origin    the starting point of the ray
     * @param direction the direction vector of the ray (will be normalized)
     */
    public Ray(Point origin, Vector direction) {
        this._origin = origin;
        this._direction = direction.normalize();
    }



    /**
     * Constructor to initialize Ray with a given origin point, direction vector, and a normal vector.
     * The origin is shifted by a small DELTA along the normal to avoid self-intersection.
     *
     * @param origin    the original starting point of the ray
     * @param direction the direction vector of the ray (will be normalized)
     * @param normal    the normal vector at the point
     */
    public Ray(Point origin, Vector direction, Vector normal) {
        this._direction = direction.normalize();

        // Check if the direction and normal are on the same side
        double nDotDir = normal.dotProduct(this._direction);

        // Shift the origin slightly in the direction of the normal
        Vector deltaVector = normal.scale(nDotDir > 0 ? DELTA : -DELTA);
        this._origin = origin.add(deltaVector);
    }
    /**
     * Getter for the origin point.
     *
     * @return the origin point of the ray
     */
    public Point origin() {
        return _origin;
    }

    /**
     * Getter for the direction vector.
     *
     * @return the normalized direction vector of the ray
     */
    public Vector direction() {
        return _direction;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj instanceof Ray other) {
            return this._origin.equals(other._origin) && this._direction.equals(other._direction);
        }
        return false;
    }

    @Override
    public String toString() {
        return "Ray: origin=" + _origin + ", direction=" + _direction;
    }


    /**
     * Calculates a point on the ray at a given distance from the origin.
     * P = P0 + t * v
     *
     * @param t the distance from the origin
     * @return the calculated Point
     */
    public Point getPoint(double t) {
        if (primitives.Util.isZero(t)) {
            return _origin;
        }
        try {
            return _origin.add(_direction.scale(t));
        } catch (IllegalArgumentException e) {
            // התמודדות עם מצב של t שיוצר וקטור אפס (כפי שהוגדר בבנאי של Vector)
            return _origin;
        }
    }

    /**
     * Finds the closest point to the ray's origin from a given list of points.
     *
     * @param points list of points to check
     * @return the closest point, or null if the list is null or empty
     */
    public Point findClosestPoint(List<Point> points) {
        if (points == null || points.isEmpty()) {
            return null;
        }

        Point closest = null;
        double minDistanceSq = Double.POSITIVE_INFINITY; // Initialize to infinity

        for (Point p : points) {
            double distSq = p.distanceSquared(_origin); // Use squared distance for performance
            if (distSq < minDistanceSq) {
                minDistanceSq = distSq;
                closest = p;
            }
        }

        return closest;
    }

    // --- Add these methods to the Ray class ---

    /**
     * Finds the closest intersection from a given list of intersections.
     * * @param intersections list of intersections to check
     * @return the closest intersection, or null if the list is null or empty
     */
    public Intersectable.Intersection findClosestIntersection(List<Intersectable.Intersection> intersections) {
        if (intersections == null || intersections.isEmpty()) {
            return null;
        }

        Intersectable.Intersection closest = null;
        double minDistanceSq = Double.POSITIVE_INFINITY;

        for (Intersectable.Intersection intersection : intersections) {
            double distSq = intersection.point.distanceSquared(_origin);
            if (distSq < minDistanceSq) {
                minDistanceSq = distSq;
                closest = intersection;
            }
        }
        return closest;
    }

}