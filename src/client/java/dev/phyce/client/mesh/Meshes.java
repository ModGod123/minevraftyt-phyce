package dev.phyce.client.mesh;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.*;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.FilterMode;
import dev.phyce.Phyce;
import java.nio.*;
import java.util.*;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.feature.*;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.resources.Identifier;
import org.joml.*;

/** Draws the kit's models. Items, entities and blocks all come here; equal pieces are drawn together in one go. */
public final class Meshes implements FeatureRenderer<Meshes.Node> {
	private static final FeatureRendererType<Node> TYPE = FeatureRendererType.create("PHYCE mesh");

	record Node(Shape.Piece piece, Matrix4f pose, int paint, int light, float glow, int more, float[] bend) implements SubmitNode { Node(Shape.Piece piece, Matrix4f pose, int paint, int light, float glow, int more) { this(piece, pose, paint, light, glow, more, NO_BEND); }
		 @Override public FeatureRendererType<Node> featureType() { return TYPE; } }
	/** A car's dents, see the shader: eight numbers. */
	private static final float[] NO_BEND = new float[8];
	private record Batch(Shape.Piece piece, int from, int count) {}
	private record Group(GpuBufferSlice view, List<Batch> batches) {}

	/** What differs from copy to copy: three rows of its place, its paint, its light. */
	private static final VertexFormat COPY = VertexFormat.builder(1).addAttribute("PlaceX", GpuFormat.RGBA32_FLOAT).addAttribute("PlaceY", GpuFormat.RGBA32_FLOAT).addAttribute("PlaceZ", GpuFormat.RGBA32_FLOAT)
		.addAttribute("Paint", GpuFormat.RGBA8_UNORM).addAttribute("UV2", GpuFormat.RG16_SINT).addAttribute("Extra", GpuFormat.RG32_FLOAT).addAttribute("Dents", GpuFormat.RGBA32_FLOAT).addAttribute("Middle", GpuFormat.RGBA32_FLOAT).build();
	private static final Identifier LEAF = Phyce.id("meshes/street/leaf.png");
	private static final Map<Shape.Look, RenderPipeline> PIPELINES = new EnumMap<>(Shape.Look.class);
	static {
		for (Shape.Look look : Shape.Look.values()) {
			var b = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET).withLocation(Phyce.id("pipeline/mesh_" + look.name().toLowerCase(Locale.ROOT))).withVertexShader(Phyce.id("core/mesh")).withFragmentShader(Phyce.id("core/mesh"))
				.withBindGroupLayout(BindGroupLayouts.LIGHTING).withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2).withVertexBinding(0, Shape.FORMAT).withVertexBinding(1, COPY).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
				.withCull(look == Shape.Look.SOLID).withShaderDefine("LOOK_" + look.name());
			b.withColorTargetState(look == Shape.Look.GLASS ? new ColorTargetState(BlendFunction.TRANSLUCENT) : ColorTargetState.DEFAULT);
			b.withDepthStencilState(look == Shape.Look.GLASS ? new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false) : DepthStencilState.DEFAULT);
			PIPELINES.put(look, b.build());
		}
	}

	private final List<Group> groups = new ArrayList<>();
	private ByteBuffer copies = ByteBuffer.allocateDirect(COPY.getVertexSize() * 1024).order(ByteOrder.nativeOrder());
	private GpuBufferSlice uploaded;
	/** Looked up before drawing starts: the first time, that uploads it. */
	private com.mojang.renderpearl.api.textures.GpuTextureView leaf;

	public static void register() { FeatureRendererRegistry.register(TYPE, Meshes::new); }

	/** One piece on its own, with the pose stack at the model's origin. */
	static void piece(SubmitNodeCollector to, Shape.Piece p, PoseStack at, int paint, int light) { to.submitCustom(SubmitRenderPhases.SOLID, new Node(p, new Matrix4f(at.last().pose()).translate(p.x(), p.y(), p.z()), paint, light, 1, 0)); }
	/** The forest's sheets: paint is the ground's color, more the color of what glows. */
	static void draw(SubmitNodeCollector to, Shape shape, PoseStack at, int paint, int light, int more) { for (Shape.Piece p : shape.pieces) to.submitCustom(SubmitRenderPhases.SOLID, new Node(p, new Matrix4f(at.last().pose()), paint, light, 1, more)); }

	/** The whole model. The mover may turn or shift each piece about its own origin; null leaves them. */
	public static void draw(SubmitNodeCollector to, Shape shape, PoseStack at, int paint, int light, Mover mover) { draw(to, shape, at, paint, light, mover, null); }
	/** bend: front + 32 rear, left + 32 right + 1024 roof (each 0 to 31), creasing, length; then room for each piece's own place, and width. */
	static void draw(SubmitNodeCollector to, Shape shape, PoseStack at, int paint, int light, Mover mover, float[] bend) {
		for (Shape.Piece p : shape.pieces) {
			Matrix4f place = new Matrix4f(at.last().pose()).translate(p.x(), p.y(), p.z());
			if (mover != null && !mover.move(p, place)) continue;
			boolean last = p.look() == Shape.Look.GLASS && !Minecraft.getInstance().options.improvedTransparency().get();
			to.submitCustom(last ? SubmitRenderPhases.TRANSLUCENT_CUSTOM_GEOMETRY : SubmitRenderPhases.SOLID, new Node(p, place, paint, light, mover == DARK ? 0 : 1, 0, bend == null ? NO_BEND : new float[] {bend[0], bend[1], bend[2], bend[3], p.x(), p.y(), p.z(), bend[4]}));
		}
	}

	/** Moves nothing, but switches off whatever glows. */
	static final Mover DARK = (piece, place) -> true;

	/** Changes a piece's place. False leaves the piece out. */
	public interface Mover { boolean move(Shape.Piece piece, Matrix4f place); }

	@Override public void beginPrepare(FeatureFrameContext context) { groups.clear(); copies.clear(); uploaded = null; }

	@Override public void prepareGroup(FeatureFrameContext context, List<Node> nodes, boolean ordered) {
		leaf = context.textureManager().getTexture(LEAF).textureView();
		Map<Shape.Piece, List<Node>> same = new LinkedHashMap<>();
		for (Node n : nodes) same.computeIfAbsent(n.piece, p -> new ArrayList<>()).add(n);
		List<Batch> batches = new ArrayList<>();
		same.forEach((piece, list) -> {
			batches.add(new Batch(piece, copies.position() / COPY.getVertexSize(), list.size()));
			for (Node n : list) {
				if (copies.remaining() < COPY.getVertexSize()) copies = ByteBuffer.allocateDirect(copies.capacity() * 2).order(ByteOrder.nativeOrder()).put(copies.flip());
				Matrix4f m = n.pose;
				copies.putFloat(m.m00()).putFloat(m.m10()).putFloat(m.m20()).putFloat(m.m30()).putFloat(m.m01()).putFloat(m.m11()).putFloat(m.m21()).putFloat(m.m31()).putFloat(m.m02()).putFloat(m.m12()).putFloat(m.m22()).putFloat(m.m32());
				copies.put((byte) (n.paint >> 16)).put((byte) (n.paint >> 8)).put((byte) n.paint).put((byte) 255).putInt(n.light).putFloat(n.glow).putFloat(n.more); for (float f : n.bend) copies.putFloat(f);
			}
		});
		batches.sort(Comparator.comparing(b -> b.piece.look()));
		groups.add(new Group(RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy()), batches));
	}

	@Override public void finishPrepare(FeatureFrameContext context) {
		if (copies.position() > 0) uploaded = RenderSystem.getDevice().createCommandEncoder().transientMemory().uploadGpu(copies.flip(), 16, GpuBuffer.USAGE_VERTEX);
	}

	@Override public void executeGroup(FeatureFrameContext context, OitStage stage, RenderPass pass, int index, List<Node> nodes, boolean ordered) {
		if (uploaded == null || stage != null) return;
		Group group = groups.get(index); Shape.Look look = null; var samplers = RenderSystem.getSamplerCache();
		for (Batch b : group.batches) {
			if (look != b.piece.look()) {
				look = b.piece.look(); pass.setPipeline(RenderSystem.getCompiledPipeline(PIPELINES.get(look), pass.activeSubpass())); RenderSystem.bindDefaultUniforms(pass);
				pass.setUniform("DynamicTransforms", group.view); pass.setVertexBuffer(1, uploaded);
				pass.setUniform("Sampler0", leaf, samplers.getRepeat(FilterMode.LINEAR, true));
				pass.setUniform("Sampler2", context.lightmap(), samplers.getClampToEdge(FilterMode.LINEAR));
			}
			pass.setVertexBuffer(0, b.piece.shape().corners.slice()); pass.setIndexBuffer(b.piece.shape().indices, IndexType.INT);
			pass.drawIndexed(b.piece.count(), b.count, b.piece.first(), b.piece.base(), b.from);
		}
	}
}
