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
		m.wireframe = Rules.on("dev.wire") && RenderSystem.isWireframeAvailable();
		// The picture trembles about where you look, and ends exactly there.
		float x = shake > 0.02f ? (float) R.nextGaussian() * shake : 0, y = shake > 0.02f ? (float) R.nextGaussian() * shake : 0; m.player.setXRot(m.player.getXRot() + x - wasX); m.player.setYRot(m.player.getYRot() + y - wasY); wasX = x; wasY = y; shake *= 0.86f;
	}
	static void shake(JsonObject o) { Minecraft m = Minecraft.getInstance(); if (m.player == null) return; double far = m.player.position().distanceTo(new Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble())); shake = java.lang.Math.min(5, shake + (float) (o.get("s").getAsDouble() * 1.6 / (1 + far * 0.12))); }
	static float shaking() { return shake; }

	public static float fov(float fov) { double want = Rules.num("world.fov"); return want <= 0 ? fov : (float) (fov * want / Minecraft.getInstance().options.fov().get()); }
	public static Vector3fc air(Vector3fc c) { if (gray < 0.01f) return c; float l = c.x() * 0.3f + c.y() * 0.5f + c.z() * 0.2f; return new Vector3f(c).lerp(new Vector3f(l * 0.86f, l * 0.88f, l * 0.92f), gray); }
	public static float fog(float blocks, boolean end) { return thick < 0.01f ? blocks : blocks + ((end ? 75 : 2) - blocks) * thick * (blocks > (end ? 75 : 2) ? 1 : 0); }
}
