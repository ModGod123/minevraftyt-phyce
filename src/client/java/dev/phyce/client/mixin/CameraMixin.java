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
		float z = Trigger.zoom(part);
		if (z != 1) cir.setReturnValue((float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(cir.getReturnValueF()) / 2) / z)));
	}
}
