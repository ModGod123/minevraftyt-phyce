package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.world.CityGenerator;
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

	@Override void build() { server.clockManager().setPaused(clock(), walk()); }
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
		for (Car c : level.getEntitiesOfClass(Car.class, player.getBoundingBox().inflate(5), c -> c.tilt() == 0 && !c.isRemoved())) can.add(new Prompt(c.position().add(0, 0.9, 0), 3.6, c.driven() ? "Take the car" : "Get in", 0, true, () -> c.enter(player)));
		for (Folk f : level.getEntitiesOfClass(Folk.class, player.getBoundingBox().inflate(3), f -> f.isAlive() && !f.isPassenger())) {
			Vec3 at = f.position().add(0, 1.3, 0);
			if (f.job == Folk.Job.WIZARD) can.add(new Prompt(at, 2.6, "Ask the wizard", 0.6, true, () -> gifts(f)));
			else if (f.mood().equals("hands")) can.add(new Prompt(at, 2.4, "Take what they have", 1, true, () -> { progress().money += 5 + player.getRandom().nextInt(45); f.flee(player.position()); Town.trouble(player, 0.7); }));
		}
		return can;
	}
	private static final List<String> GIFTS = List.of("joint", "shrooms", "lsd", "nitrous", "blunt", "edible");
	private void gifts(Folk f) {
		for (int i = 0; i < 3; i++) { String id = GIFTS.get(player.getRandom().nextInt(GIFTS.size())); if (Catalog.of(id) != null) player.getInventory().add(Kit.stack(Catalog.of(id))); }
		level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, f.getX(), f.getY() + 1, f.getZ(), 40, 0.3, 0.8, 0.3, 0.02); f.discard();
	}
	@Override void show(JsonObject hud) {}
	@Override void every(double dt) { if (walk() && !player.getAbilities().flying) fly(); }
	@Override boolean hears(String about, JsonObject o) { if (!about.equals("hour") || !walk()) return false; hour(Goods.clamp(o.get("h").getAsDouble(), 0, 24)); return true; }
	@Override public void leave(ServerPlayer p) { store(); super.leave(p); }
}
