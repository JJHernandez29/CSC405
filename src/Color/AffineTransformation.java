package Color;

public class AffineTransformation extends AffineTransformationAbstract {

    private static final double EPSILON = 1e-12;

    @Override
    public MatrixAbstract rotateX(double theta, VectorAbstract fixedpoint, MatrixAbstract data) {
        validateFixedPoint(fixedpoint);
        validatePointMatrix(data);

        MatrixAbstract transform =
                translation(fixedpoint.getX(), fixedpoint.getY(), fixedpoint.getZ())
                        .mult(rotationX(theta))
                        .mult(translation(-fixedpoint.getX(), -fixedpoint.getY(), -fixedpoint.getZ()));

        return transform.mult(data);
    }

    @Override
    public MatrixAbstract rotateY(double theta, VectorAbstract fixedpoint, MatrixAbstract data) {
        validateFixedPoint(fixedpoint);
        validatePointMatrix(data);

        MatrixAbstract transform =
                translation(fixedpoint.getX(), fixedpoint.getY(), fixedpoint.getZ())
                        .mult(rotationY(theta))
                        .mult(translation(-fixedpoint.getX(), -fixedpoint.getY(), -fixedpoint.getZ()));

        return transform.mult(data);
    }

    @Override
    public MatrixAbstract rotateZ(double theta, VectorAbstract fixedpoint, MatrixAbstract data) {
        validateFixedPoint(fixedpoint);
        validatePointMatrix(data);

        MatrixAbstract transform =
                translation(fixedpoint.getX(), fixedpoint.getY(), fixedpoint.getZ())
                        .mult(rotationZ(theta))
                        .mult(translation(-fixedpoint.getX(), -fixedpoint.getY(), -fixedpoint.getZ()));

        return transform.mult(data);
    }

    @Override
    public MatrixAbstract translate(VectorAbstract transvec, MatrixAbstract data) {
        if (transvec == null) {
            throw new IllegalArgumentException("Translation vector cannot be null.");
        }
        validatePointMatrix(data);

        return translation(transvec.getX(), transvec.getY(), transvec.getZ()).mult(data);
    }

    @Override
    public MatrixAbstract scale(VectorAbstract factor, VectorAbstract fixedpoint, MatrixAbstract data) {
        if (factor == null) {
            throw new IllegalArgumentException("Scale factor cannot be null.");
        }
        validateFixedPoint(fixedpoint);
        validatePointMatrix(data);

        MatrixAbstract transform =
                translation(fixedpoint.getX(), fixedpoint.getY(), fixedpoint.getZ())
                        .mult(scaleMatrix(factor.getX(), factor.getY(), factor.getZ()))
                        .mult(translation(-fixedpoint.getX(), -fixedpoint.getY(), -fixedpoint.getZ()));

        return transform.mult(data);
    }

    @Override
    public MatrixAbstract rotateAxis(VectorAbstract axis, VectorAbstract fixedpoint, double arads, MatrixAbstract data) {
        if (axis == null) {
            throw new IllegalArgumentException("Axis cannot be null.");
        }
        validateFixedPoint(fixedpoint);
        validatePointMatrix(data);

        double axisLength = axis.length();
        if (axisLength < EPSILON) {
            throw new IllegalArgumentException("Axis cannot be the zero vector.");
        }

        VectorAbstract u = axis.unit();
        double x = u.getX();
        double y = u.getY();
        double z = u.getZ();

        double c = Math.cos(arads);
        double s = Math.sin(arads);
        double oneMinusC = 1.0 - c;

        MatrixAbstract arbitraryRotation = new Matrix(new double[][]{
                {c + x * x * oneMinusC,     x * y * oneMinusC - z * s, x * z * oneMinusC + y * s, 0.0},
                {y * x * oneMinusC + z * s, c + y * y * oneMinusC,     y * z * oneMinusC - x * s, 0.0},
                {z * x * oneMinusC - y * s, z * y * oneMinusC + x * s, c + z * z * oneMinusC,     0.0},
                {0.0,                       0.0,                       0.0,                       1.0}
        });

        MatrixAbstract transform =
                translation(fixedpoint.getX(), fixedpoint.getY(), fixedpoint.getZ())
                        .mult(arbitraryRotation)
                        .mult(translation(-fixedpoint.getX(), -fixedpoint.getY(), -fixedpoint.getZ()));

        return transform.mult(data);
    }

    private static void validateFixedPoint(VectorAbstract fixedpoint) {
        if (fixedpoint == null) {
            throw new IllegalArgumentException("Fixed point cannot be null.");
        }
    }

    private static void validatePointMatrix(MatrixAbstract data) {
        if (data == null || data.getMatrix() == null) {
            throw new IllegalArgumentException("Point matrix cannot be null.");
        }

        double[][] m = data.getMatrix();

        if (m.length != 4) {
            throw new IllegalArgumentException("Point data must be 4xN homogeneous coordinates.");
        }

        if (m[0] == null || m[0].length == 0) {
            throw new IllegalArgumentException("Point data must contain at least one column.");
        }

        int cols = m[0].length;
        for (int i = 1; i < 4; i++) {
            if (m[i] == null || m[i].length != cols) {
                throw new IllegalArgumentException("Point matrix must be rectangular.");
            }
        }
    }

    private static MatrixAbstract translation(double tx, double ty, double tz) {
        return new Matrix(new double[][]{
                {1.0, 0.0, 0.0, tx},
                {0.0, 1.0, 0.0, ty},
                {0.0, 0.0, 1.0, tz},
                {0.0, 0.0, 0.0, 1.0}
        });
    }

    private static MatrixAbstract scaleMatrix(double sx, double sy, double sz) {
        return new Matrix(new double[][]{
                {sx,  0.0, 0.0, 0.0},
                {0.0, sy,  0.0, 0.0},
                {0.0, 0.0, sz,  0.0},
                {0.0, 0.0, 0.0, 1.0}
        });
    }

    private static MatrixAbstract rotationX(double theta) {
        double c = Math.cos(theta);
        double s = Math.sin(theta);

        return new Matrix(new double[][]{
                {1.0, 0.0, 0.0, 0.0},
                {0.0, c,  -s,  0.0},
                {0.0, s,   c,  0.0},
                {0.0, 0.0, 0.0, 1.0}
        });
    }

    private static MatrixAbstract rotationY(double theta) {
        double c = Math.cos(theta);
        double s = Math.sin(theta);

        return new Matrix(new double[][]{
                { c,  0.0, s,  0.0},
                {0.0, 1.0, 0.0, 0.0},
                {-s,  0.0, c,  0.0},
                {0.0, 0.0, 0.0, 1.0}
        });
    }

    private static MatrixAbstract rotationZ(double theta) {
        double c = Math.cos(theta);
        double s = Math.sin(theta);

        return new Matrix(new double[][]{
                {c,  -s,  0.0, 0.0},
                {s,   c,  0.0, 0.0},
                {0.0, 0.0, 1.0, 0.0},
                {0.0, 0.0, 0.0, 1.0}
        });
    }
}