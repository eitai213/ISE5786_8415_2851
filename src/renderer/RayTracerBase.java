package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

abstract class RayTracerBase {
    protected Scene _scene;

    public RayTracerBase(Scene scene) {
        this._scene = scene;
    }

    abstract Color traceRay(Ray ray);
}