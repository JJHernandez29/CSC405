package Color;

public class Triangle extends TriangleAbstract {

    private final AffineTransformation transform = new AffineTransformation();
    private final ScanConvertAbstract scanner = new ScanConvertLine();
    private final ShaderAbstract shader = new Shader();

    public Triangle(VectorAbstract v0, VectorAbstract v1, VectorAbstract v2) {
        this.vertices = new VectorAbstract[]{copy(v0), copy(v1), copy(v2)};
    }

    @Override
    public VectorAbstract getCenter() {
        double cx = (vertices[0].getX() + vertices[1].getX() + vertices[2].getX()) / 3.0;
        double cy = (vertices[0].getY() + vertices[1].getY() + vertices[2].getY()) / 3.0;
        double cz = (vertices[0].getZ() + vertices[1].getZ() + vertices[2].getZ()) / 3.0;
        return new Vector(cx, cy, cz, null);
    }

    @Override
    public double getPerimeter() {
        double a = vertices[1].sub(vertices[0]).length();
        double b = vertices[2].sub(vertices[1]).length();
        double c = vertices[0].sub(vertices[2]).length();
        return a + b + c;
    }

    @Override
    public double getArea() {
        VectorAbstract e1 = vertices[1].sub(vertices[0]);
        VectorAbstract e2 = vertices[2].sub(vertices[0]);
        return 0.5 * e1.cross(e2).length();
    }

    @Override
    public VectorAbstract getNormal() {
        VectorAbstract e1 = vertices[1].sub(vertices[0]);
        VectorAbstract e2 = vertices[2].sub(vertices[0]);
        return e1.cross(e2).unit();
    }

    @Override
    public void render(int[][][] framebuffer, boolean shownormal, ShaderAbstract.FILLSTYLE fill, VectorAbstract viewpoint) {
        if (framebuffer == null) {
            throw new NullPointerException("Framebuffer cannot be null.");
        }

        if (!isVisible(viewpoint)) {
            return;
        }

        if (fill == ShaderAbstract.FILLSTYLE.FILL) {
            shader.solidFill(this, framebuffer);
        } else if (fill == ShaderAbstract.FILLSTYLE.SHADE) {
            shader.shadeFill(this, framebuffer);
        }

        drawEdges(framebuffer);

        if (shownormal) {
            drawNormal(framebuffer);
        }
    }

    // Added overload for TriangleFill.java
    public void render(int[][][] framebuffer, boolean shownormal) {
        render(framebuffer, shownormal, ShaderAbstract.FILLSTYLE.NONE, null);
    }

    @Override
    public Triangle rotateX(double theta, VectorAbstract fixedpoint, TriangleAbstract data) {
        return fromMatrix(transform.rotateX(theta, fixedpoint, toMatrix(data)), data);
    }

    @Override
    public Triangle rotateY(double theta, VectorAbstract fixedpoint, TriangleAbstract data) {
        return fromMatrix(transform.rotateY(theta, fixedpoint, toMatrix(data)), data);
    }

    @Override
    public Triangle rotateZ(double theta, VectorAbstract fixedpoint, TriangleAbstract data) {
        return fromMatrix(transform.rotateZ(theta, fixedpoint, toMatrix(data)), data);
    }

    @Override
    public Triangle rotateAxis(VectorAbstract axis, VectorAbstract fixedpoint, double arads, TriangleAbstract data) {
        return fromMatrix(transform.rotateAxis(axis, fixedpoint, arads, toMatrix(data)), data);
    }

    @Override
    public Triangle translate(VectorAbstract transvec, TriangleAbstract data) {
        return fromMatrix(transform.translate(transvec, toMatrix(data)), data);
    }

    @Override
    public Triangle scale(VectorAbstract factor, VectorAbstract fixedpoint, TriangleAbstract data) {
        return fromMatrix(transform.scale(factor, fixedpoint, toMatrix(data)), data);
    }

    @Override
    public boolean isVisible(VectorAbstract viewpoint) {
        if (viewpoint == null) {
            return true;
        }
        return getNormal().dot(viewpoint) < 0.0;
    }

    private void drawEdges(int[][][] framebuffer) {
        drawEdge(vertices[0], vertices[1], framebuffer);
        drawEdge(vertices[1], vertices[2], framebuffer);
        drawEdge(vertices[2], vertices[0], framebuffer);
    }

    private void drawEdge(VectorAbstract a, VectorAbstract b, int[][][] framebuffer) {
        ColorAbstract c0 = a.getColor() == null ? new Color(1.0, 1.0, 1.0) : a.getColor();
        ColorAbstract c1 = b.getColor() == null ? new Color(1.0, 1.0, 1.0) : b.getColor();

        scanner.bresenham(
                (int) Math.round(a.getX()),
                (int) Math.round(a.getY()),
                (int) Math.round(b.getX()),
                (int) Math.round(b.getY()),
                c0,
                c1,
                framebuffer
        );
    }

    private void drawNormal(int[][][] framebuffer) {
        VectorAbstract center = getCenter();
        VectorAbstract end = center.add(getNormal().mult(40.0));
        ColorAbstract white = new Color(1.0, 1.0, 1.0);

        scanner.bresenham(
                (int) Math.round(center.getX()),
                (int) Math.round(center.getY()),
                (int) Math.round(end.getX()),
                (int) Math.round(end.getY()),
                white,
                white,
                framebuffer
        );
    }

    private MatrixAbstract toMatrix(TriangleAbstract triangle) {
        VectorAbstract[] v = triangle.getVertices();

        return new Matrix(new double[][]{
                {v[0].getX(), v[1].getX(), v[2].getX()},
                {v[0].getY(), v[1].getY(), v[2].getY()},
                {v[0].getZ(), v[1].getZ(), v[2].getZ()},
                {1.0, 1.0, 1.0}
        });
    }

    private Triangle fromMatrix(MatrixAbstract matrix, TriangleAbstract source) {
        double[][] m = matrix.getMatrix();
        VectorAbstract[] original = source.getVertices();

        VectorAbstract v0 = new Vector(m[0][0], m[1][0], m[2][0], cloneColor(original[0].getColor()));
        VectorAbstract v1 = new Vector(m[0][1], m[1][1], m[2][1], cloneColor(original[1].getColor()));
        VectorAbstract v2 = new Vector(m[0][2], m[1][2], m[2][2], cloneColor(original[2].getColor()));

        return new Triangle(v0, v1, v2);
    }

    private VectorAbstract copy(VectorAbstract v) {
        return new Vector(v.getX(), v.getY(), v.getZ(), cloneColor(v.getColor()));
    }

    private ColorAbstract cloneColor(ColorAbstract c) {
        if (c == null) {
            return null;
        }
        return new Color(c.getR(), c.getG(), c.getB());
    }
}