package dev.phyce.core;

import static org.junit.Assert.*;

import com.google.gson.JsonParser;
import org.junit.Test;

public class TaleTest {
	@Test public void rubbishIsCleaned() {
		Tale t = Tale.read(JsonParser.parseString("{\"act\":-3,\"step\":\"x\",\"money\":1e99,\"items\":{\"lsd\":-2,\"joint\":3,\"\":4,\"gold\":1e9},\"done\":[1,\"a\",-5],\"took\":7}"));
		assertEquals(0, t.act); assertEquals(0, t.step); assertEquals(10_000_000, t.money); assertEquals(3, (int) t.items.get("joint")); assertFalse(t.items.containsKey("lsd")); assertFalse(t.items.containsKey(""));
		assertEquals(9999, (int) t.items.get("gold")); assertEquals(1, t.done.size()); assertTrue(t.took.isEmpty());
		assertEquals(0, Tale.read(null).money);
	}

	@Test public void aSaveSurvivesTheRoundTrip() {
		Tale t = Tale.read(null); t.act = 2; t.step = 1; t.money = 45; t.items.put("joint", 3); t.flags.put("shop", 1); t.done.add(0); t.took.add("lsd");
		assertEquals(t.write().toString(), Tale.read(t.write()).write().toString()); assertTrue(Tale.read(t.write()).took.contains("lsd"));
	}
}
