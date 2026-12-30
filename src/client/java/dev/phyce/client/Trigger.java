package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.*;
import dev.phyce.core.Rules;
import dev.phyce.entity.Car;
import dev.phyce.play.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** A gun in the player's own hands: the trigger, aiming, the kick, and the numbers on the screen. */
public final class Trigger {
	private Trigger() {}

	private static final KeyMapping RELOAD = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.reload", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, PhyceClient.USE.getCategory()));
	/** 0 at the hip, 1 with the sight before the eye. The old values are for drawing between ticks. */
	public static float aim, aimO, kick, kickO, action, actionO, reload, reloadO;
	/** Counts down while the flash at the muzzle shows. */
	public static int flash;
	private static double due, owed; private static int calm;
	private static boolean dry;

	static void register() {
		// The left button is the trigger, so it neither hits nor digs.
		ClientPreAttackCallback.EVENT.register((m, player, clicks) -> {
			if (!(player.getMainHandItem().getItem() instanceof Gun g)) return false;
			if (clicks > 0 && !g.stats(player.getMainHandItem()).auto()) pull(m, g, player.getMainHandItem());
			return true;
		});
		ClientTickEvents.END_CLIENT_TICK.register(Trigger::tick);
		HudElementRegistry.addLast(Phyce.id("held"), Trigger::draw);
	}

	private static boolean ready(Minecraft m, ItemStack s) { return m.player != null && m.gui.screen() == null && !m.player.isSpectator() && !m.player.getCooldowns().isOnCooldown(s); }

	private static void pull(Minecraft m, Gun g, ItemStack s) {
		if (!ready(m, s) || due > 1) return;
		if (g.rounds(s) <= 0 && !Rules.on("dev.noReload")) { if (!dry) PhyceClient.say("reload"); dry = true; return; }
		Gun.Stats a = g.stats(s); PhyceClient.say("fire", "aim", aim > 0.5f); dry = false;
		if (!a.auto()) due = 1200 / a.rpm();
		kick = Math.min(1.6f, kick + (float) (Math.min(1, a.climb() * 45) * Rules.num("gunFeel.kick"))); action = 1; flash = a.quiet() ? 0 : 2;
		double up = a.climb() * Rules.num("gunFeel.recoil") * (aim > 0.5f ? 0.8 : 1);
		owed += Math.toDegrees(up) * 0.75; calm = 3;
		m.player.setXRot((float) (m.player.getXRot() - Math.toDegrees(up))); m.player.setYRot((float) (m.player.getYRot() + Math.toDegrees(up) * (m.player.getRandom().nextFloat() - 0.5f) * 0.8f));
	}

	private static void tick(Minecraft m) {
		aimO = aim; kickO = kick; actionO = action; reloadO = reload;
		if (m.player == null) return;
		ItemStack s = m.player.getMainHandItem(); boolean gun = s.getItem() instanceof Gun; double full = gun ? ((Gun) s.getItem()).stats(s).reload() * 20 : 1;
		aim += ((gun && m.options.keyUse.isDown() && m.gui.screen() == null && !m.player.getCooldowns().isOnCooldown(s) ? 1 : 0) - aim) * 0.42f;
		// After the last shot the barrel comes most of the way down again.
		if (calm > 0) calm--; else if (owed > 0.01) { double back = owed * 0.22 * Math.min(1, Rules.num("gunFeel.settle")); owed -= owed * 0.22; m.player.setXRot((float) (m.player.getXRot() + back)); }
		if (gun && aim > 0.8f && ((Gun) s.getItem()).stats(s).zoom() > 2 && !m.options.keySprint.isDown()) { double sway = Rules.num("gunFeel.sway") * 0.05; m.player.setXRot((float) (m.player.getXRot() + Math.cos(m.player.tickCount * 0.11) * sway)); m.player.setYRot((float) (m.player.getYRot() + Math.cos(m.player.tickCount * 0.067) * sway)); }
		kick *= 0.55f; action = Math.max(0, action - 0.5f); if (flash > 0) flash--;
		reload = gun ? m.player.getCooldowns().getCooldownPercent(s, 0) : 0;
		if (due > 0) due--;
		while (RELOAD.consumeClick()) if (gun) PhyceClient.say("reload");
		if (gun && m.options.keyAttack.isDown()) { Gun g = (Gun) s.getItem(); if (g.stats(s).auto()) { due -= 0; for (shots += g.stats(s).rpm() / 1200; shots >= 1; shots--) pull(m, g, s); } } else shots = 0.999;
	}
	private static double shots;

	/** How much the picture is magnified now. */
	public static float zoom(float part) {
		Minecraft m = Minecraft.getInstance(); if (m.player == null || !(m.player.getMainHandItem().getItem() instanceof Gun g)) return 1;
		return 1 + (float) (g.stats(m.player.getMainHandItem()).zoom() - 1) * net.minecraft.util.Mth.lerp(part, aimO, aim);
	}

	/** In ordinary worlds only what the thing in hand needs: rounds, speed, the name of what you are feeling. */
	private static void draw(GuiGraphicsExtractor g) {
		Minecraft m = Minecraft.getInstance(); if (m.player == null) return;
		int x = g.guiWidth() - 12, y = g.guiHeight() - 24; String line = null, under = null; ItemStack s = m.player.getMainHandItem();
		if (m.player.getVehicle() instanceof Car car) { line = Math.round(car.kmh()) + " km/h"; under = dev.phyce.core.Catalog.of("vehicle_" + car.kind()).name(); }
		else if (s.getItem() instanceof Gun gun) { line = gun.rounds(s) + " / " + (Rules.on("dev.ammo") || m.player.hasInfiniteMaterials() ? "∞" : gun.spare(s)); under = s.getHoverName().getString(); }
		if (line != null) {
			g.pose().pushMatrix(); g.pose().translate(x, y - 12); g.pose().scale(2, 2); g.text(m.font, line, -m.font.width(line), 0, 0xffffffff, true); g.pose().popMatrix();
			g.text(m.font, under, x - m.font.width(under), y + 8, 0xffd8d2e0, true);
		}
		if (!dev.phyce.story.Game.telling && !Trip.showing().isEmpty()) g.text(m.font, Trip.showing(), 12, y + 8, 0xff3ad8c0, true);
	}
}
