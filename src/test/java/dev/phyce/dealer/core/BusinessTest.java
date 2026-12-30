package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import com.google.gson.JsonObject;
import java.util.Random;
import org.junit.Test;

public class BusinessTest {
	private final Deal d = Deal.read(new JsonObject());
	private final Business b = new Business(d, new Random(4));

	private Deal.Person knows(String id, String product, int n) {
		Deal.Person p = d.people.get(id); p.known = true; b.order(id, product, n, true); d.goods.put(product, new Lot(10, 0.8)); return p;
	}

	@Test public void aFairSale() {
		Deal.Person p = knows("wren", "nightjar", 2); d.hour = 12;
		int each = (int) Math.floor(b.fair("wren"));
		assertEquals(Business.Deed.SOLD, b.offer("wren", each).deed());
		assertEquals(40 + 2 * each, d.money); assertEquals(8, d.goods.get("nightjar").n());
		assertEquals(2 * (0.5 + 0.8 * 0.6), d.rep, 1e-9);
		assertEquals(3 + 5, p.rel, 0); // Fair, and round((0.8 - 0.4) * 12)
		assertEquals(0.1, d.heat, 1e-9); assertEquals(2, d.count("sold"));
		assertNull(p.want); assertTrue(p.wait >= 55 && p.wait <= 135);
	}

	@Test public void heatIsHalvedAtNightAndLessWithDell() {
		knows("wren", "nightjar", 2); d.hour = 22; d.flags.put("dell", 1);
		b.offer("wren", 5);
		assertEquals(2 * 0.05 * 0.5 * 0.6, d.heat, 1e-9);
	}

	@Test public void theThirdRefusalSendsThemOff() {
		Deal.Person p = knows("pell", "nightjar", 1); p.rel = 50;
		assertEquals(Business.Deed.REFUSED, b.offer("pell", 500).deed());
		assertEquals(Business.Deed.REFUSED, b.offer("pell", 500).deed());
		assertEquals(Business.Deed.LEFT, b.offer("pell", 500).deed());
		assertEquals(26, p.rel, 0); assertEquals(150, p.wait, 0); assertEquals(40, d.money);
		assertTrue("a story order is still there when they come back", p.want != null && p.want.no == 0);
	}

	@Test public void youCannotSellWhatYouDoNotHaveOrToSomeoneWhoIsAway() {
		Deal.Person p = knows("wren", "nightjar", 2); d.goods.put("nightjar", new Lot(1, 1));
		assertEquals(Business.Deed.NO, b.offer("wren", 5).deed());
		d.goods.put("nightjar", new Lot(5, 1)); p.wait = 10;
		assertEquals(Business.Deed.NO, b.offer("wren", 5).deed());
		p.wait = 0;
		assertEquals(Business.Deed.NO, b.offer("wren", -5).deed());
	}

	@Test public void ordinaryOrdersLapseAndStoryOrdersDoNot() {
		knows("wren", "nightjar", 1); d.people.get("pell").known = true; b.order("pell", "nightjar", 1, false);
		b.quiet = true; for (int i = 0; i < 271; i++) b.tick(1);
		assertNotNull(d.people.get("wren").want); assertNull(d.people.get("pell").want);
	}

	@Test public void knownPeopleComeBackForMoreUnlessItIsQuiet() {
		d.people.get("wren").known = true; b.quiet = true; b.tick(1); assertNull(d.people.get("wren").want);
		b.quiet = false; b.tick(1);
		assertEquals("nightjar", d.people.get("wren").want.id); assertNull(d.people.get("pell").want);
	}

	@Test public void aTasteMakesAStrangerABuyer() {
		d.goods.put("nightjar", new Lot(1, 0.5));
		assertTrue(b.taste("ozzie", "nightjar"));
		assertEquals(21, d.people.get("ozzie").rel, 0); assertEquals(2, d.rep, 0); assertEquals(0, d.goods.get("nightjar").n());
		assertFalse(b.taste("bea", "nightjar"));
	}

	@Test public void theStreet() {
		d.goods.put("nightjar", new Lot(9, 0.8)); d.drift.get("nell").cash = 12;
		assertEquals(10, b.street("nell", "nightjar", false).money()); assertEquals(2, d.drift.get("nell").cash); assertEquals(3, d.drift.get("nell").rel, 0);
		assertNull(b.street("nell", "nightjar", true).named()); assertNull(b.street("nell", "nightjar", true).named());
		String named = b.street("nell", "nightjar", true).named();
		assertTrue(d.people.get(named).known); assertEquals(39, d.drift.get("nell").rel, 0); assertEquals(4, d.count("street"));
		d.drift.get("nell").cash = 0; assertNull(b.street("nell", "nightjar", false));
	}

	@Test public void sellersSellFromTheBiggestPile() {
		d.crew.get("bus").on = true; d.goods.put("nightjar", new Lot(5, 0.6)); d.goods.put("hush", new Lot(1, 0.6));
		assertEquals(5, b.give("bus", "nightjar", 5)); assertEquals(1, b.give("bus", "hush", 5));
		b.quiet = true; for (int i = 0; i < 27; i++) b.tick(1);
		assertEquals(4, d.crew.get("bus").stock.get("nightjar").n()); assertEquals(19, d.crew.get("bus").till); // round(23.144 * 0.8)
		assertEquals(19, b.collect("bus")); assertEquals(59, d.money); assertEquals(19, d.count("taken")); assertEquals(0, d.crew.get("bus").till);
	}

	@Test public void sleeping() {
		Pot p = d.pots.get(0); p.crop = "nightjar"; p.w = 1; d.people.get("wren").wait = 100; d.heat = 0.9; d.hour = 23;
		b.sleep();
		assertEquals(8, d.hour, 0); assertTrue(p.g > 0.4 && p.g <= 0.51); assertEquals(10, d.people.get("wren").wait, 0); assertEquals(0, d.heat, 0);
		b.sleep(); assertEquals(20, d.hour, 0);
	}

	@Test public void nobodyIsEverStuck() {
		d.money = 14; b.tick(1); assertEquals(2, d.seeds);
		d.seeds = 0; d.crew.get("bus").till = 3; b.tick(1); assertEquals(0, d.seeds);
	}

	@Test public void aPotOffersTheOneThingItNeeds() {
		Pot p = d.pots.get(0);
		assertEquals(Business.Need.NO_SEEDS, b.need(0)); d.seeds = 1; assertEquals(Business.Need.PLANT, b.need(0));
		assertTrue(b.tend(0)); assertEquals(0, d.seeds); assertEquals(Business.Need.WATER, b.need(0));
		p.bug = 0.3; assertEquals(Business.Need.BRUSH, b.need(0)); b.tend(0); assertEquals(0, p.bug, 0);
		b.tend(0); assertEquals(1, p.w, 0); assertEquals(Business.Need.NOTHING, b.need(0));
		d.feed = 1; assertEquals(Business.Need.FEED, b.need(0)); b.tend(0); assertTrue(p.fed); assertEquals(0, d.feed);
		p.g = 0.5; assertEquals(Business.Need.PINCH, b.need(0)); b.tend(0); assertTrue(p.pinch);
		p.g = 1; assertEquals(Business.Need.CUT, b.need(0)); b.tend(0); assertNull(p.crop); assertTrue(d.raw.n() >= 6); assertFalse(b.tend(9));
	}

	@Test public void theFirstSeedIsQuickAndTheCuttingIsTheOldLady() {
		d.seeds = 2; d.flags.put("quick", 1); b.tend(0); assertEquals(9, d.pots.get(0).fast, 0); b.tend(1); assertEquals(1, d.pots.get(1).fast, 0);
		d.pots.get(1).crop = null; d.flags.put("cuttings", 1); b.tend(1); assertEquals("old", d.pots.get(1).crop); assertEquals(0, d.flag("cuttings"));
	}

	@Test public void mothsOnlyComeOnceNadiaDoes() {
		Pot p = d.pots.get(0); p.crop = "nightjar"; p.g = 0.2; p.w = 0; b.quiet = false;
		for (int i = 0; i < 300; i++) b.tick(1);
		assertEquals(0, p.bug, 0);
		d.flags.put("supply", 1); for (int i = 0; i < 300; i++) b.tick(1);
		assertTrue(p.bug >= 0.3);
	}

	@Test public void nadia() {
		d.money = 400;
		assertTrue(b.buy("seeds")); assertEquals(3, d.seeds); assertEquals(385, d.money);
		assertTrue(b.buy("lamp")); assertFalse("only one", b.buy("lamp")); assertEquals(205, d.money);
		assertTrue(b.buy("pot")); assertEquals(3, d.pots.size());
		d.money = 10; assertFalse(b.buy("sugar")); assertEquals(10, d.money); assertFalse(b.buy("moon"));
	}

	@Test public void making() {
		d.raw = new Lot(6, 0.8); b.trimmed(1); assertEquals(new Lot(6, 0.88), d.goods.get("nightjar")); assertEquals(0, d.raw.n());
		assertTrue(b.rolled(1)); assertEquals(new Lot(3, 0.94), d.goods.get("nightroll")); assertEquals(3, d.count("rolled"));
		assertFalse("no sugar", b.pressed(1)); d.sugar = 1; assertTrue(b.pressed(0)); assertEquals(8, d.goods.get("hush").n()); assertEquals(3, d.goods.get("nightjar").n());
	}

	@Test public void beingKnockedOut() {
		d.money = 100; d.goods.put("nightjar", new Lot(10, 0.5)); d.seeds = 4; b.knockedOut();
		assertEquals(88, d.money); assertEquals(7, d.goods.get("nightjar").n()); assertEquals(4, d.seeds);
	}
}
