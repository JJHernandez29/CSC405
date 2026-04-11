package Color;

public class ScanConvertLine extends ScanConvertAbstract {

    private static int clamp255(int v) {
        return (v < 0) ? 0 : Math.min(v, 255);
    }

    private static void plot(int x, int y, ColorAbstract c, int[][][] framebuffer) {
        int h = framebuffer[0].length;
        int w = framebuffer[0][0].length;
        if (x < 0 || x >= w || y < 0 || y >= h) return;

        int[] rgb = c.scale(255);
        framebuffer[0][y][x] = clamp255(rgb[0]);
        framebuffer[1][y][x] = clamp255(rgb[1]);
        framebuffer[2][y][x] = clamp255(rgb[2]);
    }

    private static ColorAbstract lerp(ColorAbstract a, ColorAbstract b, double t) {
        double r = a.getR() + (b.getR() - a.getR()) * t;
        double g = a.getG() + (b.getG() - a.getG()) * t;
        double bb = a.getB() + (b.getB() - a.getB()) * t;
        return new Color(r, g, bb);
    }

    @Override
    public void bresenham(int x0, int y0, int x1, int y1,
                          ColorAbstract c0, ColorAbstract c1,
                          int[][][] framebuffer) {

        if (framebuffer == null) {
            throw new NullPointerException("Framebuffer cannot be null.");
        }

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int steps = Math.max(dx, dy);

        if (steps == 0) {
            plot(x0, y0, c0, framebuffer);
            return;
        }

        int sx = (x0 < x1) ? 1 : -1;
        int sy = (y0 < y1) ? 1 : -1;

        int err = dx - dy;
        int x = x0;
        int y = y0;

        int k = 0;
        while (true) {
            double t = (double) k / (double) steps;
            plot(x, y, lerp(c0, c1, t), framebuffer);

            if (x == x1 && y == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }

            k++;
            if (k > steps) {
                k = steps;
            }
        }
    }
}