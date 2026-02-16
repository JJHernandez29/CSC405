package Assignment03;

import Common.ReadWriteImage;

public class ScanConvertTest {
	public static void main (String[] args) {
		ScanConvertAbstract sc = new ScanConvertLine();
		int anglesteps = 32;

		{
			int framebuffer[][][] = new int[3][256][256];
			try {
				for (int x = 0; x < framebuffer[0][0].length; x += anglesteps) {
					sc.bresenham(x, 0, framebuffer[0][0].length - x - 1, framebuffer[0].length - 1, framebuffer);
				}
				for (int y = 0; y < framebuffer[0].length; y += anglesteps) {
					sc.bresenham(0, y, framebuffer[0][0].length - 1, framebuffer[0].length - y - 1, framebuffer);
				}
				ReadWriteImage.writeImage(framebuffer, "bresenham.png");
			}
			catch (Exception e) {
				System.out.println(e);
			}
		}	
	}

}
