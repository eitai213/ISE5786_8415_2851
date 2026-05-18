package lighting;

import primitives.Color;

/**
 * Abstract base class for all lights in the scene.
 * <p>
 * A {@code Light} stores only the original intensity (color) of the light
 * source. Sub-classes are responsible for modeling how that intensity reaches
 * an arbitrary point in the scene (ambient, directional, point, spot, etc.).
 * <p>
 * The {@link #getIntensity()} method defined here is a plain accessor for the
 * original intensity and is <b>not</b> dependent on any point in the scene.
 * The contract for computing the light intensity that actually arrives at a
 * specific point in the scene is defined by the {@link LightSource} interface.
 * <p>
 * The class is package-private on purpose: it is an internal abstraction of
 * the lighting model and should not be exposed outside the {@code lighting}
 * package.
 */
abstract class Light {

    /** The original intensity (color) of the light source. */
    protected final Color _intensity;

    /**
     * Constructs a light with the given intensity.
     * <p>
     * Access is restricted to subclasses, since {@code Light} is an
     * abstract base type and should not be instantiated directly.
     * @param intensity the original intensity (color) of the light source
     */
    protected Light(Color intensity) {
        this._intensity = intensity;
    }

    /**
     * Returns the original intensity (color) of the light source.
     * <p>
     * This is a regular accessor that does not depend on any point in the
     * scene. Sub-classes that need to compute the intensity at a particular
     * point should implement {@link LightSource#getIntensity(primitives.Point)}.
     * @return the original intensity of the light
     */
    public Color getIntensity() {
        return _intensity;
    }
}