package dev.phyce.play;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.world.CityGenerator;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** Everybody and everything that moves in the Sandbox's city: the crowd, the traffic, gangs, wizards and the police. */
public final class Town {
	/** The one city that is alive now, or null. */
	public static Town now;

	public record Gang(String name, int color, double x, double z, List<String> carries) {}
	public static final List<Gang> GANGS = new ArrayList<>();
	static { for (JsonElement e : Data.read("places").getAsJsonObject().getAsJsonArray("gangs")) { JsonObject g = e.getAsJsonObject(); List<String> c = new ArrayList<>(); g.getAsJsonArray("carries").forEach(i -> c.add(i.getAsString())); GANGS.add(new Gang(g.get("name").getAsString(), Integer.parseInt(g.get("color").getAsString().substring(1), 16), g.get("x").getAsDouble(), g.get("z").getAsDouble(), c)); } }
	private static final List<String> CARS = new ArrayList<>();
	static { for (JsonElement e : Data.read("vehicles").getAsJsonObject().getAsJsonArray("vehicles")) { String n = e.getAsJsonObject().get("notes").toString(); if (!n.contains("hyper") && !n.contains("police") && !n.contains("motorbike")) CARS.add(e.getAsJsonObject().get("id").getAsString()); } }
	private static final int CROWD = 34, TRAFFIC = 13, STREET = CityGenerator.STREET; private static final double NEAR = 30, FAR = 95;

	private final ServerLevel level; public ServerPlayer player; private final RandomSource r;
	public final Heat heat = new Heat(); private boolean seen; private int ticks;
	/** Money goes to whoever keeps the save. */
	private final java.util.function.IntConsumer pay;
	/** False in the stories: nobody comes by themselves there. */
	private final boolean alive;

	public Town(ServerLevel level, ServerPlayer player, boolean alive, java.util.function.IntConsumer pay) { this.alive = alive; this.level = level; this.player = player; this.pay = pay; r = level.getRandom(); }

	// What others ask

	public static int stars(LivingEntity who) { return now != null && who == now.player && !Rules.on("dev.neverWanted") ? now.heat.stars() : 0; }
	public static void trouble(LivingEntity who, double much) { if (now != null && who == now.player && Rules.on("police.on") && !Rules.on("dev.neverWanted")) now.heat.add(much); }
	/** An officer is looking. */
	public static boolean watched() { return now != null && now.seen; }
	public static void money(ServerPlayer p, int n) { if (now != null && p == now.player) now.pay.accept(n); }

	/** Somebody was hurt. It only counts when it is the player who did it; gangs stand by their own. */
	public static void crime(LivingEntity who, Folk victim, boolean killed, boolean fists) {
		if (now == null) return;
		boolean cop = victim.job == Folk.Job.COP || victim.job == Folk.Job.SWAT; trouble(who, cop ? killed ? 4 : 2 : victim.job == Folk.Job.GANG ? killed ? 0.5 : 0.1 : killed ? 2 : fists ? 0.7 : 1.4);
		for (Folk f : now.folk(26, victim.position())) if (f != victim) { if (victim.job == Folk.Job.GANG && f.gang == victim.gang) f.fight(who); else if (cop && (f.job == Folk.Job.COP || f.job == Folk.Job.SWAT)) f.fight(who); else if (!fists || killed) f.flee(victim.position()); }
	}
	/** A shot was heard, and people near a raised gun react to it. */
	public static void shot(LivingEntity who) { if (now == null || who != now.player) return; trouble(who, 0.4); for (Folk f : now.folk(30, who.position())) f.flee(who.position()); }

	public static void bust(ServerPlayer p) {
		if (now == null) return; now.heat.set(0); p.stopRiding(); for (Folk f : now.folk(80, p.position())) if (f.job == Folk.Job.COP || f.job == Folk.Job.SWAT) f.calm();
		for (var s : p.getInventory().getNonEquipmentItems()) if (s.getItem() instanceof Gun) s.set(Kit.LEFT, 0);
		p.teleportTo(level(p), 37.5, STREET, -60.5, Set.of(), 90, 0, true); p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Busted")); p.setHealth(p.getMaxHealth());
	}
	private static ServerLevel level(ServerPlayer p) { return p.level(); }

	public List<Folk> folk(double near, Vec3 at) { return level.getEntitiesOfClass(Folk.class, new AABB(at, at).inflate(near), e -> e.isAlive()); }
	public List<Car> cars(double near) { return level.getEntitiesOfClass(Car.class, player.getBoundingBox().inflate(near)); }

	// Bringing people in

	public Folk spawn(Folk.Job job, int gang, String kind, Vec3 at) { Folk f = new Folk(Kit.FOLK, level); f.as(job, gang, kind); f.snapTo(at.x, at.y, at.z, r.nextInt(360), 0); level.addFreshEntity(f); return f; }
	public static String passer(RandomSource r) { int i = r.nextInt(51); return i < 40 ? String.format("p%02d", i + 1) : i < 46 ? "m" + (i - 39) : "f" + (i - 45); }
	public Folk officer(boolean heavy, Vec3 at) { return spawn(heavy ? Folk.Job.SWAT : Folk.Job.COP, -1, heavy ? "swat" : r.nextBoolean() ? "cop" : "cop2", at); }
	public Folk member(int gang, Vec3 at) { return spawn(Folk.Job.GANG, gang, "gang" + gang + "abc".charAt(r.nextInt(3)), at); }

	/** Some free bit of pavement that far away, preferably out of sight. Null when there is none. */
	private Vec3 pavement(double near, double far) {
		for (int n = 0; n < 24; n++) {
			double a = r.nextDouble() * Math.PI * 2, d = near + r.nextDouble() * (far - near), x = player.getX() + Math.cos(a) * d, z = player.getZ() + Math.sin(a) * d, i = Math.rint(x / 100) * 100, j = Math.rint(z / 100) * 100, lx = x - i, lz = z - j; if (Math.abs(lx) > 40 || Math.abs(lz) > 40) continue;
			if (Math.abs(lx) > Math.abs(lz)) lx = Math.signum(lx) * 36.7; else lz = Math.signum(lz) * 36.7;
			Vec3 at = new Vec3(i + lx, STREET, j + lz); if (Math.max(Math.abs(at.x), Math.abs(at.z)) > 840 || CityGenerator.inPark((int) at.x, (int) at.z)) continue;
			double off = at.distanceTo(player.position()); if (off < near * 0.8 || off > far * 1.2 || !level.isLoaded(net.minecraft.core.BlockPos.containing(at)) || !level.noCollision(new AABB(at.x - 0.35, at.y + 0.05, at.z - 0.35, at.x + 0.35, at.y + 1.8, at.z + 0.35))) continue;
			if (off < 45 && player.getLookAngle().dot(at.subtract(player.position()).normalize()) > 0.6) continue;
			return at;
		}
		return null;
	}

	/** A car in its lane, with somebody at the wheel. */
	public Car drive(String kind, int paint, double near, double far, boolean chase) {
		for (int n = 0; n < 20; n++) {
			boolean alongX = r.nextBoolean(); double c = Math.floor((alongX ? player.getZ() : player.getX()) / 100) * 100 + 50 + (r.nextInt(3) - 1) * 100, v = (alongX ? player.getX() : player.getZ()) + (r.nextBoolean() ? 1 : -1) * (near + r.nextDouble() * (far - near)); int way = r.nextBoolean() ? 1 : -1; if (Math.abs(c) > 800 || Math.abs(v) > 800) continue;
			double off = 4.6 * way; Vec3 at = alongX ? new Vec3(v, STREET, c + off) : new Vec3(c - off, STREET, v); float yaw = alongX ? way > 0 ? -90 : 90 : way > 0 ? 0 : 180;
			if (CityGenerator.inPark((int) at.x, (int) at.z) || at.distanceTo(player.position()) < near * 0.7 || at.distanceTo(player.position()) > far * 1.5 || !level.isLoaded(net.minecraft.core.BlockPos.containing(at)) || !level.getEntities((Entity) null, new AABB(at, at).inflate(8, 3, 8), e -> e instanceof Car).isEmpty()) continue;
			Car car = new Car(Kit.CAR, level).set(kind, paint); car.snapTo(at.x, at.y + 0.05, at.z, yaw, 0); car.driver(chase ? player : null); level.addFreshEntity(car); return car;
		}
		return null;
	}

	// Every tick

	public void tick() {
		ticks++; RandomSource r = this.r; List<Folk> all = folk(170, player.position()); List<Car> cars = cars(190);
		seen = all.stream().anyMatch(f -> (f.job == Folk.Job.COP || f.job == Folk.Job.SWAT) && f.isAlive() && f.distanceToSqr(player) < 2500 && f.hasLineOfSight(player)) || cars.stream().anyMatch(c -> c.chasing() && c.distanceToSqr(player) < 1600);
		if (Rules.on("dev.neverWanted") || !Rules.on("police.on")) heat.set(0); heat.tick(0.05, seen);
		if (player.getMainHandItem().getItem() instanceof Gun && ticks % 8 == 0) { Vec3 eye = player.getEyePosition(), look = player.getLookAngle(); for (Folk f : all) { Vec3 d = f.getEyePosition().subtract(eye); if (d.length() < 12 && look.dot(d.normalize()) > 0.985 && f.hasLineOfSight(player)) { if (f.job == Folk.Job.GANG && f.foe() == null) { for (Folk g : all) if (g.gang == f.gang) g.fight(player); } else f.handsUp(player); } } }
		if (ticks % 10 != 0) return;
		for (Car c : cars) if (!c.wanted && !c.driven() && c.getPassengers().isEmpty() && c.distanceToSqr(player) > 110 * 110) c.discard();
		for (Folk f : all) if (f.distanceToSqr(player) > 130 * 130 && f.job != Folk.Job.WIZARD && !f.isPassenger()) f.discard(); for (Car c : cars) if (c.driven() && c.distanceToSqr(player) > 165 * 165) c.discard();
		long passers = all.stream().filter(f -> f.job == Folk.Job.PASSER && !f.isPassenger()).count(), traffic = cars.stream().filter(Car::driven).count(), police = all.stream().filter(f -> f.job == Folk.Job.COP || f.job == Folk.Job.SWAT).count(), chase = cars.stream().filter(Car::chasing).count();
		if (alive) {
		if (passers < CROWD) { Vec3 at = pavement(ticks < 200 ? 8 : NEAR, FAR); if (at != null) spawn(Folk.Job.PASSER, -1, passer(r), at); }
		if (traffic - chase < TRAFFIC && !Rules.on("dev.freezeTraffic")) { String k = CARS.get(r.nextInt(CARS.size())); drive(k, CarItem.anyPaint(k, r), ticks < 200 ? 20 : 60, 140, false); }
		if (ticks % 40 == 0) { gangs(all); wizards(); }
		}
		int s = heat.stars(); if (s == 0) { if (police > 0 && ticks % 200 == 0) all.stream().filter(f -> f.foe() == player && f.job != Folk.Job.GANG && f.job != Folk.Job.PASSER).forEach(Folk::calm); if (alive && police < 2 && r.nextInt(20) == 0) { Vec3 at = pavement(NEAR, FAR); if (at != null && Rules.on("police.on")) officer(false, at); } return; }
		if (ticks % 30 == 0 && police < s * 3 + 1) { Vec3 at = pavement(26, 60); if (at != null) officer(s >= 4 && r.nextBoolean(), at).fight(player); }
		if (ticks % 60 == 0 && chase < s) drive(s >= 4 && r.nextBoolean() ? "swat" : "police", 0xffffff, 50, 110, true);
		if (s >= 4 && ticks % 40 == 0 && level.getEntitiesOfClass(Chopper.class, player.getBoundingBox().inflate(200)).isEmpty()) chopper();
	}

	public Chopper chopper() { for (Chopper old : level.getEntitiesOfClass(Chopper.class, player.getBoundingBox().inflate(200))) return old;
		 Chopper h = new Chopper(Kit.CHOPPER, level); h.snapTo(player.getX() + 60, player.getY() + 34, player.getZ() - 60, 0, 0); h.after = player; level.addFreshEntity(h); return h; }

	private void gangs(List<Folk> all) {
		for (int g = 0; g < GANGS.size(); g++) {
			Gang q = GANGS.get(g); int n = g; if (!Rules.on("police.gangs")) { all.stream().filter(f -> f.gang == n).forEach(Entity::discard); continue; }
			Vec3 at = corner(g); if (at.distanceTo(player.position()) > 110 || at.distanceTo(player.position()) < 14 || !level.isLoaded(net.minecraft.core.BlockPos.containing(at))) continue;
			for (long have = all.stream().filter(f -> f.gang == n).count(); have < 5; have++) member(g, at.add(r.nextGaussian() * 2, 0, r.nextGaussian() * 2));
		}
	}
	/** Where a gang stands: the pavement at the corner of its block nearest the middle. */
	public static Vec3 corner(int g) { Gang q = GANGS.get(g); return new Vec3(q.x + (q.x < 0 ? 37 : -37), STREET, q.z + (q.z < 0 ? 37 : -37)); }

	private void wizards() { if (level.getEntitiesOfClass(Folk.class, player.getBoundingBox().inflate(150), f -> f.job == Folk.Job.WIZARD).size() < 2) { Vec3 at = pavement(45, 110); if (at != null) spawn(Folk.Job.WIZARD, -1, "w1", at); } }
	public Folk wizard() { return level.getEntitiesOfClass(Folk.class, player.getBoundingBox().inflate(300), f -> f.job == Folk.Job.WIZARD).stream().min(Comparator.comparingDouble(f -> f.distanceToSqr(player))).orElse(null); }

	public void clearPolice() { heat.set(0); for (Folk f : folk(300, player.position())) if (f.job == Folk.Job.COP || f.job == Folk.Job.SWAT) f.discard(); for (Car c : cars(300)) if (c.chasing()) c.discard(); level.getEntitiesOfClass(Chopper.class, player.getBoundingBox().inflate(400)).forEach(Entity::discard); }
	/** Everybody forgets what they were angry about. */
	public void calm() { heat.set(0); for (Folk f : folk(300, player.position())) if (f.foe() != null || !f.mood().equals("stroll")) f.calm(); for (Car c : cars(300)) if (c.chasing()) c.discard(); }
	public void bring(int gang) { Vec3 at = near(9); for (int i = 0; i < 5; i++) member(gang, at.add(r.nextGaussian() * 1.5, 0, r.nextGaussian() * 1.5)); }
	/** Open ground that far ahead of the player. */
	public Vec3 near(double d) { Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize(), eye = player.position().add(0, 0.8, 0); var hit = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(look.scale(d)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player)); double far = Math.max(1, hit.getLocation().distanceTo(eye) - 0.8); return player.position().add(look.scale(far)); }
	public JsonObject show() { JsonObject o = new JsonObject(); o.addProperty("stars", heat.stars()); o.addProperty("search", heat.searching()); return o; }
}
