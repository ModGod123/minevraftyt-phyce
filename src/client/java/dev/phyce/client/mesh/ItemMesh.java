package dev.phyce.client.mesh;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import dev.phyce.core.Catalog;
import dev.phyce.play.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.*;
import org.joml.*;

/** Anything from the catalog, in a hand, on the ground or in a frame: its model, with whatever is fitted to it. */
public final class ItemMesh implements SpecialModelRenderer<ItemStack> {
	public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {
		public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());
		@Override public SpecialModelRenderer<ItemStack> bake(BakingContext context) { return new ItemMesh(); }
		@Override public MapCodec<Unbaked> type() { return CODEC; }
	}

	@Override public ItemStack extractArgument(ItemStack s) { return s.copy(); }
	@Override public void getExtents(Consumer<Vector3fc> out) { out.accept(new Vector3f(0.3f, 0.3f, 0.3f)); out.accept(new Vector3f(0.7f, 0.7f, 0.7f)); }

	/** Which model a stack shows now: a meal has as many bites left as it has, a battery may be empty. */
	static String mesh(ItemStack s, Catalog.Entry e) {
		if (e.kind().equals("meal")) return e.mesh() + "_" + s.getOrDefault(Kit.LEFT, 5);
		if (e.item().startsWith("yart")) return e.mesh() + "_empty";
		return e.mesh();
	}

	/** The stack with its model's own origin where the pose stack is. mover may move the gun's working parts. */
	public static void draw(SubmitNodeCollector to, ItemStack s, PoseStack at, int light, boolean near, Meshes.Mover mover) {
		Catalog.Entry e = Kit.entry(s); if (e == null) return;
		String name = mesh(s, e); int paint = s.getItem() instanceof CarItem c ? c.paint(s) : 0xffffff;
		if (e.kind().equals("gun") && !near && !name.equals("item/chowmein")) name += "_low";
		if (e.kind().equals("car") || e.kind().equals("motorbike")) { CarRenderer.model(to, e.item().substring(8), name + "_mid", at, paint, light, 0, 0); return; }
		Meshes.draw(to, Shape.of(name), at, paint, light, mover);
		if (e.item().startsWith("yart") && !Kit.variant(s).isEmpty()) Meshes.draw(to, Shape.of("cart/" + Kit.variant(s)), at, paint, light, (p, m) -> !p.name().equals("oil") || oil(p, m, s));
		if (e.kind().equals("gun")) { List<String> on2 = s.get(Kit.PARTS); if (on2 != null) for (String part : on2) { float[] on = mount(Shape.of(e.mesh()).info, part); if (on != null) { at.pushPose(); at.translate(on[0], on[1], on[2]); Meshes.draw(to, Shape.of("part/" + part), at, paint, light, null); at.popPose(); } } }
	}

	private static boolean oil(Shape.Piece p, Matrix4f m, ItemStack s) { float left = s.getOrDefault(Kit.OIL, 0f); m.scale(1, 1, java.lang.Math.max(0.02f, left)); return left > 0; }

	/** Where a part goes, from what the gun's file says about its rail, its underside and its muzzle. Null: it isn't seen. */
	static float[] mount(JsonObject i, String part) {
		return switch (part) {
			case "box", "holo", "x3" -> i.has("rail") ? new float[] {0, f(i, "rail", 0), f(i, "rail", 1)} : null;
			case "quiet", "brake", "comp" -> i.has("muzzle") ? new float[] {f(i, "muzzle", 0), f(i, "muzzle", 1), f(i, "muzzle", 2)} : null;
			case "grip" -> i.has("under") ? new float[] {0, f(i, "under", 0), f(i, "under", 1)} : null;
			case "laser", "lamp", "light" -> i.has("muzzle") ? new float[] {0.012f, f(i, "muzzle", 1) - 0.032f, f(i, "muzzle", 2) + 0.07f} : null;
			default -> null;
		};
	}
	static float f(JsonObject o, String key, int i) { return o.getAsJsonArray(key).get(i).getAsFloat(); }

	/** The drawn size, in the item's own unit cube. Small things are shown larger than life, or nobody would see them in a hand. */
	@Override public void submit(ItemStack s, PoseStack at, SubmitNodeCollector to, int light, int overlay, boolean foil, int outline) {
		Catalog.Entry e = s == null ? null : Kit.entry(s); if (e == null) return;
		Shape shape = Shape.of(mesh(s, e)); float big = 0; for (int k = 0; k < 3; k++) big = java.lang.Math.max(big, shape.high[k] - shape.low[k]);
		boolean gun = e.kind().equals("gun") || e.kind().equals("melee"); float scale = gun ? 1.25f : java.lang.Math.min(e.placed() || e.kind().equals("car") || e.kind().equals("motorbike") ? 0.62f / big : 2.2f, 0.55f / big);
		at.pushPose(); at.translate(0.5f, 0.5f, 0.5f); at.scale(scale, scale, scale);
		if (!gun) at.translate(-(shape.low[0] + shape.high[0]) / 2, -(shape.low[1] + shape.high[1]) / 2, -(shape.low[2] + shape.high[2]) / 2);
		draw(to, s, at, light, false, null); at.popPose();
	}
}
