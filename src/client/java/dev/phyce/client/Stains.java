package dev.phyce.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.phyce.Phyce;
import dev.phyce.core.Rules;
import dev.phyce.entity.*;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.*;

/** What is left on the ground, the walls and the glass before your eyes. It spreads, runs down, dries, and fades. */
final class Stains {
	private Stains() {}
	private record Stain(Vec3 at, Vec3 out, double size, int color, long born, int cell, float turn, boolean print) {}
	private static final net.minecraft.resources.Identifier SPLAT = Phyce.id("textures/misc/splat.png");
	private static final int MOST = 500;
	private static final ArrayDeque<Stain> ALL = new ArrayDeque<>(); private static final Map<Integer, double[]> WET = new HashMap<>(); private static final Random R = new Random(); private static long t;
	/** Drops on the lens: x, y, size, when, which. */
	private static final List<double[]> LENS = new ArrayList<>();

	static void register() { LevelRenderEvents.COLLECT_SUBMITS.register(c -> { if (!ALL.isEmpty()) draw(c.submitNodeCollector(), c.poseStack(), c.gameRenderer().mainCamera().position()); }); }
	static int count() { return ALL.size(); }
	static void clear() { ALL.clear(); LENS.clear(); WET.clear(); }

	static void hear(JsonObject o) { add(new Vec3(o.get("x").getAsDouble(), o.get("y").getAsDouble(), o.get("z").getAsDouble()), new Vec3(o.get("nx").getAsDouble(), o.get("ny").getAsDouble(), o.get("nz").getAsDouble()), o.get("size").getAsDouble(), o.get("c").getAsInt(), false); }
	private static void add(Vec3 at, Vec3 out, double size, int color, boolean print) { while (ALL.size() >= MOST) ALL.poll(); ALL.add(new Stain(at.add(out.scale(0.006 + R.nextDouble() * 0.012)), out, size, color, t, size > 0.9 ? 3 : R.nextInt(3), out.y == 0 ? 0 : R.nextFloat() * 6.28f, print)); }

	static void tick(Minecraft m) {
		t++; long last = (long) (Rules.num("gore.last") * 20); ALL.removeIf(s -> t - s.born > (s.print ? last / 2 : last)); LENS.removeIf(l -> t - l[3] > 90);
		if (m.player.hurtTime > 0 && m.player.hurtTime == m.player.hurtDuration && Rules.on("gore.lens") && Rules.on("gore.on")) for (int i = 0; i < 3; i++) LENS.add(new double[] {R.nextDouble(), R.nextDouble(), 0.1 + R.nextDouble() * 0.2, t, R.nextInt(3)});
		if (t % 2 != 0 || !Rules.on("gore.prints") || ALL.isEmpty()) return;
		// Whoever walks or drives through a pool that is still wet carries some of it along.
		for (Entity e : m.level.getEntities((Entity) null, m.player.getBoundingBox().inflate(40), e -> e instanceof Car || e instanceof LivingEntity && !e.isPassenger())) {
			for (Stain s : ALL) if (!s.print && s.out.y > 0.5 && s.size > 0.7 && t - s.born < Rules.num("gore.dry") * 20 && Math.abs(s.at.y - e.getY()) < 0.3 && e.position().distanceToSqr(s.at) < s.size * s.size * 0.5) { WET.put(e.getId(), new double[] {e instanceof Car ? 22 : 12, e.getX(), e.getZ(), s.color}); break; }
			double[] w = WET.get(e.getId()); if (w == null || Math.hypot(e.getX() - w[1], e.getZ() - w[2]) < 0.55) continue;
			double a = Math.toRadians(e.getYRot()), side = e instanceof Car ? 0.75 : 0.12; w[1] = e.getX(); w[2] = e.getZ(); if (w[0]-- <= 0) { WET.remove(e.getId()); continue; }
			if (e instanceof Car) for (int k : new int[] {-1, 1}) add(new Vec3(e.getX() + Math.cos(a) * side * k, e.getY(), e.getZ() + Math.sin(a) * side * k), new Vec3(0, 1, 0), 0.22, (int) w[3], true); else { int k = w[0] % 2 == 0 ? 1 : -1; add(new Vec3(e.getX() + Math.cos(a) * side * k, e.getY(), e.getZ() + Math.sin(a) * side * k), new Vec3(0, 1, 0), 0.13, (int) w[3], true); }
		}
	}

	private static void draw(net.minecraft.client.renderer.SubmitNodeCollector to, PoseStack at, Vec3 eye) {
		var level = Minecraft.getInstance().level; if (level == null) return; boolean liquid = Rules.on("gore.liquid"); double flow = Rules.num("gore.flow"), dry = Rules.num("gore.dry") * 20, last = Rules.num("gore.last") * 20;
		at.pushPose(); at.translate(-eye.x, -eye.y, -eye.z);
		to.submitCustomGeometry(at, RenderTypes.entityTranslucent(SPLAT), (p, v) -> {
			for (Stain s : ALL) {
				if (s.at.distanceToSqr(eye) > 3600) continue; double age = t - s.born, wet = Math.max(0, 1 - age / dry), spread = !liquid || s.print ? 1 : s.out.y > 0.5 ? 0.35 + 0.65 * Math.min(1, age * flow / 90) : 1, r = s.size * spread, run = liquid && s.out.y == 0 ? Math.min(1.6, age * flow * 0.008) * s.size : 0; float k = (float) (0.42 + 0.58 * wet), gone = (float) Math.clamp((last * (s.print ? 0.5 : 1) - age) / 60, 0, 1);
				int color = (int) (gone * 235) << 24 | (int) ((s.color >> 16 & 255) * k) << 16 | (int) ((s.color >> 8 & 255) * k) << 8 | (int) ((s.color & 255) * k);
				Vec3 up = s.out.y != 0 ? new Vec3(Math.sin(s.turn), 0, Math.cos(s.turn)) : new Vec3(0, 1, 0), side = up.cross(s.out); BlockPos b = BlockPos.containing(s.at.add(s.out.scale(0.3))); int light = LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, b), level.getBrightness(LightLayer.SKY, b)); float u = s.cell % 2 * 0.5f, w = s.cell / 2 * 0.5f;
				double[][] c = {{-r, r, 0, 0}, {-r, -r - run, 0, 0.5}, {r, -r - run, 0.5, 0.5}, {r, r, 0.5, 0}};
				for (double[] q : c) v.addVertex(p, (float) (s.at.x + side.x * q[0] + up.x * q[1]), (float) (s.at.y + side.y * q[0] + up.y * q[1]), (float) (s.at.z + side.z * q[0] + up.z * q[1])).setColor(color).setUv(u + (float) q[2], w + (float) q[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, (float) s.out.x, (float) s.out.y, (float) s.out.z);
			}
		});
		at.popPose();
	}

	static void lens(GuiGraphicsExtractor g) {
		for (double[] l : LENS) { int r = (int) (l[2] * g.guiHeight()), x = (int) (l[0] * g.guiWidth()) - r / 2, y = (int) (l[1] * g.guiHeight()) - r / 2, a = (int) (170 * Math.clamp((90 - (t - l[3])) / 50.0, 0, 1)), c = Integer.parseInt(Rules.get("gore.color").getAsString().substring(1), 16); float u = (int) l[4] % 2 * 0.5f, v = (int) l[4] / 2 * 0.5f;
			g.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, SPLAT, x, y, u * 512, v * 512, r, r, 256, 256, 512, 512, a << 24 | c); }
	}
}
