package dev.phyce.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.buffers.Std140Builder;
import dev.phyce.client.Trip;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.GlobalSettingsUniform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Makes room for the hallucination engine at the end of the block every shader can read. globals.glsl has the same fields. */
@Mixin(GlobalSettingsUniform.class)
abstract class GlobalSettingsUniformMixin {
	@ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140SizeCalculator;get()I"))
	private static int phyce$room(int size) { return size + Trip.SIZE; }

	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;get()Ljava/nio/ByteBuffer;"))
	private ByteBuffer phyce$write(Std140Builder b, Operation<ByteBuffer> get) { return get.call(Trip.write(b)); }
}
