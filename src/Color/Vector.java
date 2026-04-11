package Color;

public class Vector extends VectorAbstract {

    public Vector(double x, double y, double z, ColorAbstract color) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
    }

    @Override
    public double angleBetween(VectorAbstract v2) {
        if (v2 == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        double len1 = this.length();
        double len2 = v2.length();

        if (len1 == 0.0 || len2 == 0.0) {
            throw new ArithmeticException("Cannot compute angle with zero-length vector");
        }

        double cos = this.dot(v2) / (len1 * len2);
        cos = Math.max(-1.0, Math.min(1.0, cos));
        return Math.acos(cos);
    }

    @Override
    public double dot(VectorAbstract v2) {
        if (v2 == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return this.x * v2.getX() + this.y * v2.getY() + this.z * v2.getZ();
    }

    @Override
    public VectorAbstract cross(VectorAbstract v2) {
        if (v2 == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return new Vector(
                this.y * v2.getZ() - this.z * v2.getY(),
                this.z * v2.getX() - this.x * v2.getZ(),
                this.x * v2.getY() - this.y * v2.getX(),
                null
        );
    }

    @Override
    public VectorAbstract unit() {
        double len = this.length();
        if (len == 0.0) {
            throw new ArithmeticException("Cannot normalize zero-length vector");
        }

        return new Vector(this.x / len, this.y / len, this.z / len, this.color);
    }

    @Override
    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    @Override
    public VectorAbstract add(VectorAbstract v2) {
        if (v2 == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return new Vector(
                this.x + v2.getX(),
                this.y + v2.getY(),
                this.z + v2.getZ(),
                this.color
        );
    }

    @Override
    public VectorAbstract sub(VectorAbstract v2) {
        if (v2 == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return new Vector(
                this.x - v2.getX(),
                this.y - v2.getY(),
                this.z - v2.getZ(),
                this.color
        );
    }

    @Override
    public VectorAbstract mult(double scale) {
        return new Vector(this.x * scale, this.y * scale, this.z * scale, this.color);
    }

    @Override
    public ColorAbstract getColor() {
        return this.color;
    }

    @Override
    public void setColor(Color c) {
        this.color = c;
    }
}