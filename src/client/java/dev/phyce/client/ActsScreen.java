package dev.phyce.client;

import dev.phyce.Phyce;
import dev.phyce.story.*;
import java.nio.file.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;

/** A story's chapters, and the way into its world. */
public final class ActsScreen extends Screen {
	private final Screen back;
	private final Mode mode;
	private Save save;

	ActsScreen(Screen back, Mode mode) { super(Component.literal(mode.world)); this.back = back; this.mode = mode; }

	private Path folder() { return minecraft.getLevelSource().getLevelPath(mode.world); }

	@Override
	protected void init() {
		save = Save.read(Game.file(folder()), mode);
		int columns = mode.words.acts() > 20 ? 3 : 2, rows = (mode.words.acts() + columns - 1) / columns, row = Math.min(20, (height - 92) / rows), w = Math.min(190, (width - 20) / columns - 6);
		boolean begun = !save.progress.done.isEmpty() || save.progress.act + save.progress.step > 0;
		addRenderableWidget(Button.builder(Component.literal(begun ? "Go on" : "Begin"), b -> enter(-1)).bounds(width / 2 - 100, 28, 200, 20).build());
		for (int i = 0; i < mode.words.acts(); i++) {
			int act = i; boolean open = mode.playable(i, save.progress);
			Button b = Button.builder(Component.literal((i + 1) + ". " + mode.words.title(i) + (save.progress.done.contains(i) ? "  ✔" : "")), x -> enter(act)).bounds(width / 2 - columns * (w + 6) / 2 + i / rows * (w + 6) + 3, 56 + i % rows * row, w, row - 2).build();
			b.active = open; addRenderableWidget(b);
		}
		addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose()).bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	private void enter(int act) { PhyceClient.wanted = act; world(minecraft, mode, this); }

	/** Opens a mode's own world, making it the first time. */
	static void world(net.minecraft.client.Minecraft m, Mode mode, Screen from) {
		var flows = m.createWorldOpenFlows();
		if (Files.isDirectory(m.getLevelSource().getLevelPath(mode.world))) { flows.openWorld(mode.world, () -> m.gui.setScreen(from)); return; }
		var settings = new LevelSettings(mode.world, GameType.ADVENTURE, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, true), false, WorldDataConfiguration.DEFAULT);
		flows.createFreshLevel(mode.world, settings, WorldOptions.defaultWithRandomSeed(), registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(ResourceKey.create(Registries.WORLD_PRESET, Phyce.id(mode == Mode.WALK ? "walk" : "city"))).value().createWorldDimensions(), from);
	}

	@Override public void onClose() { minecraft.gui.setScreen(back); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		g.centeredText(font, title, width / 2, 12, Hud.YELLOW);
	}
}
