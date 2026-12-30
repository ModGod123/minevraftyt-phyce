package dev.phyce.dealer.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.dealer.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class DealerClient implements ClientModInitializer {
	public static final KeyMapping USE = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce_dealer.use", InputConstants.Type.KEYBOARD, InputConstants.KEY_F, KeyMapping.Category.register(DealerMod.id("keys"))));

	/** What the title screen asked for: an act to start, or -1 to go on from the save. */
	static int wanted = -1;
	/** The line being spoken, or null. Kept here so that pausing doesn't lose it. */
	static JsonObject line;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(Msg.TYPE, (msg, context) -> hear(context.client(), msg));
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> { line = null; Hud.clear(); });
		ClientTickEvents.END_CLIENT_TICK.register(DealerClient::tick);
		HudElementRegistry.addLast(DealerMod.id("hud"), Hud::draw);
		for (var id : new net.minecraft.resources.Identifier[] {VanillaHudElements.HEALTH_BAR, VanillaHudElements.FOOD_BAR, VanillaHudElements.ARMOR_BAR, VanillaHudElements.AIR_BAR, VanillaHudElements.INFO_BAR,
			VanillaHudElements.INFO_BAR_FOREGROUND, VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.HOTBAR, VanillaHudElements.HELD_ITEM_TOOLTIP})
			HudElementRegistry.replaceElement(id, old -> graphics -> { if (!here()) old.extractRenderState(graphics); });
		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
			if (screen instanceof TitleScreen) Screens.getWidgets(screen).add(Button.builder(Component.translatable("phyce_dealer.title"), b -> client.gui.setScreen(new ActsScreen(screen))).bounds(w / 2 - 100, h / 4 + 24, 200, 20).build());
		});
	}

	/** True in the dealer's world and nowhere else. */
	static boolean here() { Minecraft m = Minecraft.getInstance(); return m.level != null && DealerMod.isCity(m.level); }

	static void say(String about, Object... pairs) {
		JsonObject o = new JsonObject();
		for (int i = 0; i < pairs.length; i += 2) o.add((String) pairs[i], new com.google.gson.Gson().toJsonTree(pairs[i + 1]));
		ClientPlayNetworking.send(Msg.of(about, o));
	}

	private static void tick(Minecraft m) {
		if (!here() || m.player == null) return;
		Hud.tick();
		if (wanted > -2) { if (wanted < 0) say("resume"); else say("start", "act", wanted); wanted = -2; }
		while (USE.consumeClick()) if (m.gui.screen() == null) say("use");
		if (line != null && m.gui.screen() == null) m.gui.setScreen(new TalkScreen());
	}

	private static void hear(Minecraft m, Msg msg) {
		JsonObject o = msg.read();
		switch (msg.about()) {
			case "say" -> { line = o; if (m.gui.screen() instanceof TalkScreen t) t.next(); else if (m.gui.screen() == null) m.gui.setScreen(new TalkScreen()); }
			case "close" -> { line = null; if (m.gui.screen() instanceof TalkScreen) m.gui.setScreen(null); }
			case "trim" -> m.gui.setScreen(new TrimScreen(o.get("n").getAsInt(), o.get("q").getAsDouble()));
			default -> Hud.hear(msg.about(), o);
		}
	}
}
