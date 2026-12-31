package dev.phyce.core;

import static org.junit.Assert.*;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.junit.Test;

/** Every model file, read the way the game reads it, against the list that came with them; and a model and a picture for every item in the data. */
public class MeshTest {
	private static final Path ASSETS = Path.of("src/main/resources/assets/phyce");

	/** Creatures and the lone eye have no far version; asking for one must give the model itself. */
	@Test public void farAwayThereIsAlwaysAModel() {
		for (Catalog.Entry e : Catalog.ALL) if (e.mesh().startsWith("wood/")) assertTrue(e.mesh(), Files.exists(ASSETS.resolve("meshes/" + Mesh.far(e.mesh()) + ".glb")));
		assertEquals("wood/whale", Mesh.far("wood/whale")); assertEquals("wood/oak_far", Mesh.far("wood/oak"));
	}

	private static Mesh read(String id) throws IOException { try (InputStream in = Files.newInputStream(ASSETS.resolve("meshes/" + id + ".glb"))) { return Mesh.read(in); } }
	private static JsonElement json(String path) throws IOException { return JsonParser.parseString(Files.readString(Path.of("src/main/resources/" + path))); }

	@Test public void everyModelIsWhole() throws IOException {
		JsonObject index = json("assets/phyce/meshes/index.json").getAsJsonObject(); assertTrue(index.size() >= 398);
		for (String id : index.keySet()) {
			JsonObject want = index.getAsJsonObject(id); Mesh mesh = read(id); int triangles = 0; float[] low = {9e9f, 9e9f, 9e9f}, high = {-9e9f, -9e9f, -9e9f}; List<String> names = new ArrayList<>();
			for (Mesh.Part p : mesh.parts) {
				names.add(p.name()); triangles += p.triangles(); int n = p.corners(); assertTrue(id, n > 0 && p.triangles() > 0);
				assertEquals(id, n * 3, p.normals().length); assertEquals(id, n * 4, p.colors().length); assertEquals(id, n * 4, p.materials().length); assertEquals(id, p.name().equals("leaves"), p.uvs() != null);
				for (int i : p.indices()) assertTrue(id, i >= 0 && i < n);
				float[] from = {p.x(), p.y(), p.z()}; for (int i = 0; i < n * 3; i++) { float v = p.positions()[i] + from[i % 3]; low[i % 3] = Math.min(low[i % 3], v); high[i % 3] = Math.max(high[i % 3], v); }
				for (int i = 0; i < n; i++) { double l = 0; for (int k = 0; k < 3; k++) l += Math.pow(p.normals()[i * 3 + k] / 127.0, 2); assertEquals(id + " normal " + i, 1, l, 0.06); }
			}
			assertEquals(id, want.get("triangles").getAsInt(), triangles); assertEquals(id, want.getAsJsonArray("nodes").asList().stream().map(JsonElement::getAsString).toList(), names);
			for (int k = 0; k < 3; k++) assertEquals(id, want.getAsJsonArray("size").get(k).getAsFloat(), high[k] - low[k], 0.002f);
		}
	}

	@Test public void everythingInTheDataHasAModelAndAPicture() throws IOException {
		List<String> ids = new ArrayList<>();
		for (JsonElement g : json("data/phyce/guns.json").getAsJsonArray()) { String id = g.getAsJsonObject().get("id").getAsString(); ids.add(id.equals("chowmein") ? "item/chowmein" : "gun/" + id); }
		for (JsonElement i : json("data/phyce/items.json").getAsJsonArray()) { String id = i.getAsJsonObject().get("id").getAsString(); if (!id.equals("cart")) ids.add("item/" + id); }
		for (JsonElement s : json("data/phyce/strains.json").getAsJsonArray()) if (!s.getAsJsonObject().get("wild").getAsBoolean()) { String id = s.getAsJsonObject().get("id").getAsString(); ids.add("cart/" + id); assertTrue(id, Files.exists(ASSETS.resolve("textures/item/joint/" + id + ".png"))); }
		for (JsonElement v : json("data/phyce/vehicles.json").getAsJsonObject().getAsJsonArray("vehicles")) ids.add("vehicle/" + v.getAsJsonObject().get("id").getAsString());
		for (JsonElement w : json("data/phyce/woods.json").getAsJsonObject().getAsJsonArray("woods")) for (String plant : w.getAsJsonObject().getAsJsonObject("plants").keySet()) ids.add("wood/" + plant.toLowerCase(Locale.ROOT));
		assertTrue(ids.size() > 130);
		for (String id : ids) { assertTrue(id, Files.exists(ASSETS.resolve("meshes/" + id + ".glb"))); assertTrue(id, Files.exists(ASSETS.resolve("textures/item/" + id + ".png"))); }
	}
}
