package dev.phyce.client.mesh;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import dev.phyce.Phyce;
import dev.phyce.core.Mesh;
import java.io.InputStream;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** A model from assets/phyce/meshes, kept in the graphics card's memory. */
public final class Shape {
	/** How a piece is drawn. The see-through ones come last. */
	enum Look { SOLID, LEAVES, LAND, FLOOR, GLASS }
	/** A piece that can move by itself; x, y, z is where it sits and what it turns about, middle the center of its box from there. */
	public record Piece(Shape shape, String name, float x, float y, float z, Look look, int first, int count, int base, float[] middle) {}

	static final VertexFormat FORMAT = VertexFormat.builder(0).addAttribute("Position", GpuFormat.RGB32_FLOAT).addAttribute("Color", GpuFormat.RGBA8_UNORM).addAttribute("Normal", GpuFormat.RGBA8_SNORM)
		.addAttribute("Material", GpuFormat.RGBA8_UNORM).addAttribute("UV0", GpuFormat.RG32_FLOAT).build();
	private static final Map<String, Shape> ALL = new HashMap<>();

	public final List<Piece> pieces = new ArrayList<>();
	public final JsonObject info;
	/** Lowest and highest corner of the whole model. */
	public final float[] low = {9e9f, 9e9f, 9e9f}, high = {-9e9f, -9e9f, -9e9f};
	final GpuBuffer corners, indices;

	/** For example "gun/pistol". The first call reads the file. */
	public static Shape of(String name) { return ALL.computeIfAbsent(name, Shape::new); }

	static void clear() { ALL.values().forEach(s -> { s.corners.close(); s.indices.close(); }); ALL.clear(); }

	private Shape(String name) { this(name, read(name)); }
	private Shape(String name, Mesh mesh) { this(name, mesh.parts, mesh.info); }
	/** One made in code. */
	Shape(String name, List<Mesh.Part> parts) { this(name, parts, new JsonObject()); }

	private static Mesh read(String name) {
		try (InputStream in = Minecraft.getInstance().getResourceManager().open(Phyce.id("meshes/" + name + ".glb"))) { return Mesh.read(in); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException("No model called " + name, e); }
	}

	private Shape(String name, List<Mesh.Part> parts, JsonObject info) {
		this.info = info;
		int n = parts.stream().mapToInt(Mesh.Part::corners).sum(), m = parts.stream().mapToInt(p -> p.indices().length).sum(), base = 0, first = 0;
		ByteBuffer v = ByteBuffer.allocateDirect(n * FORMAT.getVertexSize()).order(ByteOrder.nativeOrder()), i = ByteBuffer.allocateDirect(m * 4).order(ByteOrder.nativeOrder());
		for (Mesh.Part p : parts) {
			for (int c = 0; c < p.corners(); c++) {
				for (int k = 0; k < 3; k++) { float at = p.positions()[c * 3 + k]; v.putFloat(at); at += k == 0 ? p.x() : k == 1 ? p.y() : p.z(); low[k] = Math.min(low[k], at); high[k] = Math.max(high[k], at); }
				v.put(p.colors(), c * 4, 4).put(p.normals(), c * 3, 3).put((byte) 0).put(p.materials(), c * 4, 4);
				v.putFloat(p.uvs() == null ? 0 : p.uvs()[c * 2]).putFloat(p.uvs() == null ? 0 : p.uvs()[c * 2 + 1]);
			}
			float[] lo = {9e9f, 9e9f, 9e9f}, hi = {-9e9f, -9e9f, -9e9f}; for (int c = 0; c < p.positions().length; c++) { lo[c % 3] = Math.min(lo[c % 3], p.positions()[c]); hi[c % 3] = Math.max(hi[c % 3], p.positions()[c]); }
			for (int at : p.indices()) i.putInt(at);
			Look look = p.name().equals("land") ? Look.LAND : p.name().equals("floor") ? Look.FLOOR : p.name().startsWith("glass") || p.name().startsWith("oil") ? Look.GLASS : p.uvs() != null ? Look.LEAVES : Look.SOLID;
			pieces.add(new Piece(this, p.name(), p.x(), p.y(), p.z(), look, first, p.indices().length, base, new float[] {(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2})); base += p.corners(); first += p.indices().length;
		}
		corners = RenderSystem.getDevice().createBuffer(() -> name + " corners", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, v.flip());
		indices = RenderSystem.getDevice().createBuffer(() -> name + " indices", GpuBuffer.USAGE_INDEX | GpuBuffer.USAGE_COPY_DST, i.flip());
	}
}
