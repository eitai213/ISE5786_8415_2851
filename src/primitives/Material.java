package primitives;

/**
 * PDS (Plain Data Structure) describing the optical properties of a geometry's
 * surface.
 * <p>
 * The fields used in the Phong reflection model are exposed directly and can
 * be configured fluently via the {@code setKa}, {@code setKd}, {@code setKs}
 * and {@code setShininess} chained setters.
 */
public class Material {

    /** Attenuation coefficient for ambient light (default {@code (1,1,1)}). */
    public Double3 kA = Double3.ONE;

    /** Diffuse reflection coefficient (default {@link Double3#ZERO}). */
    public Double3 kD = Double3.ZERO;

    /** Specular reflection coefficient (default {@link Double3#ZERO}). */
    public Double3 kS = Double3.ZERO;

    /** Shininess exponent {@code n_sh} for the specular term (default 0). */
    public int nShininess = 0;
    /** Transmission/Transparency coefficient (default {@link Double3#ZERO}). */
    public Double3 kT = Double3.ZERO;

    /** Reflection coefficient (default {@link Double3#ZERO}). */
    public Double3 kR = Double3.ZERO;

    //Anti-Aliasing improving
    /** * Radius for blurry reflections/refractions (Glossy surfaces).
     * 0.0 means a perfect mirror/glass.
     */
    public double blurRadius = 0.0;

    /**
     * Sets the blur radius for glossy reflections and refractions.
     * @param blurRadius the radius of the target area for scattered rays
     * @return this material (builder pattern)
     */
    public Material setBlurRadius(double blurRadius) {
        this.blurRadius = blurRadius;
        return this;
    }

    // ------------------------------------------------------------------
    // Chained setters for kT
    // ------------------------------------------------------------------

    /**
     * Sets the transmission/transparency coefficient using a {@link Double3}.
     * @param kT the new transparency coefficient
     * @return this material (builder pattern)
     */
    public Material setKT(Double3 kT) {
        this.kT = kT;
        return this;
    }

    /**
     * Sets the transmission/transparency coefficient using a single scalar.
     * @param kT the new transparency coefficient
     * @return this material (builder pattern)
     */
    public Material setKT(double kT) {
        this.kT = new Double3(kT);
        return this;
    }

    // ------------------------------------------------------------------
    // Chained setters for kR
    // ------------------------------------------------------------------

    /**
     * Sets the reflection coefficient using a {@link Double3}.
     * @param kR the new reflection coefficient
     * @return this material (builder pattern)
     */
    public Material setKR(Double3 kR) {
        this.kR = kR;
        return this;
    }

    /**
     * Sets the reflection coefficient using a single scalar.
     * @param kR the new reflection coefficient
     * @return this material (builder pattern)
     */
    public Material setKR(double kR) {
        this.kR = new Double3(kR);
        return this;
    }
    /**
     * Sets the ambient attenuation coefficient using a {@link Double3}.
     * @param  kA the new ambient attenuation coefficient
     * @return    this material (builder pattern)
     */
    public Material setKa(Double3 kA) {
        this.kA = kA;
        return this;
    }

    /**
     * Sets the ambient attenuation coefficient using a single scalar
     * (applied uniformly to all three components).
     * @param  kA the new ambient attenuation coefficient
     * @return    this material (builder pattern)
     */
    public Material setKa(double kA) {
        this.kA = new Double3(kA);
        return this;
    }

    // ------------------------------------------------------------------
    // Chained setters for kD
    // ------------------------------------------------------------------

    /**
     * Sets the diffuse reflection coefficient using a {@link Double3}.
     * @param  kD the new diffuse reflection coefficient
     * @return    this material (builder pattern)
     */
    public Material setKD(Double3 kD) {
        this.kD = kD;
        return this;
    }

    /**
     * Sets the diffuse reflection coefficient using a single scalar
     * (applied uniformly to all three components).
     * @param  kD the new diffuse reflection coefficient
     * @return    this material (builder pattern)
     */
    public Material setKD(double kD) {
        this.kD = new Double3(kD);
        return this;
    }

    // ------------------------------------------------------------------
    // Chained setters for kS
    // ------------------------------------------------------------------

    /**
     * Sets the specular reflection coefficient using a {@link Double3}.
     * @param  kS the new specular reflection coefficient
     * @return    this material (builder pattern)
     */
    public Material setKS(Double3 kS) {
        this.kS = kS;
        return this;
    }

    /**
     * Sets the specular reflection coefficient using a single scalar
     * (applied uniformly to all three components).
     * @param  kS the new specular reflection coefficient
     * @return    this material (builder pattern)
     */
    public Material setKS(double kS) {
        this.kS = new Double3(kS);
        return this;
    }

    // ------------------------------------------------------------------
    // Chained setter for nShininess
    // ------------------------------------------------------------------

    /**
     * Sets the shininess exponent {@code n_sh} used by the specular term of
     * the Phong reflection model.
     * @param  nShininess the new shininess exponent
     * @return            this material (builder pattern)
     */
    public Material setShininess(int nShininess) {
        this.nShininess = nShininess;
        return this;
    }

}