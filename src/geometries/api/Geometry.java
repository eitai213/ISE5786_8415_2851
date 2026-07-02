package geometries.api;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

/**
 * Geometry is the base abstract class for all geometric objects...
 */
public abstract class Geometry extends Intersectable{


    private Color emission = Color.BLACK;
    private Material material = new Material();

    /**
     * Gets the emission color of the geometry.
     * * @return the emission color
     */
    public Color getEmission() {
        return emission;
    }

    /**
     * Sets the emission color of the geometry.
     * * @param emission the new emission color
     * @return this Geometry object (builder pattern)
     */
    public Geometry setEmission(Color emission) {
        this.emission = emission;
        return this;
    }

    /**
     * Gets the material properties of the geometry.
     * * @return the material
     */
    public Material getMaterial() {
        return material;
    }

    /**
     * Sets the material properties of the geometry.
     * * @param material the new material
     * @return this Geometry object (builder pattern)
     */
    public Geometry setMaterial(Material material) {
        this.material = material;
        return this;
    }

    /**
     * Calculates the normal vector to the geometry shape at a given point.
     *
     * @param point the point on the geometry surface
     * @return the normal vector to the geometry at the given point
     */
    public abstract Vector getNormal(Point point);
}