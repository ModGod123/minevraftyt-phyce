package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.core.Tale;
import dev.phyce.story.*;
import dev.phyce.world.Home;
import net.minecraft.world.phys.Vec3;

/** Story Mode, as far as it is built. */
public class StoryPlaythrough extends Hands {
	private static final Vec3 MIRROW = new Vec3(2.5, 65.6, 60.5);

	@Override Mode mode() { return Mode.STORY; }

	@Override void play() {
		open(); shot("s02-chapters"); click("Begin");
		until("the park", m -> m.player != null && m.gui.screen() == null && goal().equals("Find the wizard in the park")); c.waitTicks(40);
		look(MIRROW); shot("s03-street"); walk(38, 28); walk(4, 24); look(MIRROW); shot("s04-park"); walk(4, 40); walk(3.5, 58.6); look(MIRROW); c.waitTicks(10); shot("s05-mirrow");
		prompt("Talk to the wizard"); until("Mirrow", m -> PhyceClient.line != null); c.waitTicks(20); shot("s06-talk"); talk();

		until("the walk home", m -> goal().equals("Take the LSD and walk home")); c.waitTicks(5); shot("s07-pockets");
		check("a tab and three joints, and no money", m -> m.player.getInventory().countItem(dev.phyce.play.Kit.ITEMS.get("lsd")) == 1 && m.player.getInventory().countItem(dev.phyce.play.Kit.ITEMS.get("joint")) == 3);
		hold(dev.phyce.play.Kit.ITEMS.get("lsd")); in.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT); until("it to be gone", m -> m.player.getInventory().countItem(dev.phyce.play.Kit.ITEMS.get("lsd")) == 0);

		// Quit halfway: the tab is taken, but the step begins again and gives it back.
		quit(); check("saved at the second step", m -> saved().step == 1); open(); click("Go on");
		until("the same step", m -> m.player != null && m.gui.screen() == null && goal().equals("Take the LSD and walk home")); c.waitTicks(10);
		hold(dev.phyce.play.Kit.ITEMS.get("lsd")); in.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		until("colors", m -> Trip.strength() > 0.9); shot("s08-park-lsd"); in.pressKey(PhyceClient.NORMAL); until("normal vision", m -> Trip.strength() == 0); shot("s09-normal"); in.pressKey(PhyceClient.NORMAL); until("colors again", m -> Trip.strength() > 0.9);
		walk(6, 52); walk(39, 50.5); walk(46, 50.5); walk(58, 50.5); look(new Vec3(100, 80, 70)); shot("s10-street-lsd"); walk(60.8, 60); walk(60.8, 106.5); walk(63, 106.5); look(Home.RED_DOOR); c.waitTicks(5); shot("s11-red-door"); prompt("Go home");

		until("the couch", m -> goal().equals("Sit on the couch")); c.waitTicks(25); shot("s12-room");
		hold(dev.phyce.play.Kit.ITEMS.get("joint")); in.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT); c.waitTicks(30); check("smoke in the room", m -> Trip.haze() > 0.03);
		look(Home.DOOR); prompt("Go outside"); c.waitTicks(4); check("the door says not yet", m -> Home.inside(m.player.position()));
		walk(Home.at(-1.6, 0, -0.6).x, Home.at(-1.6, 0, -0.6).z); prompt("Sit down"); until("sitting", m -> m.player.isPassenger()); c.waitTicks(150); look(Home.at(0, 1, 2)); shot("s13-couch");
		c.waitTicks(330); shot("s14-company"); until("the Host", m -> PhyceClient.line != null); c.waitTicks(20); shot("s15-host"); talk();
		until("clear eyes", m -> Trip.strength() < 0.05 && m.gui.screen() == null); c.waitTicks(20); shot("s16-after");
		quit(); Tale t = (Tale) saved(); check("chapter 1 is done", m -> t.done.contains(0) && t.act == 1 && t.step == 0 && t.money == 0);
		open(); shot("s17-chapters-after"); click("Back"); c.waitTicks(3); click("Back"); c.waitTicks(3);
	}

	private void hold(net.minecraft.world.item.Item item) { c.runOnClient(m -> { for (int i = 0; i < 9; i++) if (m.player.getInventory().getItem(i).is(item)) m.player.getInventory().setSelectedSlot(i); }); c.waitTicks(3); }
}
