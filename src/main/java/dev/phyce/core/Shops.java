package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** The 29 shop doors, what is on the shelves behind them, and what the twelve in the alleys have on them today. */
public final class Shops {
	private Shops() {}
	public record Good(String item, String name, int price, int n) {}
	public record Shelf(String name, List<Good> goods) {}
	/** kind counts the three sorts of shops. nx, nz points out into the street. */
	public record Door(int x, int z, int nx, int nz, int kind, String sign, int color) {}

	private static final JsonObject DATA = Data.read("shops").getAsJsonObject();
	public static final List<String> KINDS = new ArrayList<>();
	public static final List<List<Shelf>> SHELVES = new ArrayList<>();
	public static final List<Door> DOORS = new ArrayList<>();
	public static final List<String> DEALERS = new ArrayList<>();
	static {
		for (JsonElement e : DATA.getAsJsonArray("shops")) {
			JsonObject s = e.getAsJsonObject(); int kind = KINDS.size(), n = 0; KINDS.add(s.get("id").getAsString()); List<Shelf> shelves = new ArrayList<>(); JsonArray signs = s.getAsJsonArray("signs");
			for (JsonElement h : s.getAsJsonArray("shelves")) { List<Good> goods = new ArrayList<>(); for (JsonElement g : h.getAsJsonObject().getAsJsonArray("goods")) goods.add(good(g.getAsJsonObject())); shelves.add(new Shelf(h.getAsJsonObject().get("name").getAsString(), goods)); }
			SHELVES.add(shelves); int color = Integer.parseInt(s.get("color").getAsString().substring(1), 16);
			for (JsonElement d : s.getAsJsonArray("doors")) DOORS.add(door(d.getAsJsonArray().get(0).getAsInt(), d.getAsJsonArray().get(1).getAsInt(), kind, signs.get(n++ % signs.size()).getAsString(), color));
		}
		DATA.getAsJsonObject("dealers").getAsJsonArray("names").forEach(n -> DEALERS.add(n.getAsString()));
	}

	/** The original puts doors about 34 from the middle of a block; here they are exactly in the wall. */
	private static Door door(int x, int z, int kind, String sign, int color) {
		int i = Math.floorDiv(x + 50, 100) * 100, j = Math.floorDiv(z + 50, 100) * 100, lx = x - i, lz = z - j; boolean side = Math.abs(lx) > Math.abs(lz);
		return side ? new Door(i + 34 * Integer.signum(lx), z, Integer.signum(lx), 0, kind, sign, color) : new Door(x, j + 34 * Integer.signum(lz), 0, Integer.signum(lz), kind, sign, color);
	}

	private static Good good(JsonObject g) {
		String name = g.get("name").getAsString(); return new Good(find(name), name, g.get("price").getAsInt(), g.get("n").getAsInt());
	}
	/** The item with that name on its label. */
	static String find(String name) { for (Catalog.Entry e : Catalog.ALL) if (e.name().equalsIgnoreCase(name)) return e.item(); throw new IllegalArgumentException("Nothing is called " + name); }

	/** Nine of one list, three of the other, and five carts. It changes from day to day. */
	public static List<Shelf> dealer(int who, long day) {
		Random r = new Random(who * 7919L + day * 104729L); JsonObject d = DATA.getAsJsonObject("dealers"); List<Good> many = new ArrayList<>(), few = new ArrayList<>(), carts = new ArrayList<>();
		d.getAsJsonArray("nineOf").forEach(g -> many.add(good(g.getAsJsonObject()))); d.getAsJsonArray("threeOf").forEach(g -> few.add(good(g.getAsJsonObject()))); Collections.shuffle(many, r); Collections.shuffle(few, r);
		List<Catalog.Entry> all = new ArrayList<>(Catalog.ALL.stream().filter(e -> e.item().equals("cart")).toList()); Collections.shuffle(all, r); for (Catalog.Entry e : all.subList(0, d.get("carts").getAsInt())) carts.add(new Good("cart/" + e.variant(), e.name(), d.get("cartPrice").getAsInt(), 1));
		return List.of(new Shelf("From the coat", many.subList(0, 9)), new Shelf("From the bag", few.subList(0, 3)), new Shelf("Carts", carts));
	}
}
