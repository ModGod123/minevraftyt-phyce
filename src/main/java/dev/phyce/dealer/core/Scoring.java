package dev.phyce.dealer.core;

/** How the three jobs at the long table are marked. Parts are scored 0 to 1, in the order of the weights. */
public enum Scoring {
	/** strip, clip, weigh, seal */
	TRIM(0.6, new double[] {1, 1.4, 1.2, 1}, "Odile would nod", "Good clean bags", "They’ll do", "Bags, technically"),
	/** grind, filter, fill, tight, tuck, gum, seal, pack, twist */
	ROLL(0.5, new double[] {1, 0.6, 1.6, 1.6, 0.8, 0.8, 1.4, 0.6, 0.8}, "You could frame it", "Beautifully rolled", "They’ll burn", "They look nervous"),
	/** pour, stir, color, press */
	PRESS(0.45, new double[] {1, 1.3, 0.7, 1.5}, "Like shop glass", "Good and round", "Mostly round", "Shapes");

	private final double material;
	private final double[] weights;
	private final String[] results;

	Scoring(double material, double[] weights, String... results) { this.material = material; this.weights = weights; this.results = results; }

	public double score(double... parts) {
		if (parts.length != weights.length) throw new IllegalArgumentException(this + " has " + weights.length + " parts");
		double sum = 0, all = 0;
		for (int i = 0; i < parts.length; i++) { sum += Goods.clamp(parts[i]) * weights[i]; all += weights[i]; }
		return sum / all;
	}

	/** Quality of what you made, from the quality of what went in and your own score. */
	public double quality(double in, double score) { return material * in + (1 - material) * Goods.clamp(score); }

	public String result(double score) { return results[score > 0.9 ? 0 : score > 0.7 ? 1 : score > 0.45 ? 2 : 3]; }

	/** 1 inside lo to hi, falling to 0 over soft on either side. */
	public static double band(double v, double lo, double hi, double soft) { return Goods.clamp(1 - Math.max(lo - v, v - hi) / soft); }

	public static double strip(int tears) { return Goods.clamp(1 - 0.13 * tears); }
	public static double clip(int tips, int heads) { return Goods.clamp(tips / 15.0 - 0.08 * heads); }
	public static double weigh(double w) { return band(w, 0.94, 1.06, 0.3); }
	public static double grind(double turns) { return band(turns, 5, 9.5, 4.5); }
	public static double shape(double tight) { return band(tight, 0.72, 1.06, 0.55); }
	public static double pack(int taps) { return band(taps, 3, 6, 4); }
	public static double twist(double turns) { return band(turns, 1.4, 3.6, 1.6); }
	public static double pour(double level) { return band(level, 0.62, 0.8, 0.35); }
	public static double stir(double turns) { return band(turns, 6, 10, 5); }
	public static double color(int drops) { return drops <= 3 ? drops / 3.0 : Goods.clamp(1 - 0.3 * (drops - 3)); }
}
