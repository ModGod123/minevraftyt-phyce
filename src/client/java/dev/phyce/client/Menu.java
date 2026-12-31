package dev.phyce.client;

import dev.phyce.Phyce;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.*;
import net.minecraft.util.Mth;

/** The look of PHYCE's own full screens: night, slow colored light, and plain dark buttons. */
final class Menu {
	private Menu() {}
	private static final net.minecraft.resources.Identifier SOFT = Phyce.id("textures/misc/soft.png");
	private static final int[] LIGHT = {0x7a2d8a, 0xff5597, 0x2fd3c2, 0x5a3fd8, 0xffa040, 0x3a7fe0};

	static Dock.Tap button(int x, int y, int w, int h, String s, Runnable go) { return button(x, y, w, h, s, go, () -> false); }
	static Dock.Tap button(int x, int y, int w, int h, String s, Runnable go, BooleanSupplier lit) { return new Dock.Tap(x, y, w, h, s, go, lit); }

	/** Behind everything. */
	static void back(GuiGraphicsExtractor g, int w, int h) {
		double t = System.nanoTime() / 1e9; g.fillGradient(0, 0, w, h, 0xff0d0714, 0xff24102f);
		for (int i = 0; i < 9; i++) { int r = (int) (h * (0.55 + 0.25 * Math.sin(i * 2.1 + t * 0.11))), x = (int) (w * (0.5 + 0.6 * Math.sin(t * 0.043 * (1 + i * 0.13) + i * 1.9))), y = (int) (h * (0.5 + 0.55 * Math.cos(t * 0.037 * (1 + i * 0.11) + i * 2.7))); g.blit(GuiPipeline.TEXTURED, SOFT, x - r, y - r, 0, 0, r * 2, r * 2, 64, 64, 64, 64, 0x46000000 | LIGHT[i % LIGHT.length]); }
	}

	/** The name, letter by letter in its colors, breathing a little. */
	static void logo(GuiGraphicsExtractor g, float cx, float y, float size) {
		double t = System.nanoTime() / 1e9; String s = "PHYCE"; float x = cx - Type.titleWidth(s) * size / 2;
		for (int i = 0; i < 5; i++) { String c = s.substring(i, i + 1); float hue = (float) (0.02 + 0.13 * i / 4.0 + 0.05 * Math.sin(t * 0.8 + i)), up = Mth.sin((float) t * 1.3f + i * 0.9f) * size * 0.6f; g.pose().pushMatrix(); g.pose().translate(x, y + up); g.pose().scale(size, size); Type.title(g, c, 0, 0, 0xff000000 | java.awt.Color.HSBtoRGB(hue, 0.82f, 1), true); g.pose().popMatrix(); x += Type.titleWidth(c) * size; }
	}
}
