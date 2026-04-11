package Color;

import java.io.IOException;

public class TriangleFill {

    public static void main(String[] args) {
        int[][][] framebuffer = new int[3][512][512];

        try {
            renderRed(framebuffer);
            renderGreen(framebuffer);
            renderBlue(framebuffer);
            renderYellow(framebuffer);

            ReadWriteImage.writeImage(framebuffer, "TriangleFillResults.png");
            System.out.println("Done. Wrote TriangleFillResults.png");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void renderRed(int[][][] framebuffer) throws IOException {
        ColorAbstract red = new Color(1.0, 0.0, 0.0);
        Triangle t = STLReader.readSingleTriangle("triangle-ascii.stl", red);

        VectorAbstract center = t.getCenter();
        t = t.scale(new Vector(15.0, 10.0, 5.0, null), center, t);
        t = t.translate(new Vector(50.0, 50.0, 0.0, null), t);

        t.render(framebuffer, false);
    }

    private static void renderGreen(int[][][] framebuffer) throws IOException {
        ColorAbstract green = new Color(0.0, 1.0, 0.0);
        Triangle t = STLReader.readSingleTriangle("triangle-ascii.stl", green);

        VectorAbstract center = t.getCenter();
        t = t.scale(new Vector(15.0, 10.0, 5.0, null), center, t);
        center = t.getCenter();
        t = t.translate(new Vector(100.0, 100.0, 0.0, null), t);
        center = t.getCenter();
        t = t.rotateZ(Math.toRadians(-90.0), center, t);

        t.render(framebuffer, false);
    }

    private static void renderBlue(int[][][] framebuffer) throws IOException {
        ColorAbstract blue = new Color(0.0, 0.0, 1.0);
        Triangle t = STLReader.readSingleTriangle("triangle-ascii.stl", blue);

        VectorAbstract center = t.getCenter();
        t = t.scale(new Vector(20.0, 20.0, 20.0, null), center, t);
        center = t.getCenter();
        t = t.translate(new Vector(200.0, 300.0, 0.0, null), t);
        center = t.getCenter();
        t = t.rotateZ(Math.toRadians(-90.0), center, t);

        t.render(framebuffer, false);
    }

    private static void renderYellow(int[][][] framebuffer) throws IOException {
        ColorAbstract yellow = new Color(1.0, 1.0, 0.0);
        Triangle t = STLReader.readSingleTriangle("triangle-ascii.stl", yellow);

        VectorAbstract center = t.getCenter();
        t = t.scale(new Vector(15.0, 10.0, 5.0, null), center, t);
        center = t.getCenter();
        t = t.translate(new Vector(300.0, 375.0, 0.0, null), t);
        center = t.getCenter();
        t = t.rotateZ(Math.toRadians(-90.0), center, t);

        t.render(framebuffer, false);
    }
}