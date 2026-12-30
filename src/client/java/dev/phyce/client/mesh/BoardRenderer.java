package dev.phyce.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.Phyce;
import dev.phyce.world.ShopSign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

/** The boards over the shops: a painted panel five blocks wide with a rim, and big letters lit from behind. */
public final class BoardRenderer implements BlockEntityRenderer<ShopSign.Board, BoardRenderer.State> {
	public static final class State extends BlockEntityRenderState { String text = ""; float turn; int color; }
	private static final net.minecraft.resources.Identifier PLAIN = Phyce.id("textures/misc/plain.png");
	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(ShopSign.Board b, State s, float part, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) { BlockEntityRenderer.super.extractRenderState(b, s, part, camera, cracks); s.text = b.text; s.turn = b.getBlockState().getValue(ShopSign.FACING).toYRot(); s.color = ShopSign.color(b.text); }

	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		Font f = Minecraft.getInstance().font; var line = Component.literal(s.text).getVisualOrderText(); float k = Math.min(0.062f, 4.3f / Math.max(1, f.width(line)));
		at.pushPose(); at.translate(0.5, 0.5, 0.5); at.rotate(Axis.YP.rotationDegrees(-s.turn)); at.translate(0, 0, -0.5);
		to.submitCustomGeometry(at, RenderTypes.entityCutout(PLAIN), (p, v) -> { box(p, v, -2.5f, -0.40f, 0, 2.5f, 0.42f, 0.14f, shade(s.color, 0.55f), s.lightCoords); box(p, v, -2.43f, -0.33f, 0.1f, 2.43f, 0.35f, 0.16f, s.color, LightCoordsUtil.FULL_BRIGHT); });
		at.translate(0, 0, 0.172); at.scale(k, -k, k); to.submitText(at, -f.width(line) / 2f + 0.5f, -4, line, false, Font.DisplayMode.POLYGON_OFFSET, LightCoordsUtil.FULL_BRIGHT, 0xfffff4dc, 0, 0); at.popPose();
	}
	private static int shade(int c, float k) { return (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k); }
	private static void box(PoseStack.Pose p, com.mojang.blaze3d.vertex.VertexConsumer v, float x0, float y0, float z0, float x1, float y1, float z1, int c, int light) {
		float[][] q = {{x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1}, {x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0}, {x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0}, {x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0}, {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0}};
		for (float[] f : q) for (int i = 0; i < 4; i++) v.addVertex(p, f[i * 3], f[i * 3 + 1], f[i * 3 + 2]).setColor(0xff000000 | c).setUv(i == 1 || i == 2 ? 1 : 0, i > 1 ? 1 : 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, f[12], f[13], f[14]);
	}
	@Override public boolean shouldRenderOffScreen() { return true; }
	@Override public int getViewDistance() { return 128; }
}
