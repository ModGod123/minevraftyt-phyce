package dev.phyce.dealer.core;

import com.google.gson.*;
import java.util.*;

/** One player's story: money, goods, people and progress. read() accepts any JSON and repairs it. */
public final class Deal {
	public static final class Want {
		public final String id;
		public final int n;
		/** Patience, 0 to 1. */
		public final double mood;
		/** A story order: it never lapses. */
		public final boolean hold;
		/** Refusals so far, and seconds since they asked. */
		public int no;
		public double t;

		public Want(String id, int n, double mood, boolean hold) { this.id = id; this.n = n; this.mood = mood; this.hold = hold; }
	}

	public static final class Person { public boolean known; public double rel, wait; public Want want; }

	public static final class Drifter { public int cash, given; public double t, rel; }

	public static final class Crew { public boolean on; public int till; public double t; public final Map<String, Lot> stock = new LinkedHashMap<>(); }

	public int act, step, money, feed, seeds, sugar;
	public double rep, heat, hour;
	public final Set<Integer> done = new TreeSet<>();
	/** Story flags. A plain yes is 1. */
	public final Map<String, Integer> flags = new TreeMap<>();
	public final List<Pot> pots = new ArrayList<>();
	public Lot raw = Lot.NONE;
	public final Map<String, Lot> goods = new LinkedHashMap<>();
	/** Bought once: lamp, drip, blades, press. */
	public final Set<String> up = new TreeSet<>();
	private final Map<String, Integer> count = new LinkedHashMap<>();
	public final Map<String, Person> people = new LinkedHashMap<>();
	public final Map<String, Drifter> drift = new LinkedHashMap<>();
	public final Map<String, Crew> crew = new LinkedHashMap<>();

	private static final List<String> COUNTS = List.of("sold", "earned", "cut", "porch", "hush", "made", "taken", "picked", "rolled", "street", "smoked");
	private static final List<String> UPGRADES = List.of("lamp", "drip", "blades", "press");

	private Deal() {}

	public int flag(String name) { return flags.getOrDefault(name, 0); }
	public int count(String name) { return count.get(name); }
	public void count(String name, int more) { count.merge(name, more, Integer::sum); }
	public void add(String product, int n, double q) { goods.put(product, goods.get(product).mix(n, q)); }

	// Reading. Every number is clamped, and anything that isn't what it should be becomes its default.

	private static JsonObject obj(JsonElement e) { return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject(); }
	private static JsonObject obj(JsonObject o, String key) { return obj(o.get(key)); }

	private static double num(JsonElement e, double d, double a, double b) {
		if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return d;
		double v = e.getAsDouble();
		return Double.isFinite(v) ? Goods.clamp(v, a, b) : d;
	}
	private static double num(JsonObject o, String key, double d, double a, double b) { return num(o.get(key), d, a, b); }
	private static int whole(JsonObject o, String key, int d) { return (int) num(o, key, d, 0, 1e7); }

	private static boolean yes(JsonObject o, String key) {
		if (!(o.get(key) instanceof JsonPrimitive p)) return false;
		return p.isBoolean() ? p.getAsBoolean() : p.isNumber() && p.getAsDouble() != 0;
	}

	private static Lot lot(JsonElement e) { JsonObject o = obj(e); return new Lot((int) num(o, "n", 0, 0, 9999), num(o, "q", 0, 0, 1)); }

	private static void lots(JsonObject from, Map<String, Lot> to) { for (String k : Goods.PRODUCTS.keySet()) to.put(k, lot(from.get(k))); }

	public static Deal read(JsonElement json) {
		JsonObject s = obj(json); Deal d = new Deal();
		d.act = whole(s, "act", 0); d.step = whole(s, "step", 0); d.money = whole(s, "money", 40);
		d.feed = whole(s, "feed", 0); d.seeds = whole(s, "seeds", 0); d.sugar = whole(s, "sugar", 0);
		d.rep = num(s, "rep", 0, 0, 1e7); d.heat = num(s, "heat", 0, 0, 3); d.hour = num(s, "hour", 19, 0, 24); d.raw = lot(s.get("raw"));
		if (s.get("done") instanceof JsonArray a) for (JsonElement e : a) { int i = (int) num(e, -1, -1, 1000); if (i >= 0) d.done.add(i); }
		JsonObject flags = obj(s, "flags"); for (String k : flags.keySet()) d.flags.put(k, whole(flags, k, 0));
		if (s.get("pots") instanceof JsonArray a) for (JsonElement e : a) if (d.pots.size() < 6) d.pots.add(pot(obj(e)));
		while (d.pots.size() < 2) d.pots.add(new Pot());
		lots(obj(s, "goods"), d.goods);
		JsonObject up = obj(s, "up"), count = obj(s, "count"), people = obj(s, "people"), drift = obj(s, "drift"), crew = obj(s, "crew");
		for (String k : UPGRADES) if (yes(up, k)) d.up.add(k);
		for (String k : COUNTS) d.count.put(k, whole(count, k, 0));
		for (Goods.Buyer b : Goods.PEOPLE) d.people.put(b.id(), person(obj(people, b.id())));
		for (int i = 0; i < Goods.DRIFTERS.size(); i++) {
			JsonObject q = obj(drift, Goods.DRIFTERS.get(i).id()); Drifter x = new Drifter();
			x.cash = (int) num(q, "cash", 5 + i * 7 % 13, 0, 60); x.t = num(q, "t", 0, 0, 1e4); x.rel = num(q, "rel", 0, 0, 100); x.given = (int) num(q, "given", 0, 0, 1e4);
			d.drift.put(Goods.DRIFTERS.get(i).id(), x);
		}
		for (Goods.Seller c : Goods.CREW) {
			JsonObject q = obj(crew, c.id()); Crew x = new Crew();
			x.on = yes(q, "on"); x.till = whole(q, "till", 0); x.t = num(q, "t", 0, 0, 1e7); lots(obj(q, "stock"), x.stock);
			d.crew.put(c.id(), x);
		}
		return d;
	}

	private static Pot pot(JsonObject o) {
		Pot p = new Pot();
		if (!(o.get("crop") instanceof JsonPrimitive c) || !Set.of("nightjar", "old").contains(c.getAsString())) return p;
		p.crop = c.getAsString(); p.g = num(o, "g", 0, 0, 1); p.w = num(o, "w", 0, 0, 1); p.care = num(o, "care", 0, 0, 1); p.bug = num(o, "bug", 0, 0, 1);
		p.fed = yes(o, "fed"); p.pinch = yes(o, "pinch"); p.fast = num(o, "fast", 1, 1, 20);
		return p;
	}

	private static Person person(JsonObject o) {
		Person p = new Person(); p.known = yes(o, "known"); p.rel = num(o, "rel", 0, 0, 100); p.wait = num(o, "wait", 0, 0, 1e4);
		JsonObject w = obj(o, "want");
		if (w.get("id") instanceof JsonPrimitive id && Goods.PRODUCTS.containsKey(id.getAsString())) {
			p.want = new Want(id.getAsString(), (int) num(w, "n", 1, 1, 9), num(w, "mood", 0.5, 0, 1), yes(w, "hold"));
			p.want.no = whole(w, "no", 0); p.want.t = num(w, "t", 0, 0, 1e7);
		}
		return p;
	}

	/** Gson writes the fields under the same names that read() looks for. */
	public JsonObject write() {
		JsonObject o = new Gson().toJsonTree(this).getAsJsonObject(), have = new JsonObject();
		for (String k : up) have.addProperty(k, 1);
		o.add("up", have);
		return o;
	}
}
