package dev.phyce.client.mixin;

import dev.phyce.client.Trigger;
import net.minecraft.client.Camera;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Aiming a gun magnifies the picture; some things make the view sway. */
@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow @Final private Quaternionf rotation;
	@Inject(method = "setRotation", at = @At(value = "INVOKE", target = "Lorg/joml/Quaternionf;rotationYXZ(FFF)Lorg/joml/Quaternionf;", shift = At.Shift.AFTER))
	private void phyce$sway(float yaw, float pitch, CallbackInfo ci) { float[] s = dev.phyce.client.Trip.sway(); if (s != null) rotation.rotateZ(s[2]).rotateY(s[1]).rotateX(s[0]); }

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void phyce$zoom(float part, CallbackInfoReturnable<Float> cir) {
		float z = Trigger.zoom(part), wide = dev.phyce.client.Trip.fov(dev.phyce.client.Sky.fov(cir.getReturnValueF()));
		if (z != 1 || wide != cir.getReturnValueF()) cir.setReturnValue((float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(wide) / 2) / z)));
	}
}
