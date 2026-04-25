package Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Firework {

    public enum TYPE { CHRYSANTHEMUM, PEONY, CRACKLE }

    private static final Random RNG = new Random(17);

    private Vector position;
    private Vector velocity;
    private final Color color;
    private final TYPE type;
    private final int particleCount;
    private final double targetHeightY;

    private boolean exploded;
    private int age;
    private int framesSinceExplosion;

    private final ArrayList<Particle> particles;
    private final ArrayList<Vector> trailPoints;

    private final double driftX;
    private final double driftZ;

    private final boolean spiral;
    private final double spiralAmplitude;
    private final double spiralFrequency;
    private final double spiralPhase;
    private final double spiralAxisX;
    private final double spiralAxisZ;

    public Firework(Vector position,
                    Vector velocity,
                    Color color,
                    TYPE type,
                    int particleCount,
                    double targetHeightY) {

        this.position = position;
        this.velocity = velocity;
        this.color = color;
        this.type = type;
        this.particleCount = particleCount;
        this.targetHeightY = targetHeightY;

        this.exploded = false;
        this.age = 0;
        this.framesSinceExplosion = 0;

        this.particles = new ArrayList<>();
        this.trailPoints = new ArrayList<>();

        this.driftX = -0.010 + RNG.nextDouble() * 0.020;
        this.driftZ = -0.006 + RNG.nextDouble() * 0.012;

        this.spiral = RNG.nextDouble() < 0.70;
        this.spiralAmplitude = 0.020 + RNG.nextDouble() * 0.055;
        this.spiralFrequency = 0.18 + RNG.nextDouble() * 0.18;
        this.spiralPhase = RNG.nextDouble() * Math.PI * 2.0;

        double angle = RNG.nextDouble() * Math.PI * 2.0;
        this.spiralAxisX = Math.cos(angle);
        this.spiralAxisZ = Math.sin(angle);

        addTrailPoint(position);
    }

    public void update() {
        age++;

        if (!exploded) {
            position = (Vector) position.add(velocity);
            addTrailPoint(position);

            double spiralVX = 0.0;
            double spiralVZ = 0.0;

            if (spiral) {
                double theta = spiralPhase + age * spiralFrequency;
                spiralVX = spiralAmplitude * Math.cos(theta) * spiralAxisX
                        - spiralAmplitude * Math.sin(theta) * spiralAxisZ * 0.6;
                spiralVZ = spiralAmplitude * Math.cos(theta) * spiralAxisZ
                        + spiralAmplitude * Math.sin(theta) * spiralAxisX * 0.6;
            }

            velocity = (Vector) velocity.add(new Vector(
                    driftX + spiralVX,
                    -0.11,
                    driftZ + spiralVZ,
                    null
            ));

            if (position.getY() >= targetHeightY || velocity.getY() <= 0.25 || age > 90) {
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
        while (trailPoints.size() > 22) {
            trailPoints.remove(0);
        }
    }

    private void explode() {
        exploded = true;
        framesSinceExplosion = 0;

        switch (type) {
            case PEONY:
                spawnPeony();
                break;
            case CRACKLE:
                spawnCrackle();
                break;
            default:
                spawnChrysanthemum();
                break;
        }
    }

    private void spawnChrysanthemum() {
        for (int i = 0; i < particleCount; i++) {
            Vector dir = randomSphereDirection();
            double speed = 2.6 + RNG.nextDouble() * 2.4;

            Color particleColor = jitter(color, 0.10);
            double life = 48 + RNG.nextDouble() * 22;
            double size = 0.85 + RNG.nextDouble() * 0.55;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    particleColor,
                    life,
                    size,
                    false,
                    16,
                    0.038,
                    0.985,
                    RNG.nextDouble() * Math.PI * 2.0
            ));
        }

        for (int i = 0; i < particleCount / 4; i++) {
            Vector dir = randomSphereDirection();
            double speed = 1.2 + RNG.nextDouble() * 1.1;

            Color emberColor = blend(color, new Color(1.0, 1.0, 1.0), 0.55);
            double life = 24 + RNG.nextDouble() * 14;
            double size = 0.28 + RNG.nextDouble() * 0.22;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    emberColor,
                    life,
                    size,
                    true,
                    7,
                    0.030,
                    0.978,
                    RNG.nextDouble() * Math.PI * 2.0
            ));
        }
    }

    private void spawnPeony() {
        for (int i = 0; i < particleCount; i++) {
            Vector dir = randomSphereDirection();
            double speed = 3.1 + RNG.nextDouble() * 2.7;

            Color particleColor = jitter(color, 0.12);
            double life = 44 + RNG.nextDouble() * 18;
            double size = 0.90 + RNG.nextDouble() * 0.50;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    particleColor,
                    life,
                    size,
                    true,
                    18,
                    0.034,
                    0.987,
                    RNG.nextDouble() * Math.PI * 2.0
            ));
        }

        for (int i = 0; i < particleCount / 3; i++) {
            Vector dir = randomSphereDirection();
            double speed = 1.4 + RNG.nextDouble() * 1.5;

            Color coreDust = new Color(1.0, 0.95, 0.92);
            double life = 20 + RNG.nextDouble() * 12;
            double size = 0.24 + RNG.nextDouble() * 0.16;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    coreDust,
                    life,
                    size,
                    true,
                    6,
                    0.028,
                    0.980,
                    RNG.nextDouble() * Math.PI * 2.0
            ));
        }
    }

    private void spawnCrackle() {
        for (int i = 0; i < particleCount; i++) {
            Vector dir = randomSphereDirection();
            double speed = 2.4 + RNG.nextDouble() * 2.0;

            Color particleColor = jitter(color, 0.14);
            double life = 40 + RNG.nextDouble() * 16;
            double size = 0.75 + RNG.nextDouble() * 0.45;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    particleColor,
                    life,
                    size,
                    false,
                    14,
                    0.040,
                    0.983,
                    RNG.nextDouble() * Math.PI * 2.0
            ));
        }

        for (int i = 0; i < particleCount; i++) {
            Vector dir = randomSphereDirection();
            double speed = 0.8 + RNG.nextDouble() * 1.8;

            Color crackDust = blend(color, new Color(1.0, 0.95, 0.85), 0.65);
            double life = 18 + RNG.nextDouble() * 10;
            double size = 0.18 + RNG.nextDouble() * 0.18;

            particles.add(new Particle(
                    position,
                    (Vector) dir.mult(speed),
                    crackDust,
                    life,
                    size,
                    true,
                    5,
                    0.032,
                    0.975,
                    RNG.nextDouble() * Math.PI * 2.0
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

    private Color blend(Color a, Color b, double t) {
        return new Color(
                clamp01(a.getR() * (1.0 - t) + b.getR() * t),
                clamp01(a.getG() * (1.0 - t) + b.getG() * t),
                clamp01(a.getB() * (1.0 - t) + b.getB() * t)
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