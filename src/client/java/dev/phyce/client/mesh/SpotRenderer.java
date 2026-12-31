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
	public static final class State extends BlockEntityRenderState { String mesh, light; int lamp = -1; float turn, scale; boolean lit, far; }

	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(ModelBlock.Spot spot, State s, float part, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
		BlockEntityRenderer.super.extractRenderState(spot, s, part, camera, cracks);
		var state = spot.getBlockState(); if (!(state.getBlock() instanceof ModelBlock b)) return;
		s.mesh = b.entry.mesh(); s.turn = ModelBlock.turn(state); s.scale = ModelBlock.scale(state); s.lit = state.getValue(ModelBlock.LIT);
		// The original draws the television's picture and the purple tube apart from the furniture.
		s.light = !s.lit ? null : s.mesh.equals("home/television") ? "hand/static_" + spot.getLevel().getGameTime() / 2 % 4 : s.mesh.equals("den/grow_lamp") ? "hand/tube" : null;
		s.lamp = -1; if (s.lit && s.mesh.equals("street/signal")) { long now = spot.getLevel().getGameTime(); boolean x = Math.abs(Math.sin(Math.toRadians(s.turn))) > 0.7; s.lamp = !dev.phyce.entity.Car.green(now, x) ? 2 : dev.phyce.entity.Car.green(now + 30, x) ? 0 : 1; }
		s.far = (s.mesh.startsWith("wood/") || s.mesh.equals("street/tree")) && !spot.getBlockPos().closerToCenterThan(camera, 40 * s.scale);
	}

	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		if (s.mesh == null) return;
		at.pushPose(); at.translate(0.5f, 0, 0.5f); at.rotate(Axis.YP.rotationDegrees(180 - s.turn)); at.scale(s.scale, s.scale, s.scale);
		Meshes.draw(to, Shape.of(s.far ? dev.phyce.core.Mesh.far(s.mesh) : s.mesh), at, 0xffffff, s.lightCoords, s.lit ? null : Meshes.DARK); if (s.lamp >= 0) lamps(s, at, to); if (s.light != null) Meshes.draw(to, Shape.of(s.light), at, 0xffffff, s.lightCoords, null); at.popPose();
	}

	/** Green, amber or red on each of its heads, by the clock the traffic goes by. */
	private static void lamps(State s, PoseStack at, SubmitNodeCollector to) {
		var all = Shape.of(s.mesh).info.getAsJsonArray("lamps");
		for (int i = s.lamp; i < all.size(); i += 3) { var l = all.get(i).getAsJsonArray(); at.pushPose(); at.translate(l.get(0).getAsFloat(), l.get(1).getAsFloat(), l.get(2).getAsFloat()); Meshes.draw(to, Shape.of("hand/lens"), at, Integer.parseInt(l.get(3).getAsString().substring(1), 16), s.lightCoords, null); at.popPose(); }
	}

	/** Trees are far taller than the piece of world they stand in, so that piece being hidden doesn't hide them. */
	@Override public boolean shouldRenderOffScreen() { return true; }
	@Override public int getViewDistance() { return 192; }
}
