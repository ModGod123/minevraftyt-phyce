package dev.phyce.dealer.core;

/** One flowerpot. crop is null, "nightjar" or "old". */
public final class Pot {
	public String crop;
	/** Growth, water, care and moths, each 0 to 1. */
	public double g, w, care, bug;
	public boolean fed, pinch;
	public double fast = 1;

	/** One pot, dt seconds later. Dry pots nearly stop; care remembers how well it was looked after. */
	public void grow(double dt, boolean lamp, boolean drip) {
		if (crop == null) return;
		if (drip) w = Math.max(w, 0.7);
		double wet = Goods.clamp(w / 0.3);
		double d = Math.min(1 - g, dt / 150 * (0.12 + 0.88 * wet) * (lamp ? 1.5 : 1) * (fed ? 1.3 : 1) * (1 - 0.45 * bug) * fast);
		if (d > 0) {
			care = (care * g + wet * (1 - 0.7 * bug) * d) / (g + d);
			g += d;
		}
		w = Math.max(0, w - dt / 95);
	}

	/** Leaf cut from a finished pot. */
	public Lot cut(boolean blades) {
		boolean old = "old".equals(crop);
		int n = (old ? 7 : 4) + (int) Math.round(care * 2) + (blades ? 2 : 0) + (pinch ? 2 : 0);
		return new Lot(n, Goods.clamp((old ? 0.75 + care * 0.25 : 0.3 + care * 0.5) + (fed ? 0.08 : 0)));
	}

	void plant(String what, double speed) { clear(); crop = what; g = 0.001; w = 0.12; fast = speed; }

	void clear() { crop = null; g = w = care = bug = 0; fed = pinch = false; fast = 1; }
}
