package dev.phyce.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** In the stories the dev menu, the garage and the editor are locked. The right code opens them until you leave. */
final class Keypad extends Screen {
	/** Open for as long as this story is. */
	static boolean open;
	private static final String CODE = "7002";
	private final java.util.function.Supplier<Screen> next; private String typed = "";
	private Keypad(java.util.function.Supplier<Screen> next) { super(Component.literal("Locked")); this.next = next; }

	/** The screen itself, or the keypad in front of it. */
	static Screen before(java.util.function.Supplier<Screen> next) { return !dev.phyce.story.Game.telling || open || Settings.more.has("free") && Settings.more.get("free").getAsBoolean() ? next.get() : new Keypad(next); }

	@Override protected void init() { String keys = "123456789<0"; for (int i = 0; i < keys.length(); i++) { char k = keys.charAt(i); addRenderableWidget(new Dock.Tap(width / 2 - 48 + i % 3 * 33, height / 2 - 30 + i / 3 * 24, 30, 21, String.valueOf(k), () -> type(k), () -> false)); } }
	void type(char k) { if (k == '<') { if (!typed.isEmpty()) typed = typed.substring(0, typed.length() - 1); return; } typed += k; if (typed.length() < 4) return; if (typed.equals(CODE)) { open = true; minecraft.gui.setScreen(next.get()); } else typed = ""; }
	@Override public boolean keyPressed(KeyEvent e) { int k = e.key(); String digit = com.mojang.blaze3d.platform.InputConstants.getKey(e).getDisplayName().getString(); if (digit.length() == 1 && Character.isDigit(digit.charAt(0))) { type(digit.charAt(0)); return true; } return super.keyPressed(e); }
	@Override public boolean isPauseScreen() { return false; }
	@Override public void extractRenderState(GuiGraphicsExtractor g) { g.fill(width / 2 - 62, height / 2 - 78, width / 2 + 62, height / 2 + 76, Dock.INK); super.extractRenderState(g); g.centeredText(font, "This is locked in a story", width / 2, height / 2 - 70, Hud.DIM); g.centeredText(font, "● ".repeat(typed.length()) + "○ ".repeat(4 - typed.length()), width / 2, height / 2 - 50, Hud.YELLOW); }
}
