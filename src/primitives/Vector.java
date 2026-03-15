package primitives;

/**
 * Class Vector represents a mathematical vector in 3D space.
 * It inherits from Point and adds vector-specific operations.
 */
public final class Vector extends Point {

    /** Unit vector in the X direction */
    public static final Vector AXIS_X = new Vector(1, 0, 0);
    /** Unit vector in the Y direction */
    public static final Vector AXIS_Y = new Vector(0, 1, 0);
    /** Unit vector in the Z direction */
    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructor for Vector using three double values.
     * Throws an exception if the provided coordinates create a zero vector.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @throws IllegalArgumentException if the vector is the zero vector
     */
    public Vector(double x, double y, double z) {
        super(x, y, z);
        if (this._xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("Vector cannot be the zero vector");
        }
    }

    /**
     * Constructor for Vector using a Double3 object.
     * Throws an exception if the provided object represents a zero vector.
     *
     * @param xyz Double3 object containing the coordinates
     * @throws IllegalArgumentException if the vector is the zero vector
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (this._xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("Vector cannot be the zero vector");
        }
    }

    /**
     * Adds a given vector to this vector.
     * Uses Double3.add to adhere to the DRY principle.
     *
     * @param other the vector to add
     * @return a new Vector representing the sum
     */
    public Vector add(Vector other) {
        return new Vector(this._xyz.add(other._xyz));
    }

    /**
     * Scales this vector by a scalar.
     * Uses Double3.scale to adhere to the DRY principle.
     *
     * @param scalar the scaling factor
     * @return a new scaled Vector
     */
    public Vector scale(double scalar) {
        return new Vector(this._xyz.scale(scalar));
    }

    /**
     * Calculates the dot product (scalar product) of this vector and another vector.
     * Calculated directly without creating temporary objects.
     *
     * @param other the other vector
     * @return the dot product result (a scalar)
     */
    public double dotProduct(Vector other) {
        return this._xyz._d1() * other._xyz._d1() +
                this._xyz._d2() * other._xyz._d2() +
                this._xyz._d3() * other._xyz._d3();
    }

    /**
     * Calculates the cross product (vector product) of this vector and another vector.
     * Calculated directly without creating temporary objects.
     *
     * @param other the other vector
     * @return a new Vector representing the cross product (orthogonal to both)
     */
    public Vector crossProduct(Vector other) {
        double cx = this._xyz._d2() * other._xyz._d3() - this._xyz._d3() * other._xyz._d2();
        double cy = this._xyz._d3() * other._xyz._d1() - this._xyz._d1() * other._xyz._d3();
        double cz = this._xyz._d1() * other._xyz._d2() - this._xyz._d2() * other._xyz._d1();
        return new Vector(cx, cy, cz);
    }

    /**
     * Calculates the squared length of this vector.
     * Calculated directly without using Math.pow.
     *
     * @return the squared length
     */
    public double lengthSquared() {
        double dx = this._xyz._d1();
        double dy = this._xyz._d2();
        double dz = this._xyz._d3();
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Calculates the exact length of this vector.
     *
     * @return the Euclidean length of the vector
     */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    /**
     * Normalizes this vector (changes its length to 1 while keeping the same direction).
     *
     * @return a new normalized Vector
     */
    public Vector normalize() {
        return scale(1.0 / length());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj instanceof Vector other) {
            return super.equals(other);
        }
        return false;
    }

    @Override
    public String toString() {
        return "Vector: " + _xyz;
    }
}