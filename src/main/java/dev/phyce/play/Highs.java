package dev.phyce.play;

import com.google.gson.*;
import dev.phyce.*;
import dev.phyce.core.Body;
import dev.phyce.story.Game;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;

/** What each player has taken, in every world where no story is running. */
public final class Highs {
	private static final Map<UUID, Highs> ALL = new HashMap<>();
	private static final Map<String, net.minecraft.core.Holder<Attribute>> MOVES = Map.of("run", Attributes.MOVEMENT_SPEED, "leap", Attributes.JUMP_STRENGTH, "float", Attributes.GRAVITY);

	public final Body body = new Body();
	private String seen = "";
	private double heal;

	public static Highs of(ServerPlayer p) { return ALL.computeIfAbsent(p.getUUID(), k -> new Highs()); }
	public static void forget(ServerPlayer p) { ALL.remove(p.getUUID()); }
	public static void clear() { ALL.clear(); }

	public static void tick(MinecraftServer server) {
		if (Game.telling) return;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) { Highs h = ALL.get(p.getUUID()); if (h != null) h.tick(p); }
	}

	private void tick(ServerPlayer p) {
		if (p.isDeadOrDying()) body.clear();
		boolean room = Phyce.isCity(p.level()) && dev.phyce.world.Home.inside(p.position()); body.tick(0.05); body.air(0.05, room);
		if (p.tickCount % 5 != 0) return;
		MOVES.forEach((what, attribute) -> {
			AttributeInstance a = p.getAttribute(attribute); double f = body.feel(what);
			if (Math.abs(f - 1) < 0.01) a.removeModifier(Phyce.id("high")); else a.addOrUpdateTransientModifier(new AttributeModifier(Phyce.id("high"), f - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		});
		if ((heal += body.feel("heal") * 0.25) >= 5) { heal = 0; p.heal(1); }
		String now = picture(body, room ? Math.round(body.haze * 50) / 50.0 : 0).toString();
		if (!now.equals(seen) && ServerPlayNetworking.canSend(p, Msg.TYPE)) { seen = now; ServerPlayNetworking.send(p, new Msg("trip", now)); }
	}

	/** What the client needs to draw it. */
	public static JsonObject picture(Body body, double haze) {
		JsonObject o = new JsonObject(), fx = new JsonObject();
		body.mix().forEach((id, f) -> { JsonObject one = new JsonObject(); one.addProperty("s", Math.round(f.strength() * 100) / 100.0); one.addProperty("v", f.speed()); if (f.palette() != null) one.addProperty("p", f.palette()); fx.add(id, one); });
		o.add("fx", fx); o.addProperty("haze", haze); o.addProperty("name", body.name());
		return o;
	}
}
