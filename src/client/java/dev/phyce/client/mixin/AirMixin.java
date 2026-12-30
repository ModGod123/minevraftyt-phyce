package dev.phyce.client.mixin;

import dev.phyce.client.*;
import net.minecraft.world.attribute.*;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The woods color the sky and thicken the fog. */
@Mixin(EnvironmentAttributeProbe.class)
abstract class AirMixin {
	@Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private void phyce$air(EnvironmentAttribute<?> what, float part, CallbackInfoReturnable cir) {
		if (what == EnvironmentAttributes.SKY_COLOR || what == EnvironmentAttributes.FOG_COLOR) cir.setReturnValue(Sky.air(Walk.air((Vector3fc) cir.getReturnValue(), what == EnvironmentAttributes.FOG_COLOR)));
		else if (what == EnvironmentAttributes.FOG_START_DISTANCE) cir.setReturnValue(Sky.fog(Walk.fogStart((Float) cir.getReturnValue()), false));
		else if (what == EnvironmentAttributes.FOG_END_DISTANCE) cir.setReturnValue(Sky.fog(Walk.fogEnd((Float) cir.getReturnValue()), true));
	}
}
