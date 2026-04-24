package Color;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class SceneObject extends SceneObjectAbstract {

    public SceneObject(String stlfilename) throws IOException {
        super();
        this.triangles = STLParser.read(stlfilename);

        for (TriangleAbstract tri : triangles) {
            for (VectorAbstract v : tri.getVertices()) {
                v.setColor(new Color(1.0, 1.0, 1.0));
            }
        }
    }

    public void colorCubeFaces() {
        VectorAbstract objectCenter = getCenter();
        VectorAbstract[] extents = getExtents();
        double halfX = (extents[1].getX() - extents[0].getX()) / 2.0;
        double halfY = (extents[1].getY() - extents[0].getY()) / 2.0;
        double halfZ = (extents[1].getZ() - extents[0].getZ()) / 2.0;
        double epsilon = Math.max(1e-9, Math.max(halfX, Math.max(halfY, halfZ)) * 1e-6);

        for (TriangleAbstract tri : triangles) {
            VectorAbstract center = tri.getCenter();
            double dx = center.getX() - objectCenter.getX();
            double dy = center.getY() - objectCenter.getY();
            double dz = center.getZ() - objectCenter.getZ();

            double ax = Math.abs(dx / (halfX == 0.0 ? 1.0 : halfX));
            double ay = Math.abs(dy / (halfY == 0.0 ? 1.0 : halfY));
            double az = Math.abs(dz / (halfZ == 0.0 ? 1.0 : halfZ));

            Color faceColor;
            if (ax >= ay - epsilon && ax >= az - epsilon) {
                faceColor = dx >= 0.0 ? new Color(1.0, 0.0, 0.0) : new Color(0.0, 1.0, 1.0);
            } else if (ay >= ax - epsilon && ay >= az - epsilon) {
                faceColor = dy >= 0.0 ? new Color(0.0, 1.0, 0.0) : new Color(1.0, 0.0, 1.0);
            } else {
                faceColor = dz >= 0.0 ? new Color(0.0, 0.0, 1.0) : new Color(1.0, 1.0, 0.0);
            }

            for (VectorAbstract v : tri.getVertices()) {
                v.setColor(new Color(faceColor.getR(), faceColor.getG(), faceColor.getB()));
            }
        }
    }

    @Override
    public void rotate(VectorAbstract axis, double theta) {
        double radians = Math.toRadians(theta);
        VectorAbstract center = getCenter();
        ArrayList<TriangleAbstract> updated = new ArrayList<>();

        for (TriangleAbstract tri : triangles) {
            updated.add(tri.rotateAxis(axis, center, radians, tri));
        }

        triangles = updated;
    }

    @Override
    public void translate(VectorAbstract trans) {
        ArrayList<TriangleAbstract> updated = new ArrayList<>();

        for (TriangleAbstract tri : triangles) {
            updated.add(tri.translate(trans, tri));
        }

        triangles = updated;
    }

    @Override
    public void scale(VectorAbstract scale) {
        VectorAbstract center = getCenter();
        ArrayList<TriangleAbstract> updated = new ArrayList<>();

        for (TriangleAbstract tri : triangles) {
            updated.add(tri.scale(scale, center, tri));
        }

        triangles = updated;
    }

    @Override
    public void render(int[][][] framebuffer, boolean shownormals, ShaderAbstract.FILLSTYLE fill, VectorAbstract viewpoint) {
        ArrayList<TriangleAbstract> ordered = new ArrayList<>(triangles);
        Collections.sort(ordered, Comparator.comparingDouble(t -> -t.getCenter().getZ()));

        for (TriangleAbstract tri : ordered) {
            tri.render(framebuffer, shownormals, fill, viewpoint);
        }
    }

    @Override
    public VectorAbstract getCenter() {
        if (triangles == null || triangles.isEmpty()) {
            return new Vector(0.0, 0.0, 0.0, null);
        }

        double sx = 0.0;
        double sy = 0.0;
        double sz = 0.0;
        int count = 0;

        for (TriangleAbstract tri : triangles) {
            for (VectorAbstract v : tri.getVertices()) {
                sx += v.getX();
                sy += v.getY();
                sz += v.getZ();
                count++;
            }
        }

        return new Vector(sx / count, sy / count, sz / count, null);
    }

    @Override
    public VectorAbstract[] getExtents() {
        if (triangles == null || triangles.isEmpty()) {
            Vector zero = new Vector(0.0, 0.0, 0.0, null);
            return new VectorAbstract[]{zero, zero};
        }

        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (TriangleAbstract tri : triangles) {
            for (VectorAbstract v : tri.getVertices()) {
                minX = Math.min(minX, v.getX());
                minY = Math.min(minY, v.getY());
                minZ = Math.min(minZ, v.getZ());
                maxX = Math.max(maxX, v.getX());
                maxY = Math.max(maxY, v.getY());
                maxZ = Math.max(maxZ, v.getZ());
            }
        }

        return new VectorAbstract[]{
                new Vector(minX, minY, minZ, null),
                new Vector(maxX, maxY, maxZ, null)
        };
    }
}