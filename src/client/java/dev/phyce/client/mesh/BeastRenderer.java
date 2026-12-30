package dev.phyce.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.entity.Beast;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.*;
import net.minecraft.world.phys.AABB;

/** The walk's creatures in the ordinary world. They move as they do on the walk. */
public final class BeastRenderer extends EntityRenderer<Beast, BeastRenderer.State> {
	public static final class State extends EntityRenderState { String kind = "stag"; float yaw, phase; }
	private static final float[] LEGS = {0, 3.14f, 3.46f, 0.1f};
	public BeastRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0.6f; }
	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(Beast b, State s, float part) { super.extractRenderState(b, s, part); s.kind = b.kind(); s.yaw = b.getYRot(part); s.phase = Mth.lerp(part, b.phaseO, b.phase); }
	@Override protected AABB getBoundingBoxForCulling(Beast b, float part) { return b.getBoundingBox().inflate(b.kind().equals("whale") ? 16 : 2); }
	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		at.pushPose(); at.rotate(Axis.YP.rotationDegrees(180 - s.yaw)); float t = s.ageInTicks * 0.05f;
		switch (s.kind) {
			case "stag" -> Meshes.draw(to, Shape.of("wood/stag"), at, 0xffffff, s.lightCoords, (p, m) -> { if (p.name().startsWith("leg")) m.rotateX(Mth.sin(s.phase + LEGS[p.name().charAt(3) - '0']) * 0.4f); return true; });
			case "whale" -> { at.translate(0, Mth.sin(t * 0.7f) * 1.2f, 0); at.rotate(Axis.XP.rotation(Mth.sin(t) * 0.07f)); Meshes.draw(to, Shape.of("wood/whale"), at, 0xffffff, s.lightCoords, null); }
			default -> { float b = Mth.sin(t * 2.4f); at.translate(0, b * 0.25f, 0); at.scale(1 + b * 0.14f, 1 - b * 0.1f, 1 + b * 0.14f); Meshes.draw(to, Shape.of("wood/jelly"), at, 0xffffff, LightCoordsUtil.FULL_BRIGHT, null); }
		}
		at.popPose(); super.submit(s, at, to, camera);
	}
}
