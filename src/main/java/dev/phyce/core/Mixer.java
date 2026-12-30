package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** The hallucination engine's mind: three layers of effects in, one strength and one running clock for each effect out. The client's shaders read the result. */
public final class Mixer {
	/** One effect's knobs. Colors a and b count only when the palette is "own". */
	public record Setting(double strength, double speed, double scale, double frequency, double direction, double wander, int style, int blend, int seed, String a, String b, String palette) {
		public static Setting plain(String id) { return new Setting(0.6, 1, 1, 1, 0, 0, 0, List.of("trails", "echoes", "halo").contains(id) ? 2 : 0, 0, "#ff2a7a", "#19e3ff", "spectrum"); }
		public double get(String knob) { return switch (knob) { case "strength" -> strength; case "speed" -> speed; case "scale" -> scale; case "frequency" -> frequency; case "direction" -> direction; case "wander" -> wander; case "style" -> style; case "blend" -> blend; case "seed" -> seed; default -> throw new IllegalArgumentException(knob); }; }
		/** A copy with one knob turned, never past its end. */
		public Setting with(String knob, double v) {
			double[] r = RANGES.get(knob); double x = Goods.clamp(v, r[0], r[1]); int i = (int) Math.round(x);
			return switch (knob) {
				case "strength" -> new Setting(x, speed, scale, frequency, direction, wander, style, blend, seed, a, b, palette); case "speed" -> new Setting(strength, x, scale, frequency, direction, wander, style, blend, seed, a, b, palette);
				case "scale" -> new Setting(strength, speed, x, frequency, direction, wander, style, blend, seed, a, b, palette); case "frequency" -> new Setting(strength, speed, scale, x, direction, wander, style, blend, seed, a, b, palette);
				case "direction" -> new Setting(strength, speed, scale, frequency, x, wander, style, blend, seed, a, b, palette); case "wander" -> new Setting(strength, speed, scale, frequency, direction, x, style, blend, seed, a, b, palette);
				case "style" -> new Setting(strength, speed, scale, frequency, direction, wander, i, blend, seed, a, b, palette); case "blend" -> new Setting(strength, speed, scale, frequency, direction, wander, style, i, seed, a, b, palette);
				default -> new Setting(strength, speed, scale, frequency, direction, wander, style, blend, i, a, b, palette);
			};
		}
		public Setting colors(String a, String b, String palette) { return new Setting(strength, speed, scale, frequency, direction, wander, style, blend, seed, a.matches("#[0-9a-fA-F]{6}") ? a : this.a, b.matches("#[0-9a-fA-F]{6}") ? b : this.b, PALETTES.contains(palette) ? palette : this.palette); }
	}

	public record Effect(String id, String name, String group, String stage, String text) {}

	public static final Map<String, double[]> RANGES = new LinkedHashMap<>();
	public static final List<Effect> EFFECTS = new ArrayList<>();
	public static final List<String> IDS = new ArrayList<>(), PALETTES = new ArrayList<>(), STYLES = new ArrayList<>(), BLENDS = new ArrayList<>(), GROUPS = new ArrayList<>();
	/** Name, text and settings of each preset. The last one, Custom, is empty. */
	private static final List<JsonObject> PRESETS = new ArrayList<>();
	static {
		RANGES.put("strength", new double[] {0, 1.5}); RANGES.put("speed", new double[] {0, 4}); RANGES.put("scale", new double[] {0.25, 4}); RANGES.put("frequency", new double[] {0.25, 4}); RANGES.put("direction", new double[] {0, 360});
		RANGES.put("wander", new double[] {0, 1}); RANGES.put("style", new double[] {0, 5}); RANGES.put("blend", new double[] {0, 7}); RANGES.put("seed", new double[] {0, 1000});
		JsonObject all = Data.read("effects").getAsJsonObject(); PALETTES.add("own");
		for (JsonElement e : all.getAsJsonArray("effects")) { JsonObject o = e.getAsJsonObject(); Effect x = new Effect(s(o, "id"), s(o, "name"), s(o, "group"), s(o, "stage"), s(o, "text")); EFFECTS.add(x); IDS.add(x.id); if (!GROUPS.contains(x.group)) GROUPS.add(x.group); }
		for (JsonElement e : all.getAsJsonArray("palettes")) PALETTES.add(s(e.getAsJsonObject(), "id"));
		all.getAsJsonArray("styles").forEach(x -> STYLES.add(x.getAsString())); all.getAsJsonArray("blends").forEach(x -> BLENDS.add(x.getAsString()));
		for (JsonElement e : Data.read("presets").getAsJsonArray()) PRESETS.add(e.getAsJsonObject());
	}
	private static String s(JsonObject o, String key) { return o.get(key).getAsString(); }
	private static final Gson GSON = new Gson();

	private static final class Live { double i, out, phase; Setting source; }

	private final Map<String, Setting> own = new LinkedHashMap<>();
	private final Set<String> on = new LinkedHashSet<>();
	private final List<Live> live = new ArrayList<>();
	private Map<String, Setting> substances = Map.of(), mode = Map.of();
	private boolean normal;
	private double time, front = 700;
	private int preset = PRESETS.size() - 1;
	private String name = "Custom";
	/** How much of your own mix is shown, 0 to 1.5; calm caps how quickly brightness can swing; music is how loud it is, 0 to 1. */
	public double dose = 1, music;
	public boolean calm = true;

	public Mixer() { for (String id : IDS) { own.put(id, Setting.plain(id)); live.add(new Live()); } }

	// Yours

	public Setting get(String id) { return own.get(id); }
	public Set<String> on() { return on; }
	public void set(String id, Setting s, boolean isOn) { own.put(id, s); if (isOn) on.add(id); else on.remove(id); if (isOn) wake(); }
	public String name() { return name; }
	public static int presets() { return PRESETS.size(); }
	public static String presetName(int i) { return s(PRESETS.get(i), "name"); }
	public static String presetText(int i) { return s(PRESETS.get(i), "text"); }
	public void preset(int i) { preset = Math.floorMod(i, PRESETS.size()); load(PRESETS.get(preset)); }
	public void step(int by) { preset(preset + by); }
	public void clear() { on.clear(); own.replaceAll((id, s) -> Setting.plain(id)); name = "Custom"; preset = PRESETS.size() - 1; }

	private void load(JsonObject o) {
		int was = preset; clear(); JsonObject fx = o.getAsJsonObject("fx"); name = o.has("name") ? s(o, "name") : "Custom"; preset = was;
		for (String id : fx.keySet()) {
			if (!own.containsKey(id)) continue;
			JsonObject f = fx.getAsJsonObject(id); Setting s = Setting.plain(id);
			for (String k : RANGES.keySet()) if (f.has(k)) s = s.with(k, f.get(k).getAsDouble());
			own.put(id, s.colors(f.has("a") ? s(f, "a") : "", f.has("b") ? s(f, "b") : "", f.has("palette") ? s(f, "palette") : "")); on.add(id);
		}
		if (!on.isEmpty()) wake();
	}

	/** Your mix as text, to keep or to give away. */
	public String text() { JsonObject o = new JsonObject(), fx = new JsonObject(); o.addProperty("name", name); for (String id : IDS) if (on.contains(id)) fx.add(id, GSON.toJsonTree(own.get(id))); o.add("fx", fx); return o.toString(); }
	/** False, and nothing changed, when the text isn't a mix. */
	public boolean read(String text) {
		try { JsonObject o = JsonParser.parseString(text).getAsJsonObject(); Mixer test = new Mixer(); test.load(o); load(o); return true; } catch (RuntimeException e) { return false; }
	}
	public void rename(String to) { name = to; }

	public static Setting random(String id, Random r) {
		return new Setting(0.3 + r.nextDouble() * 0.7, r.nextDouble() * 2.2 + 0.1, skew(r), skew(r), r.nextInt(360), r.nextDouble() * r.nextDouble(), r.nextInt(STYLES.size() - 1), r.nextInt(BLENDS.size()), r.nextInt(1000), hex(r), hex(r), PALETTES.get(1 + r.nextInt(PALETTES.size() - 1)));
	}
	private static double skew(Random r) { return Goods.clamp(Math.pow(2, r.nextDouble() * 2.4 - 1.2), 0.25, 4); }
	private static String hex(Random r) { return String.format("#%06x", r.nextInt(0x1000000)); }

	public void randomize(Random r) {
		clear(); String[] groups = {"Geometry", "World bending", "Color", "Organic", "Motion", "Space"}; int[] many = {2, 2, 2, 2, 1, 1};
		for (int g = 0; g < groups.length; g++) { String group = groups[g]; List<Effect> pool = EFFECTS.stream().filter(e -> e.group.equals(group)).toList(); for (int n = 0; n < many[g]; n++) { String id = pool.get(r.nextInt(pool.size())).id; own.put(id, random(id, r)); on.add(id); } }
		// Effects on the whole view hide the world at full strength.
		for (String id : List.of("kaleido", "corridor", "tiles", "droste")) own.computeIfPresent(id, (k, s) -> s.with("strength", s.strength * 0.45));
		name = "Random mix"; wake();
	}

	// The other two layers

	public void layer(Map<String, Body.Fx> fx) { Map<String, Setting> all = new HashMap<>(); fx.forEach((id, f) -> { Setting s = Setting.plain(id).with("strength", f.strength()).with("speed", f.speed()); all.put(id, f.palette() == null ? s : s.colors("", "", f.palette())); }); substances = all; }
	/** What the mode itself wants, such as the five voices of a walk. */
	public void mode(Map<String, Setting> fx) { if (mode.isEmpty() && !fx.isEmpty()) front = 700; mode = Map.copyOf(fx); }

	/** N. Everything stops at once; your own mix is still there when you come back. */
	public void normal(boolean yes) { if (!yes && normal) { normal = false; wake(); } normal = yes; }
	public boolean normal() { return normal; }

	/** The first change after clear sight spreads outwards from the player as a wave. */
	private void wake() { if (!any() && !on.isEmpty()) front = 0; }
	public double front() { return front; }

	// Every frame

	private static double wobble(double t, double s) { return Math.sin(t * 0.37 + s * 12.9) * 0.6 + Math.sin(t * 0.83 + s * 78.2) * 0.4; }

	private double modulate(Setting p, Live l) {
		double k = 1;
		switch (p.style) {
			case 1 -> k = 0.62 + 0.38 * Math.sin(l.phase * 0.7);
			case 2 -> k = 0.35 + 0.65 * Math.pow(0.5 + 0.5 * Math.sin(time * Math.min(calm ? 1.6 : 4, 1.4 * p.speed + 0.2) * 2), 2);
			case 3 -> k = 0.7 + 0.3 * wobble(time, p.seed + 3);
			case 4 -> { double b = time * 1.1 % 1; k = 0.55 + 0.45 * (Math.exp(-b * 9) + 0.7 * Math.exp(-Math.abs(b - 0.28) * 11)); }
			case 5 -> k = 0.3 + 0.9 * music;
			default -> {}
		}
		if (p.wander > 0) k *= 1 + p.wander * 0.55 * wobble(time, p.seed + 9);
		return Goods.clamp(k, 0, 1.4);
	}

	public void update(double dt) {
		time += dt; front = Math.min(700, front + dt * (40 + front * 1.1)); double ease = 1 - Math.exp(-dt * (normal ? 12 : 1.9));
		for (int n = 0; n < live.size(); n++) {
			String id = IDS.get(n); Live l = live.get(n); Setting s = own.get(id), best = s; double target = normal || !on.contains(id) ? 0 : s.strength * Math.min(dose, 1.5);
			if (!normal) for (Map<String, Setting> layer : List.of(substances, mode)) { Setting o = layer.get(id); if (o != null && o.strength > target) { best = o; target = o.strength; } }
			if (target > 0 || l.source == null) l.source = best;
			l.i += (target - l.i) * ease; if (Math.abs(l.i - target) < 0.003) l.i = target;
			l.phase += dt * l.source.speed; l.out = l.i > 0 ? l.i * modulate(l.source, l) : 0;
		}
	}

	public boolean any() { for (Live l : live) if (l.i > 0) return true; return false; }
	public double out(int n) { return live.get(n).out; }
	public double phase(int n) { return live.get(n).phase; }
	public Setting source(int n) { Setting s = live.get(n).source; return s == null ? own.get(IDS.get(n)) : s; }
	/** Radians, wandering if it is told to. */
	public double direction(int n) { Setting s = source(n); return Math.toRadians(s.direction + s.wander * 90 * wobble(time * 0.5, s.seed + 1)); }
	public double scale(int n) { Setting s = source(n); return s.scale * (1 + s.wander * 0.4 * wobble(time * 0.6, s.seed + 2)); }
}
