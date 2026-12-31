package dev.phyce.client;

import dev.phyce.Phyce;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.network.chat.*;
import net.minecraft.util.FormattedCharSequence;

/** PHYCE's own letters: Archivo, wide and bold. Everything the mod writes on the screen goes through here. */
final class Type {
	private Type() {}
	private static final Style UI = Style.EMPTY.withFont(new FontDescription.Resource(Phyce.id("ui"))), TITLE = Style.EMPTY.withFont(new FontDescription.Resource(Phyce.id("title")));
	private static Font font() { return Minecraft.getInstance().font; }
	static Component ui(String s) { return Component.literal(s).withStyle(UI); }
	private static Component title(String s) { return Component.literal(s).withStyle(TITLE); }

	static int width(String s) { return font().width(ui(s)); }
	static int width(FormattedCharSequence s) { return font().width(s); }
	static int titleWidth(String s) { return font().width(title(s)); }
	static List<FormattedCharSequence> split(String s, int room) { return font().split(ui(s), room); }
	/** The beginning of it that fits. */
	static String cut(String s, int room) { while (!s.isEmpty() && width(s) > room) s = s.substring(0, s.length() - 1); return s; }

	static void text(GuiGraphicsExtractor g, String s, int x, int y, int color) { text(g, s, x, y, color, true); }
	static void text(GuiGraphicsExtractor g, String s, int x, int y, int color, boolean shadow) { g.text(font(), ui(s), x, y, color, shadow); }
	static void text(GuiGraphicsExtractor g, FormattedCharSequence s, int x, int y, int color) { g.text(font(), s, x, y, color, true); }
	static void center(GuiGraphicsExtractor g, String s, int x, int y, int color) { text(g, s, x - width(s) / 2, y, color); }
	static void center(GuiGraphicsExtractor g, FormattedCharSequence s, int x, int y, int color) { text(g, s, x - width(s) / 2, y, color); }
	static void title(GuiGraphicsExtractor g, String s, int x, int y, int color, boolean shadow) { g.text(font(), title(s), x, y, color, shadow); }
}
