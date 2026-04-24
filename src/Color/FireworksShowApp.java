package Color;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class FireworksShowApp {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;
    private static final int TOTAL_FRAMES = 480;
    private static final double FOCAL = 700.0;
    private static final Random RNG = new Random(7);

    public static void main(String[] args) {
        try {
            ArrayList<Firework> fireworks = new ArrayList<>();
            ArrayList<Building3D> buildings = createBuildings();
            ArrayList<Star> stars = createStars();

            File outDir = new File("OUTPUT_FIREWORKS");
            if (!outDir.exists()) {
                outDir.mkdirs();
            }

            for (int frame = 0; frame < TOTAL_FRAMES; frame++) {
                int[][][] fb = new int[3][HEIGHT][WIDTH];

                Camera camera = buildCamera(frame);

                drawBackground(fb, frame);
                renderStars(fb, stars, camera, frame);
                renderGround(fb, camera);
                renderBuildings(fb, camera, buildings);

                maybeLaunchFireworks(frame, fireworks);
                updateFireworks(fireworks);
                renderFireworks(fb, fireworks, camera);

                String fileName = String.format("OUTPUT_FIREWORKS/fireworks_%04d.PNG", frame);
                ReadWriteImage.writeImage(fb, fileName);
                System.out.println("Wrote " + fileName);
            }

            System.out.println("Done.");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static Camera buildCamera(int frame) {
        double x = Math.sin(frame * 0.012) * 16.0;
        double y = 28.0 + Math.sin(frame * 0.010) * 1.6;
        double z = -230.0 + Math.cos(frame * 0.008) * 4.0;
        double yaw = Math.sin(frame * 0.010) * 0.08;
        return new Camera(x, y, z, yaw);
    }

    private static ArrayList<Building3D> createBuildings() {
        ArrayList<Building3D> buildings = new ArrayList<>();

        double x = -290.0;
        for (int i = 0; i < 15; i++) {
            double width = 26.0 + RNG.nextDouble() * 28.0;
            double height = 70.0 + RNG.nextDouble() * 120.0;
            double depth = 24.0 + RNG.nextDouble() * 26.0;
            double z = 145.0 + RNG.nextDouble() * 165.0;

            double r = 0.09 + RNG.nextDouble() * 0.08;
            double g = 0.10 + RNG.nextDouble() * 0.08;
            double b = 0.15 + RNG.nextDouble() * 0.10;

            buildings.add(new Building3D(i, x, z, width, height, depth, new Color(r, g, b)));
            x += 34.0 + RNG.nextDouble() * 24.0;
        }

        buildings.add(new Building3D(50, -150.0, 150.0, 56.0, 195.0, 34.0, new Color(0.16, 0.17, 0.23)));
        buildings.add(new Building3D(51, 85.0, 155.0, 48.0, 165.0, 32.0, new Color(0.18, 0.18, 0.24)));
        buildings.add(new Building3D(52, 185.0, 182.0, 58.0, 130.0, 40.0, new Color(0.15, 0.16, 0.22)));

        return buildings;
    }

    private static ArrayList<Star> createStars() {
        ArrayList<Star> stars = new ArrayList<>();
        for (int i = 0; i < 90; i++) {
            double x = -600.0 + RNG.nextDouble() * 1200.0;
            double y = 120.0 + RNG.nextDouble() * 150.0;
            double z = 620.0 + RNG.nextDouble() * 350.0;

            double size = 0.35 + RNG.nextDouble() * 0.28;
            double base = 0.45 + RNG.nextDouble() * 0.30;
            double amp = 0.15 + RNG.nextDouble() * 0.20;
            double speed = 0.035 + RNG.nextDouble() * 0.040;
            double phase = RNG.nextDouble() * Math.PI * 2.0;

            stars.add(new Star(x, y, z, size, base, amp, speed, phase));
        }
        return stars;
    }

    private static void maybeLaunchFireworks(int frame, ArrayList<Firework> fireworks) {
        if (frame % 18 == 0 && frame < 270) {
            fireworks.add(randomFirework(false));
        }
        if (frame >= 270 && frame % 8 == 0) {
            fireworks.add(randomFirework(true));
            if (frame % 16 == 0) {
                fireworks.add(randomFirework(true));
            }
        }
    }

    private static Firework randomFirework(boolean finale) {
        double x = -170 + RNG.nextDouble() * 340;
        double z = 120 + RNG.nextDouble() * 280;
        double vy = 7.8 + RNG.nextDouble() * 1.8;

        double vx = -0.18 + RNG.nextDouble() * 0.36;
        double vz = -0.05 + RNG.nextDouble() * 0.10;

        Color color = palette(RNG.nextInt(6));
        Firework.TYPE type = Firework.TYPE.values()[RNG.nextInt(Firework.TYPE.values().length)];
        int count = finale ? 170 + RNG.nextInt(80) : 100 + RNG.nextInt(40);

        return new Firework(
                new Vector(x, 0.0, z, null),
                new Vector(vx, vy, vz, null),
                color,
                type,
                count
        );
    }

    private static Color palette(int i) {
        switch (i) {
            case 0: return new Color(1.0, 0.25, 0.25);
            case 1: return new Color(0.20, 0.80, 1.00);
            case 2: return new Color(0.40, 1.00, 0.35);
            case 3: return new Color(1.00, 0.82, 0.20);
            case 4: return new Color(0.95, 0.45, 1.00);
            default: return new Color(1.00, 0.60, 0.20);
        }
    }

    private static void updateFireworks(ArrayList<Firework> fireworks) {
        Iterator<Firework> it = fireworks.iterator();
        while (it.hasNext()) {
            Firework f = it.next();
            f.update();
            if (f.dead()) {
                it.remove();
            }
        }
    }

    private static void drawBackground(int[][][] fb, int frame) {
        for (int y = 0; y < HEIGHT; y++) {
            double t = y / (double) (HEIGHT - 1);

            int r = (int) Math.round(2 + 4 * (1.0 - t));
            int g = (int) Math.round(4 + 7 * (1.0 - t));
            int b = (int) Math.round(14 + 18 * (1.0 - t));

            for (int x = 0; x < WIDTH; x++) {
                fb[0][y][x] = r;
                fb[1][y][x] = g;
                fb[2][y][x] = b;
            }
        }

        int horizon = (int) (HEIGHT * 0.79);
        for (int y = horizon; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                fb[0][y][x] = (int) (fb[0][y][x] * 0.40);
                fb[1][y][x] = (int) (fb[1][y][x] * 0.40);
                fb[2][y][x] = (int) (fb[2][y][x] * 0.52);
            }
        }

        int moonX = 770 + (int) (Math.sin(frame * 0.008) * 6.0);
        int moonY = 92;
        fillCircle(fb, moonX, moonY, 26, new Color(0.95, 0.95, 0.88), 0.92);
        fillCircle(fb, moonX - 8, moonY - 6, 26, new Color(0.26, 0.28, 0.33), 0.88);
    }

    private static void renderStars(int[][][] fb, ArrayList<Star> stars, Camera camera, int frame) {
        ArrayList<FaceTriangle> tris = new ArrayList<>();

        for (Star star : stars) {
            double twinkle = star.baseBrightness
                    + star.amplitude * (0.5 + 0.5 * Math.sin(frame * star.speed + star.phase));

            Color c = new Color(
                    clamp01(0.75 * twinkle),
                    clamp01(0.82 * twinkle),
                    clamp01(1.00 * twinkle)
            );

            addSparkObject(tris, new P3(star.x, star.y, star.z), star.size, c, camera, 1.2);
        }

        tris.sort(Comparator.comparingDouble(t -> -t.depth));
        for (FaceTriangle tri : tris) {
            rasterizeTriangle(fb, tri);
        }
    }

    private static void renderGround(int[][][] fb, Camera camera) {
        ArrayList<FaceTriangle> tris = new ArrayList<>();

        P3 a = new P3(-700.0, 0.0, 110.0);
        P3 b = new P3(700.0, 0.0, 110.0);
        P3 c = new P3(900.0, 0.0, 650.0);
        P3 d = new P3(-900.0, 0.0, 650.0);

        Color groundColor = new Color(0.03, 0.04, 0.08);

        addTriangleFace(tris, a, b, c, groundColor, camera, false);
        addTriangleFace(tris, a, c, d, groundColor, camera, false);

        tris.sort(Comparator.comparingDouble(t -> -t.depth));
        for (FaceTriangle tri : tris) {
            rasterizeTriangle(fb, tri);
        }
    }

    private static void renderBuildings(int[][][] fb, Camera camera, ArrayList<Building3D> buildings) {
        ArrayList<FaceTriangle> tris = new ArrayList<>();

        for (Building3D building : buildings) {
            building.addTriangles(tris, camera);
        }

        tris.sort(Comparator.comparingDouble(t -> -t.depth));

        for (FaceTriangle tri : tris) {
            rasterizeTriangle(fb, tri);
        }
    }

    private static void renderFireworks(int[][][] fb, ArrayList<Firework> fireworks, Camera camera) {
        ArrayList<FaceTriangle> sparkTriangles = new ArrayList<>();

        for (Firework fw : fireworks) {
            if (fw.showRocketAfterExplosion()) {
                P3 rocketPos = toP3(fw.getPosition());
                addSparkObject(sparkTriangles, rocketPos, 1.9, fw.getColor(), camera, 1.2);
                renderRocketTrail(sparkTriangles, fw.getTrailPoints(), fw.getColor(), camera);
            }

            for (Particle p : fw.getParticles()) {
                if (!p.alive()) {
                    continue;
                }

                double fade = p.fade();
                Color shaded = scaleColor(p.getColor(), 0.75 + 0.25 * fade);
                double sparkSize = (0.55 + p.getSize() * 0.50) * (0.80 + 0.20 * fade);

                renderParticleTrail(sparkTriangles, p.getTrailPoints(), p.getColor(), camera);
                addSparkObject(sparkTriangles, toP3(p.getPosition()), sparkSize, shaded, camera, 1.0);
            }
        }

        sparkTriangles.sort(Comparator.comparingDouble(t -> -t.depth));

        for (FaceTriangle tri : sparkTriangles) {
            rasterizeTriangle(fb, tri);
        }
    }

    private static void renderRocketTrail(ArrayList<FaceTriangle> tris, List<Vector> trailPoints, Color baseColor, Camera camera) {
        if (trailPoints == null || trailPoints.size() < 2) {
            return;
        }

        ArrayList<P3> points = new ArrayList<>();
        for (Vector v : trailPoints) {
            points.add(toP3(v));
        }

        ArrayList<P3> curve = buildCatmullRomCurve(points, 4);
        int n = curve.size();

        for (int i = 0; i < n; i++) {
            double t = i / (double) Math.max(1, n - 1);

            double brightness = 0.16 + 0.75 * t;
            double size = 0.10 + 0.42 * t;

            Color c = scaleColor(baseColor, brightness);
            addSparkObject(tris, curve.get(i), size, c, camera, 0.95);
        }
    }

    private static void renderParticleTrail(ArrayList<FaceTriangle> tris, List<Vector> trailPoints, Color baseColor, Camera camera) {
        if (trailPoints == null || trailPoints.size() < 2) {
            return;
        }

        int n = trailPoints.size();
        for (int i = 0; i < n; i++) {
            double t = i / (double) Math.max(1, n - 1);

            double brightness = 0.10 + 0.55 * t;
            double size = 0.05 + 0.16 * t;

            Color c = scaleColor(baseColor, brightness);
            addSparkObject(tris, toP3(trailPoints.get(i)), size, c, camera, 0.90);
        }
    }

    private static ArrayList<P3> buildCatmullRomCurve(ArrayList<P3> pts, int samplesPerSegment) {
        ArrayList<P3> out = new ArrayList<>();

        if (pts.size() == 2) {
            for (int i = 0; i <= samplesPerSegment; i++) {
                double t = i / (double) samplesPerSegment;
                out.add(lerp(pts.get(0), pts.get(1), t));
            }
            return out;
        }

        for (int i = 0; i < pts.size() - 1; i++) {
            P3 p0 = pts.get(Math.max(0, i - 1));
            P3 p1 = pts.get(i);
            P3 p2 = pts.get(i + 1);
            P3 p3 = pts.get(Math.min(pts.size() - 1, i + 2));

            for (int s = 0; s < samplesPerSegment; s++) {
                double t = s / (double) samplesPerSegment;
                out.add(catmullRom(p0, p1, p2, p3, t));
            }
        }

        out.add(pts.get(pts.size() - 1));
        return out;
    }

    private static P3 catmullRom(P3 p0, P3 p1, P3 p2, P3 p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;

        double x = 0.5 * (
                (2.0 * p1.x) +
                        (-p0.x + p2.x) * t +
                        (2.0 * p0.x - 5.0 * p1.x + 4.0 * p2.x - p3.x) * t2 +
                        (-p0.x + 3.0 * p1.x - 3.0 * p2.x + p3.x) * t3
        );

        double y = 0.5 * (
                (2.0 * p1.y) +
                        (-p0.y + p2.y) * t +
                        (2.0 * p0.y - 5.0 * p1.y + 4.0 * p2.y - p3.y) * t2 +
                        (-p0.y + 3.0 * p1.y - 3.0 * p2.y + p3.y) * t3
        );

        double z = 0.5 * (
                (2.0 * p1.z) +
                        (-p0.z + p2.z) * t +
                        (2.0 * p0.z - 5.0 * p1.z + 4.0 * p2.z - p3.z) * t2 +
                        (-p0.z + 3.0 * p1.z - 3.0 * p2.z + p3.z) * t3
        );

        return new P3(x, y, z);
    }

    private static P3 lerp(P3 a, P3 b, double t) {
        return new P3(
                a.x + (b.x - a.x) * t,
                a.y + (b.y - a.y) * t,
                a.z + (b.z - a.z) * t
        );
    }

    private static void addSparkObject(ArrayList<FaceTriangle> tris, P3 center, double scale, Color base, Camera camera, double brightnessMultiplier) {
        double sx = scale * 0.60;
        double sy = scale * 1.15;
        double sz = scale * 0.60;

        P3 top = new P3(center.x, center.y + sy, center.z);
        P3 bottom = new P3(center.x, center.y - sy, center.z);
        P3 left = new P3(center.x - sx, center.y, center.z);
        P3 right = new P3(center.x + sx, center.y, center.z);
        P3 front = new P3(center.x, center.y, center.z - sz);
        P3 back = new P3(center.x, center.y, center.z + sz);

        Color lit = scaleColor(base, brightnessMultiplier);

        addTriangleFace(tris, top, right, front, lit, camera, true);
        addTriangleFace(tris, top, back, right, lit, camera, true);
        addTriangleFace(tris, top, left, back, lit, camera, true);
        addTriangleFace(tris, top, front, left, lit, camera, true);

        addTriangleFace(tris, bottom, front, right, lit, camera, true);
        addTriangleFace(tris, bottom, right, back, lit, camera, true);
        addTriangleFace(tris, bottom, back, left, lit, camera, true);
        addTriangleFace(tris, bottom, left, front, lit, camera, true);
    }

    private static void addBox(ArrayList<FaceTriangle> tris, BoxSegment box, Color base, Camera camera) {
        P3[] v = box.getVertices();

        addQuadFace(tris, v[0], v[3], v[2], v[1], base, camera); // front
        addQuadFace(tris, v[1], v[2], v[6], v[5], base, camera); // right
        addQuadFace(tris, v[4], v[7], v[3], v[0], base, camera); // left
        addQuadFace(tris, v[3], v[7], v[6], v[2], base, camera); // top
    }

    private static void addFrontWindows(ArrayList<FaceTriangle> tris, BoxSegment box, int buildingId, Camera camera) {
        double faceZ = box.cz - box.depth / 2.0 - 0.05;
        double width = box.width;
        double height = box.y1 - box.y0;

        int cols = Math.max(2, (int) (width / 7.5));
        int rows = Math.max(3, (int) (height / 10.0));

        double marginX = width * 0.12;
        double marginY = 4.0;

        double usableW = width - 2.0 * marginX;
        double usableH = height - 2.0 * marginY;

        if (usableW <= 0.0 || usableH <= 0.0) {
            return;
        }

        double gapX = 1.5;
        double gapY = 2.5;
        double winW = (usableW - (cols - 1) * gapX) / cols;
        double winH = (usableH - (rows - 1) * gapY) / rows;

        if (winW <= 0.8 || winH <= 1.0) {
            return;
        }

        double startX = box.cx - width / 2.0 + marginX;
        double startY = box.y0 + marginY;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                boolean lit = ((row * 13 + col * 7 + buildingId * 11) % 5) == 0
                        || ((row * 17 + col * 3 + buildingId * 5) % 19) == 0;

                if (!lit) {
                    continue;
                }

                double x0 = startX + col * (winW + gapX);
                double y0 = startY + row * (winH + gapY);

                P3 bl = new P3(x0, y0, faceZ);
                P3 tl = new P3(x0, y0 + winH, faceZ);
                P3 tr = new P3(x0 + winW, y0 + winH, faceZ);
                P3 br = new P3(x0 + winW, y0, faceZ);

                Color windowColor = (((row + col + buildingId) % 3) == 0)
                        ? new Color(0.98, 0.86, 0.45)
                        : new Color(0.72, 0.88, 1.00);

                addQuadFace(tris, bl, tl, tr, br, windowColor, camera);
            }
        }
    }

    private static void addRightWindows(ArrayList<FaceTriangle> tris, BoxSegment box, int buildingId, Camera camera) {
        double faceX = box.cx + box.width / 2.0 + 0.05;
        double depth = box.depth;
        double height = box.y1 - box.y0;

        int cols = Math.max(2, (int) (depth / 8.5));
        int rows = Math.max(3, (int) (height / 10.0));

        double marginZ = depth * 0.12;
        double marginY = 4.0;

        double usableW = depth - 2.0 * marginZ;
        double usableH = height - 2.0 * marginY;

        if (usableW <= 0.0 || usableH <= 0.0) {
            return;
        }

        double gapZ = 1.6;
        double gapY = 2.5;
        double winW = (usableW - (cols - 1) * gapZ) / cols;
        double winH = (usableH - (rows - 1) * gapY) / rows;

        if (winW <= 0.8 || winH <= 1.0) {
            return;
        }

        double startZ = box.cz - depth / 2.0 + marginZ;
        double startY = box.y0 + marginY;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                boolean lit = ((row * 9 + col * 5 + buildingId * 7) % 6) == 0
                        || ((row * 8 + col * 11 + buildingId * 13) % 23) == 0;

                if (!lit) {
                    continue;
                }

                double z0 = startZ + col * (winW + gapZ);
                double y0 = startY + row * (winH + gapY);

                P3 bl = new P3(faceX, y0, z0);
                P3 tl = new P3(faceX, y0 + winH, z0);
                P3 tr = new P3(faceX, y0 + winH, z0 + winW);
                P3 br = new P3(faceX, y0, z0 + winW);

                Color windowColor = (((row + col + buildingId) % 4) == 0)
                        ? new Color(1.00, 0.86, 0.40)
                        : new Color(0.66, 0.83, 1.00);

                addQuadFace(tris, bl, tl, tr, br, windowColor, camera);
            }
        }
    }

    private static Color scaleColor(Color c, double s) {
        return new Color(
                clamp01(c.getR() * s),
                clamp01(c.getG() * s),
                clamp01(c.getB() * s)
        );
    }

    private static void addQuadFace(ArrayList<FaceTriangle> tris, P3 a, P3 b, P3 c, P3 d, Color base, Camera camera) {
        addTriangleFace(tris, a, b, c, base, camera, true);
        addTriangleFace(tris, a, c, d, base, camera, true);
    }

    private static void addTriangleFace(ArrayList<FaceTriangle> tris, P3 a, P3 b, P3 c, Color base, Camera camera, boolean backfaceCull) {
        P3 ab = b.sub(a);
        P3 ac = c.sub(a);
        P3 normal = ab.cross(ac).normalize();
        P3 center = new P3((a.x + b.x + c.x) / 3.0, (a.y + b.y + c.y) / 3.0, (a.z + b.z + c.z) / 3.0);

        P3 toCamera = new P3(camera.x - center.x, camera.y - center.y, camera.z - center.z).normalize();
        if (backfaceCull && normal.dot(toCamera) <= 0.0) {
            return;
        }

        ScreenPoint p0 = project(a, camera);
        ScreenPoint p1 = project(b, camera);
        ScreenPoint p2 = project(c, camera);

        if (p0 == null || p1 == null || p2 == null) {
            return;
        }

        P3 lightDir = new P3(-0.55, 0.90, -0.60).normalize();
        double intensity = Math.max(0.18, normal.dot(lightDir));
        int[] rgb = toRGB(base, 0.38 + 0.62 * intensity);

        double depth = (p0.depth + p1.depth + p2.depth) / 3.0;
        tris.add(new FaceTriangle(p0, p1, p2, rgb[0], rgb[1], rgb[2], depth));
    }

    private static P3 toP3(Vector v) {
        return new P3(v.getX(), v.getY(), v.getZ());
    }

    private static ScreenPoint project(P3 world, Camera camera) {
        double dx = world.x - camera.x;
        double dy = world.y - camera.y;
        double dz = world.z - camera.z;

        double cos = Math.cos(camera.yaw);
        double sin = Math.sin(camera.yaw);

        double rx = dx * cos + dz * sin;
        double rz = -dx * sin + dz * cos;

        if (rz < 8.0) {
            return null;
        }

        int sx = (int) Math.round(WIDTH / 2.0 + FOCAL * rx / rz);
        int sy = (int) Math.round(HEIGHT * 0.79 - FOCAL * dy / rz);

        if (sx < -150 || sx > WIDTH + 150 || sy < -150 || sy > HEIGHT + 150) {
            return null;
        }

        return new ScreenPoint(sx, sy, rz);
    }

    private static void rasterizeTriangle(int[][][] fb, FaceTriangle tri) {
        int minX = Math.max(0, Math.min(tri.p0.x, Math.min(tri.p1.x, tri.p2.x)));
        int maxX = Math.min(WIDTH - 1, Math.max(tri.p0.x, Math.max(tri.p1.x, tri.p2.x)));
        int minY = Math.max(0, Math.min(tri.p0.y, Math.min(tri.p1.y, tri.p2.y)));
        int maxY = Math.min(HEIGHT - 1, Math.max(tri.p0.y, Math.max(tri.p1.y, tri.p2.y)));

        double area = edge(tri.p0.x, tri.p0.y, tri.p1.x, tri.p1.y, tri.p2.x, tri.p2.y);
        if (Math.abs(area) < 1e-9) {
            return;
        }

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double w0 = edge(tri.p1.x, tri.p1.y, tri.p2.x, tri.p2.y, x + 0.5, y + 0.5) / area;
                double w1 = edge(tri.p2.x, tri.p2.y, tri.p0.x, tri.p0.y, x + 0.5, y + 0.5) / area;
                double w2 = edge(tri.p0.x, tri.p0.y, tri.p1.x, tri.p1.y, x + 0.5, y + 0.5) / area;

                if (w0 >= 0.0 && w1 >= 0.0 && w2 >= 0.0) {
                    fb[0][y][x] = tri.r;
                    fb[1][y][x] = tri.g;
                    fb[2][y][x] = tri.b;
                }
            }
        }
    }

    private static double edge(double ax, double ay, double bx, double by, double px, double py) {
        return (px - ax) * (by - ay) - (py - ay) * (bx - ax);
    }

    private static void fillCircle(int[][][] fb, int cx, int cy, int radius, Color color, double alpha) {
        int[] rgb = toRGB(color, 1.0);

        for (int y = cy - radius; y <= cy + radius; y++) {
            if (y < 0 || y >= HEIGHT) continue;
            for (int x = cx - radius; x <= cx + radius; x++) {
                if (x < 0 || x >= WIDTH) continue;

                int dx = x - cx;
                int dy = y - cy;
                if (dx * dx + dy * dy <= radius * radius) {
                    blendPixel(fb, x, y, rgb[0], rgb[1], rgb[2], alpha);
                }
            }
        }
    }

    private static void blendPixel(int[][][] fb, int x, int y, int r, int g, int b, double alpha) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            return;
        }

        fb[0][y][x] = clamp255((int) Math.round(fb[0][y][x] * (1.0 - alpha) + r * alpha));
        fb[1][y][x] = clamp255((int) Math.round(fb[1][y][x] * (1.0 - alpha) + g * alpha));
        fb[2][y][x] = clamp255((int) Math.round(fb[2][y][x] * (1.0 - alpha) + b * alpha));
    }

    private static int[] toRGB(Color c, double brightness) {
        double r = clamp01(c.getR() * brightness);
        double g = clamp01(c.getG() * brightness);
        double b = clamp01(c.getB() * brightness);

        return new int[]{
                clamp255((int) Math.round(r * 255.0)),
                clamp255((int) Math.round(g * 255.0)),
                clamp255((int) Math.round(b * 255.0))
        };
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static class Camera {
        double x;
        double y;
        double z;
        double yaw;

        Camera(double x, double y, double z, double yaw) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
        }
    }

    private static class ScreenPoint {
        int x;
        int y;
        double depth;

        ScreenPoint(int x, int y, double depth) {
            this.x = x;
            this.y = y;
            this.depth = depth;
        }
    }

    private static class FaceTriangle {
        ScreenPoint p0;
        ScreenPoint p1;
        ScreenPoint p2;
        int r;
        int g;
        int b;
        double depth;

        FaceTriangle(ScreenPoint p0, ScreenPoint p1, ScreenPoint p2, int r, int g, int b, double depth) {
            this.p0 = p0;
            this.p1 = p1;
            this.p2 = p2;
            this.r = r;
            this.g = g;
            this.b = b;
            this.depth = depth;
        }
    }

    private static class P3 {
        double x;
        double y;
        double z;

        P3(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        P3 sub(P3 p) {
            return new P3(x - p.x, y - p.y, z - p.z);
        }

        P3 cross(P3 p) {
            return new P3(
                    y * p.z - z * p.y,
                    z * p.x - x * p.z,
                    x * p.y - y * p.x
            );
        }

        double dot(P3 p) {
            return x * p.x + y * p.y + z * p.z;
        }

        P3 normalize() {
            double len = Math.sqrt(x * x + y * y + z * z);
            if (len == 0.0) {
                return new P3(0.0, 0.0, 0.0);
            }
            return new P3(x / len, y / len, z / len);
        }
    }

    private static class Star {
        double x;
        double y;
        double z;
        double size;
        double baseBrightness;
        double amplitude;
        double speed;
        double phase;

        Star(double x, double y, double z, double size, double baseBrightness, double amplitude, double speed, double phase) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.size = size;
            this.baseBrightness = baseBrightness;
            this.amplitude = amplitude;
            this.speed = speed;
            this.phase = phase;
        }
    }

    private static class BoxSegment {
        double cx;
        double cz;
        double y0;
        double y1;
        double width;
        double depth;

        BoxSegment(double cx, double cz, double y0, double y1, double width, double depth) {
            this.cx = cx;
            this.cz = cz;
            this.y0 = y0;
            this.y1 = y1;
            this.width = width;
            this.depth = depth;
        }

        P3[] getVertices() {
            double hw = width / 2.0;
            double hd = depth / 2.0;

            return new P3[]{
                    new P3(cx - hw, y0, cz - hd), // 0 front bottom left
                    new P3(cx + hw, y0, cz - hd), // 1 front bottom right
                    new P3(cx + hw, y1, cz - hd), // 2 front top right
                    new P3(cx - hw, y1, cz - hd), // 3 front top left
                    new P3(cx - hw, y0, cz + hd), // 4 back bottom left
                    new P3(cx + hw, y0, cz + hd), // 5 back bottom right
                    new P3(cx + hw, y1, cz + hd), // 6 back top right
                    new P3(cx - hw, y1, cz + hd)  // 7 back top left
            };
        }
    }

    private static class Building3D {
        int id;
        double x;
        double z;
        Color baseColor;
        ArrayList<BoxSegment> segments;

        Building3D(int id, double x, double z, double width, double height, double depth, Color baseColor) {
            this.id = id;
            this.x = x;
            this.z = z;
            this.baseColor = baseColor;
            this.segments = new ArrayList<>();

            segments.add(new BoxSegment(x, z, 0.0, height * 0.62, width, depth));

            double midWidth = width * (0.72 + ((id % 3) * 0.05));
            double midDepth = depth * (0.74 + ((id % 4) * 0.04));
            segments.add(new BoxSegment(x, z, height * 0.62, height * 0.88, midWidth, midDepth));

            double topWidth = midWidth * 0.70;
            double topDepth = midDepth * 0.70;
            segments.add(new BoxSegment(x, z, height * 0.88, height, topWidth, topDepth));

            if (id % 4 == 0) {
                segments.add(new BoxSegment(x, z, height, height + 18.0, topWidth * 0.18, topWidth * 0.18));
            }
        }

        void addTriangles(ArrayList<FaceTriangle> tris, Camera camera) {
            for (BoxSegment segment : segments) {
                addBox(tris, segment, baseColor, camera);
                addFrontWindows(tris, segment, id, camera);
                addRightWindows(tris, segment, id, camera);
            }
        }
    }
}