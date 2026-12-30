package dev.phyce.dealer.client;

import dev.phyce.dealer.DealerMod;
import dev.phyce.dealer.story.*;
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

/** The twenty acts, and the way into the dealer's world. */
public final class ActsScreen extends Screen {
	public static final String WORLD = "PHYCE Dealer";
	private final Screen back;
	private Save save;

	ActsScreen(Screen back) { super(Component.literal("PHYCE: Dealer")); this.back = back; }

	private Path folder() { return minecraft.getLevelSource().getLevelPath(WORLD); }

	@Override
	protected void init() {
		save = Save.read(Game.file(folder()));
		int row = Math.min(20, (height - 92) / 10), w = Math.min(190, width / 2 - 14);
		boolean begun = !save.deal.done.isEmpty() || save.deal.act + save.deal.step > 0;
		addRenderableWidget(Button.builder(Component.literal(begun ? "Go on" : "Begin"), b -> enter(-1)).bounds(width / 2 - 100, 28, 200, 20).build());
		for (int i = 0; i < Words.acts(); i++) {
			int act = i; boolean open = Game.playable(i, save.deal);
			Button b = Button.builder(Component.literal((i + 1) + ". " + Words.title(i) + (save.deal.done.contains(i) ? "  ✔" : "")), x -> enter(act)).bounds(width / 2 + (i < 10 ? -w - 4 : 4), 56 + i % 10 * row, w, row - 2).build();
			b.active = open; addRenderableWidget(b);
		}
		addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose()).bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	private void enter(int act) {
		DealerClient.wanted = act;
		var flows = minecraft.createWorldOpenFlows();
		if (Files.isDirectory(folder())) { flows.openWorld(WORLD, () -> minecraft.gui.setScreen(this)); return; }
		var settings = new LevelSettings(WORLD, GameType.ADVENTURE, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, true), false, WorldDataConfiguration.DEFAULT);
		flows.createFreshLevel(WORLD, settings, WorldOptions.defaultWithRandomSeed(), registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(ResourceKey.create(Registries.WORLD_PRESET, DealerMod.id("city"))).value().createWorldDimensions(), this);
	}

	@Override public void onClose() { minecraft.gui.setScreen(back); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		g.centeredText(font, title, width / 2, 12, Hud.YELLOW);
	}
}
