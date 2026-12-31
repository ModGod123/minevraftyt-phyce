package dev.phyce.client.mesh;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.client.Trigger;
import dev.phyce.core.Catalog;
import dev.phyce.play.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** What you see of yourself: your hands, and what they hold. The pose stack starts at the eye. */
public final class Held {
	private Held() {}

	/** For the art test: looks at the hands from another side, in radians about a point 0.4 before the eye. */
	public static float orbitYaw, orbitPitch, back;
	/** Also for it: how far from the middle of the picture the sights were in the last frame, as a share of their distance. */
	public static float off; private static final org.joml.Matrix4f EYE = new org.joml.Matrix4f();

	/** @param down 0 when it is up, 1 when it has just been put away; use goes from 0 to 1 while the use key is held. */
	public static void draw(SubmitNodeCollector to, ItemStack s, PoseStack at, int light, float part, float down, float swing, float use, float time) {
		Catalog.Entry e = Kit.entry(s); if (e == null) return; EYE.set(at.last().pose()).invert();
		at.pushPose(); at.translate(0, -0.45f * down, 0.1f * down); at.rotate(Axis.XP.rotation(-0.6f * down));
		if (back != 0) { at.translate(0, -0.02f, -0.4f - back); at.rotate(Axis.XP.rotation(orbitPitch)); at.rotate(Axis.YP.rotation(orbitYaw)); at.translate(-0.08f, 0.12f, 0.4f); }
		float calm = e.kind().equals("gun") ? 1 - 0.8f * Trigger.aim : 1; at.translate(0.0016f * calm * Mth.sin(time * 0.05f), 0.0022f * calm * Mth.sin(time * 0.083f), 0);
		if (e.kind().equals("gun")) gun(to, s, e, at, light, part); else if (e.kind().equals("melee")) club(to, s, at, light, swing); else small(to, s, e, at, light, swing, use, time);
		at.popPose();
	}

	private static void gun(SubmitNodeCollector to, ItemStack s, Catalog.Entry e, PoseStack at, int light, float part) {
		Shape shape = Shape.of(e.mesh()); JsonObject i = shape.info; float aim = Mth.lerp(part, Trigger.aimO, Trigger.aim), kick = Mth.lerp(part, Trigger.kickO, Trigger.kick), act = Mth.lerp(part, Trigger.actionO, Trigger.action), load = Mth.lerp(part, Trigger.reloadO, Trigger.reload);
		boolean noodle = !i.has("view"); float[] view = noodle ? new float[] {0.12f, -0.16f, -0.36f} : new float[] {ItemMesh.f(i, "view", 0), ItemMesh.f(i, "view", 1), ItemMesh.f(i, "view", 2)};
		float sx = noodle ? 0 : ItemMesh.f(i, "sight", 0), sy = noodle ? 0.1f : ItemMesh.f(i, "sight", 1), az = noodle ? -0.36f : i.get("aim").getAsFloat();
		// Out and down for the first and last tenth of a reload, and tilted in between.
		float tilt = Math.clamp(Math.min(load, 1 - load) * 7, 0f, 1f); tilt = load > 0 ? tilt * tilt * (3 - 2 * tilt) : 0;
		at.translate(Mth.lerp(aim, view[0], -sx), Mth.lerp(aim, view[1], -sy), Mth.lerp(aim, view[2], az)); at.translate(0, -0.03f * tilt, 0.035f * kick);
		at.rotate(Axis.XP.rotation(0.09f * kick * (1 - 0.5f * aim) + 0.32f * tilt)); at.rotate(Axis.ZP.rotation(-0.42f * tilt)); at.rotate(Axis.YP.rotation(0.12f * tilt));
		org.joml.Vector3f eye = at.last().pose().transformPosition(sx, sy, 0, new org.joml.Vector3f()); EYE.transformPosition(eye); off = (float) Math.hypot(eye.x, eye.y) / Math.max(0.01f, -eye.z);
		float travel = i.has("travel") ? i.get("travel").getAsFloat() : 0, out = load > 0.08f && load < 0.92f ? Math.clamp(Math.min((load - 0.08f) * 5, (0.92f - load) * 4), 0f, 1f) : 0; String action = i.has("action") ? i.get("action").getAsString() : "none";
		ItemMesh.draw(to, s, at, light, true, (p, m) -> {
			switch (p.name()) {
				case "slide", "bolt" -> { if (action.equals(p.name()) || action.equals("slide")) m.translate(0, 0, travel * act); }
				case "pump" -> m.translate(0, 0, travel * Mth.sin((float) Math.PI * Math.clamp(act, 0f, 1f)));
				case "mag" -> { if (out > 0) { if (out > 0.98f) return false; m.translate(0, -0.22f * out, 0.03f * out); } }
				case "barrels", "cyl" -> m.rotateZ(act * 1.05f);
				case "trigger" -> m.rotateX(-0.2f * act);
				case "rocket" -> { return ((Gun) s.getItem()).rounds(s) > 0; }
				default -> {}
			}
			return true;
		});
		Shape.Piece trigger = shape.pieces.stream().filter(p -> p.name().equals("trigger")).findFirst().orElse(null); float tx = trigger == null ? 0 : trigger.x(), ty = trigger == null ? 0 : trigger.y(), tz = trigger == null ? 0.03f : trigger.z();
		// Right hand: web of the thumb against the back of the grip, first finger on the trigger, palm to the left.
		at.pushPose(); at.translate(tx + 0.024f, ty - 0.014f, tz + 0.108f); at.rotate(Axis.YP.rotation(0.12f)); at.rotate(Axis.XP.rotation(0.12f)); at.rotate(Axis.ZP.rotation(-1.5f)); Hand.draw(to, true, Hand.TRIGGER, at, light, 0.05f, 0.35f); at.popPose();
		// Left hand: round the other one on a pistol, under the fore-end on anything long. It goes for the magazine in a reload.
		at.pushPose(); boolean both = !i.has("offHand") || i.get("offHand").isJsonPrimitive();
		if (both) { at.translate(tx - 0.036f, ty - 0.045f - 0.2f * out, tz + 0.085f); at.rotate(Axis.YP.rotation(-0.5f)); at.rotate(Axis.XP.rotation(0.25f)); at.rotate(Axis.ZP.rotation(1.35f)); Hand.draw(to, false, Hand.SUPPORT, at, light, 0.1f, -0.25f); }
		else { at.translate(ItemMesh.f(i, "offHand", 0) - 0.028f, ItemMesh.f(i, "offHand", 1) - 0.052f - 0.16f * out, ItemMesh.f(i, "offHand", 2) + 0.075f + 0.1f * out); at.rotate(Axis.YP.rotation(-0.55f)); at.rotate(Axis.XP.rotation(0.42f)); at.rotate(Axis.ZP.rotation(2.6f)); Hand.draw(to, false, Hand.WRAP, at, light, -0.2f, -0.1f); }
		at.popPose();
	}

	private static void club(SubmitNodeCollector to, ItemStack s, PoseStack at, int light, float swing) {
		float hit = Mth.sin(swing * (float) Math.PI), wind = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
		at.translate(0.24f - 0.2f * wind, -0.24f + 0.08f * hit, -0.42f - 0.14f * hit); at.rotate(Axis.YP.rotation(0.25f + 1.1f * wind)); at.rotate(Axis.XP.rotation(1.05f - 1.25f * hit)); at.rotate(Axis.ZP.rotation(-0.25f));
		ItemMesh.draw(to, s, at, light, true, null);
		at.translate(0.026f, -0.012f, 0.08f); at.rotate(Axis.ZP.rotation(-1.5f)); Hand.draw(to, true, Hand.WRAP, at, light, 0.5f, 0.2f);
	}

	/** Things you eat, drink, smoke, throw or put down: held up in one hand, and brought to the mouth. */
	private static void small(SubmitNodeCollector to, ItemStack s, Catalog.Entry e, PoseStack at, int light, float swing, float use, float time) {
		Shape shape = Shape.of(ItemMesh.mesh(s, e)); float w = shape.high[0] - shape.low[0], h = shape.high[1] - shape.low[1], d = shape.high[2] - shape.low[2], big = Math.max(w, Math.max(h, d));
		float k = big > 0.34f ? 0.24f / big : big < 0.075f ? 0.075f / big : 1, up = Math.clamp(use * 5, 0f, 1f); up = up * up * (3 - 2 * up); boolean thin = Math.max(Math.min(w, h), Math.min(h, d)) * k < 0.022f || big * k < 0.14f && big <= 0.34f; float bite = up * 0.012f * Mth.sin(time * 1.3f), hit = Mth.sin(swing * (float) Math.PI);
		at.translate(Mth.lerp(up, 0.17f, 0.03f), Mth.lerp(up, -0.19f, -0.115f) + bite, Mth.lerp(up, -0.4f, -0.27f) - 0.12f * hit); at.rotate(Axis.YP.rotation(0.35f * (1 - up))); at.rotate(Axis.XP.rotation(0.15f + 0.35f * up - 0.5f * hit));
		// Some models stand on their origin and some hang from it; here their middle is what counts.
		float cx = (shape.low[0] + shape.high[0]) / 2, cy = (shape.low[1] + shape.high[1]) / 2, cz = (shape.low[2] + shape.high[2]) / 2, rise = thin ? 0.05f : Math.min(0.055f, h * k / 2);
		at.pushPose(); at.translate(0, rise, 0); at.scale(k, k, k);
		if (big > 0.34f) at.rotate(Axis.YP.rotation(0.6f));
		at.translate(-cx, -cy, -cz); ItemMesh.draw(to, s, at, light, true, null); at.popPose();
		// The hand comes from the lower right: fingertips on something thin, or wrapped round a can.
		float low = rise - h * k / 2, side = w * k / 2;
		if (big > 0.34f) { at.translate(0.02f, low - 0.03f, 0.06f); at.rotate(Axis.YP.rotation(0.3f)); at.rotate(Axis.XP.rotation(0.25f)); at.rotate(Axis.ZP.rotation(3.0f)); Hand.draw(to, true, Hand.PALM, at, light, -0.5f, 0); }
		else if (thin) { at.translate(0.052f, rise - 0.055f, 0.085f + d * k / 2); at.rotate(Axis.YP.rotation(0.45f)); at.rotate(Axis.XP.rotation(0.55f)); at.rotate(Axis.ZP.rotation(-0.75f)); Hand.draw(to, true, e.kind().equals("smoke") ? Hand.CIG : Hand.PINCH, at, light, 0.25f, 0.2f); }
		else { at.translate(side + 0.022f, rise - 0.01f, 0.075f); at.rotate(Axis.YP.rotation(0.2f)); at.rotate(Axis.XP.rotation(0.1f)); at.rotate(Axis.ZP.rotation(-1.45f)); Hand.draw(to, true, w * k > 0.09f ? Hand.CUP : Hand.WRAP, at, light, 0.3f, 0.35f); }
	}
}
