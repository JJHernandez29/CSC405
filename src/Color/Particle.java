package Color;

import java.util.ArrayList;
import java.util.List;

public class Particle {

    private Vector position;
    private Vector velocity;
    private Color color;
    private double life;
    private double age;
    private double size;
    private boolean willow;
    private final ArrayList<Vector> trailPoints;

    public Particle(Vector position, Vector velocity, Color color, double life, double size, boolean willow) {
        this.position = new Vector(position.getX(), position.getY(), position.getZ(), color);
        this.velocity = new Vector(velocity.getX(), velocity.getY(), velocity.getZ(), color);
        this.color = color;
        this.life = life;
        this.size = size;
        this.willow = willow;
        this.age = 0.0;
        this.trailPoints = new ArrayList<>();
        addTrailPoint(this.position);
    }

    public void update() {
        age += 1.0;

        position = (Vector) position.add(velocity);
        addTrailPoint(position);

        if (willow) {
            velocity = (Vector) velocity.add(new Vector(0.0, -0.08, 0.0, color)).mult(0.992);
        } else {
            velocity = (Vector) velocity.add(new Vector(0.0, -0.05, 0.0, color)).mult(0.996);
        }
    }

    private void addTrailPoint(Vector p) {
        trailPoints.add(new Vector(p.getX(), p.getY(), p.getZ(), color));
        if (trailPoints.size() > 14) {
            trailPoints.remove(0);
        }
    }

    public boolean alive() {
        return age < life;
    }

    public double fade() {
        return Math.max(0.0, 1.0 - age / life);
    }

    public Vector getPosition() {
        return position;
    }

    public Color getColor() {
        return color;
    }

    public double getSize() {
        return size;
    }

    public List<Vector> getTrailPoints() {
        return trailPoints;
    }
}