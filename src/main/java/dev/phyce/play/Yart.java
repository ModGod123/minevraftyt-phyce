package dev.phyce.play;

import com.google.gson.JsonObject;
import dev.phyce.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** A battery. It works only with a cart in it, and every pull burns a little oil. */
final class Yart extends Stuff {
	private static final JsonObject HEAT = Data.read("yarts").getAsJsonObject().getAsJsonArray("heat").get(1).getAsJsonObject();
	Yart(Properties p, Catalog.Entry e) { super(p, e); }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack s = player.getItemInHand(hand);
		if (Kit.variant(s).isEmpty() || s.getOrDefault(Kit.OIL, 0f) <= 0) { if (level.isClientSide()) player.sendOverlayMessage(Component.literal("Screw a weed cart into the top")); return InteractionResult.FAIL; }
		return super.use(level, player, hand);
	}

	@Override void works(ItemStack s, ServerPlayer p) {
		Highs.of(p).body.take("joint", Kit.variant(s), HEAT.get("dose").getAsDouble());
		if (p.hasInfiniteMaterials()) return;
		float left = s.getOrDefault(Kit.OIL, 0f) - HEAT.get("oil").getAsFloat();
		if (left > 0.001f) s.set(Kit.OIL, left); else { s.remove(Kit.OIL); s.remove(Kit.VARIANT); }
	}
}
