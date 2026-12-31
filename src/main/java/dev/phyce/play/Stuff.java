package dev.phyce.play;

import dev.phyce.core.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.Level;

/** Something you use up by holding the use key: eat, drink, smoke, breathe in. What it does stands in Appendix D's details. */
public class Stuff extends Item {
	public final Catalog.Entry entry;
	final Map<String, String> details;
	Stuff(Properties p, Catalog.Entry e) { super(p); entry = e; details = Catalog.details(e.details()); }

	double number(String key, double otherwise) { return details.containsKey(key) ? Double.parseDouble(details.get(key)) : otherwise; }
	/** The original counts health to 100, Minecraft to 20. */
	static float hearts(double health) { return (float) (health / 5); }

	static ItemAttributeModifiers blow(Catalog.Entry e) {
		Map<String, String> d = Catalog.details(e.details()); double hit = Double.parseDouble(d.getOrDefault("blade", d.get("blunt"))), pace = Double.parseDouble(d.get("pace"));
		return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, hearts(hit) - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
			.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, 1 / pace - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
	}

	boolean smoked() { return entry.kind().equals("smoke") || entry.kind().equals("bong"); }
	boolean drunk() { return Set.of("soda", "energy", "beer", "wine", "whiskey", "tea", "lean").contains(entry.item()); }
	/** How many times it can be used before it is gone; 0 means forever. */
	int uses() { return details.containsKey("forever") || entry.kind().equals("bong") ? 0 : entry.kind().equals("meal") ? 5 : (int) number("puffs", 1); }

	@Override public Component getName(ItemStack s) { return Kit.name(s, entry); }
	@Override @SuppressWarnings("deprecation") public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag flag) { Kit.tooltip(s, entry, out); }
	@Override public ItemUseAnimation getUseAnimation(ItemStack s) { return smoked() ? ItemUseAnimation.TOOT_HORN : drunk() ? ItemUseAnimation.DRINK : ItemUseAnimation.EAT; }
	@Override public int getUseDuration(ItemStack s, LivingEntity who) { return entry.kind().equals("melee") ? 0 : smoked() ? 32 : 24; }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (entry.kind().equals("melee")) return InteractionResult.PASS;
		if (dev.phyce.story.Game.telling && player instanceof ServerPlayer p) { dev.phyce.story.Game.now.take(p, entry.item()); return InteractionResult.SUCCESS; }
		if (dev.phyce.story.Game.telling) return InteractionResult.SUCCESS;
		player.startUsingItem(hand); return InteractionResult.CONSUME;
	}

	@Override public void onUseTick(Level level, LivingEntity who, ItemStack s, int left) {
		if (level.isClientSide()) return;
		if (smoked()) { if (left == getUseDuration(s, who) - 1) level.playSound(null, who.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.5f, 1.3f); }
		else if (left % 6 == 0) level.playSound(null, who.blockPosition(), drunk() ? SoundEvents.GENERIC_DRINK.value() : SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.5f, 0.9f + level.getRandom().nextFloat() * 0.2f);
	}

	@Override public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity who) {
		if (!(level instanceof ServerLevel world) || !(who instanceof ServerPlayer p)) return s;
		works(s, p);
		if (smoked()) { puff(world, p, (float) number("cloud", 1)); if (dev.phyce.Phyce.isCity(world) && dev.phyce.world.Home.inside(p.position())) Highs.of(p).body.smoke(0.06 * number("cloud", 1)); }
		if (uses() == 0 || p.hasInfiniteMaterials() && uses() == 1) return s;
		int left = s.getOrDefault(Kit.LEFT, uses()) - 1;
		if (left > 0) s.set(Kit.LEFT, left); else { s.remove(Kit.LEFT); s.shrink(1); }
		return s;
	}

	/** The strain comes from the thing itself (nightjar), or from how it was made (a joint of Blue Dream). */
	String strain(ItemStack s) { return details.getOrDefault("strain", Kit.variant(s)); }

	void works(ItemStack s, ServerPlayer p) {
		String id = entry.item(), acts = details.getOrDefault("acts", id);
		if (details.containsKey("cure")) { Highs.of(p).body.reverse(); return; }
		if (id.equals("papers")) { ItemStack j = new ItemStack(Kit.ITEMS.get("joint")); if (!p.getInventory().add(j)) p.drop(j, false, net.minecraft.util.Prediction.SERVER_ONLY); return; }
		if (details.containsKey("heal")) p.heal(hearts(number("heal", 0)) / Math.max(1, uses() == 5 ? 5 : 1));
		if (!smoked()) p.getFoodData().eat(entry.tab() == Catalog.Tab.FOOD ? 3 : 0, 0.5f);
		if (Body.ALL.containsKey(acts)) {
			// One puff is its share of the whole; a thing that is swallowed works all at once.
			double amount = details.containsKey("amount") ? number("amount", 1) : details.containsKey("dose") ? number("dose", 0.4) : details.containsKey("puffs") ? Math.min(1, number("gain", 1) * (uses() == 0 ? 0.35 : 1.0 / Math.max(1, uses() - 1))) : 1;
			Highs.of(p).body.take(acts, strain(s), amount);
		}
	}

	static void puff(ServerLevel world, ServerPlayer p, float cloud) {
		var at = p.getEyePosition().add(p.getLookAngle().scale(0.5)); var go = p.getLookAngle();
		for (int i = 0; i < 7 * cloud; i++) world.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y - 0.1, at.z, 0, go.x + p.getRandom().nextGaussian() * 0.15, 0.1, go.z + p.getRandom().nextGaussian() * 0.15, 0.04 + 0.03 * p.getRandom().nextFloat());
	}
}
