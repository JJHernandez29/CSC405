package Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class Spawner {

    private final int height;
    private final double horizonScreenY;
    private final Random rng;

    private static final double FRONT_FIREWORK_MIN_Z = 65.0;
    private static final double FRONT_FIREWORK_MAX_Z = 130.0;

    private static final double BACK_FIREWORK_MIN_Z = 245.0;
    private static final double BACK_FIREWORK_MAX_Z = 430.0;

    public Spawner(int height, double horizonScreenY, long seed) {
        this.height = height;
        this.horizonScreenY = horizonScreenY;
        this.rng = new Random(seed);
    }

    public void maybeLaunchFireworks(int frame,
                                     int totalFrames,
                                     ArrayList<Firework> fireworks,
                                     Camera camera,
                                     double focal) {

        int fadeOutStart = totalFrames - 24;
        int finaleStart = totalFrames - 96;

        if (frame >= fadeOutStart) {
            return;
        }

        if (frame < finaleStart) {
            if (frame % 18 == 0) {
                fireworks.add(randomFirework(camera, focal, false));
            }
            if (frame % 54 == 27) {
                fireworks.add(randomFirework(camera, focal, false));
            }
            return;
        }

        if (frame % 4 == 0) {
            fireworks.add(randomFirework(camera, focal, true));
        }
        if (frame % 8 == 0) {
            fireworks.add(randomFirework(camera, focal, true));
        }
        if (frame % 12 == 0) {
            fireworks.add(randomFirework(camera, focal, true));
        }
    }

    public void updateFireworks(ArrayList<Firework> fireworks) {
        Iterator<Firework> it = fireworks.iterator();
        while (it.hasNext()) {
            Firework f = it.next();
            f.update();
            if (f.dead()) {
                it.remove();
            }
        }
    }

    private Firework randomFirework(Camera camera, double focal, boolean finale) {
        double x = -190.0 + rng.nextDouble() * 380.0;

        boolean frontLayer = rng.nextDouble() < (finale ? 0.58 : 0.45);
        double z;
        if (frontLayer) {
            z = FRONT_FIREWORK_MIN_Z + rng.nextDouble() * (FRONT_FIREWORK_MAX_Z - FRONT_FIREWORK_MIN_Z);
        } else {
            z = BACK_FIREWORK_MIN_Z + rng.nextDouble() * (BACK_FIREWORK_MAX_Z - BACK_FIREWORK_MIN_Z);
        }

        double vy = finale ? 8.8 + rng.nextDouble() * 1.6 : 8.0 + rng.nextDouble() * 1.4;
        double vx = -0.12 + rng.nextDouble() * 0.24;
        double vz = -0.04 + rng.nextDouble() * 0.08;

        Color color = palette(rng.nextInt(6));
        Firework.TYPE type = Firework.TYPE.values()[rng.nextInt(Firework.TYPE.values().length)];
        int count = finale ? 140 + rng.nextInt(70) : 70 + rng.nextInt(25);

        double targetScreenY;
        if (finale) {
            targetScreenY = 12.0 + rng.nextDouble() * ((height * 0.42) - 12.0);
        } else {
            targetScreenY = 5.0 + rng.nextDouble() * ((height / 2.0) - 5.0);
        }

        double targetHeightY = camera.screenToWorldY(targetScreenY, x, z, horizonScreenY, focal);
        targetHeightY = Math.max(75.0, Math.min(260.0, targetHeightY));

        return new Firework(
                new Vector(x, 0.0, z, null),
                new Vector(vx, vy, vz, null),
                color,
                type,
                count,
                targetHeightY
        );
    }

    private Color palette(int i) {
        switch (i) {
            case 0: return new Color(0.72, 0.88, 1.00);
            case 1: return new Color(0.86, 0.38, 1.00);
            case 2: return new Color(1.00, 0.55, 0.26);
            case 3: return new Color(1.00, 0.33, 0.45);
            case 4: return new Color(0.98, 0.95, 0.88);
            default: return new Color(1.00, 0.78, 0.22);
        }
    }
}