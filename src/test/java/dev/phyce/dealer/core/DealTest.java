package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import com.google.gson.JsonParser;
import org.junit.Test;

public class DealTest {
	private static Deal read(String json) { return Deal.read(JsonParser.parseString(json)); }

	@Test public void anEmptySaveIsANewGame() {
		Deal d = read("{}");
		assertEquals(40, d.money); assertEquals(2, d.pots.size()); assertEquals(19, d.hour, 0);
		assertEquals(0, d.goods.get("nightjar").n());
		assertEquals(5, d.drift.get("ferris").cash); assertEquals(12, d.drift.get("nell").cash); assertEquals(6, d.drift.get("captain").cash);
		assertFalse(d.people.get("wren").known);
	}

	@Test public void rubbishIsCleaned() {
		Deal d = read("{\"money\":\"lots\",\"seeds\":-4,\"heat\":99,\"pots\":[{\"crop\":\"rose\",\"g\":1},{\"crop\":\"old\",\"g\":7}],\"people\":{\"wren\":{\"rel\":900,\"want\":{\"id\":\"gold\"}}},\"goods\":{\"hush\":{\"n\":2.9,\"q\":3}},\"crew\":7}");
		assertEquals(40, d.money); assertEquals(0, d.seeds); assertEquals(3, d.heat, 0);
		assertNull(d.pots.get(0).crop); assertEquals("old", d.pots.get(1).crop); assertEquals(1, d.pots.get(1).g, 0);
		assertEquals(100, d.people.get("wren").rel, 0); assertNull(d.people.get("wren").want);
		assertEquals(new Lot(2, 1), d.goods.get("hush"));
	}

	@Test public void aSaveSurvivesTheRoundTrip() {
		Deal d = read("{}");
		d.money = 312; d.act = 4; d.step = 2; d.flags.put("dell", 2); d.done.add(3); d.goods.put("porch", new Lot(3, 0.71));
		d.pots.get(0).crop = "nightjar"; d.pots.get(0).g = 0.4; d.pots.get(0).fast = 9; d.pots.get(0).pinch = true;
		d.people.get("bea").known = true; d.people.get("bea").want = new Deal.Want("hush", 2, 0.3, true);
		d.crew.get("bus").on = true; d.crew.get("bus").stock.put("nightjar", new Lot(5, 0.6)); d.crew.get("bus").till = 44;
		d.count("sold", 9); d.up.add("lamp");
		String saved = d.write().toString();
		assertEquals(saved, read(saved).write().toString());
		Deal e = read(saved);
		assertEquals(312, e.money); assertEquals(2, e.flag("dell")); assertTrue(e.done.contains(3)); assertTrue(e.people.get("bea").want.hold);
		assertEquals(9, e.pots.get(0).fast, 0); assertEquals(new Lot(5, 0.6), e.crew.get("bus").stock.get("nightjar")); assertTrue(e.up.contains("lamp"));
	}
}
