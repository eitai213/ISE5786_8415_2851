package primitives;

/**
 * PDS (Plain Data Structure) class representing the material properties of a geometry.
 */
public class Material {
    /** Attenuation coefficient of ambient light */
    public Double3 kA = Double3.ONE;

    /**
     * Sets the ambient attenuation coefficient using a Double3.
     * * @param kA the attenuation coefficient
     * @return this Material object (builder pattern)
     */
    public Material setKa(Double3 kA) {
        this.kA = kA;
        return this;
    }

    /**
     * Sets the ambient attenuation coefficient using a single double value.
     * * @param kA the attenuation coefficient
     * @return this Material object (builder pattern)
     */
    public Material setKa(double kA) {
        this.kA = new Double3(kA);
        return this;
    }
}