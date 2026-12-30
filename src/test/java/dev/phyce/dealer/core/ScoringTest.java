package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import org.junit.Test;

public class ScoringTest {
	@Test public void bandFallsToNothingOverSoft() {
		assertEquals(1, Scoring.band(1, 0.94, 1.06, 0.3), 1e-9);
		assertEquals(0.5, Scoring.band(0.79, 0.94, 1.06, 0.3), 1e-9);
		assertEquals(0.5, Scoring.band(1.21, 0.94, 1.06, 0.3), 1e-9);
		assertEquals(0, Scoring.band(3, 0.94, 1.06, 0.3), 1e-9);
	}

	@Test public void aPerfectRunScoresOneAtEveryTable() {
		assertEquals(1, Scoring.TRIM.score(1, 1, 1, 1), 1e-9);
		assertEquals(1, Scoring.ROLL.score(1, 1, 1, 1, 1, 1, 1, 1, 1), 1e-9);
		assertEquals(1, Scoring.PRESS.score(1, 1, 1, 1), 1e-9);
	}

	@Test public void weightsCount() { assertEquals(1.4 / 4.6, Scoring.TRIM.score(0, 1, 0, 0), 1e-9); }

	@Test public void qualityMixesMaterialAndHands() {
		assertEquals(0.6 * 0.8 + 0.4 * 0.5, Scoring.TRIM.quality(0.8, 0.5), 1e-9);
		assertEquals(0.65, Scoring.ROLL.quality(0.8, 0.5), 1e-9);
		assertEquals(0.45 * 0.8 + 0.55 * 0.5, Scoring.PRESS.quality(0.8, 0.5), 1e-9);
	}

	@Test public void results() {
		assertEquals("Odile would nod", Scoring.TRIM.result(0.91));
		assertEquals("They’ll do", Scoring.TRIM.result(0.7));
		assertEquals("They look nervous", Scoring.ROLL.result(0));
		assertEquals("Good and round", Scoring.PRESS.result(0.71));
	}

	@Test public void penalties() {
		assertEquals(1 - 0.26, Scoring.strip(2), 1e-9);
		assertEquals(10 / 15.0 - 0.08, Scoring.clip(10, 1), 1e-9);
		assertEquals(0, Scoring.clip(0, 3), 1e-9);
		assertEquals(1, Scoring.color(3), 1e-9);
		assertEquals(0.7, Scoring.color(4), 1e-9);
	}
}
