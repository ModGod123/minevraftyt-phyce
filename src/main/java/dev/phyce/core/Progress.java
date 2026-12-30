package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** How far a story has come, and the careful reading that both kinds of save need: every number is clamped, and anything odd becomes its default. */
public abstract class Progress {
	public int act, step, money;
	public final Set<Integer> done = new TreeSet<>();
	/** Story flags. A plain yes is 1. */
	public final Map<String, Integer> flags = new TreeMap<>();

	public int flag(String name) { return flags.getOrDefault(name, 0); }

	public abstract JsonObject write();

	void readProgress(JsonObject s, int firstMoney) {
		act = whole(s, "act", 0); step = whole(s, "step", 0); money = whole(s, "money", firstMoney);
		if (s.get("done") instanceof JsonArray a) for (JsonElement e : a) { int i = (int) num(e, -1, -1, 1000); if (i >= 0) done.add(i); }
		JsonObject f = obj(s, "flags"); for (String k : f.keySet()) flags.put(k, whole(f, k, 0));
	}

	static JsonObject obj(JsonElement e) { return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject(); }
	static JsonObject obj(JsonObject o, String key) { return obj(o.get(key)); }

	static double num(JsonElement e, double d, double a, double b) {
		if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return d;
		double v = e.getAsDouble();
		return Double.isFinite(v) ? Goods.clamp(v, a, b) : d;
	}
	static double num(JsonObject o, String key, double d, double a, double b) { return num(o.get(key), d, a, b); }
	static int whole(JsonObject o, String key, int d) { return (int) num(o, key, d, 0, 1e7); }
}
