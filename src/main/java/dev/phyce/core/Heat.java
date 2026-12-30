package dev.phyce.core;

/** How much the police want you. Trouble adds up; out of sight it is forgotten after a while. */
public final class Heat {
	private static final double[] AT = {1, 3, 7, 14, 26}, HIDE = {14, 20, 28, 38, 50};
	private double total, hidden;

	public static int stars(double total) { int s = 0; while (s < 5 && total >= AT[s]) s++; return s; }
	public int stars() { return stars(total); }
	public double total() { return total; }
	public void add(double trouble) { total = Math.min(40, total + trouble); hidden = 0; }
	public void set(int stars) { total = stars <= 0 ? 0 : AT[Math.min(5, stars) - 1]; hidden = 0; }
	/** They have lost you, and are looking. */
	public boolean searching() { return stars() > 0 && hidden > 1; }
	public void tick(double dt, boolean seen) {
		int s = stars(); if (s == 0) { total = Math.max(0, total - dt * 0.02); return; }
		hidden = seen ? 0 : hidden + dt; if (hidden >= HIDE[s - 1]) total = hidden = 0;
	}
}
