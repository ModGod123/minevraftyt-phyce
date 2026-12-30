package dev.phyce.core;

import static org.junit.Assert.*;

import com.google.gson.*;
import org.junit.*;

/** The dev menu's switches and sliders: they start where Appendix D says, and never leave their range. */
public class RulesTest {
	@Before public void fresh() { Rules.reset(); }

	@Test public void everythingStartsAtTheValueInAppendixD() {
		JsonObject s = Data.read("settings").getAsJsonObject();
		for (String g : new String[] {"dev", "gunFeel", "gore"}) for (var e : s.getAsJsonObject(g).entrySet()) assertEquals(g + "." + e.getKey(), e.getValue(), Rules.get(g + "." + e.getKey()));
		for (var e : Data.read("vehicles").getAsJsonObject().getAsJsonObject("crash").entrySet()) assertEquals(e.getValue(), Rules.get("crash." + e.getKey()));
		assertEquals(0.1, Rules.num("people.fight"), 0); assertEquals(0.08, Rules.num("people.gun"), 0); assertTrue(Rules.on("police.on")); assertTrue(Rules.on("police.gangs"));
	}

	@Test public void slidersStopAtTheirEnds() {
		Rules.set("dev.speed", 99); assertEquals(8, Rules.num("dev.speed"), 0); Rules.set("dev.gravity", -5); assertEquals(-0.2, Rules.num("dev.gravity"), 0); Rules.set("crash.soft", 0); assertEquals(0.2, Rules.num("crash.soft"), 0); Rules.set("gore.blood", 9); assertEquals(3, Rules.num("gore.blood"), 0);
	}

	@Test public void cheatsEndWithTheGameButCrashGoreAndGunFeelAreKept() {
		Rules.set("dev.god", true); Rules.set("crash.soft", 2); Rules.set("gore.blood", 2); Rules.set("gunFeel.kick", 2); JsonObject kept = Rules.kept(); Rules.reset(); Rules.keep(kept);
		assertFalse(Rules.on("dev.god")); assertEquals(2, Rules.num("crash.soft"), 0); assertEquals(2, Rules.num("gore.blood"), 0); assertEquals(2, Rules.num("gunFeel.kick"), 0);
	}

	@Test public void aPresetStartsFromTheUsualValues() { Rules.preset("gore", "Brutal"); assertEquals(1.9, Rules.num("gore.blood"), 0); Rules.preset("gore", "Light"); assertEquals(0.4, Rules.num("gore.blood"), 0); assertEquals(1, Rules.num("gore.bleed"), 0); Rules.preset("crash", "Jelly"); assertEquals(0.92, Rules.num("crash.elastic"), 0); }

	@Test public void oneTapCheatsSwitchOffAgain() {
		Rules.mix("Low gravity"); assertEquals(0.22, Rules.num("dev.gravity"), 0); assertEquals(1.6, Rules.num("dev.jump"), 0); assertTrue(Rules.mixed("Low gravity")); Rules.mix("Low gravity"); assertEquals(1, Rules.num("dev.gravity"), 0); assertEquals(1, Rules.num("dev.jump"), 0);
	}

	@Test(expected = IllegalArgumentException.class) public void unknownNamesAreRefused() { Rules.set("dev.nonsense", true); }

	@Test public void heatTurnsIntoStars() { double[] at = {0, 0.9, 1, 3, 7, 14, 26, 99}; int[] stars = {0, 0, 1, 2, 3, 4, 5, 5}; for (int i = 0; i < at.length; i++) assertEquals(stars[i], Heat.stars(at[i])); }
	@Test public void hidingCoolsYouDownInTheTimeThePlanGives() {
		int[] seconds = {14, 20, 28, 38, 50};
		for (int s = 1; s <= 5; s++) { Heat h = new Heat(); h.set(s); assertEquals(s, h.stars()); double t = 0; while (h.stars() > 0 && t < 100) { h.tick(0.05, false); t += 0.05; } assertEquals(seconds[s - 1], t, 0.1); }
		Heat h = new Heat(); h.set(2); for (int i = 0; i < 2000; i++) h.tick(0.05, true); assertEquals("not while they see you", 2, h.stars());
	}
}
