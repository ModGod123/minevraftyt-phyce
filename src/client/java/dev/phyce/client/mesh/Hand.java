package dev.phyce.client.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** The player's own hands, close up. Each finger bends at three joints. */
public final class Hand {
	private Hand() {}

	/** Bends in radians, knuckle to tip, for index, middle, ring and little finger; then the thumb: across, bend, bend; then how far the fingers spread. */
	public record Pose(float[] index, float[] middle, float[] ring, float[] little, float[] thumb, float fan) {
		Pose to(Pose o, float k) { return new Pose(mix(index, o.index, k), mix(middle, o.middle, k), mix(ring, o.ring, k), mix(little, o.little, k), mix(thumb, o.thumb, k), fan + (o.fan - fan) * k); }
		private static float[] mix(float[] a, float[] b, float k) { return new float[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k}; }
	}
	private static float[] f(double a, double b, double c) { return new float[] {(float) a, (float) b, (float) c}; }

	/** The original's own poses. */
	public static final Pose OPEN = new Pose(f(.1, .12, .08), f(.1, .14, .1), f(.14, .18, .12), f(.16, .2, .14), f(0, .05, .05), .4f), REST = new Pose(f(.3, .4, .25), f(.42, .5, .3), f(.5, .56, .35), f(.56, .6, .35), f(.25, .2, .2), 0),
		TRIGGER = new Pose(f(.24, .51, .26), f(1.08, 1.2, .58), f(1.2, 1.2, .6), f(1.3, 1.2, .6), f(.1, .16, .16), -.06f), SUPPORT = new Pose(f(1.1, .95, .4), f(1.15, 1.1, .4), f(1.2, 1.15, .4), f(1.2, 1.2, .6), f(-.1, .17, .3), .1f),
		WRAP = new Pose(f(.85, 1.15, .65), f(.92, 1.2, .68), f(.98, 1.2, .7), f(1, 1.15, .7), f(.8, .2, .25), -.1f), CUP = new Pose(f(.55, .8, .4), f(.58, .85, .42), f(.6, .85, .45), f(.6, .8, .45), f(.2, .15, .2), 0),
		PINCH = new Pose(f(.82, .72, .3), f(.95, .95, .45), f(1.05, 1.15, .6), f(1.1, 1.2, .65), f(.62, .35, .3), -.1f), CIG = new Pose(f(.5, .42, .2), f(.55, .45, .22), f(.85, .95, .5), f(.95, 1.05, .55), f(.3, .25, .3), .12f),
		WHEEL = new Pose(f(1, 1.15, .6), f(1.05, 1.2, .65), f(1.08, 1.2, .68), f(1.05, 1.15, .65), f(.75, .4, .4), -.1f), FIST = new Pose(f(1.35, 1.65, .9), f(1.4, 1.7, .95), f(1.42, 1.7, .95), f(1.4, 1.65, .95), f(.75, 1, 1.05), -.3f),
		PALM = new Pose(f(.18, .25, .15), f(.2, .28, .16), f(.24, .3, .18), f(.28, .34, .2), f(.1, .1, .1), .15f);

	/** Skin and sleeve, 0xrrggbb. */
	public static int skin = 0xe0ac86, sleeve = 0x5b6b86;

	/** Draws one hand with its wrist where the pose stack is, fingers along -z, back up. The arm may leave the wrist at an angle, in radians. */
	public static void draw(SubmitNodeCollector to, boolean right, Pose pose, PoseStack at, int light, float armPitch, float armYaw) {
		Shape s = Shape.of(right ? "hand/right" : "hand/left"); Map<String, Shape.Piece> p = new HashMap<>(); for (Shape.Piece x : s.pieces) p.put(x.name(), x);
		float side = right ? 1 : -1;
		put(to, p.get("palm"), at, skin, light);
		at.pushPose(); at.rotate(com.mojang.math.Axis.YP.rotation(armYaw)); at.rotate(com.mojang.math.Axis.XP.rotation(armPitch)); put(to, p.get("arm"), at, skin, light); put(to, p.get("sleeve"), at, sleeve, light); at.popPose();
		String[] names = {"index", "middle", "ring", "little"}; float[][] bends = {pose.index, pose.middle, pose.ring, pose.little};
		for (int i = 0; i < 4; i++) chain(to, p, names[i], at, bends[i], side * (1.5f - i) * (0.018f + pose.fan * 0.12f), 0, light);
		// The thumb leaves the side of the palm and folds across it.
		at.pushPose(); Shape.Piece a = p.get("thumb0"); at.translate(a.x(), a.y(), a.z());
		at.rotate(com.mojang.math.Axis.YP.rotation(side * (0.30f - pose.thumb[0] * 0.35f))); at.rotate(com.mojang.math.Axis.XP.rotation(-0.42f - pose.thumb[0] * 0.7f)); at.rotate(com.mojang.math.Axis.ZP.rotation(side * 0.9f));
		at.translate(-a.x(), -a.y(), -a.z()); put(to, a, at, skin, light); at.translate(a.x(), a.y(), a.z());
		for (int j = 1; j < 3; j++) { Shape.Piece b = p.get("thumb" + j), was = p.get("thumb" + (j - 1)); at.translate(b.x() - was.x(), b.y() - was.y(), b.z() - was.z()); at.rotate(com.mojang.math.Axis.XP.rotation(-pose.thumb[j])); at.translate(-b.x(), -b.y(), -b.z()); put(to, b, at, skin, light); at.translate(b.x(), b.y(), b.z()); }
		at.popPose();
	}

	private static void chain(SubmitNodeCollector to, Map<String, Shape.Piece> p, String name, PoseStack at, float[] bend, float fan, float up, int light) {
		at.pushPose();
		for (int j = 0; j < 3; j++) {
			Shape.Piece b = p.get(name + j), was = j == 0 ? null : p.get(name + (j - 1));
			at.translate(b.x() - (was == null ? 0 : was.x()), b.y() - (was == null ? 0 : was.y()), b.z() - (was == null ? 0 : was.z()));
			if (j == 0) at.rotate(com.mojang.math.Axis.YP.rotation(fan));
			at.rotate(com.mojang.math.Axis.XP.rotation(-bend[j])); at.translate(-b.x(), -b.y(), -b.z()); put(to, b, at, skin, light); at.translate(b.x(), b.y(), b.z());
		}
		at.popPose();
	}

	private static void put(SubmitNodeCollector to, Shape.Piece p, PoseStack at, int paint, int light) { Meshes.piece(to, p, at, paint, light); }
}
