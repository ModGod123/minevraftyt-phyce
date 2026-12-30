package dev.phyce.client;

import com.google.gson.*;
import dev.phyce.core.Data;
import dev.phyce.play.Town;
import dev.phyce.world.CityGenerator;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** The city from above. A click sets a waypoint, a right click takes it away; drag and scroll to look round. */
final class MapScreen extends Screen {
	static Vec3 waypoint;
	private static final JsonObject PLACES = Data.read("places").getAsJsonObject();
	private double x, z, zoom = 0.42; private boolean dragged;
	private static final int STREET = 0xff8f7aa3, BLOCK = 0xff2a1b38, SEA = 0xff15303a, PARK = 0xff2c6a4a;

	MapScreen() { super(Component.literal("Map")); Vec3 p = Minecraft.getInstance().player.position(); x = p.x; z = p.z; }
	@Override protected void init() { int y = 34; for (JsonElement e : PLACES.getAsJsonArray("landmarks")) { JsonObject p = e.getAsJsonObject(); addRenderableWidget(new Dock.Tap(width - 116, y, 110, 14, p.get("name").getAsString(), () -> { waypoint = new Vec3(p.get("x").getAsDouble(), CityGenerator.STREET, p.get("z").getAsDouble()); x = waypoint.x; z = waypoint.z; }, () -> false)); y += Math.min(16, (height - 40) / 16); } }
	@Override public boolean isPauseScreen() { return false; }
	@Override public boolean keyPressed(KeyEvent e) { if (PhyceClient.MAP.matches(e)) { onClose(); return true; } return super.keyPressed(e); }
	@Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { zoom = Math.clamp(zoom * Math.pow(1.2, sy), 0.12, 2.5); return true; }
	@Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) { if (super.mouseDragged(e, dx, dy)) return true; dragged = true; x -= dx / zoom; z -= dy / zoom; return true; }
	@Override public boolean mouseReleased(MouseButtonEvent e) { boolean was = dragged; dragged = false; if (super.mouseReleased(e) || was || e.x() > width - 120) return true; waypoint = e.button() == 1 ? null : new Vec3(x + (e.x() - (width - 120) / 2.0) / zoom, CityGenerator.STREET, z + (e.y() - height / 2.0) / zoom); return true; }

	@Override public void extractBackground(GuiGraphicsExtractor g) { g.fill(0, 0, width, height, SEA); paint(g, 0, 0, width - 120, height, x, z, zoom, true); g.fill(width - 120, 0, width, height, Dock.INK); g.text(font, "Map", width - 114, 8, Hud.TEXT); g.text(font, waypoint == null ? "No waypoint yet." : "Waypoint " + (int) minecraft.player.position().distanceTo(waypoint) + " m", width - 114, 20, Hud.DIM); }

	/** The city around x, z in that box; also used for the small one in the corner. */
	static void paint(GuiGraphicsExtractor g, int l, int t, int r, int b, double x, double z, double zoom, boolean names) {
		Font f = Minecraft.getInstance().font; g.enableScissor(l, t, r, b); double mx = (l + r) / 2.0, mz = (t + b) / 2.0;
		box(g, -850, -850, 850, 850, STREET, x, z, zoom, mx, mz);
		int far = (int) (Math.max(r - l, b - t) / 2.0 / zoom) / 100 + 2, ci = (int) Math.round(x / 100), cj = (int) Math.round(z / 100);
		for (int i = Math.max(-8, ci - far); i <= Math.min(8, ci + far); i++) for (int j = Math.max(-8, cj - far); j <= Math.min(8, cj + far); j++) { int c = Math.max(Math.abs(i), Math.abs(j)) > 6 ? j <= -7 ? 0xff5a4a34 : j >= 7 ? 0xff34452a : 0xff2b2436 : BLOCK; box(g, i * 100 - 40, j * 100 - 40, i * 100 + 40, j * 100 + 40, c, x, z, zoom, mx, mz); }
		box(g, -40, -40, 40, 140, PARK, x, z, zoom, mx, mz);
		for (Town.Gang q : Town.GANGS) { box(g, q.x() - 40, q.z() - 40, q.x() + 40, q.z() + 40, 0xff000000 | q.color(), x, z, zoom, mx, mz); if (names && zoom > 0.3) g.centeredText(f, q.name(), (int) (mx + (q.x() - x) * zoom), (int) (mz + (q.z() - z) * zoom) - 4, Hud.TEXT); }
		for (JsonElement e : PLACES.getAsJsonArray("landmarks")) { JsonObject p = e.getAsJsonObject(); int px = (int) (mx + (p.get("x").getAsDouble() - x) * zoom), pz = (int) (mz + (p.get("z").getAsDouble() - z) * zoom); g.fill(px - 1, pz - 1, px + 2, pz + 2, Hud.YELLOW); if (names) g.centeredText(f, p.get("name").getAsString(), px, pz - 11, Hud.YELLOW); }
		if (waypoint != null) { int px = (int) Math.clamp(mx + (waypoint.x - x) * zoom, l + 4, r - 4), pz = (int) Math.clamp(mz + (waypoint.z - z) * zoom, t + 4, b - 4); for (int i = -3; i <= 3; i++) { int w = 3 - Math.abs(i); g.fill(px - w, pz + i, px + w + 1, pz + i + 1, Hud.PINK); } }
		var p = Minecraft.getInstance().player; g.pose().pushMatrix(); g.pose().translate((float) (mx + (p.getX() - x) * zoom), (float) (mz + (p.getZ() - z) * zoom)); g.pose().rotate((float) Math.toRadians(p.getYRot() + 180)); for (int i = 0; i < 9; i++) g.fill(-i / 2, i - 5, i / 2 + 1, i - 4, 0xffffffff); g.pose().popMatrix();
		g.disableScissor();
	}
	private static void box(GuiGraphicsExtractor g, double x0, double z0, double x1, double z1, int color, double x, double z, double zoom, double mx, double mz) { g.fill((int) (mx + (x0 - x) * zoom), (int) (mz + (z0 - z) * zoom), (int) (mx + (x1 - x) * zoom), (int) (mz + (z1 - z) * zoom), color); }
}
