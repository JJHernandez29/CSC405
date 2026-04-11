package Color;

public class Shader extends ShaderAbstract {

    private static final double EPSILON = 1e-12;

    @Override
    public void solidFill(TriangleAbstract tri, int[][][] framebuffer) {
        fillTriangle(tri, framebuffer, false);
    }

    @Override
    public void shadeFill(TriangleAbstract tri, int[][][] framebuffer) {
        fillTriangle(tri, framebuffer, true);
    }

    private void fillTriangle(TriangleAbstract tri, int[][][] framebuffer, boolean gouraud) {
        if (tri == null) {
            throw new IllegalArgumentException("Triangle cannot be null.");
        }
        if (framebuffer == null) {
            throw new NullPointerException("Framebuffer cannot be null.");
        }

        VectorAbstract[] v = tri.getVertices();
        VectorAbstract v0 = v[0];
        VectorAbstract v1 = v[1];
        VectorAbstract v2 = v[2];

        int height = framebuffer[0].length;
        int width = framebuffer[0][0].length;

        int minX = (int) Math.floor(Math.min(v0.getX(), Math.min(v1.getX(), v2.getX())));
        int maxX = (int) Math.ceil(Math.max(v0.getX(), Math.max(v1.getX(), v2.getX())));
        int minY = (int) Math.floor(Math.min(v0.getY(), Math.min(v1.getY(), v2.getY())));
        int maxY = (int) Math.ceil(Math.max(v0.getY(), Math.max(v1.getY(), v2.getY())));

        minX = Math.max(0, minX);
        minY = Math.max(0, minY);
        maxX = Math.min(width - 1, maxX);
        maxY = Math.min(height - 1, maxY);

        double denom = edge(v0, v1, v2.getX(), v2.getY());
        if (Math.abs(denom) < EPSILON) {
            return;
        }

        Color c0 = getColor(v0, new Color(1.0, 1.0, 1.0));
        Color c1 = getColor(v1, new Color(1.0, 1.0, 1.0));
        Color c2 = getColor(v2, new Color(1.0, 1.0, 1.0));

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double px = x + 0.5;
                double py = y + 0.5;

                double w0 = edge(v1, v2, px, py) / denom;
                double w1 = edge(v2, v0, px, py) / denom;
                double w2 = edge(v0, v1, px, py) / denom;

                boolean inside = (w0 >= -EPSILON && w1 >= -EPSILON && w2 >= -EPSILON)
                        || (w0 <= EPSILON && w1 <= EPSILON && w2 <= EPSILON);

                if (inside) {
                    Color out;
                    if (gouraud) {
                        out = new Color(
                                clamp01(w0 * c0.getR() + w1 * c1.getR() + w2 * c2.getR()),
                                clamp01(w0 * c0.getG() + w1 * c1.getG() + w2 * c2.getG()),
                                clamp01(w0 * c0.getB() + w1 * c1.getB() + w2 * c2.getB())
                        );
                    } else {
                        out = c0;
                    }

                    int[] rgb = out.scale(255);
                    framebuffer[0][y][x] = rgb[0];
                    framebuffer[1][y][x] = rgb[1];
                    framebuffer[2][y][x] = rgb[2];
                }
            }
        }
    }

    private double edge(VectorAbstract a, VectorAbstract b, double px, double py) {
        return (px - a.getX()) * (b.getY() - a.getY()) - (py - a.getY()) * (b.getX() - a.getX());
    }

    private double clamp01(double v) {
        if (v < 0.0) return 0.0;
        if (v > 1.0) return 1.0;
        return v;
    }

    private Color getColor(VectorAbstract v, Color fallback) {
        if (v.getColor() == null) {
            return fallback;
        }
        return new Color(v.getColor().getR(), v.getColor().getG(), v.getColor().getB());
    }
}