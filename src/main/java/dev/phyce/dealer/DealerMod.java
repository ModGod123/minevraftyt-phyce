package dev.phyce.dealer;

import dev.phyce.dealer.story.Game;
import dev.phyce.dealer.world.Things;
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

public class DealerMod implements ModInitializer {
	public static final String ID = "phyce_dealer";
	public static final Logger LOG = LoggerFactory.getLogger(ID);
	public static final ResourceKey<DimensionType> CITY = ResourceKey.create(Registries.DIMENSION_TYPE, id("city"));

	public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

	/** The mod leaves every other world alone. */
	public static boolean isCity(Level level) { return level.dimensionTypeRegistration().is(CITY); }

	@Override
	public void onInitialize() {
		Things.register();
		PayloadTypeRegistry.clientboundPlay().register(Msg.TYPE, Msg.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Msg.TYPE, Msg.CODEC);
		ServerLifecycleEvents.SERVER_STARTED.register(Game::open);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> Game.close());
		ServerPlayerEvents.JOIN.register(player -> { if (Game.now != null) Game.now.join(player); });
		ServerPlayerEvents.LEAVE.register(player -> { if (Game.now != null) Game.now.leave(player); });
		ServerTickEvents.END_SERVER_TICK.register(server -> { if (Game.now != null) Game.now.tick(); });
		ServerPlayNetworking.registerGlobalReceiver(Msg.TYPE, (msg, context) -> { if (Game.now != null) Game.now.hear(context.player(), msg); });
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> isCity(level) && !player.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
	}
}
