package dev.phyce.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.core.Progress;
import dev.phyce.story.*;
import java.util.function.*;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.phys.Vec3;

/** Plays with the keyboard and mouse, the way a person would. */
abstract class Hands implements FabricClientGameTest {
	ClientGameTestContext c;
	TestInput in;
	abstract Mode mode();
	abstract void play();
	String name() { return mode().name().toLowerCase(java.util.Locale.ROOT); }

	/** -Dphyce.only=story, dealer, art or tabs runs that one test. */
	static boolean skipped(String name) { String only = System.getProperty("phyce.only", ""); return !only.isEmpty() && !only.equals(name); }

	@Override public void runTest(ClientGameTestContext context) { if (skipped(name())) return; c = context; in = c.getInput(); play(); }

	/** From the title screen to the list of chapters. */
	void open() {
		until("title screen", m -> m.gui.screen() instanceof TitleScreen); c.waitTicks(5); click("PHYCE"); c.waitTicks(3);
		if (c.computeOnClient(m -> m.gui.screen().children().size() == 1)) { shot("warning"); click("I understand"); c.waitTicks(3); }
		click(mode() == Mode.STORY ? "Story" : "Dealer"); c.waitTicks(3);
	}

	// Hands

	/** The test framework puts off the disconnecting, which leaves the "Saving world" screen on top of the title screen. */
	void quit() {
		in.pressKey(InputConstants.KEY_ESCAPE); c.waitTicks(2); click("Save and Quit to Title");
		until("the world to close", m -> m.level == null && Game.now == null && m.getSingleplayerServer() == null); c.waitTicks(5);
		c.setScreen(TitleScreen::new); c.waitTicks(3);
	}

	void at(double x, double y) {
		double[] p = c.computeOnClient(m -> new double[] {(m.gui.screen().width / 2 - 160 + x) * m.getWindow().getGuiScale(), (m.gui.screen().height / 2 - 74 + y) * m.getWindow().getGuiScale()});
		in.setCursorPos(p[0], p[1]); c.waitTick();
	}

	void drag(double x, double y, double toX, double toY) {
		at(x, y); in.holdMouse(InputConstants.MOUSE_BUTTON_LEFT); c.waitTick();
		for (int i = 1; i <= 16; i++) at(x + (toX - x) * i / 16, y + (toY - y) * i / 16);
		in.releaseMouse(InputConstants.MOUSE_BUTTON_LEFT); c.waitTick();
	}

	void click(String label) { point(label); in.pressMouse(InputConstants.MOUSE_BUTTON_LEFT); }
	void point(String label) {
		double[] p = c.computeOnClient(m -> {
			for (var w : m.gui.screen().children()) if (w instanceof AbstractWidget b && b.getMessage().getString().equals(label)) {
				if (!b.active) throw new AssertionError(label + " can't be pressed");
				return new double[] {(b.getX() + b.getWidth() / 2.0) * m.getWindow().getGuiScale(), (b.getY() + b.getHeight() / 2.0) * m.getWindow().getGuiScale()};
			}
			throw new AssertionError("No button says " + label);
		});
		in.setCursorPos(p[0], p[1]); c.waitTick();
	}

	void look(Vec3 to) {
		c.runOnClient(m -> { Vec3 d = to.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); });
		c.waitTicks(3);
	}

	void walk(double x, double z) {
		in.holdKey(o -> o.keyUp);
		for (int i = 0; i < 700; i++) {
			if (c.computeOnClient(m -> Math.hypot(m.player.getX() - x, m.player.getZ() - z) < 0.35)) { in.releaseKey(o -> o.keyUp); c.waitTicks(4); return; }
			c.runOnClient(m -> { m.player.setYRot((float) Math.toDegrees(Math.atan2(-(x - m.player.getX()), z - m.player.getZ()))); m.player.setXRot(0); }); c.waitTick();
		}
		in.releaseKey(o -> o.keyUp);
		throw new AssertionError("Couldn't walk to " + x + ", " + z + "; stopped at " + c.computeOnClient(m -> m.player.position()));
	}

	/** Waits for F to offer this, and presses it. */
	void prompt(String text) { until("the prompt \"" + text + "\"", m -> Hud.prompt().equals(text)); in.pressKey(PhyceClient.USE); }

	/** Listens to the end, always taking the first choice. */
	void talk() {
		for (int i = 0; i < 60; i++) {
			if (c.computeOnClient(m -> PhyceClient.line == null)) return;
			boolean choice = c.computeOnClient(m -> !PhyceClient.line.getAsJsonArray("choices").isEmpty());
			if (choice) { c.waitTicks(3); shot("choice"); }
			JsonObject was = c.computeOnClient(m -> PhyceClient.line);
			in.pressKey(choice ? InputConstants.KEY_1 : InputConstants.KEY_SPACE); until("the next line", m -> PhyceClient.line != was);
		}
		throw new AssertionError("They never stop talking");
	}

	// Eyes

	static String goal() { return Hud.goal(); }
	Progress saved() { return Save.read(Game.file(c.computeOnClient(m -> m.getLevelSource().getLevelPath(mode().world))), mode()).progress; }

	void until(String what, Predicate<Minecraft> test) {
		for (int i = 0; i < 1200; i++) { if (c.computeOnClient(test::test)) return; c.waitTick(); }
		shot("stuck");
		throw new AssertionError("Waited a minute for: " + what + ". Goal \"" + goal() + "\", prompt \"" + Hud.prompt() + "\"");
	}
	void check(String what, Predicate<Minecraft> test) { if (!c.computeOnClient(test::test)) { shot("wrong"); throw new AssertionError("Not true: " + what); } }
	void shot(String name) { c.takeScreenshot(name); }
}
