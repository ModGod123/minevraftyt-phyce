package dev.phyce.core;

import com.google.gson.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Every switch and slider of the dev menu, by name: "dev.god", "gore.blood". It is one set for the game that runs on this computer; the menu writes it and the world reads it.
 * On somebody else's server it always holds the usual values.
 */
public final class Rules {
	private Rules() {}

	private static final Map<String, JsonElement> USUAL = new LinkedHashMap<>(), NOW = new ConcurrentHashMap<>();
	private static final Map<String, double[]> RANGES = new HashMap<>();
	/** gore and crash presets: group, name, what they change. */
	private static final Map<String, Map<String, JsonObject>> PRESETS = new HashMap<>();
	private static final Map<String, Map<String, Double>> MIXES = new LinkedHashMap<>();
	/** Groups that are kept when the game closes. */
	private static final Set<String> KEPT = Set.of("gore", "crash", "gunFeel", "substance");
	static {
		JsonObject s = Data.read("settings").getAsJsonObject(), v = Data.read("vehicles").getAsJsonObject();
		for (String g : new String[] {"dev", "gunFeel", "gore"}) group(g, s.getAsJsonObject(g)); group("crash", v.getAsJsonObject("crash")); group("boom", v.getAsJsonObject("explosions"));
		range("gunFeel", s.getAsJsonObject("gunFeelRanges")); range("gore", s.getAsJsonObject("goreRanges")); range("crash", v.getAsJsonObject("crashRanges"));
		add("people.fight", 0.1, 0, 1); add("people.gun", 0.08, 0, 1); add("people.react", 1, 0, 2); USUAL.put("people.stay", new JsonPrimitive(false)); USUAL.put("police.on", new JsonPrimitive(true)); USUAL.put("police.gangs", new JsonPrimitive(true));
		add("boom.size", 1, 0.4, 3); add("boom.debris", 1, 0, 3); add("boom.smoke", 1, 0, 2); add("boom.shake", 1, 0, 2); add("world.weather", 0, 0, 5); add("world.fov", 0, 0, 120);
		for (var r : Map.of("speed", new double[] {0.25, 8}, "jump", new double[] {0.5, 8}, "gravity", new double[] {-0.2, 3}, "time", new double[] {0.05, 3}, "heads", new double[] {0.5, 4}).entrySet()) RANGES.put("dev." + r.getKey(), r.getValue());
		for (JsonElement e : Data.read("substances").getAsJsonArray()) { String id = e.getAsJsonObject().get("id").getAsString(); add("substance." + id + ".strength", 1, 0, 2); add("substance." + id + ".length", 1, 0.1, 4); }
		Map<String, JsonObject> gore = new LinkedHashMap<>(), crash = new LinkedHashMap<>(); s.getAsJsonObject("gorePresets").entrySet().forEach(e -> gore.put(e.getKey(), e.getValue().getAsJsonObject())); v.getAsJsonArray("crashes").forEach(e -> crash.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject().getAsJsonObject("changes")));
		PRESETS.put("gore", gore); PRESETS.put("crash", crash);
		Map<String, JsonObject> feel = new LinkedHashMap<>(); feel.put("Realistic", new JsonObject()); feel.put("Arcade", JsonParser.parseString("{recoil:0.35,kick:0.6,spread:0.6,sway:0.2}").getAsJsonObject()); feel.put("Brutal", JsonParser.parseString("{recoil:1.9,kick:1.5,spread:1.4,sway:1.8,settle:0.6}").getAsJsonObject()); PRESETS.put("gunFeel", feel);
		MIXES.put("Bullet time", Map.of("time", 0.3)); MIXES.put("Low gravity", Map.of("gravity", 0.22, "jump", 1.6)); MIXES.put("Super speed", Map.of("speed", 3.0, "jump", 2.5)); MIXES.put("Big heads", Map.of("heads", 2.6)); MIXES.put("Kung fu", Map.of("superPunch", 1.0, "jump", 2.4, "time", 0.75));
	}
	private static void group(String g, JsonObject o) { for (var e : o.entrySet()) USUAL.put(g + "." + e.getKey(), e.getValue()); }
	private static void range(String g, JsonObject o) { for (var e : o.entrySet()) RANGES.put(g + "." + e.getKey(), new double[] {e.getValue().getAsJsonArray().get(0).getAsDouble(), e.getValue().getAsJsonArray().get(1).getAsDouble()}); }
	private static void add(String key, double usual, double low, double high) { USUAL.put(key, usual == Math.rint(usual) ? new JsonPrimitive((int) usual) : new JsonPrimitive(usual)); RANGES.put(key, new double[] {low, high}); }

	public static Set<String> names() { return USUAL.keySet(); }
	public static double[] range(String key) { return RANGES.get(key); }
	public static JsonElement get(String key) { JsonElement e = NOW.get(key); if (e == null) e = USUAL.get(key); if (e == null) throw new IllegalArgumentException(key); return e; }
	public static boolean on(String key) { return get(key).getAsBoolean(); }
	public static double num(String key) { return get(key).getAsDouble(); }

	public static void set(String key, boolean v) { get(key); NOW.put(key, new JsonPrimitive(v)); }
	public static void set(String key, double v) { get(key); double[] r = RANGES.get(key); NOW.put(key, new JsonPrimitive(r == null ? v : Goods.clamp(v, r[0], r[1]))); }
	public static void set(String key, String v) { get(key); NOW.put(key, new JsonPrimitive(v)); }
	private static void put(String key, JsonElement v) { if (!USUAL.containsKey(key) || !v.isJsonPrimitive()) return; JsonPrimitive p = v.getAsJsonPrimitive(); if (p.isBoolean() != USUAL.get(key).getAsJsonPrimitive().isBoolean()) return; if (p.isNumber()) set(key, p.getAsDouble()); else NOW.put(key, p); }

	public static void reset() { NOW.clear(); }
	/** Every value of one group goes back to usual. */
	public static void reset(String group) { NOW.keySet().removeIf(k -> k.startsWith(group + ".")); }

	public static Set<String> presets(String group) { return PRESETS.get(group).keySet(); }
	public static void preset(String group, String name) { reset(group); for (var e : PRESETS.get(group).get(name).entrySet()) put(group + "." + e.getKey(), e.getValue()); }

	public static Set<String> mixes() { return MIXES.keySet(); }
	public static boolean mixed(String name) { return MIXES.get(name).entrySet().stream().allMatch(e -> { JsonPrimitive p = get("dev." + e.getKey()).getAsJsonPrimitive(); return p.isBoolean() ? p.getAsBoolean() : p.getAsDouble() == e.getValue(); }); }
	/** One tap on, one tap off. */
	public static void mix(String name) { boolean off = mixed(name); MIXES.get(name).forEach((k, v) -> { if (off) NOW.remove("dev." + k); else if (USUAL.get("dev." + k).getAsJsonPrimitive().isBoolean()) set("dev." + k, true); else set("dev." + k, (double) v); }); }

	public static JsonObject kept() { JsonObject o = new JsonObject(); NOW.forEach((k, v) -> { if (KEPT.contains(k.substring(0, k.indexOf('.')))) o.add(k, v); }); return o; }
	public static void keep(JsonObject o) { for (var e : o.entrySet()) if (e.getKey().contains(".") && KEPT.contains(e.getKey().substring(0, e.getKey().indexOf('.')))) put(e.getKey(), e.getValue()); }
}
