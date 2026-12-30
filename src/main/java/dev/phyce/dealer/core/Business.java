package dev.phyce.dealer.core;

import java.util.*;

/** The rules of the trade, applied to one save. Whoever calls this has already checked distance. */
public final class Business {
	public enum Deed { NO, SOLD, REFUSED, LEFT }
	/** What came of an offer. say is the verdict; wanted means somebody called the police. */
	public record Sale(Deed deed, String say, int money, boolean wanted) {}
	/** named is the id of a buyer they told you about, or null. */
	public record Street(int money, String named) {}
	/** The one thing a pot needs, in the order it is offered. */
	public enum Need { PLANT, NO_SEEDS, CUT, BRUSH, WATER, FEED, PINCH, NOTHING }

	private static final Sale NO = new Sale(Deed.NO, "", 0, false);

	private final Deal d;
	private final Random random;
	/** No random orders or moths while the story is talking. */
	public boolean quiet;
	private double moths;

	public Business(Deal deal, Random random) { d = deal; this.random = random; moths = mothWait(); }

	private double between(double a, double b) { return a + random.nextDouble() * (b - a); }
	private double mothWait() { return between(110, 240); }

	/** Raw hours: the script calls it night from 19:00 to 6:00. */
	public boolean night() { return d.hour >= 19 || d.hour < 6; }

	public boolean unlocked(String product) {
		return switch (product) { case "porch" -> d.flag("porch") > 0; case "nightroll" -> d.flag("rolls") > 0; case "hush" -> d.up.contains("press"); default -> true; };
	}

	public void tick(double dt) {
		for (Pot p : d.pots) {
			p.grow(dt, d.up.contains("lamp"), d.up.contains("drip"));
			if (p.bug > 0) p.bug = Math.min(1, p.bug + 0.7 * dt / 40);
		}
		if (d.flag("supply") > 0 && !quiet && (moths -= dt) <= 0) {
			moths = mothWait();
			List<Pot> at = d.pots.stream().filter(p -> p.crop != null && p.bug == 0 && p.g > 0.15 && p.g < 0.95).toList();
			if (!at.isEmpty()) at.get(random.nextInt(at.size())).bug = 0.3;
		}
		d.heat = Math.max(0, d.heat - 0.004 * dt);
		for (Goods.Buyer who : Goods.PEOPLE) {
			Deal.Person p = d.people.get(who.id());
			p.wait = Math.max(0, p.wait - dt);
			if (p.want != null) { if (!p.want.hold && (p.want.t += dt) > 270) gone(p); }
			else if (p.known && p.wait == 0 && !quiet) {
				List<String> any = Goods.PRODUCTS.keySet().stream().filter(this::unlocked).toList();
				String id = unlocked(who.likes()) && random.nextDouble() < 0.7 ? who.likes() : any.get(random.nextInt(any.size()));
				order(who.id(), id, 1 + (int) (random.nextDouble() * (1.4 + p.rel / 24)), false);
			}
		}
		for (Deal.Drifter x : d.drift.values()) if ((x.t += dt) >= 75) { x.t = 0; x.cash = Math.max(x.cash, Math.min(26, x.cash + 2 + random.nextInt(6))); }
		sellers(dt);
		if (stuck()) d.seeds = 2;
	}

	private void gone(Deal.Person p) { p.want = null; p.wait = between(55, 135); }

	private void sellers(double dt) {
		for (Goods.Seller c : Goods.CREW) {
			Deal.Crew w = d.crew.get(c.id());
			if (!w.on) continue;
			w.t += dt;
			while (w.t >= c.pace()) {
				w.t -= c.pace();
				var pile = Collections.max(w.stock.entrySet(), Comparator.comparingInt(e -> e.getValue().n()));
				if (pile.getValue().n() == 0) { w.t = 0; break; }
				w.till += (int) Math.round(Goods.worth(pile.getKey(), pile.getValue().q(), 0, false) * (1 - c.cut()));
				pile.setValue(pile.getValue().less(1));
			}
		}
	}

	/** True when there is no way left to earn a dollar. */
	private boolean stuck() {
		return d.money < 15 && d.seeds == 0 && d.raw.n() == 0 && d.flag("cuttings") == 0 && d.pots.stream().allMatch(p -> p.crop == null)
			&& d.goods.values().stream().allMatch(l -> l.n() == 0)
			&& d.crew.values().stream().allMatch(c -> c.till == 0 && c.stock.values().stream().allMatch(l -> l.n() == 0));
	}

	// Buyers

	public void order(String who, String product, int n, boolean hold) {
		Deal.Person p = d.people.get(who); p.wait = 0;
		p.want = new Deal.Want(product, Math.min(9, n), random.nextDouble(), hold);
	}

	/** What the buyer thinks one piece of what they asked for is worth. */
	public double fair(String who) {
		Deal.Person p = d.people.get(who);
		return Goods.worth(p.want.id, d.goods.get(p.want.id).q(), p.rel, likes(who).equals(p.want.id));
	}

	private static String likes(String who) { return Goods.PEOPLE.stream().filter(b -> b.id().equals(who)).findFirst().orElseThrow().likes(); }

	/** Asks for this much for each piece. */
	public Sale offer(String who, int price) {
		Deal.Person p = d.people.get(who);
		if (p == null || p.want == null || p.wait > 0 || price < 0) return NO;
		Lot have = d.goods.get(p.want.id); int n = p.want.n;
		if (have.n() < n) return NO;
		Goods.Verdict v = Goods.verdict(price, fair(who), p.want.mood);
		p.rel = Goods.clamp(p.rel + v.rel(), 0, 100);
		if (!v.ok()) {
			if (++p.want.no < 3) return new Sale(Deed.REFUSED, v.say(), 0, false);
			if (p.want.hold) p.want.no = 0; else p.want = null;
			p.wait = 150;
			return new Sale(Deed.LEFT, v.say(), 0, false);
		}
		String id = p.want.id; int money = n * price;
		d.goods.put(id, have.less(n)); earn(money);
		d.count("sold", n); if (id.equals("porch")) d.count("porch", n);
		d.rep += n * (0.5 + have.q() * 0.6);
		p.rel = Goods.clamp(p.rel + Math.round((have.q() - 0.4) * 12), 0, 100);
		gone(p);
		d.heat = Math.min(3, d.heat + n * 0.05 * (night() ? 0.5 : 1) * (d.flag("dell") > 0 ? 0.6 : 1));
		boolean wanted = d.heat > 1;
		if (wanted) d.heat = 0;
		return new Sale(Deed.SOLD, v.say(), money, wanted);
	}

	private void earn(int money) { d.money += money; d.count("earned", money); }

	/** A free taste for somebody who doesn't know you yet. */
	public boolean taste(String who, String product) {
		Deal.Person p = d.people.get(who); Lot have = d.goods.get(product);
		if (p == null || p.known || have == null || have.n() == 0) return false;
		d.goods.put(product, have.less(1));
		p.known = true; p.rel = Math.round(8 + have.q() * 26); d.rep += 2;
		return true;
	}

	/** One piece to somebody sleeping out, sold for what they have or given. Null when it can't be done. */
	public Street street(String who, String product, boolean gift) {
		Deal.Drifter x = d.drift.get(who); Lot have = d.goods.get(product);
		if (x == null || have == null || have.n() == 0 || !gift && x.cash <= 0) return null;
		int money = gift ? 0 : Goods.pittance(product, have.q(), x.cash);
		d.goods.put(product, have.less(1)); x.cash -= money; earn(money); d.count("street", 1);
		x.rel = Math.min(100, x.rel + (gift ? 12 : 3));
		String named = null;
		if (gift && ++x.given % 3 == 0) {
			List<String> strangers = d.people.entrySet().stream().filter(e -> !e.getValue().known).map(Map.Entry::getKey).toList();
			if (!strangers.isEmpty()) d.people.get(named = strangers.get(random.nextInt(strangers.size()))).known = true;
		}
		return new Street(money, named);
	}

	// Sellers

	/** Hands over up to n pieces. Returns how many. */
	public int give(String seller, String product, int n) {
		Deal.Crew w = d.crew.get(seller); Lot have = d.goods.get(product);
		if (w == null || !w.on || have == null || n <= 0) return 0;
		int k = Math.min(n, have.n());
		d.goods.put(product, have.less(k)); w.stock.put(product, w.stock.get(product).mix(k, have.q()));
		if (k > 0) d.flags.put("fed_" + seller, 1);
		return k;
	}

	public int collect(String seller) {
		Deal.Crew w = d.crew.get(seller);
		if (w == null) return 0;
		int money = w.till; w.till = 0; earn(money); d.count("taken", money);
		return money;
	}

	/** The gang got there first: that seller's goods and takings are gone. */
	public void raided(String seller) { Deal.Crew w = d.crew.get(seller); w.till = 0; w.stock.replaceAll((k, v) -> Lot.NONE); }

	// The back room

	public Need need(int pot) {
		Pot p = d.pots.get(pot);
		if (p.crop == null) return d.seeds > 0 || d.flag("cuttings") > 0 ? Need.PLANT : Need.NO_SEEDS;
		if (p.g >= 1) return Need.CUT;
		if (p.bug > 0) return Need.BRUSH;
		if (p.w < 0.72) return Need.WATER;
		if (!p.fed && d.feed > 0) return Need.FEED;
		return !p.pinch && p.g >= 0.35 && p.g <= 0.85 ? Need.PINCH : Need.NOTHING;
	}

	/** Does the one thing the pot needs. */
	public boolean tend(int pot) {
		if (pot < 0 || pot >= d.pots.size()) return false;
		Pot p = d.pots.get(pot);
		switch (need(pot)) {
			case PLANT -> {
				if (d.flag("cuttings") > 0) { d.flags.merge("cuttings", -1, Integer::sum); p.plant("old", 1); }
				else { d.seeds--; p.plant("nightjar", d.flags.remove("quick") != null ? 9 : 1); }
			}
			case CUT -> { Lot leaf = p.cut(d.up.contains("blades")); d.raw = d.raw.mix(leaf.n(), leaf.q()); d.count("cut", 1); p.clear(); }
			case BRUSH -> p.bug = 0;
			case WATER -> p.w = 1;
			case FEED -> { d.feed--; p.fed = true; }
			case PINCH -> p.pinch = true;
			default -> { return false; }
		}
		return true;
	}

	public void sleep() {
		d.hour = night() ? 8 : 20;
		for (int i = 0; i < 75; i++) for (Pot p : d.pots) p.grow(1, d.up.contains("lamp"), d.up.contains("drip"));
		for (Deal.Person p : d.people.values()) p.wait = Math.max(0, p.wait - 90);
		sellers(160);
		d.heat = 0;
	}

	public boolean buy(String what) {
		Goods.Supply s = Goods.SUPPLY.stream().filter(x -> x.id().equals(what)).findFirst().orElse(null);
		if (s == null || d.money < s.price() || s.max() > 0 && (what.equals("pot") ? d.pots.size() >= s.max() : d.up.contains(what))) return false;
		d.money -= s.price();
		switch (what) {
			case "seeds" -> d.seeds += s.n();
			case "sugar" -> d.sugar += s.n();
			case "feed" -> d.feed += s.n();
			case "pot" -> d.pots.add(new Pot());
			default -> d.up.add(what);
		}
		return true;
	}

	// The long table

	/** Every cut leaf becomes a bag. */
	public boolean trimmed(double score) {
		if (d.raw.n() == 0) return false;
		d.add("nightjar", d.raw.n(), Scoring.TRIM.quality(d.raw.q(), score)); d.count("made", d.raw.n()); d.raw = Lot.NONE;
		return true;
	}

	public boolean rolled(double score) { return make(1, 0, "nightroll", 3, Scoring.ROLL, score, "rolled"); }

	public boolean pressed(double score) { return make(2, 1, "hush", 8, Scoring.PRESS, score, "hush"); }

	private boolean make(int bags, int sugar, String product, int n, Scoring job, double score, String counter) {
		Lot leaf = d.goods.get("nightjar");
		if (leaf.n() < bags || d.sugar < sugar) return false;
		d.goods.put("nightjar", leaf.less(bags)); d.sugar -= sugar;
		d.add(product, n, job.quality(leaf.q(), score)); d.count(counter, n);
		return true;
	}

	/** Knocked out or arrested: 12% of the cash and 30% of the bags are gone. */
	public void knockedOut() {
		d.money -= (int) Math.round(d.money * 0.12);
		d.goods.replaceAll((k, l) -> l.less((int) Math.round(l.n() * 0.3)));
	}
}
