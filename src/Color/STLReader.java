package Color;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class STLReader {

    public static Triangle readSingleTriangle(String filename, ColorAbstract color) throws IOException {
        ArrayList<TriangleAbstract> triangles = readTriangles(filename, color);
        if (triangles.isEmpty()) {
            throw new IOException("No triangles found in STL file: " + filename);
        }
        return (Triangle) triangles.get(0);
    }

    public static ArrayList<TriangleAbstract> readTriangles(String filename) throws IOException {
        return readTriangles(filename, new Color(1.0, 1.0, 1.0));
    }

    public static ArrayList<TriangleAbstract> readTriangles(String filename, ColorAbstract color) throws IOException {
        ArrayList<TriangleAbstract> triangles = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            ArrayList<VectorAbstract> verts = new ArrayList<>(3);

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (line.regionMatches(true, 0, "vertex", 0, 6)) {
                    String[] parts = line.split("\\s+");
                    if (parts.length < 4) {
                        throw new IOException("Malformed STL vertex line: " + line);
                    }

                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    double z = Double.parseDouble(parts[3]);

                    verts.add(new Vector(x, y, z, color));

                    if (verts.size() == 3) {
                        triangles.add(new Triangle(verts.get(0), verts.get(1), verts.get(2)));
                        verts.clear();
                    }
                }
            }
        }

        if (triangles.isEmpty()) {
            throw new IOException("No triangles found in STL file: " + filename);
        }

        return triangles;
    }
}