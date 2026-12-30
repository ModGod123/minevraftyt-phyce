package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** What somebody has taken, how strongly each thing is working now, and what that looks like. Game effects only, from Appendix D3. */
public final class Body {
	/** One effect of the hallucination engine. palette may be null. */
	public record Fx(double strength, double speed, String palette) {}
	/** Seconds of rising, lasting and fading. */
	public record Substance(String id, String name, double on, double hold, double off, Map<String, Fx> fx) {}

	public static final Map<String, Substance> ALL = new LinkedHashMap<>();
	static {
		for (JsonElement e : Data.read("substances").getAsJsonArray()) {
			JsonObject s = e.getAsJsonObject(); String id = s.get("id").getAsString();
			ALL.put(id, new Substance(id, s.get("name").getAsString(), s.get("on").getAsDouble(), s.get("hold").getAsDouble(), s.get("off").getAsDouble(), mix(s.getAsJsonArray("fx"))));
		}
	}

	static Map<String, Fx> mix(JsonArray fx) {
		Map<String, Fx> all = new LinkedHashMap<>();
		for (JsonElement e : fx) { JsonObject f = e.getAsJsonObject(); all.put(f.get("id").getAsString(), new Fx(f.get("strength").getAsDouble(), f.has("speed") ? f.get("speed").getAsDouble() : 1, f.has("palette") ? f.get("palette").getAsString() : null)); }
		return all;
	}

	private static final class Dose { double amount, t; }

	private final Map<String, Dose> doses = new LinkedHashMap<>();
	/** The story can hold one substance at full strength. */
	public String pin;

	/** amount 1 is all of it; a pull on something is less. Taking more starts the lasting part again, not the rising. */
	public void take(String id, double amount) {
		Substance s = ALL.get(id);
		if (s == null) return;
		Dose d = doses.computeIfAbsent(id, k -> new Dose());
		if (d.t > s.on) d.t = s.on;
		d.amount = Math.min(1, d.amount + amount);
	}

	public void tick(double dt) {
		doses.entrySet().removeIf(e -> { Substance s = ALL.get(e.getKey()); return (e.getValue().t += dt) >= s.on + s.hold + s.off; });
	}

	public double level(String id) {
		if (id.equals(pin)) return 1;
		Dose d = doses.get(id);
		if (d == null) return 0;
		Substance s = ALL.get(id);
		return d.amount * (d.t < s.on ? d.t / s.on : d.t <= s.on + s.hold ? 1 : 1 - (d.t - s.on - s.hold) / s.off);
	}

	public void clear() { doses.clear(); pin = null; }

	/** Every effect that is working now. Where two substances share one, the stronger decides. */
	public Map<String, Fx> mix() {
		Map<String, Fx> all = new TreeMap<>(); Set<String> ids = new LinkedHashSet<>(doses.keySet());
		if (pin != null) ids.add(pin);
		for (String id : ids) {
			double k = level(id);
			if (k > 0) ALL.get(id).fx.forEach((fx, f) -> all.merge(fx, new Fx(f.strength * k, f.speed, f.palette), (a, b) -> b.strength > a.strength ? b : a));
		}
		return all;
	}
}
