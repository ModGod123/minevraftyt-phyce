package dev.phyce.client;

import com.google.gson.*;
import com.mojang.blaze3d.buffers.*;
import dev.phyce.Phyce;
import dev.phyce.core.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** How the {@link Mixer}'s values reach the shaders: at the end of Minecraft's own Globals block, once a frame. */
public final class Trip {
	private Trip() {}

	static final Identifier CHAIN = Phyce.id("trip");
	public static final Mixer MIX = new Mixer();
	private static final int N = Mixer.IDS.size(), STOPS = 5;
	private static final float[][] PALETTE = new float[Mixer.PALETTES.size() * STOPS][];
	static {
		for (int i = 0; i < STOPS; i++) PALETTE[i] = new float[] {1, 1, 1};
		int row = 1;
		for (JsonElement e : Data.read("effects").getAsJsonObject().getAsJsonArray("palettes")) { JsonArray c = e.getAsJsonObject().getAsJsonArray("colors"); for (int i = 0; i < STOPS; i++) PALETTE[row * STOPS + i] = rgb(c.get(i).getAsString()); row++; }
	}
	/** What the block grows by. */
	public static final int SIZE = 2 * 64 + 4 * 16 + 4 * N * 16 + PALETTE.length * 16;

	private static float haze, wantHaze, sway, lids, wiggle, wantSway, wantLids, wantWiggle;
	/** What the strongest thing taken is called. */
	static String name = "";
	/** The flash limiter. On unless the player turns it off. */
	static boolean limiter = true;
	private static long last = System.nanoTime();
	private static int slot, frames;
	private static double seconds, ground = Double.NaN;
	private static float yaw, pitch; private static final Vector3f move = new Vector3f();

	private static float[] rgb(String hex) { int v = Integer.parseInt(hex.substring(1), 16); return new float[] {(v >> 16 & 255) / 255f, (v >> 8 & 255) / 255f, (v & 255) / 255f}; }

	static void clear() { MIX.layer(Map.of()); MIX.mode(Map.of()); MIX.normal(false); wantHaze = haze = wantSway = wantLids = wantWiggle = sway = lids = wiggle = 0; name = ""; ground = Double.NaN; }

	private static float felt(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsFloat() : 0; }
	static void hear(JsonObject o) {
		Map<String, Body.Fx> fx = new HashMap<>(); JsonObject all = o.getAsJsonObject("fx"); wantHaze = o.get("haze").getAsFloat(); wantSway = felt(o, "sway"); wantLids = felt(o, "lids"); wantWiggle = felt(o, "wiggle"); name = o.has("name") ? o.get("name").getAsString() : "";
		for (String id : all.keySet()) { JsonObject f = all.getAsJsonObject(id); fx.put(id, new Body.Fx(f.get("s").getAsDouble(), f.get("v").getAsDouble(), f.has("p") ? f.get("p").getAsString() : null)); }
		MIX.layer(fx);
	}

	static float haze() { return haze; }
	/** Unsteady on your feet: the view rolls slowly, and a pill makes it twitch. In radians about x, y and z. */
	public static float[] sway() {
		if (MIX.normal() || sway < 0.01 && wiggle < 0.05) return null;
		double t = System.nanoTime() / 1e9, k = Minecraft.getInstance().options.screenEffectScale().get(), s = sway * 0.028 * k, w = limiter || Math.sin(t * 0.9) < 0.55 ? 0 : wiggle * 0.0035 * k;
		return new float[] {(float) (s * 0.6 * Math.sin(t * 0.73)), (float) (s * 0.8 * Math.sin(t * 0.47) + w * Math.sin(t * 47)), (float) (s * Math.sin(t * 0.61) + s * 0.5 * Math.sin(t * 1.13))};
	}
	/** How far the eyelids have come down, 0 to 0.5. Now and then they nearly shut. */
	static double lids() { double t = System.nanoTime() / 1e9; return MIX.normal() ? 0 : Math.min(0.5, lids * (0.24 + 0.1 * Math.sin(t * 0.5) + 0.5 * Math.pow(Math.max(0, Math.sin(t * 0.37)), 60))); }
	/** Adds something to the text in the corner: the name of what you feel, or the wood you are in. */
	static String showing() { return MIX.normal() ? "Normal vision" : !name.isEmpty() ? name : Walk.on() ? Walk.wood() : MIX.on().isEmpty() ? "" : MIX.name(); }
	/** 0 when everything looks as it is. */
	static float strength() { float most = haze > 0.003f ? 0.01f : 0; for (int i = 0; i < N; i++) most = Math.max(most, (float) MIX.out(i)); return most; }
	private static double out(String id) { return MIX.out(Mixer.IDS.indexOf(id)); }

	/** Depth pulse is the one effect that is neither paint nor bending: the view itself widens and narrows. */
	public static float fov(float fov) { double k = out("depthpulse"); if (k <= 0) return fov; int i = Mixer.IDS.indexOf("depthpulse"); return (float) Math.clamp(fov * (1 + 0.32 * k * Math.sin(MIX.phase(i) * 0.9) * MIX.scale(i)), 20.0, 140.0); }

	private static void ease() {
		long t = System.nanoTime(); float dt = Math.min(0.1f, (t - last) / 1e9f); last = t; seconds += dt;
		float ease = 1 - (float) Math.exp(-dt / 1.6); haze += (wantHaze - haze) * ease; sway += (wantSway - sway) * ease; lids += (wantLids - lids) * ease; wiggle += (wantWiggle - wiggle) * ease; MIX.calm = limiter; MIX.update(dt);
		Minecraft m = Minecraft.getInstance(); frames = strength() > 0 ? frames + 1 : 0;
		if (m.player != null && m.level != null) {
			Vec3 v = m.player.getDeltaMovement(), look = m.player.getLookAngle(); float y = m.player.getYRot(), p = m.player.getXRot(), k = Math.min(1, dt * 8);
			move.lerp(new Vector3f(Math.clamp((y - yaw) / 90 / Math.max(dt, 0.005f), -1f, 1f), Math.clamp((p - pitch) / 90 / Math.max(dt, 0.005f), -1f, 1f), Math.clamp((float) (v.x * look.x + v.z * look.z) * 4, -1f, 1f)), k); yaw = y; pitch = p;
			// In the city the street is the ground; elsewhere it is wherever the player has been standing.
			double to = Phyce.isCity(m.level) && Math.abs(m.player.getY() - dev.phyce.world.CityGenerator.STREET) < 40 ? dev.phyce.world.CityGenerator.STREET : m.player.getY(); ground = Double.isNaN(ground) ? to : ground + (to - ground) * Math.min(1, dt * 0.7);
		}
		if (dt > 0) dt_ = dt;
	}
	private static float dt_ = 0.016f;

	/** Called by the mixin with Minecraft's own values already in place. globals.glsl has the same fields in the same order. */
	public static Std140Builder write(Std140Builder b) {
		ease(); Minecraft m = Minecraft.getInstance(); Camera camera = m.gameRenderer.mainCamera(); Matrix4f forward = camera.getViewRotationProjectionMatrix(new Matrix4f());
		Vec3 feet = m.player == null ? Vec3.ZERO : m.player.position(); int now = (int) (seconds * 7.5); boolean fill = now != slot; slot = now;
		float night = m.level == null ? 0 : Math.clamp(1 - Mth.cos((float) ((m.level.getDefaultClockTime() % 24000 / 24000.0 - 0.25) * Math.PI * 2)) * 2.2f - 0.4f, 0f, 1f);
		b.putMat4f(forward.invert(new Matrix4f())).putMat4f(forward).putVec4(haze, (float) MIX.front(), night, strength() > 0 ? 1 : 0);
		b.putVec4((float) feet.x, (float) (Double.isNaN(ground) ? 0 : ground), (float) feet.z, m.player != null && m.player.isPassenger() ? 4.2f : 2.2f).putVec4(move.x, move.y, move.z, 2 * (float) Math.tan(Math.toRadians(camera.getFov()) / 2)).putVec4(dt_, fill ? now % 4 : now % 4 + 4, frames, limiter ? 1 : 0);
		for (int i = 0; i < N; i++) b.putVec4((float) MIX.out(i), (float) MIX.phase(i), (float) MIX.scale(i), (float) MIX.source(i).frequency());
		for (int i = 0; i < N; i++) b.putVec4((float) Math.cos(MIX.direction(i)), (float) Math.sin(MIX.direction(i)), MIX.source(i).seed(), 0);
		for (int i = 0; i < N; i++) { float[] c = rgb(MIX.source(i).a()); b.putVec4(c[0], c[1], c[2], Mixer.PALETTES.indexOf(MIX.source(i).palette())); }
		for (int i = 0; i < N; i++) { float[] c = rgb(MIX.source(i).b()); b.putVec4(c[0], c[1], c[2], MIX.source(i).blend()); }
		for (float[] c : PALETTE) b.putVec4(c[0], c[1], c[2], 1);
		return b;
	}
}
