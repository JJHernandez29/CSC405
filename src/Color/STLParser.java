package Color;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class STLParser {

    private STLParser() {
    }

    public static ArrayList<TriangleAbstract> read(String filename) throws IOException {
        ArrayList<TriangleAbstract> triangles = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            ArrayList<VectorAbstract> currentVertices = new ArrayList<>(3);

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (startsWithIgnoreCase(line, "vertex")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length < 4) {
                        throw new IOException("Malformed STL vertex line: " + line);
                    }

                    double x = parseDouble(parts[1], line);
                    double y = parseDouble(parts[2], line);
                    double z = parseDouble(parts[3], line);

                    currentVertices.add(new Vector(x, y, z, new Color(1.0, 1.0, 1.0)));

                    if (currentVertices.size() == 3) {
                        triangles.add(new Triangle(
                                currentVertices.get(0),
                                currentVertices.get(1),
                                currentVertices.get(2)
                        ));
                        currentVertices.clear();
                    }
                }
            }

            if (!currentVertices.isEmpty()) {
                throw new IOException("Malformed STL: incomplete triangle at end of file.");
            }
        }

        if (triangles.isEmpty()) {
            throw new IOException("No triangles found in STL file.");
        }

        return triangles;
    }

    private static boolean startsWithIgnoreCase(String text, String prefix) {
        return text.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static double parseDouble(String token, String line) throws IOException {
        try {
            return Double.parseDouble(token);
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid numeric value in STL line: " + line, ex);
        }
    }
}