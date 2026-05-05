package scene;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import primitives.Color;
import primitives.Point;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;

/**
 * Parses an XML file to construct a Scene object.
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

            // 3. Parse Geometries
            NodeList geometriesNodes = root.getElementsByTagName("geometries");
            if (geometriesNodes.getLength() > 0) {
                Element geometriesRoot = (Element) geometriesNodes.item(0);
                NodeList shapes = geometriesRoot.getChildNodes();

                for (int i = 0; i < shapes.getLength(); i++) {
                    if (shapes.item(i) instanceof Element shapeElement) {
                        String nodeName = shapeElement.getNodeName();

                        switch (nodeName) {
                            case "sphere":
                                Point center = parsePoint(shapeElement.getAttribute("center"));
                                double radius = Double.parseDouble(shapeElement.getAttribute("radius"));
                                scene.geometries.add(new Sphere(center, radius));
                                break;
                            case "triangle":
                                Point p0 = parsePoint(shapeElement.getAttribute("p0"));
                                Point p1 = parsePoint(shapeElement.getAttribute("p1"));
                                Point p2 = parsePoint(shapeElement.getAttribute("p2"));
                                scene.geometries.add(new Triangle(p0, p1, p2));
                                break;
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
}