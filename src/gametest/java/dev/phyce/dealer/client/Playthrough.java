package dev.phyce.dealer.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.dealer.core.*;
import dev.phyce.dealer.story.*;
import dev.phyce.dealer.world.Den;
import java.util.function.*;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.phys.Vec3;

/** Plays the story with the keyboard and mouse, the way a person would. */
public class Playthrough implements FabricClientGameTest {
	private ClientGameTestContext c;
	private TestInput in;

	@Override
	public void runTest(ClientGameTestContext context) {
		c = context; in = c.getInput();
		until("title screen", m -> m.gui.screen() instanceof TitleScreen);
		c.waitTicks(40); shot("01-title"); click("Dealer"); c.waitTicks(3); shot("02-acts"); click("Begin");
		until("the back room", m -> m.player != null && DealerClient.here() && m.gui.screen() == null);
		c.waitTicks(20); shot("03-act-card");

		until("the goal", m -> goal().equals("Answer the telephone"));
		walk(Den.DOOR.x + 1, Den.DOOR.z); look(Den.DOOR.add(0, 1, 0)); prompt("Go outside"); c.waitTicks(4); shot("04-locked");
		check("the door stays locked", m -> m.player.distanceToSqr(Den.ENTER) < 9);
		walk(Den.DESK.x + 0.3, Den.DESK.z - 1.2); look(Den.DESK); shot("05-desk"); prompt("Answer the telephone");
		until("Odile", m -> DealerClient.line != null); c.waitTicks(15); shot("06-odile"); talk();

		until("the seed", m -> goal().equals("Plant a seed on the bench"));
		walk(Den.pot(0).x + 0.4, Den.pot(0).z + 1.4); shot("07-room"); look(Den.pot(0)); prompt("Plant a seed");
		until("the water", m -> goal().equals("Water it"));

		// Quit halfway, as people do. The step starts again; nothing earlier does.
		quit();
		check("saved at the second step", m -> saved().step == 1 && saved().act == 0);
		click("Dealer"); c.waitTicks(3); click("Go on");
		until("the same step", m -> m.player != null && m.gui.screen() == null && goal().equals("Plant a seed on the bench"));

		walk(Den.pot(0).x + 0.4, Den.pot(0).z + 1.4); look(Den.pot(0)); prompt("Plant a seed"); prompt("Water it");
		until("Odile on patience", m -> DealerClient.line != null); talk();
		c.waitTicks(120); shot("08-growing");
		look(Den.pot(0)); until("ripe", m -> goal().equals("Cut the plant")); c.waitTicks(10); shot("09-ripe"); prompt("Cut it");

		until("the trimming", m -> goal().equals("Trim the leaf at the long table"));
		walk(Den.TRIM.x - 1, Den.TRIM.z); look(Den.TRIM); shot("10-table"); prompt("Trim the leaf");
		until("the table", m -> m.gui.screen() instanceof TrimScreen); c.waitTicks(3); shot("11-strip");
		int leaf = c.computeOnClient(m -> Hud.leaf());
		click("Leave the table"); c.waitTicks(3); check("leaving loses nothing", m -> Hud.leaf() == leaf);
		prompt("Trim the leaf"); until("the table again", m -> m.gui.screen() instanceof TrimScreen);
		trim();
		until("the result", m -> !Words.line(0, 2, 1).equals(goal())); c.waitTicks(3); shot("16-result"); click("Done");
		until("Odile on bags", m -> DealerClient.line != null); talk();
		until("the act is over", m -> goal().isEmpty() && m.gui.screen() == null); c.waitTicks(30); shot("17-after");
		quit();
		Deal d = saved();
		check("act 1 is done and selling is open", m -> d.done.contains(0) && d.act == 1 && d.step == 0 && d.flag("trade") == 1);
		check("well trimmed: " + d.goods.get("nightjar"), m -> d.goods.get("nightjar").n() >= 6 && d.goods.get("nightjar").q() > 0.7);
		click("Dealer"); c.waitTicks(3); shot("18-acts-after"); click("Back"); c.waitTicks(3);
	}

	/** A careful run at the long table. */
	private void trim() {
		for (int i = 0; i < 8; i++) { double x = i % 2 == 0 ? 140 : 180, y = 38 + i / 2 * 28; drag(x, y, x + (i % 2 == 0 ? -50 : 50), y); }
		c.waitTicks(2); shot("12-clip");
		for (int i = 0; i < 15; i++) { double a = i * 2.1; int h = i % 5; at(100 + h * 30 + Math.cos(a) * 17, (h % 2 == 0 ? 62 : 100) + Math.sin(a) * 17); in.pressMouse(InputConstants.MOUSE_BUTTON_LEFT); }
		c.waitTicks(2); at(160, 60); in.holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		until("0.9 on the scale", m -> ((TrimScreen) m.gui.screen()).weight() > 0.89); in.releaseMouse(InputConstants.MOUSE_BUTTON_LEFT); c.waitTicks(15); shot("13-weigh"); click("Next");
		for (int i = 0; i < 3; i++) drag(160, 40, 160, 95);
		c.waitTicks(2); shot("14-fold"); at(101, 74); in.holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		for (int i = 0; i < 10; i++) { at(106 + i * 12, 74); int seg = i; until("a sealed bit", m -> !(m.gui.screen() instanceof TrimScreen t) || t.heated(seg)); if (i == 5) shot("15-seal"); }
		in.releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
	}

	// Hands

	/** The test framework puts off the disconnecting, which leaves the "Saving world" screen on top of the title screen. */
	private void quit() {
		in.pressKey(InputConstants.KEY_ESCAPE); c.waitTicks(2); click("Save and Quit to Title");
		until("the world to close", m -> m.level == null && Game.now == null && m.getSingleplayerServer() == null); c.waitTicks(5);
		c.setScreen(TitleScreen::new); c.waitTicks(3);
	}

	private void at(double x, double y) {
		double[] p = c.computeOnClient(m -> new double[] {(m.gui.screen().width / 2 - 160 + x) * m.getWindow().getGuiScale(), (m.gui.screen().height / 2 - 74 + y) * m.getWindow().getGuiScale()});
		in.setCursorPos(p[0], p[1]); c.waitTick();
	}

	private void drag(double x, double y, double toX, double toY) {
		at(x, y); in.holdMouse(InputConstants.MOUSE_BUTTON_LEFT); c.waitTick();
		for (int i = 1; i <= 16; i++) at(x + (toX - x) * i / 16, y + (toY - y) * i / 16);
		in.releaseMouse(InputConstants.MOUSE_BUTTON_LEFT); c.waitTick();
	}

	private void click(String label) {
		double[] p = c.computeOnClient(m -> {
			for (var w : m.gui.screen().children()) if (w instanceof AbstractWidget b && b.getMessage().getString().equals(label)) {
				if (!b.active) throw new AssertionError(label + " can't be pressed");
				return new double[] {(b.getX() + b.getWidth() / 2.0) * m.getWindow().getGuiScale(), (b.getY() + b.getHeight() / 2.0) * m.getWindow().getGuiScale()};
			}
			throw new AssertionError("No button says " + label);
		});
		in.setCursorPos(p[0], p[1]); c.waitTick(); in.pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
	}

	private void look(Vec3 to) {
		c.runOnClient(m -> { Vec3 d = to.subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); });
		c.waitTicks(3);
	}

	private void walk(double x, double z) {
		in.holdKey(o -> o.keyUp);
		for (int i = 0; i < 200; i++) {
			if (c.computeOnClient(m -> Math.hypot(m.player.getX() - x, m.player.getZ() - z) < 0.35)) { in.releaseKey(o -> o.keyUp); c.waitTicks(4); return; }
			c.runOnClient(m -> { m.player.setYRot((float) Math.toDegrees(Math.atan2(-(x - m.player.getX()), z - m.player.getZ()))); m.player.setXRot(0); }); c.waitTick();
		}
		in.releaseKey(o -> o.keyUp);
		throw new AssertionError("Couldn't walk to " + x + ", " + z + "; stopped at " + c.computeOnClient(m -> m.player.position()));
	}

	/** Waits for F to offer this, and presses it. */
	private void prompt(String text) { until("the prompt \"" + text + "\"", m -> Hud.prompt().equals(text)); in.pressKey(DealerClient.USE); }

	/** Listens to the end, always taking the first choice. */
	private void talk() {
		for (int i = 0; i < 60; i++) {
			if (c.computeOnClient(m -> DealerClient.line == null)) return;
			boolean choice = c.computeOnClient(m -> !DealerClient.line.getAsJsonArray("choices").isEmpty());
			if (choice) { c.waitTicks(3); shot("choice"); }
			JsonObject was = c.computeOnClient(m -> DealerClient.line);
			in.pressKey(choice ? InputConstants.KEY_1 : InputConstants.KEY_SPACE); until("the next line", m -> DealerClient.line != was);
		}
		throw new AssertionError("They never stop talking");
	}

	// Eyes

	private static String goal() { return Hud.goal(); }
	private Deal saved() { return Save.read(Game.file(c.computeOnClient(m -> m.getLevelSource().getLevelPath("PHYCE Dealer")))).deal; }

	private void until(String what, Predicate<Minecraft> test) {
		for (int i = 0; i < 1200; i++) { if (c.computeOnClient(test::test)) return; c.waitTick(); }
		shot("stuck");
		throw new AssertionError("Waited a minute for: " + what + ". Goal \"" + goal() + "\", prompt \"" + Hud.prompt() + "\"");
	}
	private void check(String what, Predicate<Minecraft> test) { if (!c.computeOnClient(test::test)) { shot("wrong"); throw new AssertionError("Not true: " + what); } }
	private void shot(String name) { c.takeScreenshot(name); }
}
