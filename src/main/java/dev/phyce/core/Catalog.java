package dev.phyce.core;

import com.google.gson.*;
import java.util.*;

/** Everything you can hold, in the order of the creative tabs. The registry, the tabs, the dev menu's Items page and the tests all read this one list. */
public final class Catalog {
	private Catalog() {}

	public enum Tab {
		GUNS("PHYCE Guns", "pistol"), SMOKES("PHYCE Smokes and substances", "joint"), YARTS("PHYCE Yarts", "yart"), FOOD("PHYCE Food and drink", "lomein"), DEALER("PHYCE Dealer", "nightjar"),
		VEHICLES("PHYCE Vehicles", "vehicle_sedan"), PEOPLE("PHYCE People", "person/wizard"), HOME("PHYCE Home and street", "home_couch"), WOODS("PHYCE The woods", "wood_shrooma");
		public final String title, icon;
		Tab(String title, String icon) { this.title = title; this.icon = icon; }
		public String id() { return "tab" + (ordinal() + 1) + "_" + name().toLowerCase(Locale.ROOT); }
	}

	/**
	 * One picture in a tab. item is what is registered; things that come in kinds share one, and variant ("" for the plain one) tells them apart.
	 * kind is also a word the search finds. details is Appendix D's own shorthand; see {@link #details}.
	 */
	public record Entry(Tab tab, String item, String variant, String kind, String name, String text, String mesh, String icon, String details) {
		public boolean placed() { return kind.equals("furniture") || kind.equals("street") || kind.equals("plant"); }
	}

	private static final Set<String> FOOD = Set.of("chips", "sandwich", "lomein", "orange", "friedrice", "brownie", "soda", "energy", "beer", "wine", "whiskey"), WILD = Set.of("nightjar", "nightroll", "porch", "hush");
	private static final List<String> DISHES = List.of("chips", "sandwich", "lomein", "orange", "friedrice", "brownie", "soda", "energy", "beer", "wine", "whiskey");
	private static final String[] PARTS = {"box", "holo", "x3", "quiet", "brake", "comp", "grip", "laser", "lamp", "light", "long", "drum", "gold", "switch"};
	/** What the data leaves without a line of its own. */
	private static final Map<String, String> SAY = Map.ofEntries(Map.entry("grenade", "Pull, throw, and be somewhere else"), Map.entry("cigarette", "A short head rush, gone in under a minute"), Map.entry("joint", "Warm haze, heavy eyelids, time drags a little"),
		Map.entry("blunt", "The same, and then some more of the same"), Map.entry("papers", "Papers, tray and enough for a joint each time"), Map.entry("pill", "Everybody is your friend and everything has a beat"), Map.entry("lsd", "The walls remember how to breathe"), Map.entry("shrooms", "The ground has opinions"));

	/** What stands over the doors, and the color of the board. */
	public static final String[] SIGNS = {"CORNER STORE|#1f8a5b", "24 HR MARKET|#1f8a5b", "LIQUOR|#a3202c", "BOTTLE SHOP|#a3202c", "LUCKY CARTON|#b3121f", "NIGHT NOODLES|#b3121f", "Marsh Flowers|#24483c"};
	/** name, what it is called, what is said about it, how much light it gives. tools/blocks.py draws them. */
	private static final String CITY = "asphalt|Asphalt|Every street begins with it|0;asphalt_patched|Patched asphalt|Mended in a hurry|0;asphalt_center|Asphalt, double yellow|Do not cross. Everybody does|0;asphalt_edge|Asphalt, edge line|Where the road ends|0;asphalt_dash|Asphalt, lane line|Now you may|0;asphalt_stripe|Crossing stripe|Look both ways|0;paving|Paving|Mind the gaps|0;paving_small|Small paving|Quicker to lay, quicker to trip on|0;kerb|Kerb|Four wheels have found it|0;limestone|Limestone|Downtown is made of this|0;limestone_smooth|Smooth limestone|Between one floor and the next|0;limestone_trim|Limestone trim|For the top of something proud|0;brick_red|Red brick|The rows, forty thousand times|0;brick_brown|Brown brick|The same, but older|0;brick_cream|Cream brick|It was white once|0;brick_dark|Dark brick|Soot included|0;concrete|Concrete|Honest about it|0;concrete_dark|Dark concrete|Honest, and in a mood|0;steel|Steel|It holds the glass up|0;window|Window|Somebody is out|0;window_blind|Window, blind half down|Somebody is in, and busy|0;window_curtain|Window with curtains|Somebody would rather not|0;window_lit|Lit window|Somebody is still up|6;window_dark|Dark-framed window|Nobody has worked here since spring|0;window_dark_lit|Dark-framed window, lit|Except one|6;curtain_wall|Curtain wall|The sky, by the square metre|0;goods_corner|Shop window, groceries|Corner store, seen from the street|5;goods_bottles|Shop window, bottles|Bottle shop, seen from the street|5;goods_boxes|Shop window, noodle boxes|Lucky Carton, seen from the street|5;goods_flowers|Shop window, flowers|Marsh Flowers, seen from the street|5;shop_base|Shopfront base|Where dogs stop|0;shop_door|Shop door, lower half|Pull. No, push|4;shop_door_top|Shop door, upper half|The bell hangs here|6;roof|Roof|Pigeons only|0;container_red|Red container|Forty feet of something|0;container_blue|Blue container|Do not ask|0;container_green|Green container|It came by sea|0;container_yellow|Yellow container|It was not declared|0;corrugated|Corrugated|The yards, by the sheet|0;shutter|Shutter|Closed|0;shingles|Shingles|Rain slides off|0;siding|Siding|The suburbs, by the plank|0;neon_pink|Pink neon|Open all night|14;neon_cyan|Cyan neon|Open all night, but cooler|14;gold_door|Gold lift door|The lift goes to the top|0";

	public static final List<Entry> ALL = new ArrayList<>();
	private static final Map<String, Entry> FIRST = new HashMap<>();
	static {
		guns(); goods(); vehicles();
		String furniture = "couch|Couch|Room for two, or for you and your thoughts;television|Television|There is always something on;coffee_table|Coffee table|Holds everything you put down and forget;rug|Rug|It really ties the room together;lava_lamp|Lava lamp|Slow, warm and in no hurry;floor_lamp|Floor lamp|A warm corner;bookshelf|Bookshelf|Most of them have been read;house_plant|House plant|It likes the window;speaker|Speaker|The neighbors know it well;pizza_box|Pizza box|One slice left. Nobody admits it";
		String den = "long_table|Long table|Everything passes over it once;growing_bench|Growing bench|Room for six pots;grow_lamp|Grow lamp|A small purple sun;empty_pots|Another pot|There is room for six on the bench.;drying_line|Drying line|Leaf hangs here until it is ready;jar_shelf|Jar shelf|What is dry goes in the jars;desk|Desk|The laptop's place;laptop|Laptop|People, corners and what the day brought;telephone|Telephone|It rings when it wants to;table_lamp|Table lamp|A small yellow circle;stool|Stool|Older than you;stove|Stove|For tea, and for sugar;cot|Cot|It creaks where she slept;rag_rug|Rag rug|Made of everybody's old clothes;photographs|Photographs|People who used to come by;soil_sack|Soil|Good black soil, a sackful";
		String street = "lamp|Street lamp|It hums at dusk;parklamp|Park lamp|Porchlights like it;signal|Traffic signal|Red means something else after midnight;tree|Street tree|Somebody waters it;bench|Bench|Room for three strangers;bin|Bin|Mostly cups;hydrant|Hydrant|Don't;mailbox|Mailbox|Collected at five;meter|Parking meter|It takes coins and forgives nothing;news|Newspaper box|Yesterday's news, today;cone|Traffic cone|It was like this when I got here;dumpster|Dumpster|The lid is heavy;bag|Trash bag|Tied twice;camp|Bedroll|Somebody's whole house;camp_cart|Cart|Nobody touches the cart";
		String grow = "plant_0|Seedling|Nightjar on its first day;plant_1|Sprout|It has found the light;plant_2|Young nightjar|It opens only in the dark;plant_3|Nightjar plant|Nearly as tall as the lamp;plant_4|Heavy nightjar|Not yet;plant_5|Ripe nightjar|Ready to cut;caps|Porchlights|Small orange caps, still switched on";
		String[] old = {"The Old Lady's cutting|Hers, freshly rooted", "Old Lady, sprouting|She grows at her own pace", "Young Old Lady|There is no other like it", "The Old Lady|Forty years old, and new again", "Heavy Old Lady|She leans", "Ripe Old Lady|One plant like this in the whole city"};
		for (String s : grow.split(";")) thing(Tab.DEALER, "grow", s, "furniture");
		for (int i = 0; i < 6; i++) thing(Tab.DEALER, "grow", "plant_old_" + i + "|" + old[i], "furniture");
		add(new Entry(Tab.DEALER, "grow_pot", "", "furniture", "Empty pot", "Earth, and room for something", "own/pot", "own/pot", ""));
		for (String s : furniture.split(";")) thing(Tab.HOME, "home", s, "furniture");
		for (String s : den.split(";")) thing(Tab.HOME, "den", s, "furniture");
		for (String s : street.split(";")) thing(Tab.HOME, "street", s, "street");
		String wood = "oak|Oak|Somebody planted it in one afternoon;birch|Birch|White as paper;pine|Black pine|It keeps the dark in;shrooma|Red mushroom tree|Taller than it should be;shroomb|Violet mushroom tree|It leans when you aren't looking;shroomc|Orange mushroom tree|Lit from the inside;curl|Curl|It never found out how to stop;crystal|Crystal|It rings when the wind is right;eye|Eye stalk|It noticed you first;eyeball|Eye|Only an eye;rib|Rib|From something larger;door|Door|It opens onto the same wood;moon|Low moon|Close enough to touch;coral|Coral|It is still underwater;book|Book tree|Due back yesterday;hand|Hand|It wants to clap;paper|Paper tree|Folded, not grown;clock|Clock tree|Half past, always;candle|Candle|It has been burning for years;hive|Hive|It hums one note;brolly|Umbrella|In case it rains up;organ|Pipes|Breathe out and it plays;lolly|Lollipop tree|Sweet all the way through;cane|Candy cane|Twice your height;lamp|Wood lamp|Nobody lit it;stag|Stag|It walks where the path would go;whale|Whale|It swims between the crowns;jelly|Jellyfish|Slow light, going up";
		for (String s : "seeds|Nightjar seeds|Three to a paper, already in soil.;cutting|The Old Lady's cutting|Forty years old. Keep her upright;soil|Potting soil|A pot's worth, and some for your shoes;feed|Plant food|One scoop for each plant, once;bags|Empty bags|Three rolls to a bag;sugar|Sugar and color|Enough for one pan of Hush.;drip|Drip line|The pots water themselves.;blades|Odile's good scissors|More leaf left on the leaf;press|Candy press|Twelve at a time, all smiling".split(";")) { String[] p = s.split("\\|"); add(new Entry(Tab.DEALER, "deal_" + p[0], "", "supply", p[1], p[2], "own/" + p[0], "own/" + p[0], "")); }
		for (String s : "counter|Shop counter|The till sticks;shelf|Shop shelves|Facing forwards, all of it;fridge|Drinks fridge|It hums in F;grill|Wok station|Two rings, one cook".split(";")) { String[] p = s.split("\\|"); add(new Entry(Tab.HOME, "shop_" + p[0], "", "furniture", p[1], p[2], "own/" + p[0], "own/" + p[0], "")); }
		for (String s : SIGNS) { String[] p = s.split("\\|"); add(new Entry(Tab.HOME, "shop_sign", p[0], "sign", "Sign, " + p[0], "It buzzes after dark", "", "own/sign", p[1])); }
		for (String s : CITY.split(";")) { String[] p = s.split("\\|"); add(new Entry(Tab.HOME, "city_" + p[0], "", "block", p[1], p[2], "", "../block/city_" + p[0], p[3])); }
		people();
		for (String s : wood.split(";")) {
			String[] p = s.split("\\|");
			for (String size : new String[] {"", "small", "giant"}) add(new Entry(Tab.WOODS, "wood_" + p[0], size, "plant", size.isEmpty() ? p[1] : p[1] + ", " + size, p[2], "wood/" + p[0], "wood/" + p[0], ""));
		}
		for (String s : "grass|Tall grass|It leans towards you;fern|Fern|Older than the city;caps|Glowing caps|Follow them, or don't".split(";")) { String[] p = s.split("\\|"); String at = p[0].equals("caps") ? "grow/caps" : "own/" + p[0]; for (String size : new String[] {"", "small", "giant"}) add(new Entry(Tab.WOODS, "wood_" + p[0], size, "plant", size.isEmpty() ? p[1] : p[1] + ", " + size, p[2], at, at, "")); }
		int n = 0; for (Woods.Wood w : Woods.ALL) add(new Entry(Tab.WOODS, "air", String.valueOf(++n), "air", "Air of " + w.name(), w.line(), "own/bottle", "own/air_" + n, ""));
	}

	/** details of a person: skin, job, gang, height. */
	private static void people() {
		one("walker", "p07", "passer", 0, "Passer-by", "Going somewhere. Different every time"); one("wizard", "w1", "wizard", 0, "Wizard", "He has a few free things for you"); one("officer", "cop", "cop", 0, "Officer", "Only doing the job"); one("armored", "swat", "swat", 0, "Armored officer", "Comes at four stars");
		String[] gangs = {"Moss Street", "Nine Lanterns", "Harbor Kings", "The Violets"}; for (int i = 0; i < 4; i++) one("gang" + i, "gang" + i + "a", "gang", i, gangs[i] + " member", "Leaves you alone until you don't");
		one("dealer", "dealer", "passer", 0, "Alley dealer", "Stands by a barrel fire"); one("clerk", "clerk", "passer", 0, "Shop clerk", "Behind the counter since noon"); one("cook", "cook", "passer", 0, "Cook", "Two woks, no waiting");
		for (Goods.Buyer b : Goods.PEOPLE) one(b.id(), b.kind(), "passer", 0, b.name(), b.about()); for (Goods.Seller s : Goods.CREW) one(s.id(), s.kind(), "passer", 0, s.name(), s.about()); for (Goods.Drifter d : Goods.DRIFTERS) one(d.id(), d.kind(), "passer", 0, d.name(), d.about());
		one("mirrow", "w1", "passer", 0, "Mirrow", "Knows what the pigeons know"); one("odile", "f4", "passer", 0, "Odile", "Your grandmother. The shop was hers"); one("emmett", "m2", "passer", 0, "Emmett", "Wants to learn how to cut"); one("nadia", "f5", "passer", 0, "Nadia", "Drives the hearse. Delivers");
		String[][] bosses = {{"sunday", "Mr. Sunday", "g1", "Takes a fifth of everything"}, {"choir", "The Choir", "f5", "They hold one note"}, {"wheel", "The Wheel", "m3", "Round and round"}, {"barker", "The Barker", "m4", "Step right up"}, {"conductor", "The Conductor", "m6", "This train does not stop"}, {"inspector", "The Inspector", "s1", "Tickets, please"}, {"lamplighter", "The Lamplighter", "g3", "He puts them out, too"}, {"field", "The Long Field", "m5", "Moves only when you look away"}, {"metronome", "The Metronome", "m1", "Never late"}, {"mothcoat", "The Moth in the Coat", "g2", "Keep it from the light"}, {"dtof", "D to F", "f3", "Two notes and a grudge"}, {"reflection", "Your Reflection", "you", "It does everything you do"}};
		for (String[] b : bosses) add(new Entry(Tab.PEOPLE, "person", b[0], "person", b[1], b[3], "", "person/" + (b[2].equals("you") ? "p18" : b[2]), "skin " + b[2] + ", job boss, tall 1.15"));
		one("giant", "g3", "giant", 0, "Giant", "Mostly legs, from down here");
		for (String s : "stag|Glowing stag|It walks ahead of you;whale|Sky whale|It sings through the ground;jelly|Air jellyfish|They only want to look".split(";")) { String[] p = s.split("\\|"); add(new Entry(Tab.PEOPLE, "creature", p[0], "creature", p[1], p[2], "wood/" + p[0], "wood/" + p[0], "")); }
	}
	private static void one(String id, String skin, String job, int gang, String name, String text) { add(new Entry(Tab.PEOPLE, "person", id, "person", name, text, "", "person/" + skin, "skin " + skin + ", job " + job + ", gang " + gang)); }

	private static void add(Entry e) { ALL.add(e); FIRST.putIfAbsent(e.item, e); }
	private static void thing(Tab tab, String folder, String line, String kind) { String[] p = line.split("\\|"); add(new Entry(tab, folder + "_" + p[0], "", kind, p[1], p[2], folder + "/" + p[0], folder + "/" + p[0], "")); }
	private static String s(JsonObject o, String key) { return o.get(key).getAsString(); }

	private static void guns() {
		for (JsonElement e : Data.read("guns").getAsJsonArray()) {
			JsonObject g = e.getAsJsonObject(); String id = s(g, "id"), at = id.equals("chowmein") ? "item/" + id : "gun/" + id;
			String text = "Damage " + g.get("damage") + (g.get("pellets").getAsInt() > 1 ? " × " + g.get("pellets") : "") + ", " + g.get("mag") + " rounds" + (s(g, "text").isEmpty() ? "" : ", " + s(g, "text"));
			add(new Entry(Tab.GUNS, id, "", "gun", s(g, "name"), text, at, at, ""));
		}
		int i = 0;
		for (JsonElement e : Data.read("parts").getAsJsonArray()) { JsonObject p = e.getAsJsonObject(); String id = PARTS[i++]; add(new Entry(Tab.GUNS, "part_" + id, "", "gun part", s(p, "name"), s(p, "slot") + ". " + s(p, "effect"), "part/" + id, "part/" + id, s(p, "slot"))); }
		for (String id : List.of("bat", "knife", "machete", "grenade", "molotov")) add(item(Tab.GUNS, id, ""));
	}

	private static JsonObject data(String id) { for (JsonElement e : Data.read("items").getAsJsonArray()) if (s(e.getAsJsonObject(), "id").equals(id)) return e.getAsJsonObject(); throw new IllegalArgumentException(id); }

	private static Entry item(Tab tab, String id, String variant) {
		JsonObject o = data(id); String text = s(o, "text").isEmpty() ? SAY.getOrDefault(id, "") : s(o, "text"), mesh = id.equals("cart") ? "cart/" + variant : "item/" + id;
		return new Entry(tab, id, variant, s(o, "kind"), s(o, "name"), text, mesh, id.equals("cart") || id.equals("joint") && !variant.isEmpty() ? id + "/" + variant : "item/" + id, s(o, "details"));
	}

	private static void goods() {
		List<JsonObject> flowers = new ArrayList<>();
		for (JsonElement e : Data.read("strains").getAsJsonArray()) if (!e.getAsJsonObject().get("wild").getAsBoolean()) flowers.add(e.getAsJsonObject());
		add(item(Tab.SMOKES, "joint", ""));
		for (JsonObject f : flowers) { Entry j = item(Tab.SMOKES, "joint", s(f, "id")); add(new Entry(j.tab, j.item, j.variant, j.kind, s(f, "name") + " joint", s(f, "text"), j.mesh, j.icon, j.details)); }
		for (JsonElement e : Data.read("items").getAsJsonArray()) {
			String id = s(e.getAsJsonObject(), "id"), kind = s(e.getAsJsonObject(), "kind");
			if (List.of("smoke", "eat", "roll", "bong").contains(kind) && !FOOD.contains(id) && !WILD.contains(id) && !id.equals("joint") && !id.startsWith("yart")) add(item(Tab.SMOKES, id, ""));
		}
		for (String b : List.of("yart", "yartpen")) add(item(Tab.YARTS, b, ""));
		for (String b : List.of("yart", "yartpen")) { Entry y = item(Tab.YARTS, b, "bluedream"); add(new Entry(y.tab, b, "bluedream", y.kind, y.name + ", Blue Dream", y.text, y.mesh, y.icon, y.details)); }
		for (JsonObject f : flowers) { Entry c = item(Tab.YARTS, "cart", s(f, "id")); add(new Entry(c.tab, c.item, c.variant, c.kind, s(f, "name") + " cart", s(f, "text"), c.mesh, c.icon, c.details)); }
		for (String id : DISHES) add(item(Tab.FOOD, id, ""));
		for (String id : List.of("nightjar", "nightroll", "porch", "hush")) add(item(Tab.DEALER, id, ""));
	}

	private static void vehicles() {
		for (JsonElement e : Data.read("vehicles").getAsJsonObject().getAsJsonArray("vehicles")) {
			JsonObject v = e.getAsJsonObject(); String id = s(v, "id");
			add(new Entry(Tab.VEHICLES, "vehicle_" + id, "", v.get("notes").toString().contains("motorbike") ? "motorbike" : "car", s(v, "name"), s(v, "text"), "vehicle/" + id, "vehicle/" + id, ""));
		}
	}

	/** The first entry of a registered item. Null when there is none. */
	public static Entry of(String item) { return FIRST.get(item); }
	public static Entry of(String item, String variant) { for (Entry e : ALL) if (e.item.equals(item) && e.variant.equals(variant)) return e; return of(item); }
	/** Each registered item once. */
	public static Collection<Entry> items() { Map<String, Entry> all = new LinkedHashMap<>(); for (Entry e : ALL) all.putIfAbsent(e.item, e); return all.values(); }

	/** "puffs 9, acts as cigarette, forever" as a map: puffs=9, acts=cigarette, forever="". */
	public static Map<String, String> details(String line) {
		Map<String, String> all = new HashMap<>();
		for (String p : line.split(", ")) { String[] w = p.replace("acts as", "acts").split(" ", 2); all.put(w[0], w.length > 1 ? w[1] : ""); }
		return all;
	}

	/** For tools/items.mjs. */
	public static void main(String[] args) { for (Entry e : ALL) System.out.println(String.join("\t", e.item, e.variant, e.kind, e.icon, e.mesh)); }
}
