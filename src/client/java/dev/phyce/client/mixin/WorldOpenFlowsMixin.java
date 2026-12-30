package dev.phyce.client.mixin;

import dev.phyce.story.Mode;
import java.util.Arrays;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mod's own worlds count as "experimental", and would be asked about every time. Other worlds still do. */
@Mixin(WorldOpenFlows.class)
abstract class WorldOpenFlowsMixin {
	@Inject(method = "askForBackup", at = @At("HEAD"), cancellable = true)
	private void phyce$open(LevelStorageSource.LevelStorageAccess world, boolean oldCustomized, Runnable load, Runnable cancel, CallbackInfo info) {
		if (!oldCustomized && Arrays.stream(Mode.values()).anyMatch(m -> m.world.equals(world.getLevelId()))) { info.cancel(); load.run(); }
	}
}
