package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** A save of Story Mode. */
public final class Tale extends Progress {
	/** What is in the pockets: item id to how many. */
	public final Map<String, Integer> items = new TreeMap<>();
	/** What has been taken in this chapter. */
	public final Set<String> took = new TreeSet<>();

	private Tale() {}

	public static Tale read(JsonElement json) {
		JsonObject s = obj(json), items = obj(s, "items"); Tale t = new Tale(); t.readProgress(s, 0);
		for (String k : items.keySet()) { int n = (int) num(items, k, 0, 0, 9999); if (n > 0 && !k.isBlank()) t.items.put(k, n); }
		if (s.get("took") instanceof JsonArray a) for (JsonElement e : a) if (e.isJsonPrimitive()) t.took.add(e.getAsString());
		return t;
	}

	@Override public JsonObject write() { return new Gson().toJsonTree(this).getAsJsonObject(); }
}
