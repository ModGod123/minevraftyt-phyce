package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.core.Deal;
import dev.phyce.story.*;
import dev.phyce.world.Den;

/** Dealer Mode, as far as it is built. */
public class DealerPlaythrough extends Hands {
	@Override Mode mode() { return Mode.DEALER; }

	@Override void play() {
		open(); shot("02-acts"); click("Begin");
		until("the back room", m -> m.player != null && PhyceClient.here() && m.gui.screen() == null);
		c.waitTicks(20); shot("03-act-card");

		until("the goal", m -> goal().equals("Answer the telephone"));
		walk(Den.DOOR.x + 1, Den.DOOR.z); look(Den.DOOR.add(0, 1, 0)); prompt("Go outside"); c.waitTicks(4); shot("04-locked");
		check("the door stays locked", m -> m.player.distanceToSqr(Den.ENTER) < 9);
		walk(Den.DESK.x + 0.3, Den.DESK.z - 1.2); look(Den.DESK); shot("05-desk"); prompt("Answer the telephone");
		until("Odile", m -> PhyceClient.line != null); c.waitTicks(15); shot("06-odile"); talk();

		until("the seed", m -> goal().equals("Plant a seed on the bench"));
		walk(Den.pot(0).x + 0.4, Den.pot(0).z + 1.4); shot("07-room"); look(Den.pot(0)); prompt("Plant a seed");
		until("the water", m -> goal().equals("Water it"));

		// Quit halfway, as people do. The step starts again; nothing earlier does.
		quit();
		check("saved at the second step", m -> saved().step == 1 && saved().act == 0);
		open(); click("Go on");
		until("the same step", m -> m.player != null && m.gui.screen() == null && goal().equals("Plant a seed on the bench"));

		walk(Den.pot(0).x + 0.4, Den.pot(0).z + 1.4); look(Den.pot(0)); prompt("Plant a seed"); prompt("Water it");
		until("Odile on patience", m -> PhyceClient.line != null); talk();
		c.waitTicks(120); shot("08-growing");
		look(Den.pot(0)); until("ripe", m -> goal().equals("Cut the plant")); c.waitTicks(10); shot("09-ripe"); prompt("Cut it");

		until("the trimming", m -> goal().equals("Trim the leaf at the long table"));
		walk(Den.TRIM.x - 1, Den.TRIM.z); look(Den.TRIM); shot("10-table"); prompt("Trim the leaf");
		until("the table", m -> m.gui.screen() instanceof TrimScreen); c.waitTicks(3); shot("11-strip");
		int leaf = c.computeOnClient(m -> Hud.leaf());
		click("Leave the table"); c.waitTicks(3); check("leaving loses nothing", m -> Hud.leaf() == leaf);
		prompt("Trim the leaf"); until("the table again", m -> m.gui.screen() instanceof TrimScreen);
		trim();
		until("the result", m -> !Words.DEALER.line(0, 2, 1).equals(goal())); c.waitTicks(3); shot("16-result"); click("Done");
		until("Odile on bags", m -> PhyceClient.line != null); talk();
		until("the act is over", m -> goal().isEmpty() && m.gui.screen() == null); c.waitTicks(30); shot("17-after");
		quit();
		Deal d = (Deal) saved();
		check("act 1 is done and selling is open", m -> d.done.contains(0) && d.act == 1 && d.step == 0 && d.flag("trade") == 1);
		check("well trimmed: " + d.goods.get("nightjar"), m -> d.goods.get("nightjar").n() >= 6 && d.goods.get("nightjar").q() > 0.7);
		open(); shot("18-acts-after"); click("Back"); c.waitTicks(3); click("Back"); c.waitTicks(3);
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
}
