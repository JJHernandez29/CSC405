package CurvesAssignment;

import java.io.IOException;

public class CurvesTest {

	public static void main(String[] args) {
		
		CurvesAbstract curves = new Curves();
		int h = 512;
		int w = 512;
		int[][][] framebuffer;

		VectorAbstract p0 = new Vector(64, 384, 0);
		VectorAbstract p00 = new Vector(192, 64, 0);
		VectorAbstract p10 = new Vector(320, 64, 0);
		VectorAbstract p1 = new Vector(448, 384, 0);
		
		// -- make vectors from the pairs of points
		VectorAbstract v0 = new Vector(p00.getX() - p0.getX(), p00.getY() - p0.getY(), p00.getZ() - p0.getZ());
		VectorAbstract v1 = new Vector(p10.getX() - p1.getX(), p10.getY() - p1.getY(), p10.getZ() - p1.getZ());
		
		framebuffer = new int[3][h][w];
		curves.setHermiteCoefs(p0,  v0,  v1,  p1);
		curves.renderHermite(framebuffer);

		curves.setBezierCoefs(p0,  p00,  p10, p1);
		curves.renderBezier(framebuffer);

		try {
			ReadWriteImage.writeImage(framebuffer,  "curves.png");
		} 
		catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println("done");
	}

}
