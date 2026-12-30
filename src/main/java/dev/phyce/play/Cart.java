package dev.phyce.play;

import dev.phyce.core.Catalog;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** A glass cart of oil. Use it with a battery in the other hand, or anywhere in your pockets, to screw it in. */
final class Cart extends Stuff {
	Cart(Properties p, Catalog.Entry e) { super(p, e); }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack cart = player.getItemInHand(hand), battery = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		if (!(battery.getItem() instanceof Yart)) battery = player.getInventory().getNonEquipmentItems().stream().filter(s -> s.getItem() instanceof Yart && Kit.variant(s).isEmpty()).findFirst().orElse(ItemStack.EMPTY);
		if (battery.isEmpty()) { if (level.isClientSide()) player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("It needs a battery to go in")); return InteractionResult.FAIL; }
		if (!level.isClientSide()) {
			String was = Kit.variant(battery); float oil = battery.getOrDefault(Kit.OIL, 0f);
			battery.set(Kit.VARIANT, Kit.variant(cart).isEmpty() ? "bluedream" : Kit.variant(cart)); battery.set(Kit.OIL, cart.getOrDefault(Kit.OIL, 1f));
			// What was in it comes back out.
			if (!was.isEmpty() && oil > 0) { cart.set(Kit.VARIANT, was); cart.set(Kit.OIL, oil); } else cart.shrink(1);
			level.playSound(null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1, 1.4f);
		}
		return InteractionResult.SUCCESS;
	}
}
