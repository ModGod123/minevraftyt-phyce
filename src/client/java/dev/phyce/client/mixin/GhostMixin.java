package dev.phyce.client.mixin;

import dev.phyce.core.Rules;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** The dev menu's "Fly through walls". Only ever on in a world on this computer. */
@Mixin(Player.class)
abstract class GhostMixin {
	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSpectator()Z", ordinal = 0))
	private boolean phyce$ghost(Player p) { return p.isSpectator() || Rules.on("dev.fly"); }
}
