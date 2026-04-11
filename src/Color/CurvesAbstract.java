package Color;

public abstract class CurvesAbstract {

	/***
	 * Compute the coefficents (a, b, c, D) for the cubic curve based on the Hermite
	 * boundary conditions
	 * 
	 * @param p0 starting point of curve -- VectorAbstract
	 * @param p0prime starting point vector specified as a
	 *                point. The vector will be p0 -> p0prime. -- VectorAbstract
	 * @param p1prime ending point vector specified as a
	 *                point. The vector will be p3 -> p3prime. -- VectorAbstract
	 * @param p1 ending point of curve -- VectorAbstract
	 */
	public abstract void setHermiteCoefs(VectorAbstract p0, VectorAbstract p0prime, VectorAbstract p1prime, VectorAbstract p1);

	/***
	 * Render the cubic curve into the frame buffer. The coefficients for the curve
	 * are stored as attributes of the class.
	 * 
	 * @param framebuffer receives the rendering of the curve.
	 */
	public abstract void renderHermite(ColorAbstract c0, ColorAbstract c1, int[][][] framebuffer);

	/***
	 * Compute the coefficents (a, b, c, D) for the cubic curve based on the Bezier
	 * boundary conditions
	 * 
	 * @param p0 starting point of curve -- VectorAbstract
	 * @param p1 first control point of the curve -- VectorAbstract
	 * @param p2 second control point of the curve -- VectorAbstract
	 * @param p3 ending point of curve -- VectorAbstract 
	 */
	public abstract void setBezierCoefs(VectorAbstract p0, VectorAbstract p1, VectorAbstract p2, VectorAbstract p3);

	public abstract void renderBezier(ColorAbstract c0, ColorAbstract c1, int[][][] framebuffer);



}

