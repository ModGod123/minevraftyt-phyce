package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.core.*;
import dev.phyce.story.*;
import java.util.*;

/** Section 16: a long walk with the legs doing it, all nine events, every wood. */
public class WalkTest extends Hands {
	@Override Mode mode() { return Mode.WALK; }

	@Override void play() {
		until("title screen", m -> m.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen); c.waitTicks(5); click("PHYCE"); c.waitTicks(3);
		if (c.computeOnClient(m -> m.gui.screen().children().size() == 1)) { click("I understand"); c.waitTicks(3); }
		click("Trippy walk"); c.waitTicks(3); shot("walk-choose"); click("The Green Church"); until("the walk", m -> m.level != null && Walk.on() && m.gui.screen() == null); c.waitTicks(60); shot("walk-start");
		check("pockets", m -> m.player.getInventory().countItem(dev.phyce.play.Kit.ITEMS.get("joint")) > 0 && m.player.getInventory().countItem(dev.phyce.play.Kit.ITEMS.get("bong")) == 1);
		var trees = c.computeOnClient(m -> Woods.cell(1, -1, 0));
		in.holdKey(o -> o.keyUp); c.waitTicks(40); in.releaseKey(o -> o.keyUp); check("walking on your own feet", m -> Walk.walked > 3);
		in.pressKey(PhyceClient.USE); double from = c.computeOnClient(m -> Walk.walked); c.waitTicks(60); check("the legs do it", m -> Walk.walked > from + 4); shot("walk-legs");

		// The rest of 1,200 blocks at a run: the same steps, more of them to a tick.
		Set<String> woods = new HashSet<>(); int[] least = {9999};
		while (c.computeOnClient(m -> Walk.walked) < 1200) { c.runOnClient(m -> { for (int i = 0; i < 40; i++) Walk.tick(m); if (Walk.playing().size() != 5) throw new AssertionError("Five voices, not " + Walk.playing()); woods.add(Walk.wood()); least[0] = Math.min(least[0], Walk.standing()); }); c.waitTick(); }
		if (woods.size() < 5) throw new AssertionError("Only " + woods); if (least[0] < 300) throw new AssertionError("Only " + least[0] + " plants at some point"); shot("walk-far");

		for (String e : Woods.EVENTS) {
			// Wherever the walk has got to, with nothing else going on.
			until("the last thing to end", m -> { for (int i = 0; i < 20; i++) Walk.tick(m); return Woods.EVENTS.stream().noneMatch(Walk::busy); });
			c.runOnClient(m -> { Walk.quiet = true; Walk.happen(e); }); check(e + " began", m -> Walk.busy(e)); int wait = switch (e) { case "whale" -> 440; case "stag" -> 120; case "walkers" -> 240; case "giant" -> 130; case "twin" -> 60; default -> 90; };
			for (int i = 0; i < wait / 10; i++) { c.runOnClient(m -> { for (int k = 0; k < 9; k++) Walk.tick(m); }); c.waitTick(); }
			c.waitTicks(3); shot("event-" + e); until(e + " to end by itself", m -> { for (int i = 0; i < 20; i++) Walk.tick(m); return !Walk.busy(e); });
		}
		in.pressKey(PhyceClient.NORMAL); c.waitTicks(14); check("N clears the picture", m -> Trip.strength() < 0.02); shot("walk-normal"); in.pressKey(PhyceClient.NORMAL); c.waitTicks(40); check("and N again brings it back", m -> Trip.strength() > 0.1);
		if (!trees.equals(c.computeOnClient(m -> Woods.cell(1, -1, 0)))) throw new AssertionError("Different trees");
		for (int i = 0; i < Woods.ALL.size(); i++) { int wood = i; c.runOnClient(m -> { Walk.end(); Walk.first = wood; Walk.begin(m); Walk.quiet = true; for (int k = 0; k < 60; k++) Walk.tick(m); }); c.waitTicks(12); shot(String.format("wood-%02d", i + 1)); }
		c.runOnClient(m -> Walk.quiet = false); quit();
	}
	@Override void shot(String name) { c.takeScreenshot(name); }
}
