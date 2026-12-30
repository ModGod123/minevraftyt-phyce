package dev.phyce.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.phyce.client.mesh.Held;
import dev.phyce.play.Kit;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mod's own things are held in the mod's own hands. At the wheel the hands are on it, see CarRenderer; empty ones aren't shown in the city. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class FirstPersonMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
	private void phyce$hold(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state, float part, float xRot, InteractionHand hand, float attack, ItemStack stack, float down, PoseStack at, SubmitNodeCollector to, int light, CallbackInfo ci) {
		var me = net.minecraft.client.Minecraft.getInstance().player; if (me != null && (me.getVehicle() instanceof dev.phyce.entity.Car c && c.getControllingPassenger() == me || stack.isEmpty() && dev.phyce.Phyce.isCity(me.level()))) { ci.cancel(); return; }
		if (hand != InteractionHand.MAIN_HAND || stack.isEmpty() || Kit.entry(stack) == null || player.avatarRenderState == null) return;
		boolean using = player.avatarRenderState.isUsingItem && state.useItemRemainingTicks > 0; float all = Math.max(1, state.mainHandUseDuration);
		Held.draw(to, stack, at, light, part, down, attack, using ? (all - state.useItemRemainingTicks + part) / all : 0, player.avatarRenderState.ageInTicks); ci.cancel();
	}
}
