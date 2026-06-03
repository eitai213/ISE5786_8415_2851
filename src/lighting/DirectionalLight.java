package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A directional light source whose rays are parallel (e.g. sunlight).
 * <p>
 * A {@code DirectionalLight} has a constant direction and an intensity that
 * does <b>not</b> depend on the distance from the source.
 */
public class DirectionalLight extends Light implements LightSource {

    /** The (normalized) direction in which the light propagates. */
    private final Vector _direction;

    /**
     * Constructs a directional light with the given intensity and propagation
     * direction.
     * <p>
     * The direction vector is normalized before being stored so that
     * {@link #getL(Point)} can return it unchanged.
     * @param intensity the intensity (color) of the light
     * @param direction the propagation direction of the light
     */
    public DirectionalLight(Color intensity, Vector direction) {
        super(intensity);
        this._direction = direction.normalize();
    }

    @Override
    public Vector getL(Point p) {
        // For a directional light, the direction is constant regardless of p.
        return _direction;
    }

    @Override
    public Color getIntensity(Point p) {
        // No distance attenuation for a directional light.
        return _intensity;
    }

    @Override
    public double getDistance(Point point) {
        // Directional light is infinitely far away
        return Double.POSITIVE_INFINITY;
    }

}