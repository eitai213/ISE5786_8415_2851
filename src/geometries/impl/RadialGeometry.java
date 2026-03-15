package geometries.impl;

import geometries.api.Geometry;

/**
 * RadialGeometry is an abstract class that serves as a base for all geometries with a radius.
 */
public abstract class RadialGeometry extends Geometry {

    /** The radius of the geometry */
    protected final double _radius;

    /** The squared radius of the geometry (calculated once for performance) */
    protected final double _radiusSquared;

    /**
     * Constructor for RadialGeometry.
     * Initializes the radius and its squared value.
     *
     * @param radius the radius of the geometry
     */
    public RadialGeometry(double radius) {
        this._radius = radius;
        this._radiusSquared = radius * radius; // חישוב ריבוע ישיר, ללא Math.pow
    }
}