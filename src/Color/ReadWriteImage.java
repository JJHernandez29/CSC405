package Color;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ReadWriteImage {

	public static int[][] LUT = new int[256][3];

	public static void setLUT() {
		for (int i = 0; i < LUT.length; ++i) {
			LUT[i][0] = (int) (255 * Math.random()) % 256;
			LUT[i][1] = (int) (255 * Math.random()) % 256;
			LUT[i][2] = (int) (255 * Math.random()) % 256;
		}
	}

	public static BufferedImage toBI(int[][][] img) {
		BufferedImage bi = new BufferedImage(img[0][0].length, img[0].length, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < bi.getHeight(); ++i) {
			for (int j = 0; j < bi.getWidth(); ++j) {
				int pixel = (img[0][i][j] << 16) | (img[1][i][j] << 8) | (img[2][i][j]);
				bi.setRGB(j, i, pixel);
			}
		}
		return bi;
	}

	public static void writeImage(int[][][] img, String filename) throws IOException {
		BufferedImage bi = toBI(img);

		File out = new File(filename);
		File parent = out.getParentFile();
		if (parent != null && !parent.exists() && !parent.mkdirs()) {
			throw new IOException("Could not create output directory: " + parent.getAbsolutePath());
		}

		ImageIO.write(bi, "PNG", out);
	}

	public static int[][][] readImage(String filename) throws IOException {
		BufferedImage bi = ImageIO.read(new File(filename));
		if (bi == null) {
			throw new IOException("Unsupported or unreadable image: " + filename);
		}

		int[][][] img = new int[3][bi.getHeight()][bi.getWidth()];
		for (int i = 0; i < bi.getHeight(); ++i) {
			for (int j = 0; j < bi.getWidth(); ++j) {
				img[0][i][j] = (bi.getRGB(j, i) >> 16) & 0xFF;
				img[1][i][j] = (bi.getRGB(j, i) >> 8) & 0xFF;
				img[2][i][j] = bi.getRGB(j, i) & 0xFF;
			}
		}
		return img;
	}
}