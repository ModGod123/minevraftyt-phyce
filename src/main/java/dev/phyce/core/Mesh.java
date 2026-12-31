package dev.phyce.core;

import com.google.gson.*;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Reads the models in assets/phyce/meshes. Section 27 of docs/PHYCE.md describes the format. */
public final class Mesh {
	/** One piece that can move by itself. Its corners are measured from x, y, z, which is also what it turns about. */
	public record Part(String name, float x, float y, float z, float[] positions, byte[] normals, byte[] colors, byte[] materials, float[] uvs, int[] indices) {
		public int corners() { return positions.length / 3; }
		public int triangles() { return indices.length / 3; }
	}

	public final List<Part> parts = new ArrayList<>();
	/** Where hands, wheels, muzzles and the like go. Empty for most models. */
	public final JsonObject info;

	/** The simpler model for far away, or the same one where the kit made none. */
	public static String far(String name) { return Set.of("wood/eyeball", "wood/jelly", "wood/stag", "wood/whale").contains(name) ? name : name + "_far"; }

	private Mesh(JsonObject info) { this.info = info; }

	public static Mesh read(InputStream in) throws IOException {
		ByteBuffer file = ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
		if (file.remaining() < 28 || file.getInt(0) != 0x46546c67) throw new IOException("Not a .glb file");
		int length = file.getInt(12); JsonObject doc = JsonParser.parseString(new String(file.array(), 20, length, StandardCharsets.UTF_8)).getAsJsonObject();
		ByteBuffer data = file.slice(28 + length, file.getInt(20 + length)).order(ByteOrder.LITTLE_ENDIAN);
		JsonObject asset = doc.getAsJsonObject("asset"); Mesh mesh = new Mesh(asset.has("extras") ? asset.getAsJsonObject("extras") : new JsonObject());
		for (JsonElement e : doc.getAsJsonArray("nodes")) {
			JsonObject node = e.getAsJsonObject(), shape = doc.getAsJsonArray("meshes").get(node.get("mesh").getAsInt()).getAsJsonObject().getAsJsonArray("primitives").get(0).getAsJsonObject(), at = shape.getAsJsonObject("attributes");
			float[] from = new float[3];
			if (node.has("translation")) for (int i = 0; i < 3; i++) from[i] = node.getAsJsonArray("translation").get(i).getAsFloat();
			mesh.parts.add(new Part(node.get("name").getAsString(), from[0], from[1], from[2], floats(doc, data, at.get("POSITION"), 3), bytes(doc, data, at.get("NORMAL"), 3), bytes(doc, data, at.get("COLOR_0"), 4), bytes(doc, data, at.get("_MATERIAL"), 4),
				at.has("TEXCOORD_0") ? floats(doc, data, at.get("TEXCOORD_0"), 2) : null, indices(doc, data, shape.get("indices"))));
		}
		return mesh;
	}

	private static JsonObject accessor(JsonObject doc, JsonElement id) { return doc.getAsJsonArray("accessors").get(id.getAsInt()).getAsJsonObject(); }
	private static JsonObject view(JsonObject doc, JsonObject accessor) { return doc.getAsJsonArray("bufferViews").get(accessor.get("bufferView").getAsInt()).getAsJsonObject(); }

	private static float[] floats(JsonObject doc, ByteBuffer data, JsonElement id, int size) {
		JsonObject a = accessor(doc, id); float[] out = new float[a.get("count").getAsInt() * size];
		data.slice(view(doc, a).get("byteOffset").getAsInt(), out.length * 4).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(out); return out;
	}

	private static byte[] bytes(JsonObject doc, ByteBuffer data, JsonElement id, int size) {
		JsonObject a = accessor(doc, id); int n = a.get("count").getAsInt(), from = view(doc, a).get("byteOffset").getAsInt(); byte[] out = new byte[n * size];
		// Both kinds lie 4 bytes apart; a normal leaves the fourth one empty.
		for (int i = 0; i < n; i++) data.get(from + i * 4, out, i * size, size);
		return out;
	}

	private static int[] indices(JsonObject doc, ByteBuffer data, JsonElement id) {
		JsonObject a = accessor(doc, id); int n = a.get("count").getAsInt(), from = view(doc, a).get("byteOffset").getAsInt(); boolean small = a.get("componentType").getAsInt() == 5123; int[] out = new int[n];
		for (int i = 0; i < n; i++) out[i] = small ? data.getShort(from + i * 2) & 0xffff : data.getInt(from + i * 4);
		return out;
	}
}
