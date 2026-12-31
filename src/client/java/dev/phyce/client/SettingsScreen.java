package dev.phyce.client;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.sounds.SoundSource;

/** What makes PHYCE comfortable to look at and listen to. Where Minecraft has the setting, this is Minecraft's. */
final class SettingsScreen extends Dock {
	private final Screen back;
	SettingsScreen(Screen back) { super("Settings"); this.back = back; }
	@Override List<String> pages() { return List.of("Comfort", "Sound", "Keys"); }
	@Override boolean closes(KeyEvent e) { return false; }
	@Override public void onClose() { minecraft.options.save(); Settings.save(); minecraft.gui.setScreen(back); }
	@Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor g) { Menu.back(g, width, height); super.extractBackground(g); }

	@Override void fill(int page) {
		var o = minecraft.options;
		switch (page) {
			case 0 -> {
				flip("Flash limiter", () -> Trip.limiter, v -> Trip.limiter = v); text("Keeps quick changes of light slow. Leave it on if flashing pictures trouble you. N gives normal vision at any moment.");
				slide("Overall strength", 0, 1.5, () -> Trip.MIX.dose, v -> Trip.MIX.dose = v);
				slide("Field of view", 30, 110, () -> o.fov().get(), v -> o.fov().set((int) Math.round(v)));
				flip("Head bobs when you walk", () -> o.bobView().get(), v -> o.bobView().set(v)); flip("Smooth looking", () -> o.smoothCamera, v -> o.smoothCamera = v);
				slide("Shake when hurt", 0, 1, () -> o.damageTiltStrength().get(), v -> o.damageTiltStrength().set(v)); slide("Widen with speed", 0, 1, () -> o.fovEffectScale().get(), v -> o.fovEffectScale().set(v));
			}
			case 1 -> { sound("Everything", SoundSource.MASTER); sound("Music", SoundSource.MUSIC); sound("The city", SoundSource.BLOCKS); sound("Vehicles and people", SoundSource.NEUTRAL); sound("Steps and guns", SoundSource.PLAYERS); sound("Weather", SoundSource.WEATHER); }
			default -> { text("Every key of PHYCE is in Minecraft's own list of controls, under PHYCE."); tap("Open the controls", 1, () -> minecraft.gui.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(this, o))); }
		}
	}
	private void sound(String s, SoundSource of) { var o = minecraft.options.getSoundSourceOptionInstance(of); slide(s, 0, 1, () -> o.get(), v -> o.set(v)); }
}
