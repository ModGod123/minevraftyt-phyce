package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import org.junit.Test;

/** Appendix C of docs/DEALER.md: values worked out with the original code. */
public class GoodsTest {
	private static void near(double want, double got) { assertEquals(want, got, 0.00005); }

	@Test public void worthMatchesTheOriginal() {
		near(23.1440, Goods.worth("nightjar", 0.6, 0, false));
		near(34.0032, Goods.worth("nightjar", 0.8, 40, true));
		near(74.8091, Goods.worth("hush", 1, 100, true));
		near(17.6212, Goods.worth("porch", 0.5, 15, false));
	}

	private static void verdict(double price, boolean ok, String say, int rel) {
		Goods.Verdict v = Goods.verdict(price, 20, 0.5);
		assertEquals(ok, v.ok()); assertEquals(say, v.say()); assertEquals(rel, v.rel());
	}

	@Test public void verdictMatchesTheOriginal() {
		verdict(16, true, "A gift", 5);
		verdict(20, true, "Fair", 3);
		verdict(23, true, "Steep", -1);
		verdict(24, false, "Too much", -3);
		verdict(33, false, "An insult", -8);
	}

	@Test public void smellHasFiveBands() {
		assertEquals("A gift", Goods.smell(16, 20));
		assertEquals("Fair", Goods.smell(20.8, 20));
		assertEquals("Steep. They might walk", Goods.smell(25, 20));
		assertEquals("Too much", Goods.smell(32, 20));
		assertEquals("An insult", Goods.smell(33, 20));
	}

	@Test public void pittanceNeverExceedsWhatTheyHave() {
		assertEquals(10, Goods.pittance("nightjar", 0.8, 26));
		assertEquals(17, Goods.pittance("hush", 0.8, 26));
		assertEquals(6, Goods.pittance("hush", 0.8, 6));
	}

	@Test public void mixingAveragesQuality() {
		assertEquals(new Lot(6, 0.6), new Lot(4, 0.5).mix(2, 0.8));
		assertEquals(new Lot(4, 0.5), new Lot(4, 0.5).mix(0, 1));
	}

	@Test public void ranks() {
		assertEquals("Nobody", Goods.rank(11.9));
		assertEquals("Somebody’s grandchild", Goods.rank(12));
		assertEquals("Weather", Goods.rank(500));
	}

	private static void plant(String kind, int fast, boolean care, boolean all, boolean lamp, int secs, int tolerance, int leaves, double quality) {
		Pot p = new Pot(); p.crop = kind; p.g = 0.001; p.w = 0.12; p.fast = fast;
		if (all) { p.fed = true; p.pinch = true; }
		double t = 0;
		while (p.g < 1 && t < 5000) { if (care && p.w < 0.72) p.w = 1; p.grow(0.05, lamp, false); t += 0.05; }
		assertEquals(secs, t, tolerance);
		Lot cut = p.cut(all);
		assertEquals(leaves, cut.n()); assertEquals(quality, cut.q(), 0.001);
	}

	@Test public void plantWithNothingExtra() { plant("nightjar", 1, true, false, false, 150, 1, 6, 0.7995); }
	@Test public void plantWithLamps() { plant("nightjar", 1, true, false, true, 100, 1, 6, 0.7995); }
	@Test public void plantWithEverything() { plant("nightjar", 1, true, true, true, 77, 1, 10, 0.8795); }
	@Test public void oldLady() { plant("old", 1, true, false, false, 150, 1, 9, 0.9998); }
	@Test public void firstSeed() { plant("nightjar", 9, true, false, false, 17, 1, 6, 0.7995); }
	@Test public void neverWatered() { plant("nightjar", 1, false, false, false, 1232, 1, 4, 0.3027); }
}
