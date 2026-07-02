package primitives;

import java.util.Objects;

/**
 * Class Point represents a point in 3D space.
 */
public class Point {

    /** The coordinates of the point */
    protected final Double3 _xyz;

    /** Static zero point for reference */
    public static final Point ZERO = new Point(0, 0, 0);

    /**
     * Constructor to initialize Point with three double values.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     */
    public Point(double x, double y, double z) {
        _xyz = new Double3(x, y, z);
    }

    /**
     * Constructor to initialize Point with a Double3 object.
     *
     * @param xyz Double3 object containing the coordinates
     */
    public Point(Double3 xyz) {
        _xyz = xyz;
    }

    /**
     * Subtracts a given point from this point to create a new vector.
     * Uses Double3.subtract to adhere to the DRY principle.
     *
     * @param other the point to subtract from this point
     * @return a new Vector from the other point to this point
     */
    public final Vector subtract(Point other) {
        return new Vector(this._xyz.subtract(other._xyz));
    }

    /**
     * Adds a given vector to this point to create a new point.
     * Uses Double3.add to adhere to the DRY principle.
     *
     * @param vector the vector to add to this point
     * @return a new Point after moving by the vector
     */
    public Point add(Vector vector) {
        return new Point(this._xyz.add(vector._xyz));
    }

    /**
     * Calculates the squared distance between this point and another point.
     * Calculates directly to avoid creating temporary objects.
     *
     * @param other the other point
     * @return the squared distance between the two points
     */
    public final double distanceSquared(Point other) {
        double dx = this._xyz._d1() - other._xyz._d1();
        double dy = this._xyz._d2() - other._xyz._d2();
        double dz = this._xyz._d3() - other._xyz._d3();

        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Calculates the exact Euclidean distance between this point and another point.
     * Uses distanceSquared to adhere to the DRY principle.
     *
     * @param other the other point
     * @return the exact distance
     */
    public final double distance(Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj instanceof Point other) {
            return this._xyz.equals(other._xyz);
        }
        return false;
    }

    @Override
    public String toString() {
        return "Point " + _xyz.toString();
    }

    // for MP2 AABB
    public double getX() { return _xyz._d1(); }
    public double getY() { return _xyz._d2(); }
    public double getZ() { return _xyz._d3(); }
}