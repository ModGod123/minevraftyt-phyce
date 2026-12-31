package dev.phyce.client;

import dev.phyce.story.Mode;
import java.io.IOException;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** PHYCE's own title page. The first time, it warns about flashing pictures instead. */
final class ModesScreen extends Screen {
	private static final Path SEEN = FabricLoader.getInstance().getConfigDir().resolve("phyce-warning-seen");
	private static final String WARNING = "PHYCE shows moving patterns, strong colors and flickering light. They can cause seizures in people with photosensitive epilepsy, and make others feel sick. If you feel unwell, press N for normal vision at any moment, stop, and look at something still.";
	private final Screen back;

	ModesScreen(Screen back) { super(Component.literal("PHYCE")); this.back = back; }

	private boolean warned() { return Files.exists(SEEN); }

	@Override
	protected void init() {
		if (!warned()) {
			addRenderableWidget(Menu.button(width / 2 - 100, height - 60, 200, 20, "I understand", () -> { try { Files.writeString(SEEN, ""); } catch (IOException e) { dev.phyce.Phyce.LOG.error("Can't remember the warning", e); minecraft.gui.setScreen(new ActsScreen(this, Mode.STORY)); return; } rebuildWidgets(); }));
			return;
		}
		int y = height / 2 - 50;
		for (String s : new String[] {"Story", "Dealer", "Sandbox", "Trippy walk"}) {
			Mode mode = s.equals("Story") ? Mode.STORY : s.equals("Dealer") ? Mode.DEALER : s.equals("Sandbox") ? Mode.SANDBOX : Mode.WALK;
			addRenderableWidget(Menu.button(width / 2 - 100, y, 200, 20, s, () -> { if (mode.words != null) minecraft.gui.setScreen(new ActsScreen(this, mode)); else if (mode == Mode.WALK) minecraft.gui.setScreen(new WoodsScreen(this)); else { PhyceClient.wanted = -1; ActsScreen.world(minecraft, mode, this); } })); y += 24;
		}
		addRenderableWidget(Menu.button(width / 2 - 100, y + 8, 98, 20, "Dev menu", () -> minecraft.gui.setScreen(new TitleDevScreen(this))));
		addRenderableWidget(Menu.button(width / 2 + 2, y + 8, 98, 20, "Back", this::onClose));
	}

	@Override public void extractBackground(GuiGraphicsExtractor g) { Menu.back(g, width, height); }
	@Override public void onClose() { minecraft.gui.setScreen(back); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		Menu.logo(g, width / 2f, Math.max(16, height / 2f - 100), 4);
		if (warned()) return;
		int y = height / 2 - 40; Type.center(g, "Photosensitivity warning", width / 2, y, Hud.PINK);
		for (var row : Type.split(WARNING, Math.min(320, width - 40))) { y += 12; Type.center(g, row, width / 2, y + 4, Hud.TEXT); }
	}
}
