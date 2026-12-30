package dev.phyce.dealer.client.mixin;

import dev.phyce.dealer.client.ActsScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mod's own world counts as "experimental", and would ask about it every time. Other worlds still do. */
@Mixin(WorldOpenFlows.class)
abstract class WorldOpenFlowsMixin {
	@Inject(method = "askForBackup", at = @At("HEAD"), cancellable = true)
	private void phyce$open(LevelStorageSource.LevelStorageAccess world, boolean oldCustomized, Runnable load, Runnable cancel, CallbackInfo info) {
		if (!oldCustomized && world.getLevelId().equals(ActsScreen.WORLD)) { info.cancel(); load.run(); }
	}
}
