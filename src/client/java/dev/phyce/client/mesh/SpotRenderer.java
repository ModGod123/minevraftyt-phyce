package dev.phyce.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.world.ModelBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** Furniture, street things and plants where they stand. */
public final class SpotRenderer implements BlockEntityRenderer<ModelBlock.Spot, SpotRenderer.State> {
	public static final class State extends BlockEntityRenderState { String mesh; float turn, scale; boolean lit, far; }

	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(ModelBlock.Spot spot, State s, float part, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
		BlockEntityRenderer.super.extractRenderState(spot, s, part, camera, cracks);
		var state = spot.getBlockState(); if (!(state.getBlock() instanceof ModelBlock b)) return;
		s.mesh = b.entry.mesh(); s.turn = ModelBlock.turn(state); s.scale = ModelBlock.scale(state); s.lit = state.getValue(ModelBlock.LIT);
		s.far = (s.mesh.startsWith("wood/") || s.mesh.equals("street/tree")) && !spot.getBlockPos().closerToCenterThan(camera, 40 * s.scale);
	}

	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		if (s.mesh == null) return;
		at.pushPose(); at.translate(0.5f, 0, 0.5f); at.rotate(Axis.YP.rotationDegrees(180 - s.turn)); at.scale(s.scale, s.scale, s.scale);
		Meshes.draw(to, Shape.of(s.far ? s.mesh + "_far" : s.mesh), at, 0xffffff, s.lightCoords, s.lit ? null : Meshes.DARK); at.popPose();
	}

	/** Trees are far taller than the piece of world they stand in, so that piece being hidden doesn't hide them. */
	@Override public boolean shouldRenderOffScreen() { return true; }
	@Override public int getViewDistance() { return 192; }
}
