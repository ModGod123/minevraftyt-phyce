package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.Phyce;
import dev.phyce.core.*;
import dev.phyce.entity.Person;
import dev.phyce.world.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Story Mode: the park, your room, and what you have taken. */
final class StoryGame extends Game {
	private static final Vec3 MIRROW = new Vec3(2.5, CityGenerator.STREET, 60.5);
	final Body body = new Body();
	/** Smoke in the room, 0 to 1. */
	double haze;
	/** Nobody turns up by themselves now. */
	boolean still;
	Person mirrow;
	private ArmorStand seat;
	private String seen = "";

	StoryGame(MinecraftServer server) { super(server, Mode.STORY); }

	Tale tale() { return (Tale) save.progress; }

	@Override void build() { server.clockManager().setPaused(clock(), true); Home.build(level); }
	@Override void loaded() { body.clear(); haze = 0; seen = ""; if (player != null) { pockets(); double h = mode.words.start(Math.min(tale().act, mode.words.acts() - 1), "hour"); if (h >= 0) hour(h); } }
	@Override Stage perform() { return new StoryStage(this); }
	@Override int steps(int act) { return StoryActs.steps(act); }
	@Override Progress before(int act) { Tale t = Tale.read(null); for (int i = 0; i < act; i++) StoryActs.after(i, t); if (mode.words.start(act, "money") >= 0) t.money = (int) mode.words.start(act, "money"); return t; }
	@Override void place() { StoryActs.place(tale().act, tale().step, this); }
	@Override void halt() { super.halt(); body.clear(); haze = 0; up(); }

	/** The original's angles run the other way round from Minecraft's, starting at north. */
	void street(double x, double z, double yaw) { stand(new Vec3(x + 0.5, CityGenerator.STREET, z + 0.5), (float) (180 - Math.toDegrees(yaw))); }

	Person person(String kind, Vec3 at, float tall, float solid, int dye) {
		Person p = new Person(Things.PERSON, level).look(kind, tall, solid, dye); p.snapTo(at.x, at.y, at.z, 0, 0); level.addFreshEntity(p); return p;
	}

	/** Puts in the player's hands what the save says is in their pockets. */
	void pockets() {
		player.getInventory().clearContent();
		tale().items.forEach((id, n) -> BuiltInRegistries.ITEM.getOptional(Phyce.id(id)).ifPresent(item -> player.getInventory().add(new ItemStack(item, Math.min(64, n)))));
	}

	void sit() {
		up(); seat = new ArmorStand(EntityTypes.ARMOR_STAND, level); seat.setInvisible(true); seat.setNoGravity(true);
		seat.snapTo(Home.COUCH.x, Home.COUCH.y - 1.55, Home.COUCH.z, 0, 0); level.addFreshEntity(seat); player.startRiding(seat, true, true);
	}
	void up() { if (seat != null) { seat.discard(); seat = null; } }

	@Override public void take(ServerPlayer p, String item) {
		if (p != player || stage != null && stage.talking() || tale().items.getOrDefault(item, 0) <= 0) return;
		tale().items.merge(item, -1, (a, b) -> a + b > 0 ? a + b : null); tale().took.add(item); pockets();
		body.take(item, item.equals("joint") ? 0.6 : 1);
		if (item.equals("joint") && Home.inside(player.position())) haze = Math.min(1, haze + 0.16);
		sound(item.equals("joint") ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.GENERIC_EAT.value(), player.position());
	}

	@Override void every(double dt) {
		if (mirrow == null || mirrow.isRemoved()) mirrow = person("w1", MIRROW, 1.06f, 1, 0xffffff);
		if (player.distanceTo(mirrow) < 14) mirrow.face(player.position());
		body.tick(dt); haze = Math.max(0, haze - dt / 400);
		if (seat != null && player.getVehicle() != seat) { if (stage != null && stage.locked != null) player.startRiding(seat, true, true); else up(); }
		Map<String, Body.Fx> mix = body.mix(); JsonObject o = new JsonObject(), fx = new JsonObject();
		mix.forEach((id, f) -> { JsonObject one = json("s", Math.round(f.strength() * 100) / 100.0, "v", f.speed()); if (f.palette() != null) one.addProperty("p", f.palette()); fx.add(id, one); });
		o.add("fx", fx); o.addProperty("haze", Home.inside(player.position()) ? Math.round(haze * 50) / 50.0 : 0);
		if (!o.toString().equals(seen)) { seen = o.toString(); tell("trip", o); }
	}

	@Override List<Prompt> room() {
		return List.of(
			new Prompt(Home.RED_DOOR, 3, "Go home", 0, false, () -> { tell("black", json()); stand(Home.ENTER, -90); }),
			new Prompt(Home.DOOR, 1.8, "Go outside", 0, true, () -> { if (stage != null && stage.locked != null) tell("toast", json("text", stage.locked)); else { tell("black", json()); stand(Home.OUTSIDE, 90); } }));
	}

	@Override void show(JsonObject o) {}
}
