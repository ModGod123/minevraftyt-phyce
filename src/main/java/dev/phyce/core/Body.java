package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** What somebody has taken, how strongly each thing is working now, and what that looks like. Game effects only, from Appendix D3. */
public final class Body {
	/** One effect of the hallucination engine. palette may be null. */
	public record Fx(double strength, double speed, String palette) {}
	/** Seconds of rising, lasting and fading. feel is what it does to the body, 1 or 0 meaning nothing. */
	public record Substance(String id, String name, double on, double hold, double off, Map<String, Double> feel, Map<String, Fx> fx) {}
	/** What a flower with a name adds to the thing it was smoked in. */
	public record Strain(String id, String name, String text, Map<String, Double> feel, Map<String, Fx> fx) {}

	public static final Map<String, Substance> ALL = new LinkedHashMap<>();
	public static final Map<String, Strain> STRAINS = new LinkedHashMap<>();
	/** These add up from 0; the others multiply from 1. */
	private static final Set<String> ADDED = Set.of("sway", "slow", "lids", "wiggle", "opioid", "heal", "sight", "up");
	static {
		for (JsonElement e : Data.read("substances").getAsJsonArray()) {
			JsonObject s = e.getAsJsonObject(); String id = s.get("id").getAsString();
			ALL.put(id, new Substance(id, s.get("name").getAsString(), s.get("on").getAsDouble(), s.get("hold").getAsDouble(), s.get("off").getAsDouble(), numbers(s.getAsJsonObject("body")), mix(s.getAsJsonArray("fx"))));
		}
		for (JsonElement e : Data.read("strains").getAsJsonArray()) { JsonObject s = e.getAsJsonObject(); String id = s.get("id").getAsString(); STRAINS.put(id, new Strain(id, s.get("name").getAsString(), s.get("text").getAsString(), numbers(s.getAsJsonObject("body")), mix(s.getAsJsonArray("fx")))); }
	}

	private static Map<String, Double> numbers(JsonObject o) { Map<String, Double> all = new LinkedHashMap<>(); for (var e : o.entrySet()) all.put(e.getKey(), e.getValue().getAsJsonPrimitive().isBoolean() ? 1 : e.getValue().getAsDouble()); return all; }

	static Map<String, Fx> mix(JsonArray fx) {
		Map<String, Fx> all = new LinkedHashMap<>();
		for (JsonElement e : fx) { JsonObject f = e.getAsJsonObject(); all.put(f.get("id").getAsString(), new Fx(f.get("strength").getAsDouble(), f.has("speed") ? f.get("speed").getAsDouble() : 1, f.has("palette") ? f.get("palette").getAsString() : null)); }
		return all;
	}

	private static final class Dose {
		final String id, strain; double amount, t;
		Dose(String id, String strain) { this.id = id; this.strain = strain; }
	}

	/** By substance, and by strain where there is one: "joint", "joint/bluedream". */
	private final Map<String, Dose> doses = new LinkedHashMap<>();
	/** The story can hold one substance at full strength. */
	public String pin;
	/** Smoke in your room, 0 to 1. */
	public double haze;

	public void take(String id, double amount) { take(id, "", amount); }

	/** amount 1 is all of it; a pull on something is less. Taking more starts the lasting part again, not the rising. */
	public void take(String id, String strain, double amount) {
		Substance s = ALL.get(id);
		if (s == null) return;
		String flower = STRAINS.containsKey(strain) ? strain : "";
		Dose d = doses.computeIfAbsent(flower.isEmpty() ? id : id + "/" + flower, k -> new Dose(id, flower));
		if (d.t > s.on) d.t = s.on;
		d.amount = Math.min(1, d.amount + amount);
	}

	public void tick(double dt) {
		doses.values().removeIf(d -> { Substance s = ALL.get(d.id); return (d.t += dt / Rules.num("substance." + d.id + ".length")) >= s.on + s.hold + s.off; });
	}

	public void smoke(double much) { haze = Math.min(1, haze + much); }
	/** It clears in under seven minutes. Past 30% breathing in there is smoking. */
	public void air(double dt, boolean inside) { haze = Math.max(0, haze - dt / 400); if (inside && haze > 0.3) take("joint", (haze - 0.3) * dt * 0.03); }

	private static double level(Dose d) {
		Substance s = ALL.get(d.id);
		return d.amount * Rules.num("substance." + d.id + ".strength") * (d.t < s.on ? d.t / s.on : d.t <= s.on + s.hold ? 1 : 1 - (d.t - s.on - s.hold) / s.off);
	}

	/** How strongly a substance itself is working. One smoked as a flower with a name works mostly through that flower. */
	public double level(String id) {
		if (id.equals(pin)) return 1;
		double sum = 0; for (Dose d : doses.values()) if (d.id.equals(id)) sum += level(d) * (d.strain.isEmpty() ? 1 : 0.25);
		return Math.min(2, sum);
	}

	/** Full effect at once. */
	public void now(String id) { take(id, 1); Dose d = doses.get(id); if (d != null) d.t = ALL.get(id).on; }

	public void clear() { doses.clear(); pin = null; }
	/** Naloxone: opioids stop working, everything else carries on. */
	public void reverse() { doses.values().removeIf(d -> ALL.get(d.id).feel.containsKey("opioid")); }

	private interface Each { void at(String name, double k, Map<String, Double> feel, Map<String, Fx> fx); }
	private void each(Each f) {
		Set<String> ids = new LinkedHashSet<>(); for (Dose d : doses.values()) ids.add(d.id);
		if (pin != null) ids.add(pin);
		for (String id : ids) { double k = level(id); Substance s = ALL.get(id); if (k > 0) f.at(s.name, k, s.feel, s.fx); }
		for (Dose d : doses.values()) if (!d.strain.isEmpty() && level(d) > 0) { Strain s = STRAINS.get(d.strain); f.at(s.name, level(d), s.feel, s.fx); }
	}

	/** Every effect that is working now. Where two things share one, the stronger decides. */
	public Map<String, Fx> mix() {
		Map<String, Fx> all = new TreeMap<>();
		each((name, k, feel, fx) -> fx.forEach((id, f) -> all.merge(id, new Fx(f.strength * k, f.speed, f.palette), (a, b) -> b.strength > a.strength ? b : a)));
		return all;
	}

	/** What the strongest thing is called. Empty when sober. */
	public String name() { String[] top = {""}; double[] most = {0.02}; each((name, k, feel, fx) -> { if (k > most[0]) { most[0] = k; top[0] = name; } }); return top[0]; }

	/** "run" 1.3 means running a third faster; "sway" and its like start at 0. */
	public double feel(String what) {
		double[] v = {ADDED.contains(what) ? 0 : 1};
		each((name, k, feel, fx) -> { Double f = feel.get(what); if (f != null) { if (ADDED.contains(what)) v[0] += f * k; else v[0] *= 1 + (f - 1) * k; } });
		return what.equals("slow") ? Goods.clamp(v[0], -0.3, 0.5) : v[0];
	}

	public JsonArray save() { JsonArray a = new JsonArray(); for (Dose d : doses.values()) { JsonObject o = new JsonObject(); o.addProperty("id", d.id); o.addProperty("strain", d.strain); o.addProperty("amount", d.amount); o.addProperty("t", d.t); a.add(o); } return a; }
	public void load(JsonArray a) {
		doses.clear();
		for (JsonElement e : a) { JsonObject o = e.getAsJsonObject(); take(o.get("id").getAsString(), o.get("strain").getAsString(), o.get("amount").getAsDouble()); }
		int i = 0; for (Dose d : doses.values()) d.t = a.get(i++).getAsJsonObject().get("t").getAsDouble();
	}
}
