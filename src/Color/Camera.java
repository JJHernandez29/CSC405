package Color;

public class Camera {

    private final double x;
    private final double y;
    private final double z;
    private final double yaw;

    public Camera(double x, double y, double z, double yaw) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
    }

    public static Camera build(int frame, int totalFrames) {
        double t = totalFrames <= 1 ? 0.0 : frame / (double) (totalFrames - 1);

        // Constant-rate horizontal sweep across the skyline
        double startX = -160.0;
        double endX = 160.0;
        double x = startX + (endX - startX) * t;

        // Keep these nearly fixed so the motion feels clean and cinematic
        double y = 54.0;
        double z = -215.0;

        // Small steady yaw sweep so the camera gently tracks across the skyline
        double startYaw = -0.10;
        double endYaw = 0.10;
        double yaw = startYaw + (endYaw - startYaw) * t;

        return new Camera(x, y, z, yaw);
    }

    public double screenToWorldY(double screenY,
                                 double worldX,
                                 double worldZ,
                                 double horizonScreenY,
                                 double focal) {

        double dx = worldX - x;
        double dz = worldZ - z;

        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);

        double rz = -dx * sin + dz * cos;
        if (rz < 12.0) {
            rz = 12.0;
        }

        return y + ((horizonScreenY - screenY) * rz / focal);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public double getYaw() {
        return yaw;
    }
}