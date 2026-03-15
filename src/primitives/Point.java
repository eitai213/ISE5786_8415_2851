package primitives;

/**
 * Class Point is the basic class representing a point in 3D space.
 */
public class Point {
    /** The coordinates of the point */
    protected final Double3 _xyz;

    /** Static zero point for reference */
    public static final Point ZERO = new Point(0, 0, 0);

    /**
     * Constructor to initialize Point with three double values.
     */
    public Point(double x, double y, double z) {
        _xyz = new Double3(x, y, z);
    }

    /**
     * Constructor to initialize Point with a Double3 object.
     */
    public Point(Double3 xyz) {
        _xyz = xyz;
    }

    public Double3 get_point() {
        return _xyz;
    }

    // כאן תממשי את המתודות distance, distanceSquared, add ו-subtract
    public Vector substract(Point point){
        return new Vector(this.get_point().subtract(point.get_point()));
    }
}