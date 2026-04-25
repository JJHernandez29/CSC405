package Color;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class FireworksShowApp {

    private static final int WIDTH = 2560;
    private static final int HEIGHT = 1440;
    private static final int TOTAL_FRAMES = 480;
    private static final double FOCAL = 1500.0;
    private static final double HORIZON_SCREEN_Y = HEIGHT * 0.88;

    public static void main(String[] args) {
        try {
            ArrayList<Firework> fireworks = new ArrayList<>();

            Renderer renderer = new Renderer(WIDTH, HEIGHT, FOCAL, HORIZON_SCREEN_Y);
            Spawner spawner = new Spawner(HEIGHT, HORIZON_SCREEN_Y, 7L);

            File outDir = new File("OUTPUT_FIREWORKS");
            if (!outDir.exists()) {
                outDir.mkdirs();
            }

            for (int frame = 0; frame < TOTAL_FRAMES; frame++) {
                int[][][] fb = new int[3][HEIGHT][WIDTH];

                Camera camera = Camera.build(frame, TOTAL_FRAMES);

                spawner.maybeLaunchFireworks(frame, TOTAL_FRAMES, fireworks, camera, FOCAL);
                spawner.updateFireworks(fireworks);
                renderer.renderFrame(fb, frame, camera, fireworks);

                String fileName = String.format("OUTPUT_FIREWORKS/fireworks_%04d.PNG", frame);
                ReadWriteImage.writeImage(fb, fileName);
                System.out.println("Wrote " + fileName);
            }

            System.out.println("Rendered " + TOTAL_FRAMES + " PNG frames.");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}