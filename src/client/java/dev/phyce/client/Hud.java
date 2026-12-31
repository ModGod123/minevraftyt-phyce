package dev.phyce.client;

import com.google.gson.JsonObject;
import dev.phyce.core.Goods;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Everything drawn over the game. */
final class Hud {
	private Hud() {}

	static final int NIGHT = 0xff130a1a, PANEL = 0xe01d1227, TEXT = 0xfff8f1fc, YELLOW = 0xffffc629, TEAL = 0xff2fd3c2, PINK = 0xffff5597, RED = 0xffff4d55, DIM = 0xffb7a6c4;

	private record Note(String text, int until) {}

	private static JsonObject state = new JsonObject();
	private static final List<Note> toasts = new ArrayList<>();
	private static String caption = "", title = "", about = "";
	private static int ticks, captionEnd, titleEnd, black;

	static void clear() { state = new JsonObject(); toasts.clear(); captionEnd = titleEnd = black = 0; }
	static void tick() { ticks++; if (black > 0) black--; toasts.removeIf(t -> t.until < ticks); }

	static void toast(String s) { toasts.add(new Note(s, ticks + 80)); }

	static void hear(String what, JsonObject o) {
		switch (what) {
			case "hud" -> state = o;
			case "caption" -> { caption = o.get("text").getAsString(); captionEnd = ticks + (int) (o.get("s").getAsDouble() * 20); }
			case "toast" -> toasts.add(new Note(o.get("text").getAsString(), ticks + 80));
			case "title" -> { title = o.get("title").getAsString(); about = o.get("about").getAsString(); titleEnd = ticks + 70; }
			case "black" -> black = 16;
			default -> dev.phyce.Phyce.LOG.warn("Didn't understand \"{}\"", what);
		}
	}

	private static String text(String key) { return state.has(key) ? state.get(key).getAsString() : ""; }
	static String goal() { return text("goal"); }
	static String prompt() { return text("prompt"); }
	/** Whether this mode carries things in the nine slots. */
	static boolean slots() { return List.of("STORY", "WALK", "SANDBOX").contains(text("mode")); }
	static int leaf() { return state.has("leaf") ? state.get("leaf").getAsInt() : 0; }

	/** Dark from the top and the bottom, soft at the edge. */
	private static void lids(GuiGraphicsExtractor g, double l) {
		int w = g.guiWidth(), h = g.guiHeight(), a = (int) (h * l * 0.72), b = (int) (h * l), c = (int) (h * (1 - l * 0.8)), d = (int) (h * (1 - l * 0.5));
		g.fill(0, 0, w, a, 0xff0b0708); g.fillGradient(0, a, w, b, 0xff0b0708, 0x000b0708); g.fillGradient(0, c, w, d, 0x000b0708, 0xff0b0708); g.fill(0, d, w, h, 0xff0b0708);
	}

	static void draw(GuiGraphicsExtractor g) {
		Minecraft m = Minecraft.getInstance(); double lid = Trip.lids(); if (lid > 0.005) lids(g, lid);
		if (!PhyceClient.here() || m.gui.screen() instanceof TrimScreen) return;
		Font f = m.font; int w = g.guiWidth(), h = g.guiHeight();
		if (Trip.haze() > 0.01) g.fillGradient(0, 0, w, h, (int) (Trip.haze() * 150) << 24 | 0xcfc6d8, (int) (Trip.haze() * 80) << 24 | 0xb9a8c8);
		if (state.has("money")) corner(g, f, w);
		if (text("mode").equals("SANDBOX")) city(g, f, m, w, h); Stains.lens(g);
		if (state.has("mark")) { JsonObject o = state.getAsJsonObject("mark"); mark(g, f, m, w, h, new Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble()), YELLOW); } else if (MapScreen.waypoint != null && !Walk.on()) mark(g, f, m, w, h, MapScreen.waypoint.add(0, 1.5, 0), PINK);
		for (int i = 0; i < toasts.size(); i++) {
			String s = toasts.get(i).text; List<FormattedCharSequence> rows = Type.split(s, 150); int y = 44 + i * 30;
			g.fill(w - 164, y - 4, w - 6, y + rows.size() * 10 + 2, PANEL);
			for (int r = 0; r < rows.size(); r++) Type.text(g, rows.get(r), w - 158, y + r * 10, TEXT);
		}
		if (state.has("prompt") && m.gui.screen() == null) prompt(g, f, w, h);
		if (captionEnd > ticks) centered(g, f, caption, w, h - 62, TEXT, fade(captionEnd));
		if (titleEnd > ticks) {
			int a = fade(titleEnd);
			g.fill(0, h / 2 - 34, w, h / 2 + 26, a * 3 / 4 << 24 | NIGHT & 0xffffff);
			g.pose().pushMatrix(); g.pose().translate(w / 2f, h / 2f - 24); g.pose().scale(2.5f, 2.5f);
			Type.text(g, title, -Type.width(title) / 2, 0, a << 24 | YELLOW & 0xffffff, false); g.pose().popMatrix();
			Type.center(g, about, w / 2, h / 2 + 8, a << 24 | TEXT & 0xffffff);
		}
		if (black > 0) g.fill(0, 0, w, h, Math.min(255, black * 32) << 24);
	}

	/** 5 to 255: text with less alpha than that is drawn solid. */
	private static int fade(int end) { return Math.clamp((end - ticks) * 20, 5, 255); }

	static void centered(GuiGraphicsExtractor g, Font f, String s, int w, int y, int color, int alpha) {
		List<FormattedCharSequence> rows = Type.split(s, Math.min(340, w - 40)); int wide = rows.stream().mapToInt(Type::width).max().orElse(0);
		g.fill(w / 2 - wide / 2 - 6, y - 5, w / 2 + wide / 2 + 6, y + rows.size() * 11 + 2, alpha * 7 / 8 << 24 | PANEL & 0xffffff);
		for (int r = 0; r < rows.size(); r++) Type.center(g, rows.get(r), w / 2, y + r * 11, alpha << 24 | color & 0xffffff);
	}

	private static void corner(GuiGraphicsExtractor g, Font f, int w) {
		int y = 8; Type.text(g, "$" + state.get("money").getAsInt(), 8, y, TEAL); y += 13;
		if (leaf() > 0) { Type.text(g, "Leaf " + state.get("leaf").getAsInt(), 8, y, DIM); y += 11; }
		int x = 8;
		if (state.has("goods")) for (var e : state.getAsJsonObject("goods").entrySet()) {
			Goods.Product p = Goods.PRODUCTS.get(e.getKey()); String s = p.name() + " " + e.getValue().getAsInt();
			g.fill(x, y + 2, x + 5, y + 7, 0xff000000 | p.color()); Type.text(g, s, x + 8, y, TEXT); x += Type.width(s) + 18;
		}
		if (x > 8) y += 13;
		if (state.has("goal")) for (FormattedCharSequence row : Type.split(state.get("goal").getAsString(), Math.min(220, w / 2))) { Type.text(g, row, 8, y, YELLOW); y += 10; }
		if (state.has("checks")) for (var e : state.getAsJsonArray("checks")) {
			JsonObject c = e.getAsJsonObject(); boolean done = c.get("done").getAsBoolean(); y += 2;
			g.outline(9, y, 7, 7, done ? TEAL : DIM); if (done) g.fill(11, y + 2, 14, y + 5, TEAL); Type.text(g, c.get("text").getAsString(), 20, y, done ? DIM : TEXT); y += 9;
		}
	}

	static int money() { return state.has("money") ? state.get("money").getAsInt() : 0; }
	static int stars() { return state.has("police") ? state.getAsJsonObject("police").get("stars").getAsInt() : 0; }

	/** Stars, health, nitro and the small map. */
	private static void city(GuiGraphicsExtractor g, Font f, Minecraft m, int w, int h) {
		int n = stars(); if (n > 0) { boolean lost = state.getAsJsonObject("police").get("search").getAsBoolean(); g.pose().pushMatrix(); g.pose().translate(w - 12, 8); g.pose().scale(1.6f, 1.6f); for (int i = 0; i < 5; i++) Type.text(g, "★", -9 * (5 - i), 0, i < n && !(lost && ticks / 6 % 2 == 0) ? YELLOW : 0x60f8f1fc); g.pose().popMatrix(); }
		int s = 58, x = 10, y = h - s - 26; g.fill(x - 2, y - 2, x + s + 2, y + s + 2, TEAL); MapScreen.paint(g, x, y, x + s, y + s, m.player.getX(), m.player.getZ(), 0.3, false);
		float full = Math.clamp(m.player.getHealth() / m.player.getMaxHealth(), 0f, 1f); g.fill(x - 2, y + s + 5, x + s + 2, y + s + 9, PANEL); g.fill(x - 2, y + s + 5, x - 2 + (int) ((s + 4) * full), y + s + 9, full > 0.3f ? TEAL : RED);
		if (m.player.getVehicle() instanceof dev.phyce.entity.Car c && c.hasNitro()) { g.fill(w - 72, h - 8, w - 12, h - 5, PANEL); g.fill(w - 72, h - 8, w - 72 + (int) (60 * c.nitro), h - 5, 0xff5fd8ff); }
	}

	private static void prompt(GuiGraphicsExtractor g, Font f, int w, int h) {
		String key = PhyceClient.USE.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT), s = state.get("prompt").getAsString();
		int k = Type.width(key) + 8, all = k + 6 + Type.width(s), x = w / 2 - all / 2, y = h / 2 + 26;
		g.fill(x - 5, y - 5, x + all + 5, y + 13, PANEL);
		g.fill(x, y - 2, x + k, y + 10, YELLOW); Type.text(g, key, x + 4, y, NIGHT, false); Type.text(g, s, x + k + 6, y, TEXT);
		if (state.has("busy")) g.fill(x - 5, y + 13, x - 5 + (int) ((all + 10) * state.get("busy").getAsDouble()), y + 15, TEAL);
	}

	/** A diamond where the goal is, held at the edge of the screen when it's out of view. */
	private static void mark(GuiGraphicsExtractor g, Font f, Minecraft m, int w, int h, Vec3 at, int color) {
		var cam = m.gameRenderer.mainCamera(); Vec3 to = at.subtract(cam.position());
		var fwd = cam.forwardVector(); var up = cam.upVector(); var left = cam.leftVector();
		double depth = to.x * fwd.x() + to.y * fwd.y() + to.z * fwd.z(), side = -(to.x * left.x() + to.y * left.y() + to.z * left.z()), rise = to.x * up.x() + to.y * up.y() + to.z * up.z();
		double scale = h / 2.0 / Math.tan(Math.toRadians(cam.getFov()) / 2), away = Math.max(0.1, Math.abs(depth));
		double x = side / away * scale, y = -rise / away * scale;
		if (depth < 0.1) { x = Math.signum(side) * w; y = 0; }
		int px = (int) Math.clamp(w / 2.0 + x, 12, w - 12), py = (int) Math.clamp(h / 2.0 + y, 12, h - 40);
		for (int i = -4; i <= 4; i++) { int r = 4 - Math.abs(i); g.fill(px - r, py + i, px + r + 1, py + i + 1, color); }
		int blocks = (int) to.length(); if (blocks > 3) Type.center(g, blocks + " m", px, py + 8, TEXT);
	}
}
