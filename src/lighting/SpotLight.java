package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A spot light: a point light that is restricted to a cone of directions.
 * <p>
 * The intensity that reaches the illuminated point is multiplied by the
 * (non-negative) dot product between the spot's direction and the
 * light-to-point direction. Negative contributions are clamped to zero so
 * that the spot does not illuminate points "behind" it.
 * <p>
 * An optional narrow-beam factor (used for the bonus part of the stage) can
 * be configured via {@link #setNarrowBeam(double)}; raising the dot product
 * to this exponent makes the cone of light effectively narrower.
 */
public class SpotLight extends PointLight {

    /** The (normalized) direction the spot is pointing in. */
    private final Vector _direction;

    /** Exponent for the optional narrow-beam factor (default 1). */
    private double _narrowBeam = 1d;

    /**
     * Constructs a spot light with the given intensity, position and direction.
     * <p>
     * The direction is normalized before being stored.
     * @param intensity the intensity (color) of the light
     * @param position  the position of the light source in the scene
     * @param direction the direction the spot is pointing in
     */
    public SpotLight(Color intensity, Point position, Vector direction) {
        super(intensity, position);
        this._direction = direction.normalize();
    }

    @Override
    public SpotLight setKc(double kC) {
        return (SpotLight) super.setKc(kC);
    }

    @Override
    public SpotLight setKl(double kL) {
        return (SpotLight) super.setKl(kL);
    }

    @Override
    public SpotLight setKq(double kQ) {
        return (SpotLight) super.setKq(kQ);
    }

    /**
     * Chained setter for the narrow-beam exponent (bonus feature).
     * <p>
     * A value of {@code 1} leaves the cone shape unchanged; larger values
     * produce a sharper, narrower beam.
     * @param  exponent the new narrow-beam exponent
     * @return          this spot light (builder pattern)
     */
    public SpotLight setNarrowBeam(double exponent) {
        this._narrowBeam = exponent;
        return this;
    }

    @Override
    public Color getIntensity(Point p) {
        // Reuse the point-light formula, then multiply by max(0, dir . l)^narrowBeam.
        double cos = _direction.dotProduct(getL(p));
        if (cos <= 0d) {
            return Color.BLACK;
        }
        double factor = (_narrowBeam == 1d) ? cos : Math.pow(cos, _narrowBeam);
        return super.getIntensity(p).scale(factor);
    }
}