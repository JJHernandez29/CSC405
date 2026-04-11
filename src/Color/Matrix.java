package Color;

public class Matrix extends MatrixAbstract {

    private static final double EPSILON = 1e-12;

    public Matrix() {
        this.m = new double[0][0];
    }

    public Matrix(double[][] values) {
        setMatrix(values);
    }

    @Override
    public void setMatrix(double[][] values) {
        validateNotNull(values);
        validateRectangular(values);
        this.m = deepCopy(values);
    }

    @Override
    public MatrixAbstract mult(MatrixAbstract rhs) throws IllegalArgumentException {
        if (rhs == null || rhs.getMatrix() == null) {
            throw new IllegalArgumentException("Right-hand matrix cannot be null.");
        }

        validateNotNull(this.m);
        validateRectangular(this.m);
        validateRectangular(rhs.getMatrix());

        int aRows = this.m.length;
        int aCols = this.m[0].length;
        int bRows = rhs.getMatrix().length;
        int bCols = rhs.getMatrix()[0].length;

        if (aCols != bRows) {
            throw new IllegalArgumentException(
                    "Incompatible dimensions: " + aRows + "x" + aCols + " times " + bRows + "x" + bCols
            );
        }

        double[][] result = new double[aRows][bCols];

        for (int i = 0; i < aRows; i++) {
            for (int j = 0; j < bCols; j++) {
                double sum = 0.0;
                for (int k = 0; k < aCols; k++) {
                    sum += this.m[i][k] * rhs.getMatrix()[k][j];
                }
                result[i][j] = sum;
            }
        }

        return new Matrix(result);
    }

    @Override
    public MatrixAbstract invert() throws ArithmeticException, IllegalArgumentException {
        validateNotNull(this.m);
        validateRectangular(this.m);

        int n = this.m.length;
        if (n == 0 || this.m[0].length != n) {
            throw new IllegalArgumentException("Matrix must be square to invert.");
        }

        double[][] left = deepCopy(this.m);
        double[][] right = identity(n);

        for (int col = 0; col < n; col++) {
            int pivotRow = findPivotRow(left, col);

            if (Math.abs(left[pivotRow][col]) < EPSILON) {
                throw new ArithmeticException("Matrix is singular and cannot be inverted.");
            }

            if (pivotRow != col) {
                swapRows(left, pivotRow, col);
                swapRows(right, pivotRow, col);
            }

            double pivot = left[col][col];
            scaleRow(left, col, 1.0 / pivot);
            scaleRow(right, col, 1.0 / pivot);

            for (int row = 0; row < n; row++) {
                if (row == col) {
                    continue;
                }

                double factor = left[row][col];
                if (Math.abs(factor) > EPSILON) {
                    addScaledRow(left, row, col, -factor);
                    addScaledRow(right, row, col, -factor);
                }
            }
        }

        return new Matrix(right);
    }

    @Override
    public MatrixAbstract transpose() {
        validateNotNull(this.m);
        validateRectangular(this.m);

        int rows = this.m.length;
        int cols = rows == 0 ? 0 : this.m[0].length;
        double[][] result = new double[cols][rows];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[j][i] = this.m[i][j];
            }
        }

        return new Matrix(result);
    }

    @Override
    public MatrixAbstract scale(double s) {
        validateNotNull(this.m);
        validateRectangular(this.m);

        double[][] result = new double[this.m.length][this.m.length == 0 ? 0 : this.m[0].length];

        for (int i = 0; i < this.m.length; i++) {
            for (int j = 0; j < this.m[i].length; j++) {
                result[i][j] = this.m[i][j] * s;
            }
        }

        return new Matrix(result);
    }

    private static double[][] deepCopy(double[][] source) {
        validateNotNull(source);

        double[][] copy = new double[source.length][];
        for (int i = 0; i < source.length; i++) {
            if (source[i] == null) {
                throw new IllegalArgumentException("Matrix rows cannot be null.");
            }
            copy[i] = new double[source[i].length];
            System.arraycopy(source[i], 0, copy[i], 0, source[i].length);
        }
        return copy;
    }

    private static void validateNotNull(double[][] matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("Matrix cannot be null.");
        }
    }

    private static void validateRectangular(double[][] matrix) {
        if (matrix.length == 0) {
            return;
        }

        if (matrix[0] == null) {
            throw new IllegalArgumentException("Matrix rows cannot be null.");
        }

        int cols = matrix[0].length;
        for (int i = 1; i < matrix.length; i++) {
            if (matrix[i] == null) {
                throw new IllegalArgumentException("Matrix rows cannot be null.");
            }
            if (matrix[i].length != cols) {
                throw new IllegalArgumentException("Matrix must be rectangular.");
            }
        }
    }

    private static double[][] identity(int n) {
        double[][] id = new double[n][n];
        for (int i = 0; i < n; i++) {
            id[i][i] = 1.0;
        }
        return id;
    }

    private static int findPivotRow(double[][] matrix, int col) {
        int pivotRow = col;
        double maxAbs = Math.abs(matrix[col][col]);

        for (int row = col + 1; row < matrix.length; row++) {
            double value = Math.abs(matrix[row][col]);
            if (value > maxAbs) {
                maxAbs = value;
                pivotRow = row;
            }
        }

        return pivotRow;
    }

    private static void swapRows(double[][] matrix, int r1, int r2) {
        double[] temp = matrix[r1];
        matrix[r1] = matrix[r2];
        matrix[r2] = temp;
    }

    private static void scaleRow(double[][] matrix, int row, double factor) {
        for (int j = 0; j < matrix[row].length; j++) {
            matrix[row][j] *= factor;
        }
    }

    private static void addScaledRow(double[][] matrix, int targetRow, int sourceRow, double factor) {
        for (int j = 0; j < matrix[targetRow].length; j++) {
            matrix[targetRow][j] += factor * matrix[sourceRow][j];
        }
    }
}