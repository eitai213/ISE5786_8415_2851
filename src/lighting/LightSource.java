package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Common contract for every light source that has a meaningful direction
 * and intensity at a specific point in the scene.
 * <p>
 * Concrete implementations include {@link DirectionalLight},
 * {@link PointLight} and {@link SpotLight}. Ambient light is intentionally
 * <b>not</b> a {@code LightSource}, because it has no position and no
 * direction.
 */
public interface LightSource {

    /**
     * Returns the (normalized) direction vector from the light source to the
     * given (illuminated) point.
     * <p>
     * For a {@link DirectionalLight}, this is always the constant direction
     * vector of the source; for {@link PointLight} and {@link SpotLight}, it
     * is computed from the source position to the given point.
     * @param  p the illuminated point in the scene
     * @return   a unit-length direction vector from the light source to
     *           {@code p}
     */
    Vector getL(Point p);

    /**
     * Returns the intensity (color) of the light arriving at the given point.
     * <p>
     * For {@link DirectionalLight}, the original intensity is returned
     * unchanged; for the other light sources, attenuation with distance
     * (and, for {@link SpotLight}, the angular factor) is applied.
     * @param  p the illuminated point in the scene
     * @return   the color of the light reaching {@code p}
     */
    Color getIntensity(Point p);


    /**
     * Calculates the distance from the light source to a given point in the scene.
     * This is used for shadow calculations to ensure objects behind the light source
     * do not cast a shadow.
     *
     * @param point the illuminated point
     * @return the distance from the light source to the point
     */
    double getDistance(Point point);
}


