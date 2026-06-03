package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * An omnidirectional point light source.
 * <p>
 * A {@code PointLight} radiates light equally in all directions from a fixed
 * position. The intensity that reaches a given point in the scene is
 * attenuated using a quadratic attenuation model with three coefficients:
 * <pre>
 *     I(d) = I0 / (kC + kL * d + kQ * d^2)
 * </pre>
 * where {@code d} is the distance between the light and the illuminated
 * point. The default values are {@code kC = 1}, {@code kL = 0},
 * {@code kQ = 0}, which corresponds to no attenuation.
 */
public class PointLight extends Light implements LightSource {

    /** Position of the light source in the scene. */
    private final Point _position;

    /** Constant attenuation coefficient (default 1). */
    private double _kC = 1d;
    /** Linear attenuation coefficient (default 0). */
    private double _kL = 0d;
    /** Quadratic attenuation coefficient (default 0). */
    private double _kQ = 0d;

    /**
     * Constructs a point light with the given intensity and position.
     * @param intensity the intensity (color) of the light
     * @param position  the position of the light source in the scene
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        this._position = position;
    }

    /**
     * Chained setter for the constant attenuation coefficient {@code kC}.
     * @param  kC the new constant attenuation coefficient
     * @return    this point light (builder pattern)
     */
    public PointLight setKc(double kC) {
        this._kC = kC;
        return this;
    }

    /**
     * Chained setter for the linear attenuation coefficient {@code kL}.
     * @param  kL the new linear attenuation coefficient
     * @return    this point light (builder pattern)
     */
    public PointLight setKl(double kL) {
        this._kL = kL;
        return this;
    }

    /**
     * Chained setter for the quadratic attenuation coefficient {@code kQ}.
     * @param  kQ the new quadratic attenuation coefficient
     * @return    this point light (builder pattern)
     */
    public PointLight setKq(double kQ) {
        this._kQ = kQ;
        return this;
    }

    @Override
    public Vector getL(Point p) {
        // Direction from the light source to the illuminated point.
        return p.subtract(_position).normalize();
    }

    @Override
    public Color getIntensity(Point p) {
        double d  = _position.distance(p);
        double d2 = d * d;
        double attenuation = _kC + _kL * d + _kQ * d2;
        return _intensity.scale(1d / attenuation);
    }

    @Override
    public double getDistance(Point point) {
        // Return the exact distance from the light's position to the illuminated point
        return _position.distance(point);
    }
}
