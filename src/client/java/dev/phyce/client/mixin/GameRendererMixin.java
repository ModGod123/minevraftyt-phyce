package dev.phyce.client.mixin;

import dev.phyce.client.PhyceClient;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Asks for the hallucination pass only while something is working, so clear eyes cost nothing. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Shadow @Final private List<Identifier> requestedPostEffects;

	@Inject(method = "update", at = @At("TAIL"))
	private void phyce$trip(CallbackInfo info) { PhyceClient.postEffects(requestedPostEffects); }
}
