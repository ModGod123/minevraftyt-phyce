package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** What the walk's hallucination is made of: one effect from each of five rows at a time, each swelling and fading on its own clock. */
public final class Voices {
	private static final List<Map<String, Double>> ROWS = new ArrayList<>();
	static { for (JsonElement row : Data.read("woods").getAsJsonObject().getAsJsonArray("voices")) { Map<String, Double> m = new LinkedHashMap<>(); for (JsonElement e : row.getAsJsonArray()) m.put(e.getAsJsonObject().get("id").getAsString(), e.getAsJsonObject().get("strength").getAsDouble()); ROWS.add(m); } }

	private static final class Voice { String id; double t, len, top; Mixer.Setting how; }

	private final Random r;
	private final Voice[] voices = new Voice[ROWS.size()];
	/** Weaker or stronger as a whole, 0 to 1.5. */
	public double power = 1;

	public Voices(Random r) { this.r = r; for (int i = 0; i < voices.length; i++) next(i, 4); }

	/** The most the list allows an effect. */
	static double top(String id) { for (var row : ROWS) if (row.containsKey(id)) return row.get(id); return 0; }

	private void next(int i, double t) {
		List<String> busy = playing(), pool = ROWS.get(i).keySet().stream().filter(id -> !busy.contains(id)).toList(); Voice v = new Voice(); v.id = pool.get(r.nextInt(pool.size())); v.t = t; v.len = 26 + r.nextDouble() * 34; v.top = top(v.id) * (0.65 + 0.35 * r.nextDouble());
		v.how = new Mixer.Setting(0, 0.35 + r.nextDouble() * 0.7, 0.7 + r.nextDouble() * 1.3, 0.7 + r.nextDouble() * 0.9, r.nextDouble() * 360, r.nextDouble() * 0.6, 0, i == 0 ? r.nextInt(3) : 1, r.nextInt(999), "#ff2a7a", "#19e3ff", Mixer.PALETTES.get(1 + r.nextInt(Mixer.PALETTES.size() - 1)));
		voices[i] = v;
	}

	private static double smooth(double x) { x = Goods.clamp(x); return x * x * (3 - 2 * x); }

	public void tick(double dt) { for (int i = 0; i < voices.length; i++) if ((voices[i].t += dt) > voices[i].len) next(i, 0); }

	public List<String> playing() { List<String> ids = new ArrayList<>(); for (Voice v : voices) if (v != null) ids.add(v.id); return ids; }

	public Map<String, Mixer.Setting> mix() {
		Map<String, Mixer.Setting> all = new HashMap<>();
		for (Voice v : voices) { double k = v.top * smooth(v.t / 9) * smooth((v.len - v.t) / 9) * power; if (k > 0.01) all.put(v.id, v.how.with("strength", k)); }
		return all;
	}
}
