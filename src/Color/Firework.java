package Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Firework {

    public enum TYPE { SPHERE, RING, WILLOW }

    private static final Random RNG = new Random(17);

    private Vector position;
    private Vector velocity;
    private Color color;
    private TYPE type;
    private int particleCount;
    private boolean exploded;
    private int age;
    private int framesSinceExplosion;
    private final ArrayList<Particle> particles;
    private final ArrayList<Vector> trailPoints;

    private final double driftX;
    private final double driftZ;

    public Firework(Vector position, Vector velocity, Color color, TYPE type, int particleCount) {
        this.position = position;
        this.velocity = velocity;
        this.color = color;
        this.type = type;
        this.particleCount = particleCount;
        this.exploded = false;
        this.age = 0;
        this.framesSinceExplosion = 0;
        this.particles = new ArrayList<>();
        this.trailPoints = new ArrayList<>();

        this.driftX = -0.010 + RNG.nextDouble() * 0.020;
        this.driftZ = -0.004 + RNG.nextDouble() * 0.008;

        addTrailPoint(position);
    }

    public void update() {
        age++;

        if (!exploded) {
            position = (Vector) position.add(velocity);
            addTrailPoint(position);

            velocity = (Vector) velocity.add(new Vector(driftX, -0.12, driftZ, null));

            if (velocity.getY() <= 0.4 || age > 70) {
                explode();
            }
        } else {
            framesSinceExplosion++;
        }

        for (Particle p : particles) {
            p.update();
        }
    }

    private void addTrailPoint(Vector p) {
        trailPoints.add(new Vector(p.getX(), p.getY(), p.getZ(), null));
        if (trailPoints.size() > 18) {
            trailPoints.remove(0);
        }
    }

    private void explode() {
        exploded = true;
        framesSinceExplosion = 0;

        for (int i = 0; i < particleCount; i++) {
            Vector dir;
            double speed;

            switch (type) {
                case RING:
                    double angle = 2.0 * Math.PI * i / particleCount;
                    dir = (Vector) new Vector(
                            Math.cos(angle),
                            RNG.nextDouble() * 0.15 - 0.075,
                            Math.sin(angle),
                            null
                    ).unit();
                    speed = 2.1 + RNG.nextDouble() * 1.4;
                    break;

                case WILLOW:
                    dir = randomSphereDirection();
                    dir = (Vector) new Vector(
                            dir.getX(),
                            Math.abs(dir.getY()) * 0.7 + 0.25,
                            dir.getZ(),
                            null
                    ).unit();
                    speed = 1.3 + RNG.nextDouble() * 1.0;
                    break;

                default:
                    dir = randomSphereDirection();
                    speed = 1.9 + RNG.nextDouble() * 2.0;
                    break;
            }

            Color particleColor = jitter(color, 0.16);
            double life = (type == TYPE.WILLOW ? 100 : 82) + RNG.nextDouble() * 36;
            double size = (type == TYPE.WILLOW ? 1.6 : 1.0) + RNG.nextDouble() * 0.7;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    particleColor,
                    life,
                    size,
                    type == TYPE.WILLOW
            ));
        }
    }

    private Vector randomSphereDirection() {
        double u = RNG.nextDouble() * 2.0 - 1.0;
        double theta = RNG.nextDouble() * 2.0 * Math.PI;
        double s = Math.sqrt(1.0 - u * u);
        return new Vector(s * Math.cos(theta), u, s * Math.sin(theta), null);
    }

    private Color jitter(Color c, double amount) {
        return new Color(
                clamp01(c.getR() + (RNG.nextDouble() * 2.0 - 1.0) * amount),
                clamp01(c.getG() + (RNG.nextDouble() * 2.0 - 1.0) * amount),
                clamp01(c.getB() + (RNG.nextDouble() * 2.0 - 1.0) * amount)
        );
    }

    private double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    public boolean dead() {
        if (!exploded) {
            return false;
        }

        for (Particle p : particles) {
            if (p.alive()) {
                return false;
            }
        }

        return true;
    }

    public boolean isExploded() {
        return exploded;
    }

    public boolean showRocketAfterExplosion() {
        return !exploded || framesSinceExplosion < 5;
    }

    public Vector getPosition() {
        return position;
    }

    public Color getColor() {
        return color;
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public List<Vector> getTrailPoints() {
        return trailPoints;
    }
}