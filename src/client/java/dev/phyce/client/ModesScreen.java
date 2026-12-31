package dev.phyce.client;

import dev.phyce.Phyce;
import dev.phyce.story.*;
import java.io.IOException;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** PHYCE's own title page. The first time, it warns about flashing pictures instead. */
final class ModesScreen extends Screen {
	private static final Path SEEN = FabricLoader.getInstance().getConfigDir().resolve("phyce-warning-seen");
	private static final String WARNING = "PHYCE shows moving patterns, strong colors and flickering light. They can cause seizures in people with photosensitive epilepsy, and make others feel sick. If you feel unwell, press N for normal vision at any moment, stop, and look at something still.";
	private final Screen back;
	private boolean sure; private Row chosen; private String shown = "walk", before = "walk"; private long since;

	ModesScreen(Screen back) { super(Component.literal("PHYCE")); this.back = back; }

	private boolean warned() { return Files.exists(SEEN); }

	@Override
	protected void init() {
		if (!warned()) {
			addRenderableWidget(Menu.button(width / 2 - 100, height - 60, 200, 20, "I understand", () -> { try { Files.writeString(SEEN, ""); } catch (IOException e) { dev.phyce.Phyce.LOG.error("Can't remember the warning", e); minecraft.gui.setScreen(new ActsScreen(this, Mode.STORY)); return; } rebuildWidgets(); }));
			return;
		}
		boolean saved = Files.exists(Game.file(minecraft.getLevelSource().getLevelPath(Mode.SANDBOX.world))); int y = top() + 44, x = left();
		big(x, y, "Story", "story", "A wizard, a couch, and a door that isn’t there. Twenty-nine chapters", () -> minecraft.gui.setScreen(new ActsScreen(this, Mode.STORY)));
		big(x, y += 21, "Dealer", "dealer", "A flower shop with something else in the back. A separate story in twenty acts", () -> minecraft.gui.setScreen(new ActsScreen(this, Mode.DEALER)));
		if (saved) big(x, y += 21, "Continue sandbox", "sandbox", "Back to the city, with everything you had", () -> sandbox(false));
		// Starting over empties the pockets, so it wants to be sure.
		big(x, y += 21, sure ? "Start over? Click again" : "Sandbox", "sandbox", saved ? "Starts over: on foot by the park with empty pockets. What you carry and your money are lost" : "The whole city with every tool. Start on foot by the park with empty pockets", () -> { if (saved && !sure) { sure = true; rebuildWidgets(); } else sandbox(true); });
		big(x, y += 21, "Trippy walk", "walk", "A forest that never ends, and never stays the same. No goals, just walking", () -> minecraft.gui.setScreen(new WoodsScreen(this)));
		y += 27; for (String s : new String[] {"Settings", "Dev menu", "Back"}) { Row r = new Row(x, y, 90, 13, s, null, "", s.equals("Back") ? this::onClose : () -> minecraft.gui.setScreen(s.equals("Settings") ? new SettingsScreen(this) : new TitleDevScreen(this))); addRenderableWidget(r); y += 14; }
	}
	private void big(int x, int y, String s, String picture, String about, Runnable go) { addRenderableWidget(new Row(x, y, 150, 19, s, picture, about, go)); }
	private void sandbox(boolean fresh) { PhyceClient.fresh = fresh; PhyceClient.wanted = -1; ActsScreen.world(minecraft, Mode.SANDBOX, this); }
	private int left() { return Math.max(14, width / 22); }
	private int top() { return Math.max(8, height / 2 - 122); }

	/** One line of the list. The large ones bring their own picture. */
	private final class Row extends Dock.Tap {
		final String picture, about;
		Row(int x, int y, int w, int h, String s, String picture, String about, Runnable go) { super(x, y, w, h, s, go, () -> false); this.picture = picture; this.about = about; }
		@Override protected void extractContents(GuiGraphicsExtractor g) {
			boolean on = isHoveredOrFocused_(); if (on && picture != null) { chosen = this; } if (on) g.fill(getX() - 5, getY(), getRight(), getBottom(), Hud.YELLOW);
			float k = picture == null ? 1 : 1.5f; String s = getMessage().getString(); k = Math.min(k, (getWidth() - 6f) / Type.width(s)); g.pose().pushMatrix(); g.pose().translate(getX(), getY() + (getHeight() - 8 * k) / 2 + 0.5f); g.pose().scale(k, k); Type.text(g, s, 0, 0, on ? Hud.NIGHT : 0xfff8f1fc, !on); g.pose().popMatrix();
		}
	}

	@Override public void extractBackground(GuiGraphicsExtractor g) {
		Menu.back(g, width, height); if (!warned()) return;
		String now = chosen == null ? "walk" : chosen.picture; if (!now.equals(shown)) { before = shown; shown = now; since = System.nanoTime(); }
		float k = Math.min(1, (System.nanoTime() - since) / 4e8f); if (k < 1) picture(g, before, 1); picture(g, shown, k);
		g.pose().pushMatrix(); g.pose().rotate((float) -Math.PI / 2); g.pose().translate(-height, 0); g.fillGradient(0, 0, height, width * 2 / 3, 0xe60d0714, 0x000d0714); g.pose().popMatrix(); g.fillGradient(0, height * 3 / 4, width, height, 0x000d0714, 0xb00d0714);
	}
	/** Fills the page, whatever its shape, and drifts a little. */
	private void picture(GuiGraphicsExtractor g, String name, float strong) {
		double t = System.nanoTime() / 1e9; int w = Math.max(width, height * 16 / 9) * 106 / 100, h = Math.max(height, width * 9 / 16) * 106 / 100, x = (width - w) / 2 + (int) (Math.sin(t * 0.13) * w * 0.02), y = (height - h) / 2 + (int) (Math.cos(t * 0.1) * h * 0.02);
		g.blit(GuiPipeline.TEXTURED, Phyce.id("textures/gui/title/" + name + ".png"), x, y, 0, 0, w, h, w, h, (int) (strong * 255) << 24 | 0xffffff);
	}
	@Override public void onClose() { minecraft.gui.setScreen(back); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		if (warned()) { Menu.logo(g, left() + 82, top(), 4); if (chosen != null) Type.text(g, chosen.about, left(), height - 18, Hud.TEXT); return; }
		Menu.logo(g, width / 2f, Math.max(16, height / 2f - 100), 4);
		int y = height / 2 - 40; Type.center(g, "Photosensitivity warning", width / 2, y, Hud.PINK);
		for (var row : Type.split(WARNING, Math.min(320, width - 40))) { y += 12; Type.center(g, row, width / 2, y + 4, Hud.TEXT); }
	}
}
