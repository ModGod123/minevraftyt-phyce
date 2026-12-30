package dev.phyce.client.mixin;

import dev.phyce.client.Trigger;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Aiming a gun magnifies the picture. */
@Mixin(Camera.class)
abstract class CameraMixin {
	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void phyce$zoom(float part, CallbackInfoReturnable<Float> cir) {
		float z = Trigger.zoom(part), wide = dev.phyce.client.Trip.fov(dev.phyce.client.Sky.fov(cir.getReturnValueF()));
		if (z != 1 || wide != cir.getReturnValueF()) cir.setReturnValue((float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(wide) / 2) / z)));
	}
}
