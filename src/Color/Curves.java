package Color;

public class Curves extends CurvesAbstract {

    private VectorAbstract a;
    private VectorAbstract b;
    private VectorAbstract c;
    private VectorAbstract d;

    private final ScanConvertAbstract scanner = new ScanConvertLine();

    @Override
    public void setHermiteCoefs(VectorAbstract p0, VectorAbstract p0prime, VectorAbstract p1prime, VectorAbstract p1) {
        VectorAbstract r0 = p0prime.sub(p0);
        VectorAbstract r1 = p1prime.sub(p1);

        a = p0.mult(2.0).sub(p1.mult(2.0)).add(r0).add(r1);
        b = p0.mult(-3.0).add(p1.mult(3.0)).sub(r0.mult(2.0)).sub(r1);
        c = r0;
        d = p0;
    }

    @Override
    public void renderHermite(ColorAbstract c0, ColorAbstract c1, int[][][] framebuffer) {
        renderStoredCurve(c0, c1, framebuffer);
    }

    @Override
    public void setBezierCoefs(VectorAbstract p0, VectorAbstract p1, VectorAbstract p2, VectorAbstract p3) {
        a = p3.sub(p0).add(p1.mult(3.0)).sub(p2.mult(3.0));
        b = p0.mult(3.0).sub(p1.mult(6.0)).add(p2.mult(3.0));
        c = p1.sub(p0).mult(3.0);
        d = p0;
    }

    @Override
    public void renderBezier(ColorAbstract c0, ColorAbstract c1, int[][][] framebuffer) {
        renderStoredCurve(c0, c1, framebuffer);
    }

    private void renderStoredCurve(ColorAbstract c0, ColorAbstract c1, int[][][] framebuffer) {
        if (a == null || b == null || c == null || d == null) {
            throw new IllegalStateException("Curve coefficients are not initialized.");
        }

        int segments = 200;
        VectorAbstract prev = evaluate(0.0);

        for (int i = 1; i <= segments; i++) {
            double t = i / (double) segments;
            VectorAbstract curr = evaluate(t);

            ColorAbstract startColor = lerp(c0, c1, (i - 1) / (double) segments);
            ColorAbstract endColor = lerp(c0, c1, t);

            scanner.bresenham(
                    (int) Math.round(prev.getX()),
                    (int) Math.round(prev.getY()),
                    (int) Math.round(curr.getX()),
                    (int) Math.round(curr.getY()),
                    startColor,
                    endColor,
                    framebuffer
            );

            prev = curr;
        }
    }

    private VectorAbstract evaluate(double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return a.mult(t3).add(b.mult(t2)).add(c.mult(t)).add(d);
    }

    private ColorAbstract lerp(ColorAbstract c0, ColorAbstract c1, double t) {
        return new Color(
                c0.getR() + (c1.getR() - c0.getR()) * t,
                c0.getG() + (c1.getG() - c0.getG()) * t,
                c0.getB() + (c1.getB() - c0.getB()) * t
        );
    }
}