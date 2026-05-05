package lighting;

import primitives.Color;

/**
 * Represents the ambient lighting in the scene.
 */
public class AmbientLight {

    private final Color _intensity;

    /** Constant for no ambient light (Black color) */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Constructor for AmbientLight.
     * @param color the color/intensity of the ambient light
     */
    public AmbientLight(Color color) {
        this._intensity = color;
    }

    /**
     * Returns the intensity of the ambient light.
     * @return the color intensity
     */
    public Color getIntensity() {
        return _intensity;
    }
}