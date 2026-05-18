package scene;

import geometries.impl.Geometries;
import lighting.AmbientLight;
import lighting.LightSource;
import primitives.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a 3D scene containing geometries, background color, ambient
 * lighting and a collection of external light sources.
 * <p>
 * Built as a Plain Data Structure (PDS): all fields are public and can be
 * read directly; the chained setters are provided for convenience when
 * constructing a scene fluently.
 */
public class Scene {

    /** Human-readable name of the scene. */
    public String name;

    /** Background color used where no geometry is intersected. */
    public Color background = Color.BLACK;

    /** Ambient light affecting every visible surface. */
    public AmbientLight ambientLight = AmbientLight.NONE;

    /** All geometries in the scene. */
    public Geometries geometries = new Geometries();

    /** External light sources in the scene (directional / point / spot). */
    public List<LightSource> lights = new ArrayList<>();

    /**
     * Constructs a scene with the given name.
     * @param name the scene name
     */
    public Scene(String name) {
        this.name = name;
    }

    /**
     * Chained setter for the background color.
     * @param  background the new background color
     * @return            this scene (builder pattern)
     */
    public Scene setBackground(Color background) {
        this.background = background;
        return this;
    }

    /**
     * Chained setter for the ambient light.
     * @param  ambientLight the new ambient light
     * @return              this scene (builder pattern)
     */
    public Scene setAmbientLight(AmbientLight ambientLight) {
        this.ambientLight = ambientLight;
        return this;
    }

    /**
     * Chained setter for the scene's geometries.
     * @param  geometries the new geometries collection
     * @return            this scene (builder pattern)
     */
    public Scene setGeometries(Geometries geometries) {
        this.geometries = geometries;
        return this;
    }
}