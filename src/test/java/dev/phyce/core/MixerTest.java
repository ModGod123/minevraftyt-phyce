package dev.phyce.core;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

/** The hallucination engine without its pictures: what is on, how strongly, and how it moves. */
public class MixerTest {
	private final Mixer m = new Mixer();
	private void pass(double s) { for (double t = 0; t < s; t += 0.05) m.update(0.05); }
	private static int at(String id) { return Mixer.IDS.indexOf(id); }

	@Test public void clearSightShowsNothing() { pass(1); assertFalse(m.any()); }

	@Test public void whatYouTakeFadesInAndOut() {
		m.layer(Map.of("fractal", new Body.Fx(0.8, 2, "neon"))); m.update(0.05); double first = m.out(at("fractal")); assertTrue(first > 0 && first < 0.2);
		pass(5); assertEquals(0.8, m.out(at("fractal")), 0.01); assertEquals("neon", m.source(at("fractal")).palette());
		m.layer(Map.of()); pass(0.5); assertTrue(m.out(at("fractal")) > 0.1); pass(5); assertEquals(0, m.out(at("fractal")), 0);
	}

	@Test public void theStrongerOfTheThreeLayersDecides() {
		m.set("fractal", m.get("fractal").with("strength", 0.5), true); m.layer(Map.of("fractal", new Body.Fx(0.9, 1, "reef"))); pass(6);
		assertEquals(0.9, m.out(at("fractal")), 0.01); assertEquals("reef", m.source(at("fractal")).palette());
		m.layer(Map.of("fractal", new Body.Fx(0.2, 1, "reef"))); pass(6); assertEquals(0.5, m.out(at("fractal")), 0.01);
	}

	@Test public void normalVisionEndsEverythingAndForgetsNothingOfYours() {
		m.preset(1); m.layer(Map.of("melt", new Body.Fx(1, 1, null))); pass(4); assertTrue(m.any());
		m.normal(true); pass(0.5); assertFalse("gone within half a second", m.any()); pass(5); assertFalse(m.any());
		m.normal(false); pass(4); assertTrue(m.out(at("mandala")) > 0.3);
	}

	@Test public void presetsComeOneAfterAnotherAndGoRound() {
		assertEquals("Custom", m.name()); m.step(1); assertEquals("Mushroom dream", m.name()); m.step(-1); assertEquals("Custom", m.name()); m.step(-1); assertEquals("Dream state", m.name());
	}

	@Test public void doseScalesYourOwnMixOnly() {
		m.set("lattice", m.get("lattice").with("strength", 1), true); m.dose = 0.5; m.layer(Map.of("weave", new Body.Fx(0.6, 1, null))); pass(8);
		assertEquals(0.5, m.out(at("lattice")), 0.01); assertEquals(0.6, m.out(at("weave")), 0.01);
	}

	@Test public void savingAsTextAndBackGivesTheSameMix() {
		m.preset(2); m.set("pixel", m.get("pixel").with("strength", 0.33).with("style", 2), true); String text = m.text(); Mixer o = new Mixer(); assertTrue(o.read(text));
		assertEquals(text, o.text()); assertFalse("rubbish is refused", o.read("{\"fx\":")); assertEquals(text, o.text());
	}

	@Test public void valuesFromOutsideAreKeptInTheirRange() {
		assertTrue(m.read("{\"name\":\"x\",\"fx\":{\"fractal\":{\"strength\":99,\"scale\":-4,\"palette\":\"nonsense\"},\"nothing\":{}}}")); assertEquals(1.5, m.get("fractal").strength(), 0); assertEquals(0.25, m.get("fractal").scale(), 0); assertEquals("spectrum", m.get("fractal").palette());
	}

	@Test public void theLimiterSlowsThePulse() {
		// Style 2 pulses. With the limiter on it may not swing faster than about once every two seconds.
		m.set("invert", m.get("invert").with("strength", 1).with("style", 2).with("speed", 4), true); pass(5); int limited = swings(); m.calm = false; int free = swings(); assertTrue(limited + " against " + free, limited * 2 < free + 1);
	}
	private int swings() { int n = 0; double was = m.out(at("invert")), way = 0; for (int i = 0; i < 400; i++) { m.update(0.05); double now = m.out(at("invert")), d = Math.signum(now - was); if (d != 0 && way != 0 && d != way) n++; if (d != 0) way = d; was = now; } return n; }

	@Test public void aRandomMixIsNeverEmpty() { for (int i = 0; i < 20; i++) { m.randomize(new Random(i)); assertTrue(m.on().size() >= 6); } }
}
