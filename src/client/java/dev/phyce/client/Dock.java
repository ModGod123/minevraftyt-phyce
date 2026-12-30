package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;

/** A menu docked at the left while the world keeps running: a column of page names, then the page, which scrolls. W A S D still move you. */
abstract class Dock extends Screen {
	static final int INK = 0xf21a1024, ROW = 0xff2c1d3b, OVER = 0xff40295a;
	private static final int NAMES = 74, LINE = 15;

	/** Which page of which menu was open last, and how far down. */
	private static final Map<Class<?>, int[]> LAST = new HashMap<>();
	int page; private int scroll, y, deep, left; private double x;

	Dock(String title) { super(Component.literal(title)); int[] l = LAST.getOrDefault(getClass(), new int[2]); page = l[0]; scroll = l[1]; }

	abstract List<String> pages();
	/** Puts the page's controls in, one after another, with the methods below. */
	abstract void fill(int page);

	/** Buttons in the bar at the top. */
	void top() {}
	void corner(String s, int x, int w, Runnable go, boolean lit) { addRenderableWidget(new Tap(4 + x, 3, w, 14, s, go, () -> lit)); }

	int wide() { return Math.clamp(width * 47 / 100, 230, 420); }

	void open(int p) { page = p; scroll = 0; redo(); }
	void redo() { LAST.put(getClass(), new int[] {page, scroll}); rebuildWidgets(); }

	@Override protected void init() {
		List<String> names = pages(); page = Math.min(page, names.size() - 1); int h = Math.min(20, (height - 30) / names.size());
		for (int i = 0; i < names.size(); i++) { int p = i; addRenderableWidget(new Tap(4, 24 + i * h, NAMES - 6, h - 2, names.get(i), () -> i(p), () -> page == p) { @Override boolean name() { return true; } }); }
		top(); corner("Close", wide() - 46, 38, this::onClose, false);
		y = 24 - scroll; left = NAMES + 4; x = 0; fill(page); if (x > 0) y += LINE; deep = y + scroll;
		if (scroll > Math.max(0, deep - height + 10)) { scroll = Math.max(0, deep - height + 10); rebuildWidgets(); }
	}
	private void i(int p) { open(p); }
	private int room() { return wide() - left - 8; }

	private void put(AbstractWidget w) { w.setVisible(w.getY() + w.getHeight() > 22 && w.getY() < height - 2); w.active = w.active && w.getY() >= 20; addRenderableWidget(w); }
	private void line() { if (x > 0) { y += LINE; x = 0; } }

	/** A heading. */
	void head(String s) { line(); y += 5; put(new Words(left, y, room(), 11, s, Hud.YELLOW)); y += 13; }
	void text(String s) { line(); for (var row : font.split(Component.literal(s), room())) { put(new Words(left, y, room(), 10, row, Hud.DIM)); y += 10; } y += 3; }
	/** A button that takes this share of the line: 0.5 puts two side by side. */
	void tap(String s, double share, Runnable go) { tap(s, share, go, () -> false); }
	void tap(String s, double share, Runnable go, BooleanSupplier lit) {
		if (x + share > 1.001) line();
		put(new Tap(left + (int) (room() * x), y, (int) (room() * share) - 3, LINE - 2, s, go, lit)); x += share;
	}
	/** A switch. */
	void flip(String s, BooleanSupplier is, Consumer<Boolean> set) { line(); put(new Tap(left, y, room() - 3, LINE - 2, s, () -> set.accept(!is.getAsBoolean()), is) { @Override boolean knob() { return true; } }); y += LINE; }
	void slide(String s, double low, double high, DoubleSupplier is, DoubleConsumer set) { slide(s, low, high, v -> v >= 100 || v == Math.rint(v) ? String.valueOf(Math.round(v)) : String.valueOf(Math.round(v * 100) / 100.0), is, set); }
	void slide(String s, double low, double high, DoubleFunction<String> say, DoubleSupplier is, DoubleConsumer set) { line(); put(new Slide(left, y, room() - 3, s, low, high, say, is, set)); y += LINE; }
	/** Any drawing of its own that can be clicked. */
	void picture(double share, int tall, BiConsumer<GuiGraphicsExtractor, int[]> draw, String name, Runnable go) { picture(share, tall, draw, name, go, () -> false); }
	void picture(double share, int tall, BiConsumer<GuiGraphicsExtractor, int[]> draw, String name, Runnable go, BooleanSupplier lit) {
		if (x + share > 1.001) { y += tall + 2; x = 0; }
		put(new Tap(left + (int) (room() * x), y, (int) (room() * share) - 3, tall, name, go, lit) { @Override protected void extractContents(GuiGraphicsExtractor g) { g.fill(getX(), getY(), getRight(), getBottom(), isHoveredOrFocused_() ? OVER : ROW); draw.accept(g, new int[] {getX(), getY(), getWidth(), getHeight()}); } }); x += share;
	}
	void pictures(int tall) { if (x > 0) { y += tall + 2; x = 0; } }
	EditBox box(String hint, String value, Consumer<String> typed) { line(); EditBox b = new EditBox(font, left, y, room() - 3, 13, Component.literal(hint)); b.setMaxLength(20000); b.setValue(value); b.setHint(Component.literal(hint)); b.setResponder(typed); put(b); y += LINE + 1; return b; }

	@Override public boolean isPauseScreen() { return false; }
	@Override public void extractBackground(GuiGraphicsExtractor g) { g.fill(0, 0, wide(), height, INK); g.fill(wide(), 0, wide() + 2, height, 0xff5a3a78); }
	@Override public void extractRenderState(GuiGraphicsExtractor g) {
		g.fill(0, 0, wide(), 20, 0xff130a1a); super.extractRenderState(g); if (children().stream().noneMatch(w -> w instanceof Tap t && t.getMessage().equals(title))) g.text(font, title, 8, 6, Hud.YELLOW);
		if (deep > height - 10) { int run = height - 24, bar = Math.max(12, run * run / deep); g.fill(wide() - 4, 22 + (run - bar) * scroll / Math.max(1, deep - height + 10), wide() - 2, 22 + (run - bar) * scroll / Math.max(1, deep - height + 10) + bar, 0xff7a5a98); }
	}
	@Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { if (mx > wide()) return false; int was = scroll; scroll = Math.clamp((int) (scroll - sy * 24), 0, Math.max(0, deep - height + 10)); if (was != scroll) redo(); return true; }

	private boolean typing() { return getFocused() instanceof EditBox b && b.isFocused(); }
	@Override public boolean keyPressed(KeyEvent e) {
		if (typing() && e.key() != InputConstants.KEY_ESCAPE) return super.keyPressed(e);
		if (closes(e)) { onClose(); return true; }
		var o = minecraft.options; for (KeyMapping k : new KeyMapping[] {o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keySprint, o.keyShift}) if (k.matches(e)) { k.setDown(true); return true; }
		return super.keyPressed(e);
	}
	@Override public boolean keyReleased(KeyEvent e) { var o = minecraft.options; for (KeyMapping k : new KeyMapping[] {o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keySprint, o.keyShift}) if (k.matches(e)) k.setDown(false); return super.keyReleased(e); }
	/** The key that opened it closes it too. */
	abstract boolean closes(KeyEvent e);

	/** Presses whatever says this, for the tests. */
	boolean press(String s) { for (var w : children()) if (w instanceof Tap t && t.getMessage().getString().equals(s)) { t.go.run(); return true; } return false; }
	List<Tap> taps() { return children().stream().filter(w -> w instanceof Tap).map(w -> (Tap) w).toList(); }
	List<Slide> slides() { return children().stream().filter(w -> w instanceof Slide).map(w -> (Slide) w).toList(); }

	static class Tap extends AbstractButton {
		boolean lit() { return lit.getAsBoolean(); }
		final Runnable go; private final BooleanSupplier lit;
		Tap(int x, int y, int w, int h, String s, Runnable go, BooleanSupplier lit) { super(x, y, w, h, Component.literal(s)); this.go = go; this.lit = lit; }
		boolean knob() { return false; }
		/** A page's name, down the side. */
		boolean name() { return false; }
		boolean isHoveredOrFocused_() { return active && (isHovered() || isFocused()); }
		@Override public void onPress(InputWithModifiers input) { go.run(); }
		@Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
		@Override protected void extractContents(GuiGraphicsExtractor g) {
			boolean on = lit.getAsBoolean();
			g.fill(getX(), getY(), getRight(), getBottom(), on && !knob() ? name() ? Hud.YELLOW : 0xfff8f1fc : isHoveredOrFocused_() ? OVER : name() ? 0 : ROW);
			fit(g, getMessage().getString(), getX() + 5, getY() + (getHeight() - 8) / 2 + 1, getWidth() - (knob() ? 32 : 10), !active ? 0xff7d7088 : on && !knob() ? Hud.NIGHT : Hud.TEXT, !knob() && !name());
			if (knob()) { int k = getRight() - 24, m = getY() + 2; g.fill(k, m, k + 20, getBottom() - 2, on ? Hud.TEAL : 0xff4a3a58); g.fill(on ? k + 11 : k + 1, m + 1, on ? k + 19 : k + 9, getBottom() - 3, 0xfff8f1fc); }
		}
	}

	static final class Slide extends AbstractSliderButton {
		final double low, high; private final String name; private final DoubleFunction<String> say; final DoubleSupplier is; private final DoubleConsumer set;
		Slide(int x, int y, int w, String s, double low, double high, DoubleFunction<String> say, DoubleSupplier is, DoubleConsumer set) { super(x, y, w, LINE - 2, Component.literal(s), (is.getAsDouble() - low) / (high - low)); this.low = low; this.high = high; name = s; this.say = say; this.is = is; this.set = set; }
		void put(double v) { set.accept(v); value = (v - low) / (high - low); }
		String name() { return name; }
		@Override protected void updateMessage() {}
		@Override protected void applyValue() { set.accept(low + value * (high - low)); }
		@Override public void extractWidgetRenderState(GuiGraphicsExtractor g) {
			Font f = Minecraft.getInstance().font; double v = Math.clamp((is.getAsDouble() - low) / (high - low), 0, 1); int half = getWidth() * 48 / 100, from = getX() + half, run = getWidth() - half - 34, m = getY() + getHeight() / 2; String s = say.apply(is.getAsDouble());
			g.fill(getX(), getY(), getRight(), getBottom(), isHovered() ? OVER : ROW); fit(g, name, getX() + 5, getY() + 3, half - 9, Hud.TEXT, false);
			g.fill(from, m - 1, from + run, m + 1, 0xff5a4a68); g.fill(from, m - 1, from + (int) (run * v), m + 1, Hud.YELLOW); g.fill(from + (int) (run * v) - 2, m - 4, from + (int) (run * v) + 2, m + 4, 0xfff8f1fc); g.text(f, s, getRight() - 4 - f.width(s), getY() + 3, Hud.DIM);
		}
		// The bar is only the right half; the vanilla slider takes the whole width.
		@Override public void onClick(MouseButtonEvent e, boolean twice) { to(e.x()); }
		@Override protected void onDrag(MouseButtonEvent e, double dx, double dy) { to(e.x()); }
		private void to(double mx) { int half = getWidth() * 48 / 100; value = Math.clamp((mx - getX() - half) / (getWidth() - half - 34), 0, 1); applyValue(); }
	}

	/** One line, made smaller until it fits. The dock is narrow and Minecraft's letters are big. */
	static void fit(GuiGraphicsExtractor g, String s, int x, int y, int room, int color, boolean center) {
		Font f = Minecraft.getInstance().font; int w = f.width(s); float k = Math.clamp(room / (float) Math.max(1, w), 0.5f, 0.82f); if (w * k > room) { s = f.plainSubstrByWidth(s, (int) (room / k)); w = f.width(s); }
		g.pose().pushMatrix(); g.pose().translate(center ? x + (room - w * k) / 2 : x, y + (1 - k) * 4); g.pose().scale(k, k); g.text(f, s, 0, 0, color, color != Hud.NIGHT); g.pose().popMatrix();
	}

	private static final class Words extends AbstractWidget {
		private final Object text; private final int color;
		Words(int x, int y, int w, int h, Object s, int color) { super(x, y, w, h, s instanceof String t ? Component.literal(t) : Component.empty()); text = s; this.color = color; active = false; }
		@Override protected void extractWidgetRenderState(GuiGraphicsExtractor g) { Font f = Minecraft.getInstance().font; if (text instanceof String s) g.text(f, s, getX(), getY(), color); else g.text(f, (net.minecraft.util.FormattedCharSequence) text, getX(), getY(), color); }
		@Override protected void updateWidgetNarration(NarrationElementOutput out) {}
	}
}
