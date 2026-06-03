package scene;

import geometries.api.Geometry;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;

/**
 * Parses an XML file to construct a Scene object.
 * Updated to support Stage 7 and 8 features: Lights, Emission, and Materials (Reflection & Refraction).
 */
public class SceneXmlParser {

    /**
     * Parses the given XML file and generates a Scene.
     *
     * @param filePath  the path to the XML file
     * @param sceneName the name to assign to the generated scene
     * @return the fully constructed Scene object
     */
    public static Scene parse(String filePath, String sceneName) {
        Scene scene = new Scene(sceneName);

        try {
            File xmlFile = new File(filePath);
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile);
            doc.getDocumentElement().normalize();

            Element root = doc.getDocumentElement();

            // 1. Parse Background Color
            String bgColorStr = root.getAttribute("background-color");
            if (!bgColorStr.isEmpty()) {
                scene.setBackground(parseColor(bgColorStr));
            }

            // 2. Parse Ambient Light
            NodeList ambientNodes = root.getElementsByTagName("ambient-light");
            if (ambientNodes.getLength() > 0) {
                Element ambientElement = (Element) ambientNodes.item(0);
                String ambientColorStr = ambientElement.getAttribute("color");
                scene.setAmbientLight(new AmbientLight(parseColor(ambientColorStr)));
            }

            // 3. Parse Lights (Stage 7)
            NodeList lightsNodes = root.getElementsByTagName("lights");
            if (lightsNodes.getLength() > 0) {
                NodeList lightElements = ((Element) lightsNodes.item(0)).getChildNodes();
                for (int i = 0; i < lightElements.getLength(); i++) {
                    if (lightElements.item(i) instanceof Element lightElement) {
                        String nodeName = lightElement.getNodeName();
                        Color intensity = parseColor(lightElement.getAttribute("intensity"));

                        switch (nodeName) {
                            case "directional-light":
                                Vector direction = parseVector(lightElement.getAttribute("direction"));
                                scene.lights.add(new DirectionalLight(intensity, direction));
                                break;
                            case "point-light":
                                Point position = parsePoint(lightElement.getAttribute("position"));
                                PointLight pl = new PointLight(intensity, position);
                                if (lightElement.hasAttribute("kC")) pl.setKc(Double.parseDouble(lightElement.getAttribute("kC")));
                                if (lightElement.hasAttribute("kL")) pl.setKl(Double.parseDouble(lightElement.getAttribute("kL")));
                                if (lightElement.hasAttribute("kQ")) pl.setKq(Double.parseDouble(lightElement.getAttribute("kQ")));
                                scene.lights.add(pl);
                                break;
                            case "spot-light":
                                Point spotPos = parsePoint(lightElement.getAttribute("position"));
                                Vector spotDir = parseVector(lightElement.getAttribute("direction"));
                                SpotLight sl = new SpotLight(intensity, spotPos, spotDir);
                                if (lightElement.hasAttribute("kC")) sl.setKc(Double.parseDouble(lightElement.getAttribute("kC")));
                                if (lightElement.hasAttribute("kL")) sl.setKl(Double.parseDouble(lightElement.getAttribute("kL")));
                                if (lightElement.hasAttribute("kQ")) sl.setKq(Double.parseDouble(lightElement.getAttribute("kQ")));
                                if (lightElement.hasAttribute("narrow-beam")) sl.setNarrowBeam(Double.parseDouble(lightElement.getAttribute("narrow-beam")));
                                scene.lights.add(sl);
                                break;
                        }
                    }
                }
            }

            // 4. Parse Geometries (Stage 6, 7, 8)
            NodeList geometriesNodes = root.getElementsByTagName("geometries");
            if (geometriesNodes.getLength() > 0) {
                Element geometriesRoot = (Element) geometriesNodes.item(0);
                NodeList shapes = geometriesRoot.getChildNodes();

                for (int i = 0; i < shapes.getLength(); i++) {
                    if (shapes.item(i) instanceof Element shapeElement) {
                        String nodeName = shapeElement.getNodeName();
                        Geometry geom = null;

                        switch (nodeName) {
                            case "sphere":
                                Point center = parsePoint(shapeElement.getAttribute("center"));
                                double radius = Double.parseDouble(shapeElement.getAttribute("radius"));
                                geom = new Sphere(center, radius);
                                break;
                            case "triangle":
                                Point p0 = parsePoint(shapeElement.getAttribute("p0"));
                                Point p1 = parsePoint(shapeElement.getAttribute("p1"));
                                Point p2 = parsePoint(shapeElement.getAttribute("p2"));
                                geom = new Triangle(p0, p1, p2);
                                break;
                        }

                        if (geom != null) {
                            // Parse Emission
                            if (shapeElement.hasAttribute("emission")) {
                                geom.setEmission(parseColor(shapeElement.getAttribute("emission")));
                            }

                            // Parse Material properties
                            Material material = new Material();
                            boolean hasMaterial = false;

                            if (shapeElement.hasAttribute("kA")) { material.setKa(parseDouble3(shapeElement.getAttribute("kA"))); hasMaterial = true; }
                            if (shapeElement.hasAttribute("kD")) { material.setKD(parseDouble3(shapeElement.getAttribute("kD"))); hasMaterial = true; }
                            if (shapeElement.hasAttribute("kS")) { material.setKS(parseDouble3(shapeElement.getAttribute("kS"))); hasMaterial = true; }
                            if (shapeElement.hasAttribute("kT")) { material.setKT(parseDouble3(shapeElement.getAttribute("kT"))); hasMaterial = true; }
                            if (shapeElement.hasAttribute("kR")) { material.setKR(parseDouble3(shapeElement.getAttribute("kR"))); hasMaterial = true; }
                            if (shapeElement.hasAttribute("shininess")) { material.setShininess(Integer.parseInt(shapeElement.getAttribute("shininess"))); hasMaterial = true; }

                            if (hasMaterial) {
                                geom.setMaterial(material);
                            }

                            scene.geometries.add(geom);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse XML scene file: " + e.getMessage());
            e.printStackTrace();
        }

        return scene;
    }

    /**
     * Helper method to parse a space-separated string into a Color.
     */
    private static Color parseColor(String colorStr) {
        String[] rgb = colorStr.trim().split("\\s+");
        return new Color(
                Double.parseDouble(rgb[0]),
                Double.parseDouble(rgb[1]),
                Double.parseDouble(rgb[2])
        );
    }

    /**
     * Helper method to parse a space-separated string into a Point.
     */
    private static Point parsePoint(String pointStr) {
        String[] xyz = pointStr.trim().split("\\s+");
        return new Point(
                Double.parseDouble(xyz[0]),
                Double.parseDouble(xyz[1]),
                Double.parseDouble(xyz[2])
        );
    }

    /**
     * Helper method to parse a space-separated string into a Vector.
     */
    private static Vector parseVector(String vectorStr) {
        String[] xyz = vectorStr.trim().split("\\s+");
        return new Vector(
                Double.parseDouble(xyz[0]),
                Double.parseDouble(xyz[1]),
                Double.parseDouble(xyz[2])
        );
    }

    /**
     * Helper method to parse a space-separated string or a single number into a Double3.
     */
    private static Double3 parseDouble3(String str) {
        String[] parts = str.trim().split("\\s+");
        if (parts.length == 1) {
            return new Double3(Double.parseDouble(parts[0]));
        } else if (parts.length >= 3) {
            return new Double3(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
        }
        return Double3.ZERO;
    }
}