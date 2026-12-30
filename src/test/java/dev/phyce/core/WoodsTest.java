package dev.phyce.core;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

/** The endless forest: section 16's formulas, and that the same place always grows the same trees. */
public class WoodsTest {
	@Test public void theLandFollowsTheFormulas() {
		assertEquals(1.7 * Math.sin(0.031 * 12 + 1.7) * Math.cos(0.027 * -40) + 0.55 * Math.sin(0.083 * 12 + 0.061 * -40) + 0.18 * Math.sin(0.31 * 12) * Math.sin(0.27 * -40), Woods.hill(12, -40), 1e-12);
		assertEquals(15 * Math.sin(0.021 * -100) + 8 * Math.sin(0.047 * -100 + 1.3), Woods.path(-100), 1e-12);
	}

	@Test public void theSamePlaceAlwaysGrowsTheSameTrees() {
		assertEquals(Woods.cell(3, -7, 4), Woods.cell(3, -7, 4)); assertNotEquals(Woods.cell(3, -7, 4), Woods.cell(4, -7, 4));
	}

	@Test public void nothingGrowsOnThePath() {
		for (int first = 0; first < 19; first++) for (int z = -30; z < 5; z++) for (int x = -3; x <= 3; x++) for (Woods.Plant p : Woods.cell(x, z, first)) assertTrue(p.toString(), Math.abs(p.x() - Woods.path(p.z())) >= (Woods.at(p.z(), first).ribs() ? 2.7 : 2.7));
	}

	@Test public void aLongWalkGoesThroughAllNineteenBeforeOneRepeats() {
		for (int first = 0; first < 19; first++) { List<String> seen = new ArrayList<>(); for (int i = 0; i < 19; i++) seen.add(Woods.at(-i * 230, first).name()); assertEquals(seen.toString(), 19, new HashSet<>(seen).size()); assertEquals(Woods.ALL.get(first).name(), seen.getFirst()); assertEquals(seen.getFirst(), Woods.at(-19 * 230, first).name()); }
	}

	@Test public void onlyWhatTheWoodListsGrowsThereAndEnoughOfIt() {
		for (int first = 0; first < 19; first++) {
			int n = 0; Woods.Wood w = Woods.ALL.get(first);
			for (int x = -5; x <= 5; x++) for (int z = -3; z <= -2; z++) for (Woods.Plant p : Woods.cell(x, z, first)) { n++; assertTrue(w.name() + " " + p, w.plants().containsKey(p.kind())); assertTrue(p.size() > 0.4 && p.size() < 3.3); }
			assertTrue(w.name() + " has only " + n, n > 22 * w.dense() * 0.75);
		}
	}

	@Test public void ribsArchOverThePathEverySevenBlocks() {
		int ribs = 5; List<Woods.Plant> a = Woods.ribs(-60, 60, ribs); assertTrue(a.size() > 10); for (Woods.Plant p : a) { assertEquals(0, p.z() % 7, 0); assertEquals(Woods.path(p.z()), p.x(), 0); }
		assertTrue(Woods.ribs(-60, 60, 0).isEmpty());
	}

	@Test public void fiveVoicesNeverShareAnEffectAndNeverStop() {
		Voices v = new Voices(new Random(4)); Set<String> heard = new HashSet<>();
		for (double t = 0; t < 1200; t += 0.05) { v.tick(0.05); var now = v.playing(); assertEquals(5, new HashSet<>(now).size()); heard.addAll(now); for (var e : v.mix().entrySet()) { assertTrue(e.getValue().strength() <= Voices.top(e.getKey()) + 1e-9); assertNotEquals("own", e.getValue().palette()); } if (t > 12) assertTrue("at " + t, v.mix().size() >= 2); }
		assertTrue("only " + heard.size(), heard.size() > 30);
	}

	@Test public void somethingHappensEvery13To26SecondsAndNeverTwiceRunning() {
		Random r = new Random(1); String was = ""; Set<String> all = new HashSet<>();
		for (int i = 0; i < 200; i++) { String e = Woods.event(was, r); assertNotEquals(was, e); all.add(e); was = e; double wait = Woods.pause(r); assertTrue(wait >= 13 && wait <= 26); }
		assertEquals(9, all.size());
	}
}
