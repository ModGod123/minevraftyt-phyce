package dev.phyce.play;

import dev.phyce.Phyce;
import dev.phyce.core.Rules;
import dev.phyce.story.Game;
import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.attributes.*;

/** Makes the dev menu's switches true for the player and the world, every tick, so that switching one off undoes it. */
public final class Cheats {
	private Cheats() {}
	private static boolean flew; private static int weather;

	public static void register() { ServerLivingEntityEvents.ALLOW_DAMAGE.register((who, source, amount) -> !(who instanceof ServerPlayer && Rules.on("dev.god"))); }

	public static void tick(MinecraftServer server) {
		if (Game.now == null) return;
		float rate = (float) (20 * Rules.num("dev.time") * Math.round(Highs.pace(server) * 20) / 20); if (Math.abs(server.tickRateManager().tickrate() - rate) > 0.01) server.tickRateManager().setTickRate(rate);
		int w = (int) Rules.num("world.weather"); if (w != weather) { weather = w; server.setWeatherParameters(w < 4 ? 1_000_000 : 0, w < 4 ? 0 : 1_000_000, w >= 4, w == 5); }
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			scale(p, Attributes.MOVEMENT_SPEED, Rules.num("dev.speed")); scale(p, Attributes.JUMP_STRENGTH, Math.sqrt(Rules.num("dev.jump"))); scale(p, Attributes.GRAVITY, Rules.num("dev.gravity")); scale(p, Attributes.FALL_DAMAGE_MULTIPLIER, Rules.num("dev.jump") > 1 || Rules.num("dev.gravity") < 1 ? 0 : 1);
			boolean fly = Rules.on("dev.fly"); if (fly && !p.getAbilities().flying || flew && !fly) { p.getAbilities().mayfly = fly || p.isCreative(); p.getAbilities().flying = fly; p.onUpdateAbilities(); }
			// Nobody is left standing inside a wall.
			if (flew && !fly) for (int i = 0; i < 200 && !p.level().noCollision(p); i++) p.teleportTo(p.getX(), p.getY() + 1, p.getZ());
			flew = fly;
		}
	}
	private static void scale(ServerPlayer p, Holder<Attribute> what, double by) {
		AttributeInstance a = p.getAttribute(what); if (Math.abs(by - 1) < 1e-3) a.removeModifier(Phyce.id("cheat")); else if (a.getModifier(Phyce.id("cheat")) == null || a.getModifier(Phyce.id("cheat")).amount() != by - 1) a.addOrUpdateTransientModifier(new AttributeModifier(Phyce.id("cheat"), by - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}
	public static void end() { flew = false; weather = 0; com.google.gson.JsonObject kept = Rules.kept(); Rules.reset(); Rules.keep(kept); }
}
