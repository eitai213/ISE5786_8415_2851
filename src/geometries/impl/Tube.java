package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.List;

/**
 * Tube represents an infinite 3D tube (cylinder) in space.
 */
public class Tube extends RadialGeometry {

    /** The central axis ray of the tube */
    protected final Ray _axis;

    /**
     * Constructor for Tube.
     *
     * @param radius the radius of the tube
     * @param axis   the central axis ray of the tube
     */
    public Tube(double radius, Ray axis) {
        super(radius);
        this._axis = axis;
    }

    /**
     * Calculates the normal vector to the tube at a given point on its surface.
     * The method assumes that the provided point is exactly on the tube's surface.
     *
     * @param point a point on the surface of the tube
     * @return the normalized normal vector to the tube at the given point
     */
    @Override
    public Vector getNormal(Point point) {
        // 1. Find the vector from the axis ray's origin to the given point
        Vector p0ToPoint = point.subtract(_axis.origin());

        // 2. Calculate the projection (scalar t) of p0ToPoint onto the ray's direction
        double t = _axis.direction().dotProduct(p0ToPoint);

        // 3. Find the center point O on the axis that is directly opposite to the given point
        Point o = _axis.origin(); // Default to the origin if t is exactly zero

        // Handle the case where the point is not exactly opposite the ray's origin
        if (!Util.isZero(t)) {
            // Using the getPoint method to find the point on the axis
            o = _axis.getPoint(t);
        }

        // 4. Calculate the normal vector from the center point O to the given point on the surface
        Vector normal = point.subtract(o);

        // Return the normalized vector
        return normal.normalize();
    }
    /**
     * Calculates the intersections of a ray with the infinite tube.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the tube
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        Vector v = ray.direction();
        Vector va = _axis.direction();

        // Calculate v - va * (v.dot(va))
        Vector vMinusVaDotVa = v;
        double vDotVa = primitives.Util.alignZero(v.dotProduct(va));
        if (!primitives.Util.isZero(vDotVa)) {
            try {
                vMinusVaDotVa = v.subtract(va.scale(vDotVa));
            } catch (IllegalArgumentException e) {
                // The ray is parallel to the tube axis -> no intersections
                return null;
            }
        }

        double A = vMinusVaDotVa.lengthSquared();

        // Calculate deltaP - va * (deltaP.dot(va))
        Vector deltaP = null;
        try {
            deltaP = ray.origin().subtract(_axis.origin());
        } catch (IllegalArgumentException e) {
            // The ray's origin is exactly at the tube's axis origin
        }

        Vector deltaPMinusVaDotVa = deltaP;
        if (deltaP != null) {
            double deltaPDotVa = primitives.Util.alignZero(deltaP.dotProduct(va));
            if (!primitives.Util.isZero(deltaPDotVa)) {
                try {
                    deltaPMinusVaDotVa = deltaP.subtract(va.scale(deltaPDotVa));
                } catch (IllegalArgumentException e) {
                    deltaPMinusVaDotVa = null; // deltaP is parallel to va
                }
            }
        }

        double B = 0;
        double C = -_radiusSquared;
        if (deltaPMinusVaDotVa != null) {
            B = 2 * primitives.Util.alignZero(vMinusVaDotVa.dotProduct(deltaPMinusVaDotVa));
            C = primitives.Util.alignZero(deltaPMinusVaDotVa.lengthSquared() - _radiusSquared);
        }

        // Solve the quadratic equation: A*t^2 + B*t + C = 0
        double discriminant = primitives.Util.alignZero(B * B - 4 * A * C);
        if (discriminant <= 0) {
            return null; // The ray misses the tube or is tangent to it
        }

        double sqrtDisc = Math.sqrt(discriminant);
        double t1 = primitives.Util.alignZero((-B + sqrtDisc) / (2 * A));
        double t2 = primitives.Util.alignZero((-B - sqrtDisc) / (2 * A));

        List<Intersection> result = null;
        if (t1 > 0) {
            result = new java.util.LinkedList<>();
            result.add(new Intersection(this, ray.getPoint(t1)));
        }
        if (t2 > 0) {
            if (result == null) {
                result = new java.util.LinkedList<>();
            }
            result.add(new Intersection(this, ray.getPoint(t2)));
        }

        return result;
    }
}