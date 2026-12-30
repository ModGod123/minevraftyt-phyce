package dev.phyce.play;

import dev.phyce.core.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** Clamps onto a gun: the one in the other hand, or the first in your pockets that it fits. */
public final class GunPart extends Stuff {
	public final String id;
	/** The slot it takes; two parts can't share one. */
	final String slot;
	private final Set<String> fits = new HashSet<>();

	GunPart(Properties p, Catalog.Entry e) {
		super(p, e); id = e.item().substring(5); slot = e.details();
		for (var o : Data.read("parts").getAsJsonArray()) if (o.getAsJsonObject().get("name").getAsString().equals(e.name())) o.getAsJsonObject().getAsJsonArray("fits").forEach(f -> fits.add(f.getAsString()));
	}

	private boolean fits(ItemStack s) { return s.getItem() instanceof Gun g && fits.contains(g.entry.item()); }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack part = player.getItemInHand(hand), other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		ItemStack gun = fits(other) ? other : player.getInventory().getNonEquipmentItems().stream().filter(this::fits).findFirst().orElse(ItemStack.EMPTY);
		if (gun.isEmpty()) { if (level.isClientSide()) player.sendOverlayMessage(Component.literal("You have no gun this fits")); return InteractionResult.FAIL; }
		if (!level.isClientSide()) {
			List<String> on = new ArrayList<>(gun.getOrDefault(Kit.PARTS, List.of())); boolean off = on.remove(id);
			for (Iterator<String> i = on.iterator(); i.hasNext();) { String was = i.next(); if (((GunPart) Kit.ITEMS.get("part_" + was)).slot.equals(slot)) { i.remove(); give(player, was); } }
			if (off) give(player, id); else { on.add(id); part.consume(1, player); }
			if (on.isEmpty()) gun.remove(Kit.PARTS); else gun.set(Kit.PARTS, List.copyOf(on));
			player.sendOverlayMessage(Component.literal(entry.name() + (off ? " taken off the " : " fitted to the ") + gun.getHoverName().getString()));
			level.playSound(null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1, 1);
		}
		return InteractionResult.SUCCESS;
	}

	/** Puts it on or takes it off at once, for the dev menu. */
	public static void toggle(ItemStack gun, String id) {
		if (!(Kit.ITEMS.get("part_" + id) instanceof GunPart part) || !part.fits(gun)) return;
		List<String> on = new ArrayList<>(gun.getOrDefault(Kit.PARTS, List.of())); if (!on.remove(id)) { on.removeIf(was -> ((GunPart) Kit.ITEMS.get("part_" + was)).slot.equals(part.slot)); on.add(id); }
		if (on.isEmpty()) gun.remove(Kit.PARTS); else gun.set(Kit.PARTS, List.copyOf(on));
	}
	/** The parts that go on this gun. */
	public static List<GunPart> fitting(ItemStack gun) { return Kit.ITEMS.values().stream().filter(i -> i instanceof GunPart p && p.fits(gun)).map(i -> (GunPart) i).toList(); }

	private static void give(Player p, String part) { if (p.hasInfiniteMaterials()) return; ItemStack s = new ItemStack(Kit.ITEMS.get("part_" + part)); if (!p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY); }
}
