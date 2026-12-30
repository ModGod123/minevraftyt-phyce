package dev.phyce.dealer.client;

import dev.phyce.dealer.core.Scoring;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Trimming, seen from above the long table. The table is 320 by 160 units, centered on the screen. */
final class TrimScreen extends Screen {
	private static final String[] STEPS = {"Strip the stem", "Clip", "Weigh", "Fold the bag", "Seal"};
	private static final String[] HELP = {"Drag the big leaves away. Gently: they tear.", "Click the pale tips. Leave the flowers alone.", "Hold to sprinkle, and let go early: the last pinch keeps falling.", "Drag the top of the bag down, three times.", "Hold, and run the iron along the fold. Don’t stop in one place."};
	private static final String[] ADVICE = {"Slower on the leaves next time. They’d rather come than be pulled.", "Look for the pale ends. The flowers are what they’re paying for.", "Let go a little before the line. It’s still falling.", "Keep the iron moving. It’s a fold, not a shirt."};
	private static final int LEAVES = 8, TIPS = 15, HEADS = 5, SEAM = 10;
	/** How far a leaf must come, and the seconds below which that was a yank. */
	private static final double AWAY = 34, YANK = 0.15;
	/** Where the fold starts, and how wide each bit of it is. */
	private static final int FOLD = 100, BIT = 12;

	private final int count;
	private final double quality;
	private int step;
	private final double[][] leaf = new double[LEAVES][2], tip = new double[TIPS][2], head = new double[HEADS][2];
	private final boolean[] off = new boolean[LEAVES], clipped = new boolean[TIPS];
	private int torn, hurt, held = -1, folds;
	private double fromX, fromY, mx, my, weight, falling, fold;
	private long grabbed;
	private boolean down;
	private final double[] heat = new double[SEAM];
	private double[] parts;
	private long last = System.nanoTime();

	TrimScreen(int count, double quality) {
		super(Component.literal("Trimming")); this.count = count; this.quality = quality;
		for (int i = 0; i < LEAVES; i++) { leaf[i][0] = 160 + (i % 2 == 0 ? -20 : 20); leaf[i][1] = 38 + i / 2 * 28; }
		for (int i = 0; i < HEADS; i++) { head[i][0] = 100 + i * 30; head[i][1] = i % 2 == 0 ? 62 : 100; }
		for (int i = 0; i < TIPS; i++) { double a = i * 2.1; int h = i % HEADS; tip[i][0] = head[h][0] + Math.cos(a) * 17; tip[i][1] = head[h][1] + Math.sin(a) * 17; }
	}

	double weight() { return weight; }
	boolean heated(int i) { return heat[i] >= 0.3; }

	private int left() { return width / 2 - 160; }
	private int top() { return height / 2 - 74; }

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("Leave the table"), b -> onClose()).bounds(width / 2 - 154, height - 28, 150, 20).build());
		Button next = Button.builder(Component.literal(parts != null ? "Done" : step == 4 ? "Finish" : "Next"), b -> { if (parts != null) onClose(); else advance(); }).bounds(width / 2 + 4, height - 28, 150, 20).build();
		next.active = parts != null || ready(); addRenderableWidget(next); this.next = next;
	}
	private Button next;

	/** Whether the player may go on early. */
	private boolean ready() {
		return switch (step) { case 0 -> allOff(); case 1 -> true; case 2 -> weight > 0.3; case 3 -> folds == 3; default -> sealed() > 0; };
	}

	private boolean allOff() { for (boolean b : off) if (!b) return false; return true; }
	private int clippedCount() { int n = 0; for (boolean b : clipped) if (b) n++; return n; }
	private int sealed() { int n = 0; for (double h : heat) if (h >= 0.3 && h <= 1.2) n++; return n; }

	private void advance() {
		held = -1; down = false;
		if (step < 4) { step++; rebuildWidgets(); return; }
		parts = new double[] {Scoring.strip(torn), Scoring.clip(clippedCount(), hurt), Scoring.weigh(weight), sealed() / (double) SEAM};
		DealerClient.say("trimmed", "parts", parts); rebuildWidgets();
	}

	private double x(double sx) { return sx - left(); }
	private double y(double sy) { return sy - top(); }

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		if (super.mouseClicked(e, twice) || parts != null) return true;
		mx = x(e.x()); my = y(e.y()); down = true; held = -1;
		if (step == 0) for (int i = 0; i < LEAVES; i++) if (!off[i] && Math.abs(mx - leaf[i][0]) < 20 && Math.abs(my - leaf[i][1]) < 10) { held = i; fromX = mx; fromY = my; grabbed = System.nanoTime(); break; }
		if (step == 1) {
			int hit = -1; double near = 7;
			for (int i = 0; i < TIPS; i++) { double d = Math.hypot(mx - tip[i][0], my - tip[i][1]); if (!clipped[i] && d < near) { hit = i; near = d; } }
			if (hit >= 0) clipped[hit] = true;
			else for (double[] h : head) if (Math.hypot(mx - h[0], my - h[1]) < 11) { hurt++; break; }
			if (clippedCount() == TIPS) advance();
		}
		if (step == 3 && my < 60 && mx > 90 && mx < 230) { held = 0; fromY = my; }
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		mx = x(e.x()); my = y(e.y());
		if (step == 0 && held >= 0) {
			if (Math.hypot(mx - fromX, my - fromY) > AWAY) { if ((System.nanoTime() - grabbed) / 1e9 < YANK) torn++; off[held] = true; held = -1; }
			if (allOff()) advance();
		}
		if (step == 3 && held == 0) { fold = Math.max(0, Math.min(1, (my - fromY) / 40)); if (fold >= 1) { folds++; fold = 0; held = -1; if (folds == 3) advance(); } }
		return super.mouseDragged(e, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		if (step == 2 && down) falling = 0.08;
		down = false; held = -1; fold = 0;
		return super.mouseReleased(e);
	}

	@Override public void mouseMoved(double sx, double sy) { mx = x(sx); my = y(sy); }

	/** Once a frame, by the clock, so that it feels the same at any frame rate. */
	private void run(double dt) {
		if (parts != null) return;
		if (step == 2) {
			if (down && my < 150) weight += dt * 0.32;
			else if (falling > 0) { double f = Math.min(falling, dt * 0.2); weight += f; falling -= f; }
		}
		if (step == 4 && down && Math.abs(my - 74) < 16) {
			int i = (int) Math.floor((mx - FOLD) / BIT);
			if (i >= 0 && i < SEAM) heat[i] += dt * 1.8;
			if (sealed() == SEAM) advance();
		}
	}

	@Override public boolean isPauseScreen() { return false; }
	@Override public void extractBackground(GuiGraphicsExtractor g) { g.fill(0, 0, width, height, 0xc0130a1a); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		long now = System.nanoTime(); run(Math.min(0.1, (now - last) / 1e9)); last = now;
		if (parts == null) next.active = ready();
		int names = 0; for (String s : STEPS) names += font.width(s) + 14;
		int nx = width / 2 - names / 2 + 7;
		for (int i = 0; i < STEPS.length; i++) { g.text(font, STEPS[i], nx, 10, parts == null && i == step ? Hud.YELLOW : i < step || parts != null ? Hud.TEAL : Hud.DIM); nx += font.width(STEPS[i]) + 14; }
		if (parts == null) g.centeredText(font, HELP[step], width / 2, 24, Hud.TEXT);
		g.pose().pushMatrix(); g.pose().translate(left(), top());
		for (int i = 0; i < 8; i++) g.fill(0, i * 20, 320, i * 20 + 20, i % 2 == 0 ? 0xff4a2e1f : 0xff533523);
		g.outline(0, 0, 320, 160, 0xff2c1a12);
		if (parts != null) result(g);
		else switch (step) { case 0 -> stem(g); case 1 -> heads(g); case 2 -> scale(g); case 3 -> bag(g, folds + fold); default -> { bag(g, 3); seam(g); } }
		g.pose().popMatrix();
		super.extractRenderState(g);
	}

	private void stem(GuiGraphicsExtractor g) {
		g.fill(157, 14, 163, 146, 0xff2f6a50); bloom(g, 160, 18);
		for (int i = 0; i < LEAVES; i++) if (!off[i]) {
			boolean mine = held == i; int x = (int) (leaf[i][0] + (mine ? (mx - fromX) * 0.6 : 0)), y = (int) (leaf[i][1] + (mine ? (my - fromY) * 0.6 : 0));
			for (int k = 0; k < 20; k++) { int r = (int) (6 * Math.sin(Math.PI * (k + 1) / 21)); g.fill(x - 18 + k * 2, y - r, x - 16 + k * 2, y + r + 1, mine ? 0xff57b98c : i % 2 == 0 ? 0xff3a8a68 : 0xff337a5c); }
			g.fill(x - 16, y, x + 18, y + 1, 0xff235844);
		}
		gauge(g, count(off) / (double) LEAVES, 0, 0);
	}

	private static int count(boolean[] a) { int n = 0; for (boolean b : a) if (b) n++; return n; }

	private void bloom(GuiGraphicsExtractor g, int x, int y) {
		g.fill(x - 9, y - 5, x + 9, y + 6, 0xff2b7458); g.fill(x - 6, y - 8, x + 6, y + 9, 0xff348a69);
		for (int k = 0; k < 6; k++) { int px = x + (int) (Math.cos(k * 1.05) * 5), py = y + (int) (Math.sin(k * 1.05) * 5); g.fill(px - 1, py - 1, px + 2, py + 2, 0xff96f0cd); }
		g.fill(x - 1, y - 1, x + 2, y + 2, 0xffe8fff6);
	}

	private void heads(GuiGraphicsExtractor g) {
		for (double[] h : head) bloom(g, (int) h[0], (int) h[1]);
		for (int i = 0; i < TIPS; i++) if (!clipped[i]) { int x = (int) tip[i][0], y = (int) tip[i][1]; g.fill(x - 3, y - 1, x + 4, y + 2, 0xffd8d28a); g.fill(x - 1, y - 3, x + 2, y + 4, 0xffece7a8); }
		gauge(g, clippedCount() / (double) TIPS, 0, 0);
	}

	private void scale(GuiGraphicsExtractor g) {
		g.fill(110, 96, 210, 120, 0xff8d949a); g.fill(100, 88, 220, 97, 0xffc4cace); g.fill(140, 102, 180, 115, 0xff14231c);
		g.centeredText(font, String.format(Locale.ROOT, "%.2f", weight), 160, 105, weight > 1.06 ? Hud.RED : 0xff7dffb4);
		int pile = (int) Math.min(26, weight * 22); for (int i = 0; i < pile; i++) { int half = (pile - i) * 3 / 2; g.fill(160 - half, 87 - i, 160 + half, 88 - i, i % 3 == 0 ? 0xff57b98c : 0xff2f7a5c); }
		if (down || falling > 0) for (int i = 0; i < 6; i++) { int y = (int) ((System.nanoTime() / 6_000_000 + i * 17) % 60); g.fill(156 + i * 37 % 9, y, 158 + i * 37 % 9, y + 2, 0xff4fd0a0); }
		gauge(g, weight / 1.4, 0.94 / 1.4, 1.06 / 1.4);
	}

	private void bag(GuiGraphicsExtractor g, double folded) {
		int y = 22 + (int) (folded * 14);
		g.fill(100, y, 220, 142, 0xffc09a6a); g.fill(100, y, 106, 142, 0xffab8658); g.fill(214, y, 220, 142, 0xffab8658); g.fill(100, y, 220, y + 14, 0xffd2ae7e); g.fill(100, y + 13, 220, y + 14, 0xff94713f);
		bloom(g, 160, 112);
		if (step == 3) gauge(g, folded / 3, 0, 0);
	}

	private void seam(GuiGraphicsExtractor g) {
		for (int i = 0; i < SEAM; i++) g.fill(FOLD + i * BIT, 70, FOLD + BIT - 1 + i * BIT, 78, heat[i] > 1.2 ? 0xff3a1c10 : heat[i] >= 0.3 ? Hud.TEAL : heat[i] > 0 ? 0xffe0a050 : 0xff94713f);
		int x = (int) mx, y = (int) my; g.fill(x - 9, y - 6, x + 9, y + 7, 0xff9aa2a8); g.fill(x - 6, y - 14, x + 6, y - 7, 0xff2a2226);
		gauge(g, sealed() / (double) SEAM, 0, 0);
	}

	/** A bar along the bottom of the table, with the good part marked when there is one. */
	private void gauge(GuiGraphicsExtractor g, double v, double lo, double hi) {
		g.fill(60, 150, 260, 156, Hud.NIGHT); if (hi > 0) g.fill(60 + (int) (lo * 200), 150, 60 + (int) (hi * 200), 156, 0xff2f8f5f);
		int at = 60 + (int) (Math.min(1, v) * 200); g.fill(60, 152, at, 154, Hud.YELLOW); g.fill(at - 1, 149, at + 1, 157, Hud.TEXT);
	}

	private void result(GuiGraphicsExtractor g) {
		double score = Scoring.TRIM.score(parts); g.fill(40, 10, 280, 150, Hud.PANEL);
		g.centeredText(font, Scoring.TRIM.result(score), 160, 18, Hud.YELLOW);
		g.centeredText(font, count + (count == 1 ? " bag" : " bags") + ", quality " + Math.round(Scoring.TRIM.quality(quality, score) * 100) + "%", 160, 32, Hud.TEAL);
		String[] names = {STEPS[0], STEPS[1], STEPS[2], STEPS[4]}; int worst = 0;
		for (int i = 0; i < 4; i++) {
			if (parts[i] < parts[worst]) worst = i;
			g.text(font, names[i], 60, 50 + i * 14, Hud.TEXT); g.fill(150, 52 + i * 14, 260, 57 + i * 14, Hud.NIGHT); g.fill(150, 52 + i * 14, 150 + (int) (parts[i] * 110), 57 + i * 14, parts[i] > 0.7 ? Hud.TEAL : parts[i] > 0.45 ? Hud.YELLOW : Hud.RED);
		}
		String s = parts[worst] > 0.9 ? "Nothing to add. Don’t let it go to your head." : ADVICE[worst]; int y = 112;
		for (var row : font.split(Component.literal(s), 220)) { g.centeredText(font, row, 160, y, Hud.TEXT); y += 11; }
	}
}
