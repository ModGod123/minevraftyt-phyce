package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.world.*;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Sandbox and Trippy walk: nothing to finish. Minecraft's own save keeps where you are and what you carry. */
final class FreeGame extends Game {
	private static final Map<String, Integer> WALK_POCKETS = new LinkedHashMap<>();
	static { WALK_POCKETS.put("joint", 5); WALK_POCKETS.put("shrooms", 3); WALK_POCKETS.put("lsd", 2); WALK_POCKETS.put("nitrous", 3); WALK_POCKETS.put("bong", 1); }

	FreeGame(MinecraftServer server, Mode mode) { super(server, mode); }

	private boolean walk() { return mode == Mode.WALK; }

	@Override void build() { server.clockManager().setPaused(clock(), walk()); if (!walk()) { Home.build(level); ShopRoom.build(level); } }
	/** The shop door you came in by. */
	private Shops.Door from = Shops.DOORS.getFirst(); 
	@Override void place() {
		if (walk()) { stand(new Vec3(Woods.path(0), CityGenerator.STREET + Woods.hill(Woods.path(0), 0), 0), (float) Woods.heading(0)); fly(); pockets(); return; }
		if (progress().flag("begun") > 0) return;
		progress().flags.put("begun", 1); progress().money = 60; hour(15); player.getInventory().clearContent(); stand(new Vec3(0.5, CityGenerator.STREET, 48.5), 180); store();
	}
	/** The walk's ground is drawn, not built: the client walks on the sums, and here nothing may pull you down. */
	private void fly() { player.getAbilities().mayfly = true; player.getAbilities().flying = true; player.onUpdateAbilities(); }

	private void pockets() {
		player.getInventory().clearContent();
		WALK_POCKETS.forEach((id, n) -> { ItemStack one = Kit.stack(Catalog.of(id)); if (one.getMaxStackSize() == 1) for (int i = 0; i < (id.equals("bong") ? 1 : n); i++) player.getInventory().add(one.copy()); else player.getInventory().add(one.copyWithCount(n)); });
	}

	@Override Stage perform() { return null; }
	@Override int steps(int act) { return 0; }
	@Override Progress before(int act) { return mode.read.apply(null); }
	@Override void loaded() { if (!walk()) Town.now = new Town(level, player, true, n -> progress().money += n); }
	@Override void wake() { if (walk()) place(); else stand(new Vec3(0.5, CityGenerator.STREET, 48.5), 180); }

	/** What F does in the city. */
	@Override List<Prompt> room() {
		List<Prompt> can = new ArrayList<>(); if (walk() || player.isPassenger()) return can;
		Vec3 me = player.position(); int shop = ShopRoom.inside(me);
		if (Home.inside(me)) { can.add(new Prompt(Home.DOOR, 1.8, "Go outside", 0, true, () -> through(Home.OUTSIDE, 90))); can.add(new Prompt(Home.COUCH, 2.6, "Sit down", 0, true, this::sit)); return can; }
		if (shop >= 0) { can.add(new Prompt(ShopRoom.door(shop), 2.2, "Go outside", 0, true, () -> through(new Vec3(from.x() + 0.5 + from.nx() * 2, CityGenerator.STREET, from.z() + 0.5 + from.nz() * 2), from.nx() > 0 ? -90 : from.nx() < 0 ? 90 : from.nz() > 0 ? 0 : 180))); can.add(new Prompt(ShopRoom.till(shop), 3, "Buy something", 0, true, () -> offer(shop, -1))); return can; }
		can.add(new Prompt(Home.RED_DOOR, 2.6, "Go home", 0, false, () -> through(Home.ENTER, -90)));
		for (Shops.Door d : Shops.DOORS) if (Math.abs(d.x() - me.x) < 5 && Math.abs(d.z() - me.z) < 5) can.add(new Prompt(new Vec3(d.x() + 0.5 + d.nx() * 0.6, CityGenerator.STREET + 1, d.z() + 0.5 + d.nz() * 0.6), 3, "Go into " + d.sign(), 0, true, () -> { from = d; keeper(d.kind()); through(ShopRoom.enter(d.kind()), 180); }));
		for (Car c : level.getEntitiesOfClass(Car.class, player.getBoundingBox().inflate(5), c -> c.tilt() == 0 && !c.isRemoved())) can.add(new Prompt(c.position().add(0, 0.9, 0), 3.6, c.driven() ? "Take the car" : "Get in", 0, true, () -> c.enter(player)));
		for (Folk f : level.getEntitiesOfClass(Folk.class, player.getBoundingBox().inflate(3), f -> f.isAlive() && !f.isPassenger())) {
			Vec3 at = f.position().add(0, 1.3, 0);
			if (f.job == Folk.Job.WIZARD) can.add(new Prompt(at, 2.6, "Ask the wizard", 0.6, true, () -> gifts(f)));
			else if (f.who.startsWith("dealer")) { int n = Integer.parseInt(f.who.substring(6)); can.add(new Prompt(at, 2.6, "Buy from " + Shops.DEALERS.get(n), 0, true, () -> offer(-1, n))); }
			else if (f.mood().equals("hands")) can.add(new Prompt(at, 2.4, "Take what they have", 1, true, () -> { progress().money += 5 + player.getRandom().nextInt(45); f.flee(player.position()); Town.trouble(player, 0.7); }));
			else if (f.job != Folk.Job.SWAT && f.foe() == null && !f.fallen() && player.getMainHandItem().isEmpty()) can.add(new Prompt(at, 2.2, "Talk", 0, true, () -> { f.face(player.position()); tell("caption", json("text", words(f), "s", 4.5)); }));
		}
		return can;
	}
	private void through(Vec3 to, float yaw) { tell("black", json()); stand(to, yaw); }
	private void sit() { Seat s = new Seat(Kit.SEAT, level); s.snapTo(Home.COUCH.x, Home.COUCH.y - 0.2, Home.COUCH.z, 0, 0); level.addFreshEntity(s); player.startRiding(s, true, true); }
	/** Whoever stands behind the counter. */
	private void keeper(int kind) { if (!level.getEntitiesOfClass(Folk.class, new net.minecraft.world.phys.AABB(ShopRoom.clerk(kind), ShopRoom.clerk(kind)).inflate(3), Folk::isAlive).isEmpty()) return; Folk f = Town.now.spawn(Folk.Job.PASSER, -1, kind == 2 ? "cook" : "clerk", ShopRoom.clerk(kind)); f.mood("keep"); f.who = "clerk"; f.setYRot(0); f.setYBodyRot(0); f.setYHeadRot(0); }

	private static final String[] SMALL = {"Nice shoes. Whose are they?", "You’re standing where the bus stops.", "I dreamt about this street. It was longer.", "Don’t look up. There’s a pigeon with a plan.", "Is it Tuesday? It feels like it’s been Tuesday.", "They changed the lights. Now they hum in tune.", "I’d stay and talk, but I’m late for sitting down.", "Somebody’s been painting over the numbers again."};
	private String words(Folk f) {
		for (Goods.Buyer b : Goods.PEOPLE) if (b.id().equals(f.who)) return b.name() + ": " + b.hi(); for (Goods.Drifter d : Goods.DRIFTERS) if (d.id().equals(f.who)) return d.name() + ": " + d.hi(); for (Goods.Seller s : Goods.CREW) if (s.id().equals(f.who)) return s.name() + ". " + s.about();
		return f.job == Folk.Job.COP ? "Move along." : f.job == Folk.Job.GANG ? Town.GANGS.get(f.gang).name() + ". Keep walking." : SMALL[Math.floorMod(f.getId(), SMALL.length)];
	}

	// Buying

	private List<Shops.Shelf> shelves(int shop, int dealer) { return shop >= 0 ? Shops.SHELVES.get(shop) : Shops.dealer(dealer, server.clockManager().getInstance(clock()).totalTicks() / 24000); }
	private void offer(int shop, int dealer) {
		JsonArray all = new JsonArray(); for (Shops.Shelf s : shelves(shop, dealer)) { JsonArray goods = new JsonArray(); for (Shops.Good g : s.goods()) goods.add(json("item", g.item(), "name", g.name(), "price", g.price(), "n", g.n())); JsonObject o = json("name", s.name()); o.add("goods", goods); all.add(o); }
		JsonObject o = json("shop", shop, "dealer", dealer, "title", shop >= 0 ? from.sign() : Shops.DEALERS.get(dealer)); o.add("shelves", all); tell("shop", o);
	}
	private void buy(JsonObject o) {
		int shop = o.get("shop").getAsInt(), dealer = o.get("dealer").getAsInt(); if (shop < -1 || shop >= Shops.SHELVES.size() || shop < 0 && (dealer < 0 || dealer >= Shops.DEALERS.size())) return;
		if (shop >= 0 ? ShopRoom.inside(player.position()) != shop : player.position().distanceTo(CityGenerator.dealer(dealer)) > 9) return;
		List<Shops.Shelf> all = shelves(shop, dealer); int s = o.get("shelf").getAsInt(), n = o.get("n").getAsInt(); if (s < 0 || s >= all.size() || n < 0 || n >= all.get(s).goods().size()) return;
		Shops.Good g = all.get(s).goods().get(n); if (progress().money < g.price()) { tell("toast", json("text", "Not enough money")); return; }
		progress().money -= g.price(); String[] id = g.item().split("/"); ItemStack i = Kit.stack(Catalog.of(id[0], id.length > 1 ? id[1] : ""));
		for (int k = 0; k < g.n(); k++) { ItemStack one = i.copy(); if (!player.getInventory().add(one)) player.drop(one, false, net.minecraft.util.Prediction.SERVER_ONLY); }
		sound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, player.position()); if (dealer >= 0) Town.trouble(player, Town.watched() ? 0.4 : 0);
	}
	/** The twelve by their fires, once you are near enough to see them. */
	private void dealers() {
		for (int n = 0; n < Shops.DEALERS.size(); n++) { Vec3 at = CityGenerator.dealer(n); if (at.distanceTo(player.position()) > 90 || !level.isLoaded(net.minecraft.core.BlockPos.containing(at))) continue; String who = "dealer" + n; if (level.getEntitiesOfClass(Folk.class, new net.minecraft.world.phys.AABB(at, at).inflate(12), f -> f.who.equals(who)).isEmpty()) { Folk f = Town.now.spawn(Folk.Job.PASSER, -1, "dealer", at); f.mood("keep"); f.who = who; f.face(at.add(-1, 0, 1)); } }
	}

	private static final List<String> GIFTS = List.of("joint", "shrooms", "lsd", "nitrous", "blunt", "edible");
	private void gifts(Folk f) {
		for (int i = 0; i < 3; i++) { String id = GIFTS.get(player.getRandom().nextInt(GIFTS.size())); if (Catalog.of(id) != null) player.getInventory().add(Kit.stack(Catalog.of(id))); }
		level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, f.getX(), f.getY() + 1, f.getZ(), 40, 0.3, 0.8, 0.3, 0.02); f.discard();
	}
	@Override void show(JsonObject hud) {}
	@Override void every(double dt) { if (walk()) { if (!player.getAbilities().flying) fly(); } else if (player.tickCount % 40 == 0) dealers(); }
	@Override boolean hears(String about, JsonObject o) { if (about.equals("fresh") && !walk()) { progress().flags.remove("begun"); Highs.of(player).body.clear(); player.setHealth(20); Town.now.calm(); place(); return true; } if (about.equals("buy") && !walk()) { buy(o); return true; } if (!about.equals("hour") || !walk()) return false; hour(Goods.clamp(o.get("h").getAsDouble(), 0, 24)); return true; }
	@Override public void leave(ServerPlayer p) { store(); super.leave(p); }
}
