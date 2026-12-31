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

	@Test public void smokeInTheRoomGetsYouHighPast30Percent() {
		Body b = new Body(); b.smoke(0.28); for (int i = 0; i < 40; i++) b.air(0.5, true); assertEquals(0, b.level("joint"), 0);
		b.smoke(0.5); double full = b.haze; for (int i = 0; i < 40; i++) { b.tick(0.5); b.air(0.5, false); } assertEquals("outside you breathe something else", 0, b.level("joint"), 0); assertTrue("it clears slowly", b.haze < full && b.haze > full - 0.1);
		for (int i = 0; i < 40; i++) { b.tick(0.5); b.air(0.5, true); } assertTrue(b.level("joint") > 0.1); b.smoke(9); assertEquals(1, b.haze, 0);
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

	/** The original: a flower with a name speaks over the ordinary high. */
	@Test public void aStrainShowsItsOwnPictureOverAFaintJoint() {
		Body b = new Body(); b.take("joint", "bluedream", 1); b.tick(20);
		for (String fx : Body.STRAINS.get("bluedream").fx().keySet()) assertTrue(fx, b.mix().containsKey(fx));
		assertEquals("Blue Dream", b.name()); Body plain = new Body(); plain.take("joint", 1); plain.tick(20); assertEquals("Stoned", plain.name());
		String only = Body.ALL.get("joint").fx().keySet().stream().filter(f -> !Body.STRAINS.get("bluedream").fx().containsKey(f)).findFirst().orElseThrow();
		assertEquals(plain.mix().get(only).strength() * 0.25, b.mix().get(only).strength(), 1e-9);
	}

	@Test public void aStrainChangesWhatTheBodyCanDo() {
		Body b = new Body(); assertEquals(1, b.feel("run"), 0); b.take("joint", "lemon", 1); b.tick(20);
		assertEquals(1.3, b.feel("run"), 0.01); assertEquals(1.7, b.feel("leap"), 0.01);
	}

	@Test public void naloxoneTakesOnlyTheOpioidsAway() {
		Body b = new Body(); b.take("down", 1); b.take("lsd", 1); b.reverse(); b.tick(1);
		assertEquals(0, b.level("down"), 0); assertTrue(b.level("lsd") > 0);
	}

	@Test public void whatIsTakenSurvivesSavingAndLoading() {
		Body b = new Body(); b.take("joint", "gold", 0.5); b.tick(30); Body c = new Body(); c.load(b.save());
		assertEquals(b.mix(), c.mix()); assertEquals(b.name(), c.name());
	}
}
