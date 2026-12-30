package dev.phyce.dealer.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Some pieces of one thing, and their average quality from 0 to 1. */
public record Lot(int n, double q) {
	public static final Lot NONE = new Lot(0, 0);

	/** Puts new goods in with the old: the lot takes on the average quality. */
	public Lot mix(int more, double quality) {
		if (more <= 0) return this;
		double avg = (q * n + quality * more) / (n + more);
		return new Lot(n + more, new BigDecimal(avg).setScale(3, RoundingMode.HALF_UP).doubleValue());
	}

	public Lot less(int gone) { return new Lot(Math.max(0, n - gone), q); }
}
