package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** The endless forest as sums: the lie of the land, the path, and what grows where. The path starts at z = 0 and runs towards -z. */
public final class Woods {
	private Woods() {}

	/** plants is what grows, with its odds; dense is how many stand in a cell; the colors are 0xrrggbb; sky says how far the tint goes. */
	public record Wood(String name, Map<String, Integer> plants, boolean ribs, int dense, double hour, int tint, double sky, double fog, int ground, int glow, String line) {}
	/** r is how thick it is to bump into; 0 for what you can walk under. */
	public record Plant(String kind, double x, double z, double size, double turn, double r) {}

	public static final int CELL = 22, LONG = 230;
	public static final List<Wood> ALL = new ArrayList<>();
	public static final List<String> LINES = new ArrayList<>(), EVENTS = List.of("stag", "whale", "jelly", "walkers", "giant", "eyes", "dance", "twin", "peek");
	/** Smallest size, what luck adds, how thick: from the original. */
	private static final Map<String, double[]> SIZE = new HashMap<>();
	static {
		JsonObject all = Data.read("woods").getAsJsonObject(); all.getAsJsonArray("lines").forEach(l -> LINES.add(l.getAsString()));
		for (JsonElement e : all.getAsJsonArray("woods")) {
			JsonObject w = e.getAsJsonObject(); Map<String, Integer> plants = new LinkedHashMap<>(); for (var p : w.getAsJsonObject("plants").entrySet()) plants.put(p.getKey().toLowerCase(Locale.ROOT), p.getValue().getAsInt());
			ALL.add(new Wood(s(w, "name"), plants, w.get("ribs").getAsBoolean(), w.get("dense").getAsInt(), w.get("hour").getAsDouble(), color(s(w, "tint")), w.get("sky").getAsDouble(), w.get("fog").getAsDouble(), color(s(w, "ground")), color(s(w, "glow")), s(w, "line")));
		}
		Object[][] rows = {{"oak", 1.1, 1.5, .34}, {"birch", .9, .9, .2}, {"pine", 1., 1.3, .3}, {"crystal", .6, 1.6, .6}, {"curl", .7, 1.2, .22}, {"lamp", 1., 0., .1}, {"door", .95, .4, .6}, {"eye", .6, .9, .25}, {"moon", .8, 1.1, .2}, {"coral", .6, 1.3, .32}, {"book", .8, .9, .7},
			{"paper", .7, 1.4, .16}, {"clock", .7, .9, .3}, {"candle", .5, 1.3, .55}, {"hive", .7, .8, .32}, {"brolly", .7, 1., .12}, {"organ", .8, 1.4, 1.15}, {"lolly", .6, 1.1, .12}, {"cane", .6, 1.1, .2}, {"hand", .5, 1.9, .38}, {"shrooma", .5, 2.6, .38}, {"shroomb", .5, 2.6, .38}, {"shroomc", .5, 2.6, .38}};
		for (Object[] r : rows) SIZE.put((String) r[0], new double[] {(double) r[1], (double) r[2], (double) r[3]});
	}
	private static String s(JsonObject o, String key) { return o.get(key).getAsString(); }
	private static int color(String hex) { return Integer.parseInt(hex.substring(1), 16); }

	static double hash(int x, int z, int k) {
		int h = x * 374761393 + z * 668265263 + k * (2147483647 ^ 0x5bd1e995); h = (h ^ h >>> 13) * 1274126177; h ^= h >>> 16;
		return (h & 0xffffffffL) / 4294967296.0;
	}

	public static double hill(double x, double z) { return 1.7 * Math.sin(x * 0.031 + 1.7) * Math.cos(z * 0.027) + 0.55 * Math.sin(x * 0.083 + z * 0.061) + 0.18 * Math.sin(x * 0.31) * Math.sin(z * 0.27); }
	public static double path(double z) { return 15 * Math.sin(z * 0.021) + 8 * Math.sin(z * 0.047 + 1.3); }
	/** Minecraft's yaw for walking along the path towards -z, in degrees. */
	public static double heading(double z) { return 180 + Math.toDegrees(Math.atan2(path(z - 5) - path(z), 5)); }

	/** How many woods have come by. */
	public static int index(double z) { return (int) Math.floor(Math.abs(z) / LONG + 0.12); }
	/** Every third one of the list, so that all nineteen come by before one repeats. */
	public static Wood at(double z, int first) { return ALL.get(Math.floorMod(first + index(z) * 3, ALL.size())); }

	/** What stands in one square of 22 by 22. */
	public static List<Plant> cell(int cx, int cz, int first) {
		Wood w = at((cz + 0.5) * CELL + (hash(cx, cz, 7) - 0.5) * 50, first); int sum = w.plants.values().stream().mapToInt(n -> n).sum(); List<Plant> out = new ArrayList<>();
		for (int k = 0; k < w.dense; k++) {
			double x = (cx + hash(cx, cz, k * 5 + 1)) * CELL, z = (cz + hash(cx, cz, k * 5 + 2)) * CELL, off = Math.abs(x - path(z)), q = hash(cx, cz, k * 5 + 3) * sum, h = hash(cx, cz, k * 5 + 4);
			if (off < (w.ribs ? 4.6 : 2.7)) continue;
			String kind = null; for (var e : w.plants.entrySet()) { kind = e.getKey(); if ((q -= e.getValue()) < 0) break; }
			double[] r = SIZE.get(kind); double size = r[0] + (r[1] > 1.7 ? h * h : h) * r[1];
			if (kind.startsWith("shroom") && size > 1.4 && off < 5) continue;
			// Doors and eyes look at the path.
			out.add(new Plant(kind, x, z, size, kind.equals("door") || kind.equals("eye") ? Math.atan2(path(z) - x, 0.5) : h * 40, r[2] * size));
		}
		return out;
	}

	public static List<Plant> ribs(double from, double to, int first) {
		List<Plant> out = new ArrayList<>(); for (double z = Math.ceil(from / 7) * 7; z < to; z += 7) if (at(z, first).ribs) out.add(new Plant("rib", path(z), z, 1, Math.atan2(path(z - 5) - path(z), 5), 0));
		return out;
	}

	public static String event(String last, Random r) { List<String> pool = EVENTS.stream().filter(e -> !e.equals(last)).toList(); return pool.get(r.nextInt(pool.size())); }
	public static double pause(Random r) { return 13 + r.nextDouble() * 13; }
}
