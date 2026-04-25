package Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Renderer {

    private final int width;
    private final int height;
    private final double focal;
    private final double horizonScreenY;

    private static final double BUILDING_LAYER_SPLIT_Z = 150.0;

    // Night lighting / tone constants
    private static final Color ATMOSPHERIC_GREY = new Color(0.18, 0.20, 0.25);
    private static final Color SHADOW_GREY = new Color(0.22, 0.23, 0.27);
    private static final Color EDGE_GREY = new Color(0.34, 0.36, 0.40);

    private static final Color WINDOW_GLOW_WARM = new Color(1.00, 0.82, 0.42);
    private static final Color WINDOW_GLOW_COOL = new Color(0.68, 0.84, 1.00);

    private static final P3 MAIN_LIGHT_DIR = normalizeP3(new P3(-0.58, 0.78, -0.22));
    private static final P3 SKY_LIGHT_DIR = normalizeP3(new P3(0.15, 1.00, 0.20));

    private final ArrayList<Building3D> buildings;
    private final ArrayList<Star> stars;

    public Renderer(int width, int height, double focal, double horizonScreenY) {
        this.width = width;
        this.height = height;
        this.focal = focal;
        this.horizonScreenY = horizonScreenY;
        this.buildings = createBuildings();
        this.stars = createStars();
    }

    public void renderFrame(int[][][] fb, int frame, Camera camera, ArrayList<Firework> fireworks) {
        drawBackground(fb, frame);
        renderStars(fb, camera, frame);
        renderGround(fb, camera);

        renderFireworksPass(fb, fireworks, camera, false);
        renderBuildings(fb, camera);
        renderFireworksPass(fb, fireworks, camera, true);

        sharpenImage(fb, 0.20);
    }

    private ArrayList<Building3D> createBuildings() {
        Random rng = new Random(7);
        ArrayList<Building3D> result = new ArrayList<>();

        double x = -780.0;
        int id = 0;

        for (int i = 0; i < 28; i++) {
            double width = 28.0 + rng.nextDouble() * 36.0;
            double height = 78.0 + rng.nextDouble() * 150.0;
            double depth = 24.0 + rng.nextDouble() * 32.0;
            double z = 138.0 + rng.nextDouble() * 210.0;

            // Darker night-time building palette
            double r = 0.05 + rng.nextDouble() * 0.04;
            double g = 0.06 + rng.nextDouble() * 0.04;
            double b = 0.10 + rng.nextDouble() * 0.05;

            result.add(new Building3D(id++, x, z, width, height, depth, new Color(r, g, b)));
            x += width * 0.62 + 10.0 + rng.nextDouble() * 14.0;
        }

        result.add(new Building3D(200, -910.0, 155.0, 72.0, 230.0, 40.0, new Color(0.09, 0.10, 0.15)));
        result.add(new Building3D(201, -845.0, 182.0, 52.0, 185.0, 34.0, new Color(0.08, 0.09, 0.14)));
        result.add(new Building3D(202, -700.0, 145.0, 58.0, 205.0, 36.0, new Color(0.10, 0.11, 0.16)));

        result.add(new Building3D(203, 980.0, 165.0, 74.0, 220.0, 42.0, new Color(0.09, 0.10, 0.15)));
        result.add(new Building3D(204, 1060.0, 190.0, 50.0, 170.0, 32.0, new Color(0.08, 0.09, 0.14)));
        result.add(new Building3D(205, 1140.0, 150.0, 64.0, 210.0, 38.0, new Color(0.10, 0.10, 0.16)));

        result.add(new Building3D(206, -260.0, 150.0, 62.0, 245.0, 38.0, new Color(0.09, 0.10, 0.16)));
        result.add(new Building3D(207, 120.0, 160.0, 56.0, 225.0, 36.0, new Color(0.09, 0.10, 0.16)));
        result.add(new Building3D(208, 410.0, 170.0, 60.0, 215.0, 40.0, new Color(0.08, 0.09, 0.15)));

        return result;
    }

    private ArrayList<Star> createStars() {
        Random rng = new Random(77);
        ArrayList<Star> result = new ArrayList<>();

        for (int i = 0; i < 48; i++) {
            double x = -900.0 + rng.nextDouble() * 1800.0;
            double y = 90.0 + rng.nextDouble() * 340.0;
            double z = 620.0 + rng.nextDouble() * 420.0;

            double size = 0.28 + rng.nextDouble() * 0.24;
            double base = 0.38 + rng.nextDouble() * 0.22;
            double amp = 0.10 + rng.nextDouble() * 0.18;
            double speed = 0.030 + rng.nextDouble() * 0.035;
            double phase = rng.nextDouble() * Math.PI * 2.0;

            result.add(new Star(x, y, z, size, base, amp, speed, phase));
        }

        return result;
    }

    private void drawBackground(int[][][] fb, int frame) {
        for (int y = 0; y < height; y++) {
            double t = y / (double) (height - 1);

            int r = (int) Math.round(0 + 3 * (1.0 - t));
            int g = (int) Math.round(1 + 4 * (1.0 - t));
            int b = (int) Math.round(5 + 10 * (1.0 - t));

            for (int x = 0; x < width; x++) {
                fb[0][y][x] = r;
                fb[1][y][x] = g;
                fb[2][y][x] = b;
            }
        }

        int horizon = (int) horizonScreenY;
        for (int y = horizon; y < height; y++) {
            for (int x = 0; x < width; x++) {
                fb[0][y][x] = (int) (fb[0][y][x] * 0.45);
                fb[1][y][x] = (int) (fb[1][y][x] * 0.45);
                fb[2][y][x] = (int) (fb[2][y][x] * 0.55);
            }
        }

        int moonX = (int) (width * 0.84);
        int moonY = (int) (height * 0.12);
        fillCircleAlpha(fb, moonX, moonY, 52, new Color(0.95, 0.95, 0.90), 0.92);
        fillCircleAlpha(fb, moonX - 16, moonY - 12, 52, new Color(0.22, 0.24, 0.30), 0.88);
    }

    private void renderStars(int[][][] fb, Camera camera, int frame) {
        for (Star star : stars) {
            ScreenPoint sp = project(new P3(star.x, star.y, star.z), camera);
            if (sp == null) {
                continue;
            }

            double twinkle = star.baseBrightness
                    + star.amplitude * (0.5 + 0.5 * Math.sin(frame * star.speed + star.phase));

            Color halo = new Color(
                    clamp01(0.55 * twinkle),
                    clamp01(0.68 * twinkle),
                    clamp01(1.00 * twinkle)
            );

            Color core = new Color(1.0, 1.0, 1.0);
            double scale = perspectiveScale(sp.depth) * 0.8;

            drawGlowCircleAdditive(fb, sp.x, sp.y, star.size * 6.0 * scale, halo, 0.28);
            drawGlowCircleAdditive(fb, sp.x, sp.y, star.size * 2.8 * scale, core, 0.58);
        }
    }

    private void renderGround(int[][][] fb, Camera camera) {
        ArrayList<FaceTriangle> tris = new ArrayList<>();

        P3 a = new P3(-900.0, 0.0, 110.0);
        P3 b = new P3(900.0, 0.0, 110.0);
        P3 c = new P3(1200.0, 0.0, 850.0);
        P3 d = new P3(-1200.0, 0.0, 850.0);

        Color groundColor = new Color(0.02, 0.03, 0.06);

        addTriangleFace(tris, a, b, c, groundColor, camera, 1.00);
        addTriangleFace(tris, a, c, d, groundColor, camera, 1.00);

        for (FaceTriangle tri : tris) {
            rasterizeTriangle(fb, tri);
        }
    }

    private void renderBuildings(int[][][] fb, Camera camera) {
        for (Building3D building : buildings) {
            ArrayList<FaceTriangle> tris = new ArrayList<>();
            building.addTriangles(tris, camera, this);

            for (FaceTriangle tri : tris) {
                rasterizeTriangle(fb, tri);
            }

            building.drawEdges(fb, camera, this);
        }
    }

    private void renderFireworksPass(int[][][] fb, ArrayList<Firework> fireworks, Camera camera, boolean frontPass) {
        for (Firework fw : fireworks) {
            boolean fireworkIsFront = isFrontLayer(fw.getPosition().getZ());
            if (fireworkIsFront != frontPass) {
                continue;
            }

            double objectScale = perspectiveScaleFromWorld(toP3(fw.getPosition()), camera);

            if (fw.showRocketAfterExplosion()) {
                renderRocketTrail(fb, fw.getTrailPoints(), fw.getColor(), camera, objectScale);

                ScreenPoint rocketHead = project(toP3(fw.getPosition()), camera);
                if (rocketHead != null) {
                    double headScale = perspectiveScale(rocketHead.depth);
                    drawFireworkHead(fb, rocketHead.x, rocketHead.y, 2.2 * headScale, fw.getColor(), 1.0);
                }
            }

            for (Particle p : fw.getParticles()) {
                if (!p.alive()) {
                    continue;
                }

                double fade = p.fade();
                double sparkle = p.sparkle();
                double particleScale = perspectiveScaleFromWorld(toP3(p.getPosition()), camera);

                renderParticleTrail(fb, p.getTrailPoints(), p.getColor(), camera, fade * sparkle, particleScale);

                ScreenPoint head = project(toP3(p.getPosition()), camera);
                if (head != null) {
                    double headScale = perspectiveScale(head.depth);
                    double size = (1.0 + p.getSize() * 2.0) * (0.75 + 0.25 * fade) * headScale;
                    drawFireworkHead(fb, head.x, head.y, size, p.getColor(), fade * sparkle);
                }
            }
        }
    }

    private boolean isFrontLayer(double worldZ) {
        return worldZ <= BUILDING_LAYER_SPLIT_Z;
    }

    private double perspectiveScaleFromWorld(P3 world, Camera camera) {
        ScreenPoint sp = project(world, camera);
        if (sp == null) {
            return 1.0;
        }
        return perspectiveScale(sp.depth);
    }

    private double perspectiveScale(double depth) {
        return clamp(900.0 / depth, 0.65, 1.95);
    }

    private void renderRocketTrail(int[][][] fb,
                                   List<Vector> trailPoints,
                                   Color baseColor,
                                   Camera camera,
                                   double sizeScale) {
        renderTrail(fb, trailPoints, baseColor, camera, 0.50, 3.9, true, sizeScale);
    }

    private void renderParticleTrail(int[][][] fb,
                                     List<Vector> trailPoints,
                                     Color baseColor,
                                     Camera camera,
                                     double intensity,
                                     double sizeScale) {
        renderTrail(fb, trailPoints, baseColor, camera, 0.28 * intensity, 3.2, false, sizeScale);
    }

    private void renderTrail(int[][][] fb,
                             List<Vector> trailPoints,
                             Color baseColor,
                             Camera camera,
                             double baseAlpha,
                             double maxWidth,
                             boolean whiteHotTail,
                             double sizeScale) {

        if (trailPoints == null || trailPoints.size() < 2) {
            return;
        }

        ArrayList<ScreenPoint> points = new ArrayList<>();
        for (Vector v : trailPoints) {
            ScreenPoint sp = project(toP3(v), camera);
            if (sp != null) {
                points.add(sp);
            }
        }

        if (points.size() < 2) {
            return;
        }

        int last = points.size() - 1;

        for (int i = 1; i < points.size(); i++) {
            double t = i / (double) last;

            double alpha = baseAlpha * (0.20 + 0.80 * t);
            double width = (0.45 + maxWidth * t) * sizeScale;

            Color segmentColor = scaleColor(baseColor, 0.45 + 0.75 * t);
            if (whiteHotTail) {
                segmentColor = blend(segmentColor, new Color(1.0, 0.96, 0.90), 0.35);
            }

            drawAdditiveLineGlow(
                    fb,
                    points.get(i - 1).x,
                    points.get(i - 1).y,
                    points.get(i).x,
                    points.get(i).y,
                    width,
                    segmentColor,
                    alpha
            );
        }
    }

    private void drawFireworkHead(int[][][] fb, int x, int y, double size, Color color, double alpha) {
        Color halo = scaleColor(color, 1.0);
        Color hot = blend(color, new Color(1.0, 1.0, 1.0), 0.65);
        Color core = new Color(1.0, 1.0, 1.0);

        drawGlowCircleAdditive(fb, x, y, size * 4.4, halo, 0.14 * alpha);
        drawGlowCircleAdditive(fb, x, y, size * 2.2, hot, 0.34 * alpha);
        drawGlowCircleAdditive(fb, x, y, size * 0.9, core, 0.75 * alpha);
    }

    private void drawAdditiveLineGlow(int[][][] fb,
                                      double x0, double y0,
                                      double x1, double y1,
                                      double radius,
                                      Color color,
                                      double alpha) {

        double dx = x1 - x0;
        double dy = y1 - y0;
        double length = Math.hypot(dx, dy);
        int steps = Math.max(1, (int) Math.ceil(length));

        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double x = x0 + dx * t;
            double y = y0 + dy * t;

            double localAlpha = alpha * (0.85 + 0.15 * t);
            drawGlowCircleAdditive(fb, (int) Math.round(x), (int) Math.round(y), radius, color, localAlpha);
        }
    }

    private void drawGlowCircleAdditive(int[][][] fb, int cx, int cy, double radius, Color color, double alpha) {
        int minX = Math.max(0, (int) Math.floor(cx - radius - 1));
        int maxX = Math.min(width - 1, (int) Math.ceil(cx + radius + 1));
        int minY = Math.max(0, (int) Math.floor(cy - radius - 1));
        int maxY = Math.min(height - 1, (int) Math.ceil(cy + radius + 1));

        int[] rgb = toRGB(color, 1.0);

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double dx = x - cx;
                double dy = y - cy;
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist > radius) {
                    continue;
                }

                double t = dist / Math.max(0.0001, radius);
                double falloff = 1.0 - t;
                falloff = falloff * falloff;

                int r = clamp255((int) Math.round(rgb[0] * falloff));
                int g = clamp255((int) Math.round(rgb[1] * falloff));
                int b = clamp255((int) Math.round(rgb[2] * falloff));

                addPixelAlpha(fb, x, y, r, g, b, alpha * falloff);
            }
        }
    }

    private void addPixelAlpha(int[][][] fb, int x, int y, int r, int g, int b, double alpha) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        fb[0][y][x] = clamp255((int) Math.round(fb[0][y][x] + r * alpha));
        fb[1][y][x] = clamp255((int) Math.round(fb[1][y][x] + g * alpha));
        fb[2][y][x] = clamp255((int) Math.round(fb[2][y][x] + b * alpha));
    }

    private void fillCircleAlpha(int[][][] fb, int cx, int cy, int radius, Color color, double alpha) {
        int[] rgb = toRGB(color, 1.0);

        for (int y = cy - radius; y <= cy + radius; y++) {
            if (y < 0 || y >= height) {
                continue;
            }
            for (int x = cx - radius; x <= cx + radius; x++) {
                if (x < 0 || x >= width) {
                    continue;
                }

                int dx = x - cx;
                int dy = y - cy;
                if (dx * dx + dy * dy <= radius * radius) {
                    blendPixel(fb, x, y, rgb[0], rgb[1], rgb[2], alpha);
                }
            }
        }
    }

    private void blendPixel(int[][][] fb, int x, int y, int r, int g, int b, double alpha) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        fb[0][y][x] = clamp255((int) Math.round(fb[0][y][x] * (1.0 - alpha) + r * alpha));
        fb[1][y][x] = clamp255((int) Math.round(fb[1][y][x] * (1.0 - alpha) + g * alpha));
        fb[2][y][x] = clamp255((int) Math.round(fb[2][y][x] * (1.0 - alpha) + b * alpha));
    }

    void addTriangleFace(ArrayList<FaceTriangle> tris,
                         P3 a, P3 b, P3 c,
                         Color base,
                         Camera camera,
                         double shadeMultiplier) {

        ScreenPoint p0 = project(a, camera);
        ScreenPoint p1 = project(b, camera);
        ScreenPoint p2 = project(c, camera);

        if (p0 == null || p1 == null || p2 == null) {
            return;
        }

        int[] rgb = toRGB(base, shadeMultiplier);
        tris.add(new FaceTriangle(p0, p1, p2, rgb[0], rgb[1], rgb[2], 1.0));
    }

    void addQuadFace(ArrayList<FaceTriangle> tris,
                     P3 a, P3 b, P3 c, P3 d,
                     Color base,
                     Camera camera,
                     double shadeMultiplier) {
        addTriangleFace(tris, a, b, c, base, camera, shadeMultiplier);
        addTriangleFace(tris, a, c, d, base, camera, shadeMultiplier);
    }

    private void addTriangleFaceAlpha(ArrayList<FaceTriangle> tris,
                                      P3 a, P3 b, P3 c,
                                      Color base,
                                      Camera camera,
                                      double alpha) {

        ScreenPoint p0 = project(a, camera);
        ScreenPoint p1 = project(b, camera);
        ScreenPoint p2 = project(c, camera);

        if (p0 == null || p1 == null || p2 == null) {
            return;
        }

        int[] rgb = toRGB(base, 1.0);
        tris.add(new FaceTriangle(p0, p1, p2, rgb[0], rgb[1], rgb[2], alpha));
    }

    private void addQuadFaceAlpha(ArrayList<FaceTriangle> tris,
                                  P3 a, P3 b, P3 c, P3 d,
                                  Color base,
                                  Camera camera,
                                  double alpha) {
        addTriangleFaceAlpha(tris, a, b, c, base, camera, alpha);
        addTriangleFaceAlpha(tris, a, c, d, base, camera, alpha);
    }

    void addBox(ArrayList<FaceTriangle> tris, BoxSegment box, Color base, Camera camera) {
        P3[] v = box.getVertices();

        addShadedQuadFace(tris, v[0], v[3], v[2], v[1], base, camera);
        addShadedQuadFace(tris, v[1], v[2], v[6], v[5], base, camera);
        addShadedQuadFace(tris, v[4], v[7], v[3], v[0], base, camera);
        addShadedQuadFace(tris, v[3], v[7], v[6], v[2], base, camera);
    }

    private void addShadedQuadFace(ArrayList<FaceTriangle> tris,
                                   P3 a, P3 b, P3 c, P3 d,
                                   Color base,
                                   Camera camera) {

        P3 edge1 = subtractP3(b, a);
        P3 edge2 = subtractP3(c, a);
        P3 normal = normalizeP3(crossP3(edge1, edge2));

        P3 center = new P3(
                (a.x + b.x + c.x + d.x) / 4.0,
                (a.y + b.y + c.y + d.y) / 4.0,
                (a.z + b.z + c.z + d.z) / 4.0
        );

        Color shaded = shadeBuildingColor(base, normal, center, camera);

        addTriangleFace(tris, a, b, c, shaded, camera, 1.0);
        addTriangleFace(tris, a, c, d, shaded, camera, 1.0);
    }

    private Color shadeBuildingColor(Color base, P3 normal, P3 center, Camera camera) {
        double mainLight = Math.max(0.0, dotP3(normal, MAIN_LIGHT_DIR));
        double skyLight = Math.max(0.0, dotP3(normal, SKY_LIGHT_DIR));
        double upward = Math.max(0.0, normal.y);

        // Darker overall for night
        double brightness = 0.34 + 0.24 * mainLight + 0.14 * skyLight + 0.05 * upward;
        brightness = clamp(brightness, 0.30, 0.80);

        double shadowMix = clamp(0.36 - 0.24 * mainLight - 0.10 * skyLight, 0.08, 0.34);

        Color litBase = scaleColor(base, brightness);
        Color greyShaded = blend(litBase, SHADOW_GREY, shadowMix);

        P3 toCamera = normalizeP3(new P3(
                camera.getX() - center.x,
                camera.getY() - center.y,
                camera.getZ() - center.z
        ));
        double facingCamera = Math.max(0.0, dotP3(normal, toCamera));
        Color viewLiftGrey = new Color(0.42, 0.44, 0.48);
        greyShaded = blend(greyShaded, viewLiftGrey, 0.05 * facingCamera);

        double dx = center.x - camera.getX();
        double dy = center.y - camera.getY();
        double dz = center.z - camera.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        double fogAmount = clamp((dist - 240.0) / 950.0, 0.0, 0.16);

        return blend(greyShaded, ATMOSPHERIC_GREY, fogAmount);
    }

    Color buildingEdgeColor(Color base) {
        return blend(scaleColor(base, 0.72), EDGE_GREY, 0.28);
    }

    void addFrontWindows(ArrayList<FaceTriangle> tris, BoxSegment box, int buildingId, Camera camera) {
        double faceZ = box.cz - box.depth / 2.0 - 0.05;
        double faceWidth = box.width;
        double faceHeight = box.y1 - box.y0;

        int cols = Math.max(2, (int) (faceWidth / 7.5));
        int rows = Math.max(3, (int) (faceHeight / 10.0));

        double marginX = faceWidth * 0.12;
        double marginY = 4.0;

        double usableW = faceWidth - 2.0 * marginX;
        double usableH = faceHeight - 2.0 * marginY;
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

        double startX = box.cx - faceWidth / 2.0 + marginX;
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

                Color windowColor = (((row + col + buildingId) % 3) == 0)
                        ? new Color(0.96, 0.84, 0.44)
                        : new Color(0.68, 0.85, 0.98);

                Color glowColor = (((row + col + buildingId) % 3) == 0)
                        ? WINDOW_GLOW_WARM
                        : WINDOW_GLOW_COOL;

                addFrontWindowGlow(tris, x0, y0, winW, winH, faceZ, glowColor, camera);

                P3 bl = new P3(x0, y0, faceZ);
                P3 tl = new P3(x0, y0 + winH, faceZ);
                P3 tr = new P3(x0 + winW, y0 + winH, faceZ);
                P3 br = new P3(x0 + winW, y0, faceZ);

                addQuadFace(tris, bl, tl, tr, br, windowColor, camera, 1.00);
            }
        }
    }

    private void addFrontWindowGlow(ArrayList<FaceTriangle> tris,
                                    double x0, double y0, double winW, double winH,
                                    double faceZ,
                                    Color glowColor,
                                    Camera camera) {

        double padX = Math.min(1.0, winW * 0.22);
        double padY = Math.min(1.0, winH * 0.20);
        double glowZ = faceZ - 0.01;

        P3 bl = new P3(x0 - padX, y0 - padY, glowZ);
        P3 tl = new P3(x0 - padX, y0 + winH + padY, glowZ);
        P3 tr = new P3(x0 + winW + padX, y0 + winH + padY, glowZ);
        P3 br = new P3(x0 + winW + padX, y0 - padY, glowZ);

        addQuadFaceAlpha(tris, bl, tl, tr, br, glowColor, camera, 0.10);
    }

    void addRightWindows(ArrayList<FaceTriangle> tris, BoxSegment box, int buildingId, Camera camera) {
        double faceX = box.cx + box.width / 2.0 + 0.05;
        double faceDepth = box.depth;
        double faceHeight = box.y1 - box.y0;

        int cols = Math.max(2, (int) (faceDepth / 8.5));
        int rows = Math.max(3, (int) (faceHeight / 10.0));

        double marginZ = faceDepth * 0.12;
        double marginY = 4.0;

        double usableW = faceDepth - 2.0 * marginZ;
        double usableH = faceHeight - 2.0 * marginY;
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

        double startZ = box.cz - faceDepth / 2.0 + marginZ;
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

                Color windowColor = (((row + col + buildingId) % 4) == 0)
                        ? new Color(0.98, 0.84, 0.40)
                        : new Color(0.64, 0.82, 0.98);

                Color glowColor = (((row + col + buildingId) % 4) == 0)
                        ? WINDOW_GLOW_WARM
                        : WINDOW_GLOW_COOL;

                addRightWindowGlow(tris, faceX, y0, z0, winW, winH, glowColor, camera);

                P3 bl = new P3(faceX, y0, z0);
                P3 tl = new P3(faceX, y0 + winH, z0);
                P3 tr = new P3(faceX, y0 + winH, z0 + winW);
                P3 br = new P3(faceX, y0, z0 + winW);

                addQuadFace(tris, bl, tl, tr, br, windowColor, camera, 0.95);
            }
        }
    }

    private void addRightWindowGlow(ArrayList<FaceTriangle> tris,
                                    double faceX,
                                    double y0,
                                    double z0,
                                    double winW,
                                    double winH,
                                    Color glowColor,
                                    Camera camera) {

        double padZ = Math.min(1.0, winW * 0.22);
        double padY = Math.min(1.0, winH * 0.20);
        double glowX = faceX + 0.01;

        P3 bl = new P3(glowX, y0 - padY, z0 - padZ);
        P3 tl = new P3(glowX, y0 + winH + padY, z0 - padZ);
        P3 tr = new P3(glowX, y0 + winH + padY, z0 + winW + padZ);
        P3 br = new P3(glowX, y0 - padY, z0 + winW + padZ);

        addQuadFaceAlpha(tris, bl, tl, tr, br, glowColor, camera, 0.10);
    }

    private void rasterizeTriangle(int[][][] fb, FaceTriangle tri) {
        int minX = Math.max(0, Math.min(tri.p0.x, Math.min(tri.p1.x, tri.p2.x)));
        int maxX = Math.min(width - 1, Math.max(tri.p0.x, Math.max(tri.p1.x, tri.p2.x)));
        int minY = Math.max(0, Math.min(tri.p0.y, Math.min(tri.p1.y, tri.p2.y)));
        int maxY = Math.min(height - 1, Math.max(tri.p0.y, Math.max(tri.p1.y, tri.p2.y)));

        double area = edge(
                tri.p0.x, tri.p0.y,
                tri.p1.x, tri.p1.y,
                tri.p2.x, tri.p2.y
        );

        if (Math.abs(area) < 1e-9) {
            return;
        }

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double px = x + 0.5;
                double py = y + 0.5;

                double w0 = edge(tri.p1.x, tri.p1.y, tri.p2.x, tri.p2.y, px, py) / area;
                double w1 = edge(tri.p2.x, tri.p2.y, tri.p0.x, tri.p0.y, px, py) / area;
                double w2 = edge(tri.p0.x, tri.p0.y, tri.p1.x, tri.p1.y, px, py) / area;

                if (w0 >= 0.0 && w1 >= 0.0 && w2 >= 0.0) {
                    if (tri.alpha >= 0.999) {
                        fb[0][y][x] = tri.r;
                        fb[1][y][x] = tri.g;
                        fb[2][y][x] = tri.b;
                    } else {
                        fb[0][y][x] = clamp255((int) Math.round(fb[0][y][x] * (1.0 - tri.alpha) + tri.r * tri.alpha));
                        fb[1][y][x] = clamp255((int) Math.round(fb[1][y][x] * (1.0 - tri.alpha) + tri.g * tri.alpha));
                        fb[2][y][x] = clamp255((int) Math.round(fb[2][y][x] * (1.0 - tri.alpha) + tri.b * tri.alpha));
                    }
                }
            }
        }
    }

    private double edge(double ax, double ay, double bx, double by, double px, double py) {
        return (px - ax) * (by - ay) - (py - ay) * (bx - ax);
    }

    private void drawLine(int[][][] fb, int x0, int y0, int x1, int y1, int r, int g, int b) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);

        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            if (x0 >= 0 && x0 < width && y0 >= 0 && y0 < height) {
                fb[0][y0][x0] = clamp255((int) Math.round(fb[0][y0][x0] * 0.60 + r * 0.40));
                fb[1][y0][x0] = clamp255((int) Math.round(fb[1][y0][x0] * 0.60 + g * 0.40));
                fb[2][y0][x0] = clamp255((int) Math.round(fb[2][y0][x0] * 0.60 + b * 0.40));
            }

            if (x0 == x1 && y0 == y1) {
                break;
            }

            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    private void drawProjectedEdge(int[][][] fb, P3 a, P3 b, Camera camera, Color edgeColor) {
        ScreenPoint p0 = project(a, camera);
        ScreenPoint p1 = project(b, camera);

        if (p0 == null || p1 == null) {
            return;
        }

        int[] rgb = toRGB(edgeColor, 1.0);
        drawLine(fb, p0.x, p0.y, p1.x, p1.y, rgb[0], rgb[1], rgb[2]);
    }

    private ScreenPoint project(P3 world, Camera camera) {
        double dx = world.x - camera.getX();
        double dy = world.y - camera.getY();
        double dz = world.z - camera.getZ();

        double cos = Math.cos(camera.getYaw());
        double sin = Math.sin(camera.getYaw());

        double rx = dx * cos + dz * sin;
        double rz = -dx * sin + dz * cos;

        if (rz < 8.0) {
            return null;
        }

        int sx = (int) Math.round(width / 2.0 + focal * rx / rz);
        int sy = (int) Math.round(horizonScreenY - focal * dy / rz);

        if (sx < -200 || sx > width + 200 || sy < -200 || sy > height + 200) {
            return null;
        }

        return new ScreenPoint(sx, sy, rz);
    }

    private P3 toP3(Vector v) {
        return new P3(v.getX(), v.getY(), v.getZ());
    }

    private void sharpenImage(int[][][] fb, double amount) {
        int[][][] copy = new int[3][height][width];
        for (int c = 0; c < 3; c++) {
            for (int y = 0; y < height; y++) {
                System.arraycopy(fb[c][y], 0, copy[c][y], 0, width);
            }
        }

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                for (int c = 0; c < 3; c++) {
                    int center = copy[c][y][x];
                    int blur = (
                            copy[c][y][x] * 4 +
                                    copy[c][y - 1][x] +
                                    copy[c][y + 1][x] +
                                    copy[c][y][x - 1] +
                                    copy[c][y][x + 1]
                    ) / 8;

                    int value = (int) Math.round(center + amount * (center - blur));
                    fb[c][y][x] = clamp255(value);
                }
            }
        }
    }

    private Color scaleColor(Color c, double s) {
        return new Color(
                clamp01(c.getR() * s),
                clamp01(c.getG() * s),
                clamp01(c.getB() * s)
        );
    }

    private Color blend(Color a, Color b, double t) {
        return new Color(
                clamp01(a.getR() * (1.0 - t) + b.getR() * t),
                clamp01(a.getG() * (1.0 - t) + b.getG() * t),
                clamp01(a.getB() * (1.0 - t) + b.getB() * t)
        );
    }

    private int[] toRGB(Color c, double brightness) {
        double r = clamp01(c.getR() * brightness);
        double g = clamp01(c.getG() * brightness);
        double b = clamp01(c.getB() * brightness);

        return new int[]{
                clamp255((int) Math.round(r * 255.0)),
                clamp255((int) Math.round(g * 255.0)),
                clamp255((int) Math.round(b * 255.0))
        };
    }

    private int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static P3 subtractP3(P3 a, P3 b) {
        return new P3(a.x - b.x, a.y - b.y, a.z - b.z);
    }

    private static P3 crossP3(P3 a, P3 b) {
        return new P3(
                a.y * b.z - a.z * b.y,
                a.z * b.x - a.x * b.z,
                a.x * b.y - a.y * b.x
        );
    }

    private static double dotP3(P3 a, P3 b) {
        return a.x * b.x + a.y * b.y + a.z * b.z;
    }

    private static P3 normalizeP3(P3 v) {
        double len = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
        if (len < 1e-9) {
            return new P3(0.0, 1.0, 0.0);
        }
        return new P3(v.x / len, v.y / len, v.z / len);
    }

    static class P3 {
        double x;
        double y;
        double z;

        P3(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    static class ScreenPoint {
        int x;
        int y;
        double depth;

        ScreenPoint(int x, int y, double depth) {
            this.x = x;
            this.y = y;
            this.depth = depth;
        }
    }

    static class FaceTriangle {
        ScreenPoint p0;
        ScreenPoint p1;
        ScreenPoint p2;
        int r;
        int g;
        int b;
        double alpha;

        FaceTriangle(ScreenPoint p0, ScreenPoint p1, ScreenPoint p2, int r, int g, int b, double alpha) {
            this.p0 = p0;
            this.p1 = p1;
            this.p2 = p2;
            this.r = r;
            this.g = g;
            this.b = b;
            this.alpha = alpha;
        }
    }

    static class Star {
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

    static class BoxSegment {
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
                    new P3(cx - hw, y0, cz - hd),
                    new P3(cx + hw, y0, cz - hd),
                    new P3(cx + hw, y1, cz - hd),
                    new P3(cx - hw, y1, cz - hd),
                    new P3(cx - hw, y0, cz + hd),
                    new P3(cx + hw, y0, cz + hd),
                    new P3(cx + hw, y1, cz + hd),
                    new P3(cx - hw, y1, cz + hd)
            };
        }
    }

    static class Building3D {
        int id;
        Color baseColor;
        ArrayList<BoxSegment> segments;

        Building3D(int id, double x, double z, double width, double height, double depth, Color baseColor) {
            this.id = id;
            this.baseColor = baseColor;
            this.segments = new ArrayList<>();

            double baseY = -34.0;

            double tier1Top = baseY + height * 0.62;
            double tier2Top = baseY + height * 0.88;
            double roofTop = baseY + height;

            segments.add(new BoxSegment(x, z, baseY, tier1Top, width, depth));

            double midWidth = width * (0.72 + ((id % 3) * 0.05));
            double midDepth = depth * (0.74 + ((id % 4) * 0.04));
            segments.add(new BoxSegment(x, z, tier1Top, tier2Top, midWidth, midDepth));

            double topWidth = midWidth * 0.70;
            double topDepth = midDepth * 0.70;
            segments.add(new BoxSegment(x, z, tier2Top, roofTop, topWidth, topDepth));

            if (id % 4 == 0) {
                segments.add(new BoxSegment(x, z, roofTop, roofTop + 18.0, topWidth * 0.18, topWidth * 0.18));
            }
        }

        void addTriangles(ArrayList<FaceTriangle> tris, Camera camera, Renderer renderer) {
            for (BoxSegment segment : segments) {
                renderer.addBox(tris, segment, baseColor, camera);
                renderer.addFrontWindows(tris, segment, id, camera);
                renderer.addRightWindows(tris, segment, id, camera);
            }
        }

        void drawEdges(int[][][] fb, Camera camera, Renderer renderer) {
            Color edgeColor = renderer.buildingEdgeColor(baseColor);

            for (BoxSegment segment : segments) {
                P3[] v = segment.getVertices();

                renderer.drawProjectedEdge(fb, v[3], v[2], camera, edgeColor);
                renderer.drawProjectedEdge(fb, v[0], v[3], camera, edgeColor);
                renderer.drawProjectedEdge(fb, v[1], v[2], camera, edgeColor);
            }
        }
    }
}