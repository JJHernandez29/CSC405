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
    private boolean glitter;
    private int maxTrailPoints;
    private double gravity;
    private double drag;
    private double sparklePhase;
    private final ArrayList<Vector> trailPoints;

    public Particle(Vector position,
                    Vector velocity,
                    Color color,
                    double life,
                    double size,
                    boolean glitter,
                    int maxTrailPoints,
                    double gravity,
                    double drag,
                    double sparklePhase) {

        this.position = new Vector(position.getX(), position.getY(), position.getZ(), color);
        this.velocity = new Vector(velocity.getX(), velocity.getY(), velocity.getZ(), color);
        this.color = color;
        this.life = life;
        this.size = size;
        this.glitter = glitter;
        this.maxTrailPoints = maxTrailPoints;
        this.gravity = gravity;
        this.drag = drag;
        this.sparklePhase = sparklePhase;
        this.age = 0.0;
        this.trailPoints = new ArrayList<>();

        addTrailPoint(this.position);
    }

    public void update() {
        age += 1.0;

        position = (Vector) position.add(velocity);
        addTrailPoint(position);

        velocity = (Vector) velocity.add(new Vector(0.0, -gravity, 0.0, color));
        velocity = (Vector) velocity.mult(drag);
    }

    private void addTrailPoint(Vector p) {
        trailPoints.add(new Vector(p.getX(), p.getY(), p.getZ(), color));
        while (trailPoints.size() > maxTrailPoints) {
            trailPoints.remove(0);
        }
    }

    public boolean alive() {
        return age < life;
    }

    public double fade() {
        return Math.max(0.0, 1.0 - age / life);
    }

    public double sparkle() {
        if (!glitter) {
            return 1.0;
        }
        return 0.65 + 0.35 * (0.5 + 0.5 * Math.sin(sparklePhase + age * 0.55));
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