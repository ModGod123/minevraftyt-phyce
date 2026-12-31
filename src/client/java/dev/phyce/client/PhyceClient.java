package dev.phyce.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.*;
import dev.phyce.client.mesh.*;
import dev.phyce.entity.Car;
import dev.phyce.play.Kit;
import dev.phyce.world.Things;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.chat.Component;

public class PhyceClient implements ClientModInitializer {
	public static final KeyMapping USE = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.use", InputConstants.Type.KEYBOARD, InputConstants.KEY_F, KeyMapping.Category.register(Phyce.id("keys"))));

	static final KeyMapping NORMAL = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.normal", InputConstants.Type.KEYBOARD, InputConstants.KEY_N, USE.getCategory()));

	static final KeyMapping EDITOR = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.editor", InputConstants.Type.KEYBOARD, InputConstants.KEY_GRAVE, USE.getCategory())), NEXT = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.next_preset", InputConstants.Type.KEYBOARD, InputConstants.KEY_PERIOD, USE.getCategory())), BEFORE = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce.last_preset", InputConstants.Type.KEYBOARD, InputConstants.KEY_COMMA, USE.getCategory()));

	private static KeyMapping key(String name, int code) { return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce." + name, InputConstants.Type.KEYBOARD, code, USE.getCategory())); }
	static final KeyMapping MENU = key("menu", InputConstants.KEY_TAB), GARAGE = key("garage", InputConstants.KEY_B), MAP = key("map", InputConstants.KEY_M);

	/** What the title screen asked for: an act to start, or -1 to go on from the save. */
	static int wanted = -1;
	/** The next Sandbox starts over, with empty pockets. */
	static boolean fresh;
	/** The line being spoken, or null. Kept here so that pausing doesn't lose it. */
	static JsonObject line;

	public static void postEffects(java.util.List<net.minecraft.resources.Identifier> wanted) { wanted.remove(Trip.CHAIN); if (Trip.strength() > 0) wanted.add(Trip.CHAIN); }

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(PersonModel.PERSON, PersonModel::person); ModelLayerRegistry.registerModelLayer(PersonModel.WIZARD, PersonModel::wizard);
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, Things.PERSON, PersonRenderer::new);
		Settings.load(); Meshes.register(); Trigger.register(); Walk.register(); Stains.register();
		Car.push = () -> Minecraft.getInstance().options.keySprint.isDown();
		Car.hit = f -> { if (f > 0.5) say("hit", "f", f); };
		net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Phyce.id("mesh"), ItemMesh.Unbaked.CODEC);
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, Kit.CAR, CarRenderer::new);
		var types = net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER; EntityRenderers.register(types, Kit.FOLK, PersonRenderer::new); EntityRenderers.register(types, Kit.BEAST, BeastRenderer::new); EntityRenderers.register(types, Kit.CHOPPER, CarRenderer.Air::new); EntityRenderers.register(types, Kit.DEBRIS, CarRenderer.Loose::new);
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, Kit.THROWN, net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, Kit.SEAT, net.minecraft.client.renderer.entity.NoopRenderer::new);
		net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Phyce.id("spot"), (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<dev.phyce.world.ModelBlock.Spot, SpotRenderer.State>) c -> new SpotRenderer());
		net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Phyce.id("board"), (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<dev.phyce.world.ShopSign.Board, BoardRenderer.State>) c -> new BoardRenderer());
		ClientPlayNetworking.registerGlobalReceiver(Msg.TYPE, (msg, context) -> hear(context.client(), msg));
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> { line = null; Hud.clear(); Trip.clear(); Walk.end(); Stains.clear(); Sky.clear(); Keypad.open = false; MapScreen.waypoint = null; });
		ClientTickEvents.END_CLIENT_TICK.register(PhyceClient::tick);
		// F would also swap hands. In the mod's worlds its own keys win.
		ClientTickEvents.START_CLIENT_TICK.register(m -> { if (here()) while (m.options.keySwapOffhand.consumeClick()) {} });
		HudElementRegistry.addLast(Phyce.id("hud"), Hud::draw);
		for (var id : new net.minecraft.resources.Identifier[] {VanillaHudElements.HEALTH_BAR, VanillaHudElements.FOOD_BAR, VanillaHudElements.ARMOR_BAR, VanillaHudElements.AIR_BAR, VanillaHudElements.MOUNT_HEALTH, VanillaHudElements.INFO_BAR,
			VanillaHudElements.INFO_BAR_FOREGROUND, VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.HELD_ITEM_TOOLTIP})
			HudElementRegistry.replaceElement(id, old -> graphics -> { if (!here()) old.extractRenderState(graphics); });
		HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, old -> graphics -> { if (!here() || Hud.slots()) old.extractRenderState(graphics); });
		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
			if (screen instanceof TitleScreen) Screens.getWidgets(screen).add(Button.builder(Component.translatable("phyce.title"), b -> client.gui.setScreen(new ModesScreen(screen))).bounds(w / 2 - 100, h / 4 + 24, 200, 20).build());
		});
	}

	/** True in the dealer's world and nowhere else. */
	static boolean here() { Minecraft m = Minecraft.getInstance(); return m.level != null && Phyce.isCity(m.level); }

	static void say(String about, Object... pairs) {
		JsonObject o = new JsonObject();
		for (int i = 0; i < pairs.length; i += 2) o.add((String) pairs[i], new com.google.gson.Gson().toJsonTree(pairs[i + 1]));
		ClientPlayNetworking.send(Msg.of(about, o));
	}

	private static void tick(Minecraft m) {
		if (m.player != null) while (NORMAL.consumeClick()) Trip.MIX.normal(!Trip.MIX.normal());
		if (m.player != null) { while (EDITOR.consumeClick()) m.gui.setScreen(Keypad.before(EditorScreen::new)); while (NEXT.consumeClick()) preset(1); while (BEFORE.consumeClick()) preset(-1); }
		if (!here() || m.player == null) return;
		Walk.tick(m); Stains.tick(m); Sky.tick(m);
		while (MAP.consumeClick()) if (!Walk.on()) m.gui.setScreen(new MapScreen()); while (MENU.consumeClick()) m.gui.setScreen(Walk.on() ? new EditorScreen() : Keypad.before(DevScreen::new)); while (GARAGE.consumeClick()) if (!Walk.on()) m.gui.setScreen(Keypad.before(GarageScreen::new));
		Hud.tick();
		if (wanted > -2) { if (wanted < 0) say("resume"); else say("start", "act", wanted); wanted = -2; if (fresh) say("fresh"); fresh = false; if (Hud.slots()) for (Object[] o : TitleDevScreen.START) { Object[] all = new Object[o.length + 1]; all[0] = "a"; System.arraycopy(o, 0, all, 1, o.length); say("do", all); } TitleDevScreen.START.clear(); }
		while (USE.consumeClick()) if (m.gui.screen() == null) { if (Walk.on()) Walk.legs(); else say("use"); }
		if (line != null && m.gui.screen() == null) m.gui.setScreen(new TalkScreen());
	}

	/** The city's clock, 0 to 24. */
	static double hour() { Minecraft m = Minecraft.getInstance(); return m.level == null ? 12 : (m.level.getOverworldClockTime() / 1000.0 + 6) % 24; }
	private static void preset(int by) { Trip.MIX.normal(false); Trip.MIX.step(by); Hud.toast(Trip.MIX.name()); }

	private static void hear(Minecraft m, Msg msg) {
		JsonObject o = msg.read();
		if (msg.about().equals("hud")) { String mode = o.get("mode").getAsString(); dev.phyce.story.Game.telling = mode.equals("STORY") || mode.equals("DEALER"); if (mode.equals("WALK")) { Walk.begin(m); return; } }
		switch (msg.about()) {
			case "say" -> { line = o; if (m.gui.screen() instanceof TalkScreen t) t.next(); else if (m.gui.screen() == null) m.gui.setScreen(new TalkScreen()); }
			case "close" -> { line = null; if (m.gui.screen() instanceof TalkScreen) m.gui.setScreen(null); }
			case "trip" -> Trip.hear(o);
			case "air" -> Sky.open(o); case "shop" -> m.gui.setScreen(new ShopScreen(o));
			case "stain" -> Stains.hear(o); case "shake" -> Sky.shake(o);
			case "jolt" -> { if (m.player != null && m.player.getVehicle() instanceof Car c) { c.jolt(new net.minecraft.world.phys.Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble())); } }
			case "trim" -> m.gui.setScreen(new TrimScreen(o.get("n").getAsInt(), o.get("q").getAsDouble()));
			default -> Hud.hear(msg.about(), o);
		}
	}
}
