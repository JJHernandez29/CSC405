package Color;

public class Color extends ColorAbstract {

    public Color(double r, double g, double b) throws IllegalArgumentException {
        if (r < 0.0 || r > 1.0 || g < 0.0 || g > 1.0 || b < 0.0 || b > 1.0) {
            throw new IllegalArgumentException("Color components must be in [0.0, 1.0]");
        }
        this.r = r;
        this.g = g;
        this.b = b;
    }

    @Override
    public int[] scale(int s) {
        int R = (int) Math.round(r * s);
        int G = (int) Math.round(g * s);
        int B = (int) Math.round(b * s);

        if (R < 0) R = 0; else if (R > s) R = s;
        if (G < 0) G = 0; else if (G > s) G = s;
        if (B < 0) B = 0; else if (B > s) B = s;

        return new int[]{R, G, B};
    }
}