package dev.phyce.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.phyce.core.Rules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

/** The dev menu's weather, field of view and wire frames, and the shaking after an explosion. */
public final class Sky {
	private Sky() {}
	private static float gray, thick, shake, wasX, wasY; private static final java.util.Random R = new java.util.Random();

	static void tick(Minecraft m) {
		int w = (int) Rules.num("world.weather"); gray += ((w == 0 ? 0 : w == 1 ? 0.35f : w == 3 ? 0.9f : 0.8f) - gray) * 0.05f; thick += ((w == 3 ? 1 : w == 5 ? 0.6f : 0) - thick) * 0.05f;
		if (Rules.on("dev.fly")) { m.player.getAbilities().mayfly = true; m.player.getAbilities().flying = true; }
		breathe(m.player.position()); if (m.player.tickCount % 40 == 1) skin(m);
		m.wireframe = Rules.on("dev.wire") && RenderSystem.isWireframeAvailable();
		// The picture trembles about where you look, and ends exactly there.
		float x = shake > 0.02f ? (float) R.nextGaussian() * shake : 0, y = shake > 0.02f ? (float) R.nextGaussian() * shake : 0; m.player.setXRot(m.player.getXRot() + x - wasX); m.player.setYRot(m.player.getYRot() + y - wasY); wasX = x; wasY = y; shake *= 0.86f;
	}
	static void shake(JsonObject o) { Minecraft m = Minecraft.getInstance(); if (m.player == null) return; double far = m.player.position().distanceTo(new Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble())); shake = java.lang.Math.min(5, shake + (float) (o.get("s").getAsDouble() * 1.6 / (1 + far * 0.12))); }
	static float shaking() { return shake; }

	public static float fov(float fov) { double want = Rules.num("world.fov"); return want <= 0 ? fov : (float) (fov * want / Minecraft.getInstance().options.fov().get()); }
	private static net.minecraft.resources.Identifier worn;
	/** The hands take their color from the player's own skin: the end of the right arm, and the sleeve from the top of it. */
	private static void skin(Minecraft m) {
		var id = m.player.getSkin().body().texturePath(); if (id.equals(worn)) return;
		if (!COLORS.containsKey(id)) { var file = m.getResourceManager().getResource(id); if (file.isEmpty()) return; try (var in = file.get().open(); var i = com.mojang.blaze3d.platform.NativeImage.read(in)) { skin(id, i); } catch (java.io.IOException e) { dev.phyce.Phyce.LOG.warn("Can't read the skin {}", id, e); worn = id; return; } }
		dev.phyce.client.mesh.Hand.skin = COLORS.get(id)[0]; dev.phyce.client.mesh.Hand.sleeve = COLORS.get(id)[1]; worn = id;
	}
	private static final java.util.Map<net.minecraft.resources.Identifier, int[]> COLORS = new java.util.concurrent.ConcurrentHashMap<>();
	public static void skin(net.minecraft.resources.Identifier id, com.mojang.blaze3d.platform.NativeImage i) { int k = i.getWidth() / 64; if (k > 0 && i.getHeight() >= 32 * k) COLORS.put(id, new int[] {mean(i, 44 * k, 29 * k, 3 * k, 3 * k), mean(i, 44 * k, 21 * k, 3 * k, 4 * k)}); }
	private static int mean(com.mojang.blaze3d.platform.NativeImage i, int x, int y, int w, int h) { long r = 0, g = 0, b = 0; for (int a = 0; a < w; a++) for (int c = 0; c < h; c++) { int p = i.getPixel(x + a, y + c); r += p >> 16 & 255; g += p >> 8 & 255; b += p & 255; } int n = w * h; return (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n); }

	// Bottles of a wood's air that were opened here
	private record Place(dev.phyce.core.Woods.Wood wood, Vec3 at) {}
	private static final java.util.List<Place> OPEN = new java.util.ArrayList<>(); private static dev.phyce.core.Woods.Wood wood; private static float full;
	static void open(JsonObject o) { if (OPEN.size() > 40) OPEN.removeFirst(); OPEN.add(new Place(dev.phyce.core.Woods.ALL.get(o.get("wood").getAsInt()), new Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble()))); }
	static void clear() { OPEN.clear(); wood = null; full = 0; shake = 0; }
	/** The last bottle whose air reaches here: whole for 24 blocks, thinner up to 48. */
	private static void breathe(Vec3 me) { float want = 0; for (Place p : OPEN) { double d = p.at.distanceTo(me); if (d < 48) { wood = p.wood; want = (float) java.lang.Math.min(1, (48 - d) / 24); } } full += (want - full) * 0.05f; }
	static float opened() { return full; }

	public static Vector3fc air(Vector3fc c) {
		if (full > 0.01f && wood != null) { float l = java.lang.Math.max(0.12f, c.x() * 0.3f + c.y() * 0.59f + c.z() * 0.11f) * 1.15f, k = (float) wood.sky() * full; int t = wood.tint(); c = new Vector3f(c).lerp(new Vector3f((t >> 16 & 255) / 255f * l, (t >> 8 & 255) / 255f * l, (t & 255) / 255f * l), java.lang.Math.min(1, k)); } if (gray < 0.01f) return c; float l = c.x() * 0.3f + c.y() * 0.5f + c.z() * 0.2f; return new Vector3f(c).lerp(new Vector3f(l * 0.86f, l * 0.88f, l * 0.92f), gray); }
	public static float fog(float blocks, boolean end) { if (full > 0.01f && wood != null) { float to = end ? (float) (215 - 250 * wood.fog()) : 6; if (blocks > to) blocks += (to - blocks) * full; }
		 return thick < 0.01f ? blocks : blocks + ((end ? 75 : 2) - blocks) * thick * (blocks > (end ? 75 : 2) ? 1 : 0); }
}
