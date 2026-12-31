package dev.phyce.play;

import dev.phyce.core.Catalog;
import dev.phyce.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** What the laptop sells. Outside Dealer Mode these work by hand on the invented plants: plant, feed, cut, roll, press. */
final class Supply extends Stuff {
	private final String what;
	Supply(Properties p, Catalog.Entry e) { super(p, e); what = e.item().substring(5); }

	private static void say(Player p, String s) { p.sendOverlayMessage(Component.literal(s)); }
	private static String plant(BlockState s) { return s.getBlock() instanceof ModelBlock m && m.entry.item().startsWith("grow_plant") ? m.entry.item() : null; }
	/** The same plant, that many days on. False when it is ripe already. */
	private static boolean grow(ServerLevel level, BlockPos at) {
		BlockState s = level.getBlockState(at); String p = plant(s); if (p == null || p.endsWith("5")) return false;
		Block next = ((BlockItem) Kit.ITEMS.get(p.substring(0, p.length() - 1) + (p.charAt(p.length() - 1) - '0' + 1))).getBlock(); level.setBlockAndUpdate(at, next.defaultBlockState().setValue(ModelBlock.TURN, s.getValue(ModelBlock.TURN))); level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0); return true;
	}
	private static boolean pay(Player p, String item) { if (p.hasInfiniteMaterials()) return true; for (ItemStack s : p.getInventory().getNonEquipmentItems()) if (s.is(Kit.ITEMS.get(item))) { s.shrink(1); return true; } return false; }
	private static void give(Player p, String item, int n) { ItemStack s = Kit.stack(Catalog.of(item)).copyWithCount(n); if (!p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY); }

	@Override public InteractionResult useOn(UseOnContext c) {
		if (!(c.getLevel() instanceof ServerLevel level)) return java.util.Set.of("bags", "sugar", "press").contains(what) ? InteractionResult.PASS : InteractionResult.SUCCESS;
		BlockPos at = c.getClickedPos(), above = at.relative(c.getClickedFace()); Player p = c.getPlayer(); ItemStack s = c.getItemInHand();
		switch (what) {
			case "seeds", "cutting" -> { if (!level.isEmptyBlock(above)) return InteractionResult.FAIL; level.setBlockAndUpdate(above, ((BlockItem) Kit.ITEMS.get(what.equals("seeds") ? "grow_plant_0" : "grow_plant_old_0")).getBlock().defaultBlockState()); s.consume(1, p); }
			case "soil" -> { if (!level.isEmptyBlock(above)) return InteractionResult.FAIL; level.setBlockAndUpdate(above, ((BlockItem) Kit.ITEMS.get("grow_pot")).getBlock().defaultBlockState()); s.consume(1, p); }
			case "feed" -> { if (!grow(level, at)) { say(p, "It wants a plant that is still growing"); return InteractionResult.FAIL; } s.consume(1, p); }
			case "drip" -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(at.offset(-4, -1, -4), at.offset(4, 1, 4))) if (grow(level, b.immutable())) n++; if (n == 0) { say(p, "Nothing here needs water"); return InteractionResult.FAIL; } }
			case "blades" -> { String plant = plant(level.getBlockState(at)); if (plant == null || !plant.endsWith("5")) { say(p, "Not ripe yet"); return InteractionResult.FAIL; } BlockState old = level.getBlockState(at); level.setBlockAndUpdate(at, ((BlockItem) Kit.ITEMS.get(plant.substring(0, plant.length() - 1) + "0")).getBlock().defaultBlockState().setValue(ModelBlock.TURN, old.getValue(ModelBlock.TURN))); give(p, "nightjar", plant.contains("old") ? 9 : 6); }
			default -> { return use(level, p, c.getHand()); }
		}
		level.playSound(null, at, what.equals("blades") ? SoundEvents.SHEARS_SNIP.value() : SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8f, 1); return InteractionResult.SUCCESS;
	}

	@Override public InteractionResult use(Level level, Player p, InteractionHand hand) {
		ItemStack s = p.getItemInHand(hand); if (!java.util.Set.of("bags", "sugar", "press").contains(what)) return InteractionResult.PASS; if (level.isClientSide()) return InteractionResult.SUCCESS;
		if (what.equals("press") && !p.hasInfiniteMaterials() && p.getInventory().countItem(Kit.ITEMS.get("deal_sugar")) == 0) { say(p, "It needs sugar and color, and a nightjar"); return InteractionResult.FAIL; }
		if (!pay(p, "nightjar")) { say(p, "You have no nightjar"); return InteractionResult.FAIL; }
		if (what.equals("press")) pay(p, "deal_sugar"); give(p, what.equals("bags") ? "nightroll" : "hush", what.equals("press") ? 3 : 1); if (!what.equals("press")) s.consume(1, p);
		level.playSound(null, p.blockPosition(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 1, 1); return InteractionResult.SUCCESS;
	}
}
