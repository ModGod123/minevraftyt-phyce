package dev.phyce.core;

import static org.junit.Assert.*;

import org.junit.Test;

public class BodyTest {
	private final Body b = new Body();
	private void pass(double s) { for (double t = 0; t < s - 1e-9; t += 0.05) b.tick(0.05); }

	@Test public void lsdRisesLastsAndFades() {
		b.take("lsd", 1); assertEquals(0, b.level("lsd"), 0.01);
		pass(18); assertEquals(0.5, b.level("lsd"), 0.02);
		pass(100); assertEquals(1, b.level("lsd"), 0);
		pass(148 + 55); assertEquals(0.5, b.level("lsd"), 0.02);
		pass(60); assertEquals(0, b.level("lsd"), 0); assertTrue(b.mix().isEmpty());
	}

	@Test public void aPinHoldsItAtFullStrength() {
		b.pin = "lsd"; assertEquals(1, b.level("lsd"), 0); pass(1000); assertEquals(1, b.level("lsd"), 0);
		assertEquals(1, b.mix().get("breathetex").strength(), 1e-9); assertEquals("spectrum", b.mix().get("mandala").palette()); assertEquals(0.4, b.mix().get("huecycle").speed(), 1e-9);
		b.pin = null; assertEquals(0, b.level("lsd"), 0);
	}

	@Test public void smokingAddsUpToOneAndNoFurther() {
		for (int i = 0; i < 3; i++) b.take("joint", 0.2);
		pass(20); assertEquals(0.6, b.level("joint"), 1e-9);
		for (int i = 0; i < 9; i++) b.take("joint", 0.2);
		pass(20); assertEquals(1, b.level("joint"), 1e-9);
	}

	@Test public void theStrongerOfTwoWinsInTheMix() {
		b.pin = "lsd"; b.take("joint", 1); pass(20);
		assertEquals(0.45, b.mix().get("trails").strength(), 1e-9); assertEquals(0.65, b.mix().get("halo").strength(), 1e-9);
	}

	@Test public void clearingEndsEverything() { b.take("lsd", 1); pass(40); b.pin = "dmt"; b.clear(); assertTrue(b.mix().isEmpty()); }

	@Test public void unknownThingsDoNothing() { b.take("water", 1); assertTrue(b.mix().isEmpty()); }
}
