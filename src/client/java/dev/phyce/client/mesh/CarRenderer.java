package dev.phyce.client.mesh;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.entity.Car;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public final class CarRenderer extends EntityRenderer<Car, CarRenderer.State> {
	public static final class State extends EntityRenderState { String kind = "sedan"; int paint; float yaw, roll, steer; }

	public CarRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 1.3f; }

	@Override public State createRenderState() { return new State(); }
	@Override public void extractRenderState(Car car, State s, float part) {
		super.extractRenderState(car, s, part);
		s.kind = car.kind(); s.paint = car.paint(); s.yaw = car.getYRot(part); s.roll = Mth.lerp(part, car.rollO, car.roll); s.steer = Mth.lerp(part, car.steerO, car.steer);
	}
	@Override protected AABB getBoundingBoxForCulling(Car car, float part) { return car.getBoundingBox().inflate(4); }

	@Override public void submit(State s, PoseStack at, SubmitNodeCollector to, CameraRenderState camera) {
		at.pushPose(); at.rotate(Axis.YP.rotationDegrees(180 - s.yaw)); double d = Math.sqrt(s.distanceToCameraSq);
		model(to, s.kind, "vehicle/" + s.kind + (d < 24 ? "" : d < 64 ? "_mid" : "_far"), at, s.paint, s.lightCoords, s.roll, s.steer);
		at.popPose(); super.submit(s, at, to, camera);
	}

	/** Body, wheels and steering wheel. The front of the model is -z; the first wheels in the list are the front ones. */
	static void model(SubmitNodeCollector to, String kind, String body, PoseStack at, int paint, int light, float roll, float steer) {
		Shape full = Shape.of(body); JsonObject i = full.info.has("wheels") ? full.info : Shape.of("vehicle/" + kind).info;
		Meshes.draw(to, full, at, paint, light, null);
		if (body.endsWith("_far") && !i.has("wheels")) return;
		float r = i.get("wheelRadius").getAsFloat(), w = i.get("wheelWidth").getAsFloat(); Shape wheel = Shape.of(i.get("wheel").getAsString() + (body.equals("vehicle/" + kind) ? "" : "_far"));
		for (JsonElement e : i.getAsJsonArray("wheels")) {
			JsonArray p = e.getAsJsonArray(); float x = p.get(0).getAsFloat(), z = p.get(2).getAsFloat();
			at.pushPose(); at.translate(x, p.get(1).getAsFloat(), z);
			if (z < 0) at.rotate(Axis.YP.rotationDegrees(-steer));
			if (x < 0) at.rotate(Axis.YP.rotationDegrees(180));
			at.rotate(Axis.XP.rotation(x < 0 ? roll : -roll)); at.scale(w, r, r); Meshes.draw(to, wheel, at, paint, light, null); at.popPose();
		}
		if (i.has("steeringAt") && body.equals("vehicle/" + kind)) {
			JsonArray p = i.getAsJsonArray("steeringAt"); at.pushPose(); at.translate(p.get(0).getAsFloat(), p.get(1).getAsFloat(), p.get(2).getAsFloat());
			at.rotate(Axis.XP.rotation(i.get("steeringTilt").getAsFloat())); at.rotate(Axis.ZP.rotationDegrees(-steer * 4)); Meshes.draw(to, Shape.of(i.get("steering").getAsString()), at, paint, light, null); at.popPose();
		}
	}
}
