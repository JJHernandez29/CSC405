package Color;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SceneGraphAssignment {

	public static void main(String[] args) {
		try {
			int[][][] fb = new int[3][512][512];

			SceneObject so = new SceneObject("cube-ascii.stl");
			so.colorCubeFaces();
			so.translate(new Vector(256, 256, 0, null));
			so.scale(new Vector(10, 10, 10, null));
			so.rotate(new Vector(1, 1, 1, null), 0);
			so.render(fb, false, ShaderAbstract.FILLSTYLE.FILL, new Vector(0, 0, 1, null));

			int angle = 5;
			String fname = "src/cube_0000.PNG";
			System.out.println(new File(fname).getAbsolutePath());
			ReadWriteImage.writeImage(fb, fname);

			for (int i = 0; i < 72; ++i) {
				fb = new int[3][512][512];
				so.rotate(new Vector(1, 1, 1, null), 5);
				so.render(fb, false, ShaderAbstract.FILLSTYLE.FILL, new Vector(0, 0, 1, null));

				fname = "src/cube_";
				if (angle < 9) {
					fname += "000";
				} else if (angle < 99) {
					fname += "00";
				} else if (angle < 999) {
					fname += "0";
				}

				fname += angle + ".PNG";
				ReadWriteImage.writeImage(fb, fname);
				angle += 5;
			}
		} catch (IOException ex) {
			Logger.getLogger(STLParser.class.getName()).log(Level.SEVERE, null, ex);
			System.exit(ex.hashCode());
		}
	}
}