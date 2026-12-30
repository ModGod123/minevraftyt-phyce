package dev.phyce.client;

import com.google.gson.*;
import com.mojang.blaze3d.buffers.*;
import dev.phyce.Phyce;
import dev.phyce.core.Data;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/** The hallucination engine's settings as they are this moment, and how they reach the shaders: at the end of Minecraft's own Globals block. */
public final class Trip {
	private Trip() {}

	static final Identifier CHAIN = Phyce.id("trip");
	private static final int COLORS = 5;
	private static final List<String> IDS = new ArrayList<>();
	private static final Map<String, float[][]> PALETTES = new HashMap<>();
	static {
		JsonObject all = Data.read("effects").getAsJsonObject();
		for (JsonElement e : all.getAsJsonArray("effects")) IDS.add(e.getAsJsonObject().get("id").getAsString());
		for (JsonElement e : all.getAsJsonArray("palettes")) {
			JsonArray c = e.getAsJsonObject().getAsJsonArray("colors"); float[][] rgb = new float[COLORS][];
			for (int i = 0; i < COLORS; i++) { int v = Integer.parseInt(c.get(i).getAsString().substring(1), 16); rgb[i] = new float[] {(v >> 16 & 255) / 255f, (v >> 8 & 255) / 255f, (v & 255) / 255f}; }
			PALETTES.put(e.getAsJsonObject().get("id").getAsString(), rgb);
		}
	}
	/** What the block grows by. */
	public static final int SIZE = 2 * 64 + 16 + IDS.size() * (2 + COLORS) * 16;

	private static final float[] want = new float[IDS.size()], now = new float[IDS.size()], speed = new float[IDS.size()], clock = new float[IDS.size()];
	private static final String[] palette = new String[IDS.size()];
	private static float haze, wantHaze;
	/** N: see things as they are. */
	static boolean normal;
	/** What the strongest thing taken is called. */
	static String name = "";
	private static long last = System.nanoTime();

	static void clear() { Arrays.fill(want, 0); Arrays.fill(now, 0); wantHaze = haze = 0; normal = false; name = ""; }

	static void hear(JsonObject o) {
		Arrays.fill(want, 0); JsonObject fx = o.getAsJsonObject("fx"); wantHaze = o.get("haze").getAsFloat(); name = o.has("name") ? o.get("name").getAsString() : "";
		for (String id : fx.keySet()) {
			int i = IDS.indexOf(id); JsonObject f = fx.getAsJsonObject(id);
			if (i < 0) continue;
			want[i] = f.get("s").getAsFloat(); speed[i] = f.get("v").getAsFloat(); palette[i] = f.has("p") ? f.get("p").getAsString() : "spectrum";
		}
	}

	static float haze() { return haze; }
	/** 0 when everything looks as it is. */
	static float strength() { float most = 0; for (float n : now) most = Math.max(most, n); return most; }

	/** Once a frame: everything slides towards where it should be, so nothing ever snaps. */
	private static void ease() {
		long t = System.nanoTime(); float dt = Math.min(0.1f, (t - last) / 1e9f), k = 1 - (float) Math.exp(-dt / 1.6); last = t;
		haze += (wantHaze - haze) * k;
		for (int i = 0; i < now.length; i++) { float to = normal ? 0 : want[i]; now[i] += (to - now[i]) * (normal ? Math.min(1, k * 6) : k); if (to == 0 && now[i] < 0.004f) now[i] = 0; clock[i] += dt * speed[i]; }
	}

	/** Called by the mixin with Minecraft's own values already in place. */
	public static Std140Builder write(Std140Builder b) {
		ease(); Matrix4f forward = Minecraft.getInstance().gameRenderer.mainCamera().getViewRotationProjectionMatrix(new Matrix4f());
		b.putMat4f(forward.invert(new Matrix4f())).putMat4f(forward).putVec4(haze, 0, 0, strength() > 0 ? 1 : 0);
		for (int i = 0; i < now.length; i++) b.putVec4(now[i], clock[i], 1, 1);
		for (int i = 0; i < now.length; i++) b.putVec4(0, 0, 0, i * 37 % 1000);
		for (int i = 0; i < now.length; i++) for (float[] c : PALETTES.getOrDefault(palette[i], PALETTES.get("spectrum"))) b.putVec4(c[0], c[1], c[2], 1);
		return b;
	}
}
