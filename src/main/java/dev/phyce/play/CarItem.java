package dev.phyce.play;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.Car;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Parks a vehicle where you point. Sneak and use it in the air for the next color. */
public final class CarItem extends Stuff {
	private static final List<Integer> PAINTS = new ArrayList<>();
	static { for (JsonElement p : Data.read("vehicles").getAsJsonObject().getAsJsonArray("paints")) PAINTS.add(color(p.getAsString())); }
	static int color(String hex) { return Integer.parseInt(hex.substring(1), 16); }
	/** What color a car like this has when nobody chose one. */
	public static int anyPaint(String kind, net.minecraft.util.RandomSource r) { CarItem i = (CarItem) Kit.ITEMS.get("vehicle_" + kind); return i.always != null ? i.always : PAINTS.get(r.nextInt(PAINTS.size())); }
	private final Integer always;

	CarItem(Properties p, Catalog.Entry e) { super(p, e); JsonObject info = Kit.MODELS.getAsJsonObject(e.mesh()).getAsJsonObject("info"); always = info.has("paint") ? color(info.get("paint").getAsString()) : null; }

	/** Some always have the same paint; the others start with one of the twelve. */
	public int paint(ItemStack s) { return always != null ? always : s.getOrDefault(Kit.PAINT, PAINTS.get(Math.floorMod(entry.item().hashCode(), PAINTS.size()))); }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!player.isSecondaryUseActive() && !player.getAbilities().mayBuild) { var hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.NONE); return hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? useOn(new UseOnContext(player, hand, hit)) : InteractionResult.PASS; }
		if (!player.isSecondaryUseActive() || always != null) return InteractionResult.PASS;
		ItemStack s = player.getItemInHand(hand);
		if (!level.isClientSide()) { s.set(Kit.PAINT, PAINTS.get((PAINTS.indexOf(paint(s)) + 1) % PAINTS.size())); player.sendOverlayMessage(Component.literal("■ This color").withColor(paint(s))); }
		return InteractionResult.SUCCESS;
	}

	@Override public InteractionResult useOn(UseOnContext c) {
		if (c.isSecondaryUseActive()) return use(c.getLevel(), c.getPlayer(), c.getHand());
		if (c.getLevel() instanceof ServerLevel level) {
			Car car = new Car(Kit.CAR, level).set(entry.item().substring(8), paint(c.getItemInHand())); var at = c.getClickLocation();
			car.snapTo(at.x, at.y + 0.05, at.z, c.getRotation() + 90, 0);
			if (!level.noCollision(car, car.getBoundingBox().inflate(-0.1, 0, -0.1).move(0, 0.2, 0))) { c.getPlayer().sendOverlayMessage(Component.literal("There is no room for it here")); return InteractionResult.FAIL; }
			car.wanted = true; level.addFreshEntity(car); c.getItemInHand().consume(1, c.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}
}
