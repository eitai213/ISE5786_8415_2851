package lighting;

import primitives.Color;

/**
 * Represents the ambient (background) lighting in the scene.
 * <p>
 * Ambient light models the light that has been reflected so many times in the
 * scene that it can be approximated as being uniform from every direction. It
 * does not have a position or direction and is therefore not a
 * {@link LightSource}.
 * <p>
 * The intensity and its accessor live in the abstract base class {@link Light};
 * this class only adapts the constructor and provides the
 * {@link #NONE} constant.
 */
public class AmbientLight extends Light {

    /** Constant for no ambient light (Black color). */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Constructs an ambient light with the given intensity {@code I_A}.
     * @param iA the intensity (color) of the ambient light
     */
    public AmbientLight(Color iA) {
        super(iA);
    }
}