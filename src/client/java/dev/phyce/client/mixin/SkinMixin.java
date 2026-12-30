package dev.phyce.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.phyce.client.Sky;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A downloaded skin goes straight to the graphics card, so its colors are looked at on the way. */
@Mixin(SkinTextureDownloader.class)
abstract class SkinMixin {
	@Inject(method = "registerTextureInManager", at = @At("HEAD"))
	private void phyce$look(ClientAsset.Texture id, NativeImage skin, CallbackInfoReturnable<CompletableFuture<ClientAsset.Texture>> cir) { Sky.skin(id.texturePath(), skin); }
}
