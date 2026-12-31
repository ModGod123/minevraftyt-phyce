package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.world.CityGenerator;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.*;

/** What the dev menu's buttons do in the world. The switches and sliders are {@link Rules}, which the world reads by itself. */
final class Dev {
	private Dev() {}
	private static final String MINE = "phyce_spawned";

	static Town town(Game g) { if (Town.now == null) Town.now = new Town(g.level, g.player, false, n -> g.progress().money += n); return Town.now; }

	/** True when it knew the word. */
	static boolean hears(Game g, String about, JsonObject o) {
		ServerPlayer p = g.player; ServerLevel level = g.level; Town town = town(g); RandomSource r = p.getRandom(); Car car = p.getVehicle() instanceof Car c ? c : null;
		if (about.equals("tune")) { if (car != null) if (o.has("setup")) for (JsonElement s : Data.read("vehicles").getAsJsonObject().getAsJsonArray("setups")) { if (s.getAsJsonObject().get("name").equals(o.get("setup"))) car.setup(s.getAsJsonObject().getAsJsonObject("changes")); } else if (o.get("k").getAsString().equals("paint")) car.paint(o.get("v").getAsInt()); else car.tune(o.get("k").getAsString(), o.get("v")); return true; }
		// The driver's own computer says how hard it ran into something; which side that was is known here.
		if (about.equals("hit")) { if (car != null) { double a = Math.toRadians(car.getYRot()), f = Goods.clamp(o.get("f").getAsDouble(), 0, 9); car.crash(level, car.position().add(-Math.sin(a) * 2, 0, Math.cos(a) * 2), f, null); } return true; }
		if (!about.equals("do")) return false;
		int n = o.has("n") ? o.get("n").getAsInt() : 0; String id = o.has("id") ? o.get("id").getAsString() : "";
		switch (o.get("a").getAsString()) {
			// 1 Items
			case "give" -> give(p, Catalog.of(id, o.has("v") ? o.get("v").getAsString() : ""));
			case "all" -> { for (Catalog.Entry e : Catalog.ALL) if (Set.of(Catalog.Tab.GUNS, Catalog.Tab.SMOKES, Catalog.Tab.YARTS).contains(e.tab()) && e.variant().isEmpty() && !e.kind().equals("gun part") && p.getInventory().countItem(Kit.ITEMS.get(e.item())) == 0) give(p, e); }
			// 2 Cheats
			case "heal" -> { p.setHealth(p.getMaxHealth()); p.clearFire(); p.removeAllEffects(); }
			case "money" -> g.progress().money = Math.max(0, n == 0 ? 0 : g.progress().money + n);
			case "clear" -> town.heat.set(0);
			case "creative" -> p.setGameMode(p.isCreative() ? GameType.ADVENTURE : GameType.CREATIVE);
			// 3 Go to
			case "go" -> { double x = o.get("x").getAsDouble(), z = o.get("z").getAsDouble(); go(g, x, o.has("y") ? CityGenerator.STREET + o.get("y").getAsDouble() : ground(level, x, z), z); }
			// 4 Gun feel
			case "part" -> { ItemStack s = p.getMainHandItem(); if (s.getItem() instanceof Gun) GunPart.toggle(s, id); }
			// 5 Vehicles
			case "spawn" -> spawn(g, id, o.get("paint").getAsInt(), o.get("where").getAsString(), Math.clamp(n, 1, 12));
			case "garage" -> { level.getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(80), c -> c.entityTags().contains("phyce_garage")).forEach(Entity::discard); Car c = make(level, id, o.get("paint").getAsInt(), town.near(7), p.getYRot() + 125, "phyce_garage"); if (o.get("in").getAsBoolean()) p.startRiding(c, true, true); }
			case "take" -> { for (Car c : level.getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(80), c -> c.entityTags().contains("phyce_garage"))) if (n == 1) { c.removeTag("phyce_garage"); c.addTag(MINE); p.startRiding(c, true, true); } else c.discard(); }
			case "repair" -> { if (car != null) car.repair(); }
			case "upright" -> { if (car != null) car.upright(); }
			case "launch" -> { if (car != null) car.jolt(new Vec3(0, 1.5, 0)); }
			case "blow" -> { if (car != null) car.blow(p); }
			case "repairs" -> { for (Car c : town.cars(300)) c.repair(); }
			case "remove" -> { for (Entity e : level.getAllEntities()) if (e instanceof Car c && c.entityTags().contains(MINE) || e instanceof Folk f && f.entityTags().contains(MINE)) e.discard(); }
			// 7 Crashes
			case "boom" -> Boom.at(level, p, town.near(14).add(0, 0.5, 0), 3.4);
			// 8 People
			case "people" -> { for (int i = 0; i < Math.clamp(n, 1, 30); i++) { double a = r.nextDouble() * 6.3, d = 3 + r.nextDouble() * 7; Vec3 at = p.position().add(Math.cos(a) * d, 0, Math.sin(a) * d); if (level.noCollision(new AABB(at, at).inflate(0.3, 0, 0.3).expandTowards(0, 1.8, 0))) town.spawn(Folk.Job.PASSER, -1, Town.passer(r), at).addTag(MINE); else town.spawn(Folk.Job.PASSER, -1, Town.passer(r), p.position().add(r.nextGaussian(), 0, r.nextGaussian())).addTag(MINE); } }
			case "knock" -> { for (Folk f : town.folk(60, p.position())) f.fall(6); }
			case "wizard" -> town.spawn(Folk.Job.WIZARD, -1, "w1", town.near(4)).face(p.position());
			case "to wizard" -> { Folk w = town.wizard(); if (w == null) w = town.spawn(Folk.Job.WIZARD, -1, "w1", new Vec3(86.7, CityGenerator.STREET, 36.7)); go(g, w.getX() + 1.6, w.getY(), w.getZ()); p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, w.getEyePosition()); }
			case "calm" -> town.calm();
			// 9 Police and gangs
			case "police off" -> town.clearPolice();
			case "stars" -> town.heat.set(Math.clamp(n, 0, 5));
			case "helicopter" -> town.chopper();
			case "patrol" -> spawn(g, "police", 0xffffff, "drive", 1);
			case "gang here" -> { Rules.set("police.gangs", true); town.bring(Math.floorMod(n, 4)); }
			case "gang go" -> { Vec3 c = Town.corner(Math.floorMod(n, 4)); go(g, c.x + (c.x > 0 ? 5 : -5), c.y, c.z); }
			case "gang fight" -> { Rules.set("police.gangs", true); int q = Math.floorMod(n, 4); if (town.folk(60, p.position()).stream().noneMatch(f -> f.gang == q)) town.bring(q); town.folk(60, p.position()).stream().filter(f -> f.gang == q).forEach(f -> f.fight(p)); }
			// 10 Gore
			case "clean" -> { for (Entity e : level.getAllEntities()) if (e instanceof Debris || e instanceof Folk f && !f.isAlive()) e.discard(); }
			// 11 Substances
			case "feel" -> Highs.of(p).body.now(id);
			case "sober" -> Highs.of(p).body.clear();
			// 12 Visuals
			case "hour" -> g.hour(Goods.clamp(o.get("h").getAsDouble(), 0, 23.99));
			default -> { return false; }
		}
		return true;
	}

	private static void give(ServerPlayer p, Catalog.Entry e) {
		if (e == null) return;
		// Another click on a gun you have is more rounds for it.
		if (e.kind().equals("gun")) for (ItemStack s : p.getInventory().getNonEquipmentItems()) if (s.is(Kit.ITEMS.get(e.item()))) { Gun g = (Gun) s.getItem(); s.set(Kit.SPARE, g.spare(s) + g.stats(s).mag() * 2); return; }
		ItemStack s = Kit.stack(e); if (!p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
	}

	/** The highest solid block people can stand on there, but not a roof when there is a street below. */
	static double ground(ServerLevel level, double x, double z) { level.getChunk((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4); return level.noCollision(new AABB(x - 0.4, CityGenerator.STREET + 0.1, z - 0.4, x + 0.4, CityGenerator.STREET + 1.9, z + 0.4)) ? CityGenerator.STREET : level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)); }
	private static void go(Game g, double x, double y, double z) { g.stand(new Vec3(x, y, z), g.player.getYRot()); }

	private static Car make(ServerLevel level, String kind, int paint, Vec3 at, float yaw, String tag) { Car c = new Car(Kit.CAR, level).set(Car.SPECS.containsKey(kind) ? kind : "sedan", paint); c.snapTo(at.x, at.y + 0.05, at.z, yaw, 0); c.wanted = true; c.addTag(tag); level.addFreshEntity(c); return c; }
	private static void spawn(Game g, String kind, int paint, String where, int n) {
		ServerPlayer p = g.player; Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize(), side = new Vec3(-look.z, 0, look.x); boolean sky = where.equals("sky"), drive = where.equals("drive"); Entity old = p.getVehicle(); Vec3 here = old == null ? p.position() : old.position();
		for (int i = 0; i < n; i++) {
			Vec3 at = drive && i == 0 ? here : town(g).near(8 + i / 3 * 7).add(side.scale((i % 3 - 1) * 4 * (n > 1 ? 1 : 0))).add(0, sky ? 30 + i * 4 : 0, 0); Car c = make(g.level, kind, paint, at, p.getYRot(), MINE);
			if (drive && i == 0) { p.stopRiding(); if (old instanceof Car && old.entityTags().contains(MINE)) old.discard(); p.startRiding(c, true, true); }
		}
	}
}
