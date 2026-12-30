package dev.phyce.core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Everything Dealer Mode trades in, from Appendix B. All of it is invented for this game. */
public final class Goods {
	private Goods() {}

	public record Product(String id, String name, int fair, int color, String about) {}
	/** kind is the original's character model; the mod maps it to a look. */
	public record Buyer(String id, String name, String kind, String likes, String about, String hi) {}
	/** cut is what they keep; pace is seconds for each sale. */
	public record Seller(String id, String name, String kind, int gang, double cut, int pace, String about) {}
	public record Drifter(String id, String name, String kind, boolean sit, String about, String hi) {}
	/** max is 0 when there is no limit. */
	public record Supply(String id, String name, int n, int price, int max, String about) {}
	public record Verdict(boolean ok, String say, int rel) {}

	public static final Map<String, Product> PRODUCTS = new LinkedHashMap<>();
	static {
		for (Product p : List.of(
			new Product("nightjar", "Nightjar", 22, 0x4fd0a0, "A black-green leaf that only opens in the dark. People buy it for the quiet."),
			new Product("porch", "Porchlights", 17, 0xffae3a, "Small orange caps that come up under buzzing streetlights. Best picked after dark."),
			new Product("nightroll", "Night rolls", 13, 0x8fe3b0, "Nightjar rolled in its own leaf, three to a bag. The same evening, for nearly twice the money."),
			new Product("hush", "Hush", 36, 0xff7fa8, "Hard candy pressed with nightjar syrup. One, and the room turns down."))) PRODUCTS.put(p.id(), p);
	}

	/** People who buy. */
	public static final List<Buyer> PEOPLE = List.of(
		new Buyer("wren", "Wren", "f1", "nightjar", "Paints signs. Hears them too.", "“The letters hum when I’m tired. Yours stops them.”"),
		new Buyer("pell", "Mr. Pell", "m6", "nightjar", "Piano tuner, retired. Mostly.", "“Your grandmother gave me an extra leaf at Christmas. I mention it in passing.”"),
		new Buyer("tamsin", "Tamsin", "f3", "porch", "Drives the night tram.", "“Quick, I’ve left forty people on the tram.”"),
		new Buyer("ozzie", "Ozzie Lune", "m3", "nightjar", "Sells telescopes nobody can afford.", "“The sky’s too loud lately. Don’t you find?”"),
		new Buyer("bea", "Bea", "f4", "hush", "Judges cake competitions.", "“I’ll know if you changed the sugar.”"),
		new Buyer("grist", "Grist", "m5", "porch", "Paints houses the wrong color on purpose.", "“Got the orange ones? My ladder’s been talking.”"),
		new Buyer("lark", "The Larks", "f2", "hush", "One of a pair. The other one never comes.", "“We’ll take it. She says hello.”"),
		new Buyer("hollis", "Hollis", "m1", "nightjar", "Night watchman at an empty building.", "“Nothing happened again. All night, nothing happened.”"),
		new Buyer("dove", "Professor Dove", "m4", "porch", "Gives one lecture, over and over.", "“Purely for the slides, you understand.”"),
		new Buyer("mina", "Mina", "f5", "hush", "Swims before the sun is up.", "“Two for me. One for the water.”"),
		new Buyer("arlo", "Arlo", "m2", "nightjar", "Learning to be a ventriloquist. Not well.", "“He wants it,” says Arlo, pointing at his own hand."),
		new Buyer("quist", "Mrs. Quist", "f4", "hush", "Owns eleven clocks and trusts none.", "“You’re late. Or I’m early. Give it here either way.”"));

	/** People who sell for you, one to a corner. */
	public static final List<Seller> CREW = List.of(
		new Seller("bus", "Bus", "m2", 0, 0.2, 26, "Used to drive the 14. Knows every stop and everybody on it."),
		new Seller("cricket", "Cricket", "f3", 1, 0.25, 20, "Sells umbrellas when it’s dry. People buy them."),
		new Seller("coat", "Two-Coat", "g3", 2, 0.3, 17, "Always cold. Has never once been searched properly."),
		new Seller("pilar", "Miss Pilar", "f2", 3, 0.25, 15, "Taught half this city to dance. The other half owes her money."));

	/** People with nowhere to be. They have very little on them, and will take anything. */
	public static final List<Drifter> DRIFTERS = List.of(
		new Drifter("ferris", "Ferris", "m6", true, "Used to tune the clocks in the station.", "“I’ve got a bit. Don’t look at it like that. It’s a bit.”"),
		new Drifter("nell", "Old Nell", "f4", false, "Talks to the pigeons. Wins.", "“Whatever’s going, love. I’m not proud and I’m not fussy.”"),
		new Drifter("captain", "The Captain", "m4", true, "Says the ship leaves tonight. It has been tonight for a while.", "“Permission to come aboard with what I have in my pocket.”"),
		new Drifter("jonah", "Jonah", "m5", false, "Slept in every park in the city. Has a ranking.", "“It’s cold and I counted it twice.”"),
		new Drifter("birdie", "Birdie", "f1", true, "Knits. Mostly scarves. Mostly one scarf.", "“I can do you a sock and some of this.”"),
		new Drifter("moth", "Moth Eddie", "m3", false, "Never far from a lamp.", "“You smell like Odile’s. She used to slip me the crooked ones.”"),
		new Drifter("gus", "Gus", "m6", true, "Two winters under the same bridge. There is no bridge.", "“That’s everything. I turned them out. See?”"),
		new Drifter("sal", "Sal", "m1", false, "Was somebody’s accountant.", "“I’ve run the numbers. The number is small.”"),
		new Drifter("peg", "Peg", "f4", true, "Has a cart. Nobody touches the cart.", "“Not the cart. Ask me anything but the cart.”"),
		new Drifter("dov", "Dov", "m5", false, "Whistles one tune. It’s nearly right.", "“Any of it. The bent ones. The ones from the floor.”"));

	/** What Nadia brings in the hearse. */
	public static final List<Supply> SUPPLY = List.of(
		new Supply("seeds", "Nightjar seeds", 3, 15, 0, "Three to a paper, already in soil."),
		new Supply("sugar", "Sugar and color", 1, 18, 0, "Enough for one pan of Hush."),
		new Supply("feed", "Plant food", 4, 24, 0, "One scoop for each plant, once. It grows faster and sells better."),
		new Supply("pot", "Another pot", 1, 70, 6, "There is room for six on the bench."),
		new Supply("lamp", "Better lamps", 1, 180, 1, "Purple ones. Everything grows half as fast again."),
		new Supply("drip", "Drip line", 1, 260, 1, "The pots water themselves."),
		new Supply("blades", "Odile’s good scissors", 1, 140, 1, "More leaf left on the leaf. Every batch gives two more."));

	static double clamp(double x) { return clamp(x, 0, 1); }

	public static double clamp(double x, double a, double b) { return Math.min(b, Math.max(a, x)); }

	/** What one person thinks a thing is worth: better goods and better friends pay more. */
	public static double worth(String id, double q, double rel, boolean liked) {
		return PRODUCTS.get(id).fair() * (0.62 + 0.72 * clamp(q)) * (1 + clamp(rel, 0, 100) / 260) * (liked ? 1.12 : 1);
	}

	/** How a price goes down. mood, 0 to 1, is how much patience they have today. */
	public static Verdict verdict(double price, double fair, double mood) {
		double r = price / fair;
		if (r <= 0.8) return new Verdict(true, "A gift", 5);
		if (r <= 1.04) return new Verdict(true, "Fair", 3);
		if (r <= 1.06 + mood * 0.22) return new Verdict(true, "Steep", -1);
		return r > 1.6 ? new Verdict(false, "An insult", -8) : new Verdict(false, "Too much", -3);
	}

	/** What the price tag says before you ask. The middle band is a guess. */
	public static String smell(double price, double fair) {
		double r = price / fair;
		return r <= 0.8 ? "A gift" : r <= 1.04 ? "Fair" : r <= 1.28 ? "Steep. They might walk" : r <= 1.6 ? "Too much" : "An insult";
	}

	/** What somebody sleeping out pays for one of something: a bit over a third, and never more than they have. */
	public static int pittance(String id, double q, int cash) {
		return Math.min(cash, Math.max(2, (int) Math.round(PRODUCTS.get(id).fair() * 0.4 * (0.7 + 0.6 * clamp(q)))));
	}

	private static final int[] RANK_AT = {0, 12, 30, 55, 90, 140};
	private static final String[] RANK = {"Nobody", "Somebody’s grandchild", "The flower person", "A name", "The name", "Weather"};

	public static String rank(double rep) {
		int i = RANK.length - 1;
		while (i > 0 && rep < RANK_AT[i]) i--;
		return RANK[i];
	}
}
