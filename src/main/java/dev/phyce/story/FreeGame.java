package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.*;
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
	@Override List<Prompt> room() { return List.of(); }
	@Override void show(JsonObject hud) {}
	@Override void every(double dt) { if (walk() && !player.getAbilities().flying) fly(); }
	@Override boolean hears(String about, JsonObject o) { if (!about.equals("hour") || !walk()) return false; hour(Goods.clamp(o.get("h").getAsDouble(), 0, 24)); return true; }
	@Override public void leave(ServerPlayer p) { store(); super.leave(p); }
}
