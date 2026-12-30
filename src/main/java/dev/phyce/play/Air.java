package dev.phyce.play;

import com.google.gson.JsonObject;
import dev.phyce.Msg;
import dev.phyce.core.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** A bottle of one wood's air. Pull the cork, and the place you stand has that wood's sky, fog and light until you leave the world. */
public final class Air extends Stuff {
	Air(Properties p, Catalog.Entry e) { super(p, e); }
	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack s = player.getItemInHand(hand);
		if (level instanceof ServerLevel world) {
			JsonObject o = new JsonObject(); o.addProperty("wood", Integer.parseInt(Kit.variant(s).isEmpty() ? "1" : Kit.variant(s)) - 1); o.addProperty("x", player.getX()); o.addProperty("y", player.getY()); o.addProperty("z", player.getZ());
			for (ServerPlayer p : PlayerLookup.around(world, player.position(), 90)) if (ServerPlayNetworking.canSend(p, Msg.TYPE)) ServerPlayNetworking.send(p, Msg.of("air", o));
			world.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 0.7f); player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Air of " + Woods.ALL.get(o.get("wood").getAsInt()).name())); s.consume(1, player); opened++;
		}
		return InteractionResult.SUCCESS;
	}
	/** For the tests. */
	public static int opened;
}
