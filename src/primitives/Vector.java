package primitives;

public class Vector extends Point{
    public Vector(double x, double y, double z){
        super(x, y, z);
    }

    public Vector(Double3 _xyz){
        super(_xyz);
    }
}
