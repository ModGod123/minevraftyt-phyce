package dev.phyce.core;

import static org.junit.Assert.*;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.junit.Test;

/** The data files against Appendix D: how many there are, that nothing is empty, and that every name they use exists. */
public class DataTest {
	private static JsonElement read(String name) throws Exception { return JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/phyce/" + name + ".json"))); }
	private static JsonArray list(String file, String key) throws Exception { return key == null ? read(file).getAsJsonArray() : read(file).getAsJsonObject().getAsJsonArray(key); }

	private static Set<String> all(JsonArray a, String key) {
		Set<String> s = new LinkedHashSet<>(); for (JsonElement e : a) assertTrue("twice: " + e, s.add(e.getAsJsonObject().get(key).getAsString())); return s;
	}

	private static void noNulls(String where, JsonElement e) {
		assertFalse(where + " is empty", e.isJsonNull());
		if (e.isJsonArray()) e.getAsJsonArray().forEach(x -> noNulls(where, x));
		if (e.isJsonObject()) e.getAsJsonObject().entrySet().forEach(x -> noNulls(where + "." + x.getKey(), x.getValue()));
	}

	@Test public void nothingWasLostInReading() throws Exception {
		for (String f : List.of("guns", "parts", "items", "substances", "strains", "yarts", "vehicles", "shops", "places", "effects", "woods", "settings")) noNulls(f, read(f));
	}

	@Test public void counts() throws Exception {
		assertEquals(21, all(list("guns", null), "id").size()); assertEquals(74, 21 + all(list("items", null), "id").size());
		assertEquals(24, all(list("substances", null), "id").size()); assertEquals(21, all(list("strains", null), "id").size());
		assertEquals(42, all(list("vehicles", "vehicles"), "id").size()); assertEquals(66, all(list("effects", "effects"), "id").size());
		assertEquals(7, list("effects", "presets").size()); assertEquals(14, list("effects", "palettes").size()); assertEquals(19, all(list("woods", "woods"), "name").size());
		JsonArray shops = list("shops", "shops"); int doors = 0; for (JsonElement s : shops) doors += s.getAsJsonObject().getAsJsonArray("doors").size();
		assertEquals(3, shops.size()); assertEquals(29, doors); assertEquals(12, read("shops").getAsJsonObject().getAsJsonObject("dealers").getAsJsonArray("names").size());
		assertEquals(16, list("places", "landmarks").size()); assertEquals(4, list("places", "gangs").size()); assertEquals(5, list("woods", "voices").size());
	}

	private static void mixes(JsonArray from, Set<String> effects, Set<String> palettes) {
		for (JsonElement e : from) for (JsonElement f : e.isJsonArray() ? e.getAsJsonArray() : e.getAsJsonObject().getAsJsonArray("fx")) {
			JsonObject o = f.getAsJsonObject(); assertTrue(o.toString(), effects.contains(o.get("id").getAsString()));
			if (o.has("palette")) assertTrue(o.toString(), palettes.contains(o.get("palette").getAsString()));
		}
	}

	@Test public void everyMixUsesEffectsAndPalettesThatExist() throws Exception {
		Set<String> effects = all(list("effects", "effects"), "id"), palettes = all(list("effects", "palettes"), "id");
		mixes(list("substances", null), effects, palettes); mixes(list("strains", null), effects, palettes); mixes(list("effects", "presets"), effects, palettes); mixes(list("woods", "voices"), effects, palettes);
	}

	@Test public void everythingForSaleExists() throws Exception {
		Set<String> names = all(list("items", null), "name"); names.addAll(all(list("guns", null), "name")); for (String s : all(list("strains", null), "name")) names.add(s + " cart");
		for (JsonElement s : list("shops", "shops")) for (JsonElement shelf : s.getAsJsonObject().getAsJsonArray("shelves")) for (String n : all(shelf.getAsJsonObject().getAsJsonArray("goods"), "name")) assertTrue(n, names.contains(n));
		for (String k : List.of("nineOf", "threeOf")) for (String n : all(read("shops").getAsJsonObject().getAsJsonObject("dealers").getAsJsonArray(k), "name")) assertTrue(n, names.contains(n));
		Set<String> ids = all(list("items", null), "id"); ids.addAll(all(list("guns", null), "id"));
		for (JsonElement g : list("places", "gangs")) for (JsonElement w : g.getAsJsonObject().getAsJsonArray("carries")) assertTrue(w.getAsString(), ids.contains(w.getAsString()));
	}
}
