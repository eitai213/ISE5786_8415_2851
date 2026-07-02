package geometries.impl;

import geometries.api.Intersectable;
import geometries.api.BoundingBox;
import primitives.Point;
import primitives.Ray;

import java.util.LinkedList;
import java.util.List;

/**
 * Composite class containing a collection of intersectable geometries.
 * Includes support for Bounding Volume Hierarchy (BVH) acceleration.
 */
public class Geometries extends Intersectable {

    private final List<Intersectable> _geometries = new LinkedList<>();

    /**
     * Default constructor creating an empty collection of geometries.
     */
    public Geometries() {
    }

    /**
     * Constructor initializing the collection with the provided geometries.
     *
     * @param geometries an array of geometries to add
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds an array of geometries to the collection.
     *
     * @param geometries an array of geometries to add
     */
    public void add(Intersectable... geometries) {
        this._geometries.addAll(List.of(geometries));
    }

    /**
     * Calculates the intersections of a ray with all geometries in the collection.
     * Implements the protected helper method as part of the NVI pattern.
     *
     * @param ray the ray intersecting the geometries
     * @return a list of intersections, or null if no intersections are found
     */
    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        List<Intersection> result = null;

        for (Intersectable geometry : _geometries) {
            // Intersectable.calcIntersections handles BVH AABB check automatically
            List<Intersection> geometryIntersections = geometry.calcIntersections(ray);
            if (geometryIntersections != null) {
                if (result == null) {
                    result = new LinkedList<>(geometryIntersections);
                } else {
                    result.addAll(geometryIntersections);
                }
            }
        }
        return result;
    }

    /**
     * Helper method to get the center of a bounding box on a specific axis.
     *
     * @param box  The bounding box
     * @param axis The axis ('x', 'y', or 'z')
     * @return The center coordinate on the specified axis
     */
    private double getBoxCenter(BoundingBox box, char axis) {
        if (box == null) return 0;
        return switch (axis) {
            case 'x' -> (box.minX + box.maxX) / 2.0;
            case 'y' -> (box.minY + box.maxY) / 2.0;
            case 'z' -> (box.minZ + box.maxZ) / 2.0;
            default -> 0;
        };
    }

    /**
     * Calculates and sets the bounding box for this composite geometry
     * by combining the bounding boxes of all its finite elements.
     * If there are infinite elements inside, this composite box MUST be infinite (null).
     */
    private void createCompositeBoundingBox() {
        if (_geometries == null || _geometries.isEmpty()) {
            this.box = null;
            return;
        }

        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;

        boolean hasFiniteGeometries = false;
        boolean hasInfiniteGeometries = false;

        for (Intersectable geo : _geometries) {
            if (geo.box != null) {
                hasFiniteGeometries = true;
                if (geo.box.minX < minX) minX = geo.box.minX;
                if (geo.box.maxX > maxX) maxX = geo.box.maxX;
                if (geo.box.minY < minY) minY = geo.box.minY;
                if (geo.box.maxY > maxY) maxY = geo.box.maxY;
                if (geo.box.minZ < minZ) minZ = geo.box.minZ;
                if (geo.box.maxZ > maxZ) maxZ = geo.box.maxZ;
            } else {
                hasInfiniteGeometries = true; // Identify infinite geometry (e.g., Plane)
            }
        }

        // If there is an infinite geometry, the whole group has an infinite bounding box (null)
        if (hasInfiniteGeometries) {
            this.box = null;
        } else if (hasFiniteGeometries) {
            this.box = new BoundingBox(minX, maxX, minY, maxY, minZ, maxZ);
        } else {
            this.box = null;
        }
    }

    /**
     * Builds an automatic Bounding Volume Hierarchy (BVH) tree for the geometries.
     * Separates infinite geometries from finite geometries and recursively divides
     * finite geometries into left and right sub-trees based on their spatial distribution.
     */
    public void buildBVHTree() {
        // Stop condition for recursion: if the list has 1 or fewer elements, no need to split
        if (_geometries == null || _geometries.size() <= 1) {
            createCompositeBoundingBox();
            return;
        }

        // 1. Separate finite geometries (with bounding boxes) and infinite geometries
        List<Intersectable> finiteGeos = new LinkedList<>();
        List<Intersectable> infiniteGeos = new LinkedList<>();

        for (Intersectable geo : _geometries) {
            if (geo.box != null) {
                finiteGeos.add(geo);
            } else {
                infiniteGeos.add(geo);
            }
        }

        // If there are not enough finite shapes to build a hierarchy, stop here
        if (finiteGeos.size() <= 1) {
            createCompositeBoundingBox();
            return;
        }

        // 2. Find the bounding box limits of all finite geometries to determine the split axis
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;

        for (Intersectable geo : finiteGeos) {
            if (geo.box.minX < minX) minX = geo.box.minX;
            if (geo.box.maxX > maxX) maxX = geo.box.maxX;
            if (geo.box.minY < minY) minY = geo.box.minY;
            if (geo.box.maxY > maxY) maxY = geo.box.maxY;
            if (geo.box.minZ < minZ) minZ = geo.box.minZ;
            if (geo.box.maxZ > maxZ) maxZ = geo.box.maxZ;
        }

        double sizeX = maxX - minX;
        double sizeY = maxY - minY;
        double sizeZ = maxZ - minZ;

        // 3. Sort ONLY the finite geometries along the longest axis
        if (sizeX > sizeY && sizeX > sizeZ) {
            finiteGeos.sort((g1, g2) -> Double.compare(getBoxCenter(g1.box, 'x'), getBoxCenter(g2.box, 'x')));
        } else if (sizeY > sizeX && sizeY > sizeZ) {
            finiteGeos.sort((g1, g2) -> Double.compare(getBoxCenter(g1.box, 'y'), getBoxCenter(g2.box, 'y')));
        } else {
            finiteGeos.sort((g1, g2) -> Double.compare(getBoxCenter(g1.box, 'z'), getBoxCenter(g2.box, 'z')));
        }

        // 4. Split into two sub-trees (Left and Right nodes)
        int mid = finiteGeos.size() / 2;
        Geometries leftTree = new Geometries();
        Geometries rightTree = new Geometries();

        for (int i = 0; i < mid; i++) leftTree.add(finiteGeos.get(i));
        for (int i = mid; i < finiteGeos.size(); i++) rightTree.add(finiteGeos.get(i));

        // 5. Recursively build the hierarchy for the sub-trees
        leftTree.buildBVHTree();
        rightTree.buildBVHTree();

        // 6. Reassemble the root structure
        _geometries.clear();

        // Add all infinite shapes back to the top level so they are never ignored
        this._geometries.addAll(infiniteGeos);
        this.add(leftTree, rightTree);

        // 7. Update the composite bounding box of THIS node
        this.createCompositeBoundingBox();
    }
}