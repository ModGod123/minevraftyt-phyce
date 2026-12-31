package dev.phyce.client;

import dev.phyce.core.Woods;
import dev.phyce.story.Mode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Where a walk begins: any of the nineteen woods, or wherever it likes. */
final class WoodsScreen extends Screen {
	private final Screen back;
	WoodsScreen(Screen back) { super(Component.literal("Trippy walk")); this.back = back; }

	@Override protected void init() {
		addRenderableWidget(Menu.button(width / 2 - 100, 30, 200, 20, "Anywhere", () -> go(-1)));
		int w = Math.min(150, (width - 20) / 3 - 4), row = Math.min(22, (height - 100) / 7);
		for (int i = 0; i < Woods.ALL.size(); i++) { int wood = i; addRenderableWidget(Menu.button(width / 2 - 3 * (w + 4) / 2 + i % 3 * (w + 4), 60 + i / 3 * row, w, row - 2, Woods.ALL.get(i).name(), () -> go(wood))); }
		addRenderableWidget(Menu.button(width / 2 - 100, height - 28, 200, 20, "Back", this::onClose));
	}
	private void go(int wood) { Walk.first = wood; PhyceClient.wanted = -1; ActsScreen.world(minecraft, Mode.WALK, this); }
	@Override public void extractBackground(GuiGraphicsExtractor g) { Menu.back(g, width, height); }
	@Override public void onClose() { minecraft.gui.setScreen(back); }
	@Override public void extractRenderState(GuiGraphicsExtractor g) { super.extractRenderState(g); Type.center(g, title.getString(), width / 2, 14, Hud.YELLOW); }
}
