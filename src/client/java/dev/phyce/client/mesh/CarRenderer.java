package dev.phyce.client.mesh;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.Phyce;
import dev.phyce.core.Rules;
import dev.phyce.entity.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.*;
import net.minecraft.world.phys.AABB;

public final class CarRenderer extends EntityRenderer<Car, CarRenderer.State> {
	public static final class State extends EntityRenderState { String kind = "sedan", wheels = "", glow = ""; int paint, lost, dents, tilt; float yaw, roll, steer, sway, dive, rear, height; boolean bike, mine; }
	private static final net.minecraft.resources.Identifier SOFT = Phyce.id("textures/misc/soft.png");
	/** The tuning menu's names, in the order of the kit's wheels. */
	public static final java.util.List<String> WHEELS = java.util.List.of("Multi-spoke", "Five-spoke", "Rugged steel", "Forged mesh", "Truck");

	public CarRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 1.3f; }

	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(Car car, State s, float part) {
		super.extractRenderState(car, s, part);
		s.kind = car.kind(); s.paint = car.paint(); s.yaw = car.getYRot(part); s.roll = Mth.lerp(part, car.rollO, car.roll); s.steer = Mth.lerp(part, car.steerO, car.steer); s.sway = Mth.lerp(part, car.swayO, car.sway); s.dive = Mth.lerp(part, car.diveO, car.dive);
		s.rear = Mth.lerp(part, car.rearO, car.rear); s.lost = car.lost(); s.dents = car.dents(); s.tilt = car.tilt(); s.bike = car.bike(); s.height = (float) car.tune("height"); s.wheels = car.fitted("wheels", ""); s.glow = car.fitted("glow", "");
		var me = Minecraft.getInstance(); s.mine = me.player != null && me.player.getVehicle() == car && car.getControllingPassenger() == me.player && me.options.getCameraType().isFirstPerson();
		if (Rules.on("dev.rainbow") && Minecraft.getInstance().player != null && Minecraft.getInstance().player.getVehicle() == car) s.paint = java.awt.Color.HSBtoRGB(s.ageInTicks * 0.012f, 0.85f, 1) & 0xffffff;
	}
	@Override protected AABB getBoundingBoxForCulling(Car car, float part) { return car.getBoundingBox().inflate(4); }

	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		Shape full = Shape.of("vehicle/" + s.kind); float w = full.high[0], h = full.high[1], l = full.high[2];
		at.pushPose(); at.rotate(Axis.YP.rotationDegrees(180 - s.yaw)); double d = Math.sqrt(s.distanceToCameraSq);
		if (!s.glow.isEmpty() && s.tilt == 0) glow(to, at, ARGB.opaque(Integer.parseInt(s.glow.substring(1), 16)), w * 1.5f, l * 1.15f);
		if (s.tilt > 0) { at.translate(0, s.tilt == 1 ? w : h, 0); at.rotate(Axis.ZP.rotationDegrees(s.tilt * 90)); if (s.tilt == 1) at.translate(0, -h * 0.4f, 0); }
		if (s.bike && s.rear != 0) { float back = full.info.getAsJsonArray("wheels").get(s.rear > 0 ? 1 : 0).getAsJsonArray().get(2).getAsFloat(); at.translate(0, 0, back); at.rotate(Axis.XP.rotationDegrees(s.rear)); at.translate(0, 0, -back); }
		if (s.bike) at.rotate(Axis.ZP.rotationDegrees(-s.sway));
		float[] bend = s.dents == 0 ? null : new float[] {s.dents & 1023, s.dents >> 10 & 32767, (float) (Math.round(h * 16) * 8 + Rules.num("crash.crease")), l, w};
		String size = d < 24 ? "" : d < 64 ? "_mid" : "_far", body = "vehicle/" + s.kind + size; Shape shape = Shape.of(body); JsonObject i = shape.info.has("wheels") ? shape.info : full.info;
		// The body moves on its springs; the wheels stay on the road.
		at.pushPose(); at.translate(0, s.height, 0); if (!s.bike) at.rotate(Axis.ZP.rotationDegrees(s.sway)); at.rotate(Axis.XP.rotationDegrees(s.dive * (s.bike ? 0.4f : 1)));
		Meshes.draw(to, shape, at, s.paint, s.lightCoords, s.lost == 0 ? null : (p, m) -> { int n = Car.PARTS.indexOf(p.name()); return n < 0 || (s.lost & 1 << n) == 0; }, bend);
		if (size.isEmpty() && i.has("steeringAt")) { steering(to, i, at, s.paint, s.lightCoords, s.steer); if (s.mine) hands(to, i, at, s.lightCoords, s.steer, full); } at.popPose();
		wheels(to, i, size, at, s.paint, s.lightCoords, s.roll, s.steer, WHEELS.contains(s.wheels) ? "wheel/" + WHEELS.indexOf(s.wheels) : null, s.lost >> 9);
		at.popPose(); super.submit(s, at, to, camera);
	}

	private static void glow(SubmitNodeCollector to, PoseStack at, int color, float w, float l) {
		to.submitCustomGeometry(at, RenderTypes.entityTranslucentEmissive(SOFT), (p, v) -> { for (int pass = 0; pass < 2; pass++) for (float[] c : new float[][] {{-w, -l, 0, 0}, {-w, l, 0, 1}, {w, l, 1, 1}, {w, -l, 1, 0}}) v.addVertex(p, c[0], 0.03f + pass * 0.01f, c[1]).setColor(color).setUv(c[2], c[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0); });
	}

	/** Body, wheels and steering wheel of a car that is only looked at. The front of the model is -z; the first wheels in the list are the front ones. */
	static void model(SubmitNodeCollector to, String kind, String body, PoseStack at, int paint, int light, float roll, float steer) {
		Shape full = Shape.of(body); JsonObject i = full.info.has("wheels") ? full.info : Shape.of("vehicle/" + kind).info;
		Meshes.draw(to, full, at, paint, light, null); String size = body.substring(8 + kind.length());
		wheels(to, i, size, at, paint, light, roll, steer, null, 0); if (size.isEmpty() && i.has("steeringAt")) steering(to, i, at, paint, light, steer);
	}

	private static void wheels(SubmitNodeCollector to, JsonObject i, String size, PoseStack at, int paint, int light, float roll, float steer, String other, int lost) {
		float r = i.get("wheelRadius").getAsFloat(), w = i.get("wheelWidth").getAsFloat(); Shape wheel = Shape.of((other == null ? i.get("wheel").getAsString() : other) + (size.isEmpty() ? "" : "_far")); int n = 0;
		for (JsonElement e : i.getAsJsonArray("wheels")) {
			if ((lost >> Math.min(3, n++) & 1) != 0) continue;
			JsonArray p = e.getAsJsonArray(); float x = p.get(0).getAsFloat(), z = p.get(2).getAsFloat();
			at.pushPose(); at.translate(x, p.get(1).getAsFloat(), z);
			if (z < 0) at.rotate(Axis.YP.rotationDegrees(-steer));
			if (x < 0) at.rotate(Axis.YP.rotationDegrees(180));
			at.rotate(Axis.XP.rotation(x < 0 ? roll : -roll)); at.scale(w, r, r); Meshes.draw(to, wheel, at, paint, light, null); at.popPose();
		}
	}
	private static void steering(SubmitNodeCollector to, JsonObject i, PoseStack at, int paint, int light, float steer) {
		JsonArray p = i.getAsJsonArray("steeringAt"); at.pushPose(); at.translate(p.get(0).getAsFloat(), p.get(1).getAsFloat(), p.get(2).getAsFloat());
		at.rotate(Axis.XP.rotation(i.get("steeringTilt").getAsFloat())); at.rotate(Axis.ZP.rotationDegrees(-steer * 4)); Meshes.draw(to, Shape.of(i.get("steering").getAsString()), at, paint, light, null); at.popPose();
	}

	/** The driver's own hands, at ten to two; they go round with the wheel. */
	private static void hands(SubmitNodeCollector to, JsonObject i, PoseStack at, int light, float steer, Shape car) {
		JsonArray p = i.getAsJsonArray("steeringAt"); at.pushPose(); at.translate(p.get(0).getAsFloat(), p.get(1).getAsFloat(), p.get(2).getAsFloat()); at.rotate(Axis.XP.rotation(i.get("steeringTilt").getAsFloat()));
		Shape wheel = Shape.of(i.get("steering").getAsString()); float r = wheel.high[0] - 0.012f, turn = Math.clamp(-steer * 4, -75f, 75f); at.rotate(Axis.ZP.rotationDegrees(turn));
		for (int side : new int[] {-1, 1}) { at.pushPose(); at.rotate(Axis.ZP.rotationDegrees(side * -68)); at.translate(0, r, 0.052f); at.rotate(Axis.ZP.rotationDegrees(side * 20)); at.translate(0, -0.035f, 0.05f); at.rotate(Axis.XP.rotation(0.95f)); at.rotate(Axis.YP.rotation(side * 0.25f)); Hand.draw(to, side > 0, Hand.WHEEL, at, light, -0.35f, side * 0.25f); at.popPose(); }
		at.popPose();
	}

	/** One piece that has come off. */
	public static final class Loose extends EntityRenderer<Debris, Loose.State> {
		public static final class State extends EntityRenderState { String kind, part; int paint; float yaw, spin; }
		public Loose(EntityRendererProvider.Context c) { super(c); shadowRadius = 0.4f; }
		@Override public State createRenderState() { return new State(); }
		@Override public void extractRenderState(Debris d, State s, float part) { super.extractRenderState(d, s, part); s.kind = d.kind(); s.part = d.part(); s.paint = d.paint(); s.yaw = d.getYRot(); s.spin = Mth.lerp(part, d.spinO, d.spin); }
		@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
			at.pushPose(); at.translate(0, 0.15, 0); at.rotate(Axis.YP.rotationDegrees(180 - s.yaw)); at.rotate(Axis.XP.rotationDegrees(s.spin));
			if (s.part.startsWith("wheel")) { JsonObject i = Shape.of("vehicle/" + s.kind).info; float r = i.get("wheelRadius").getAsFloat(); at.rotate(Axis.ZP.rotationDegrees(80)); at.scale(i.get("wheelWidth").getAsFloat(), r, r); Meshes.draw(to, Shape.of(i.get("wheel").getAsString()), at, s.paint, s.lightCoords, null); }
			else for (Shape.Piece p : Shape.of("vehicle/" + s.kind).pieces) if (p.name().equals(s.part)) { float[] m = p.middle(); at.translate(-p.x() - m[0], -p.y() - m[1], -p.z() - m[2]); Meshes.piece(to, p, at, s.paint, s.lightCoords); }
			at.popPose(); super.submit(s, at, to, camera);
		}
	}

	/** The police helicopter. */
	public static final class Air extends EntityRenderer<Chopper, Air.State> {
		public static final class State extends EntityRenderState { float yaw; }
		public Air(EntityRendererProvider.Context c) { super(c); shadowRadius = 2; }
		@Override public State createRenderState() { return new State(); }
		@Override public void extractRenderState(Chopper h, State s, float part) { super.extractRenderState(h, s, part); s.yaw = h.getYRot(part); }
		@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
			at.pushPose(); at.rotate(Axis.YP.rotationDegrees(180 - s.yaw)); at.rotate(Axis.XP.rotationDegrees(-6));
			Meshes.draw(to, Shape.of("hand/helicopter"), at, 0xffffff, s.lightCoords, (p, m) -> { if (p.name().equals("rotor")) m.rotateY(s.ageInTicks * 1.9f); if (p.name().equals("tail")) m.rotateX(s.ageInTicks * 2.3f); return true; });
			// The searchlight's cone, and the pool of light where it lands.
			to.submitCustomGeometry(at, RenderTypes.entityTranslucentEmissive(SOFT), (p, v) -> { for (int k = 0; k < 12; k++) { double a = k * Math.PI / 6, b = a + Math.PI / 6; float[][] c = {{0, -0.6f, -1.6f}, {0, -0.6f, -1.6f}, {(float) Math.cos(b) * 3.4f, -23, -20 + (float) Math.sin(b) * 3.4f}, {(float) Math.cos(a) * 3.4f, -23, -20 + (float) Math.sin(a) * 3.4f}}; for (int q = 0; q < 4; q++) v.addVertex(p, c[q][0], c[q][1], c[q][2]).setColor(q < 2 ? 0x50fff6d8 : 0x08fff6d8).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0); } });
			at.popPose(); super.submit(s, at, to, camera);
		}
	}
}
