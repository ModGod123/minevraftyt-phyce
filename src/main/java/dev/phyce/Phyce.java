package dev.phyce;

import dev.phyce.play.*;
import dev.phyce.story.Game;
import dev.phyce.world.Things;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Phyce implements ModInitializer {
	public static final String ID = "phyce";
	public static final Logger LOG = LoggerFactory.getLogger(ID);
	public static final ResourceKey<DimensionType> CITY = ResourceKey.create(Registries.DIMENSION_TYPE, id("city"));

	public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

	/** The mod leaves every other world alone. */
	public static boolean isCity(Level level) { return level.dimensionTypeRegistration().is(CITY); }

	@Override
	public void onInitialize() {
		Things.register(); Kit.register(); Cheats.register();
		PayloadTypeRegistry.clientboundPlay().register(Msg.TYPE, Msg.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Msg.TYPE, Msg.CODEC);
		ServerLifecycleEvents.SERVER_STARTED.register(Game::open);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> { Game.close(); Highs.clear(); Gun.clear(); });
		ServerPlayerEvents.JOIN.register(player -> { if (Game.now != null) Game.now.join(player); });
		ServerPlayerEvents.LEAVE.register(player -> { if (Game.now != null) Game.now.leave(player); Highs.forget(player); });
		ServerTickEvents.END_SERVER_TICK.register(server -> { if (Game.now != null) Game.now.tick(); Highs.tick(server); Cheats.tick(server); });
		ServerPlayerEvents.AFTER_RESPAWN.register((old, player, alive) -> { if (Game.now != null) Game.now.again(player); });
		ServerPlayNetworking.registerGlobalReceiver(Msg.TYPE, (msg, context) -> { if (!hand(context.player(), msg) && Game.now != null) Game.now.hear(context.player(), msg); });
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> isCity(level) && Game.telling && !player.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
	}

	/** What the keys of the thing in hand do, in every world. */
	private static boolean hand(net.minecraft.server.level.ServerPlayer p, Msg msg) {
		if (!msg.about().equals("fire") && !msg.about().equals("reload")) return false;
		var held = p.getMainHandItem();
		if (held.getItem() instanceof Gun g) { if (msg.about().equals("reload")) g.reload(p, held); else g.fire(p, held, msg.json().contains("true")); }
		return true;
	}
}
