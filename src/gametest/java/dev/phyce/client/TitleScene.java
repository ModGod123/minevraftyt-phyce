package dev.phyce.client;

import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.story.*;
import dev.phyce.world.*;
import java.util.*;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Takes the pictures that tools/pictures.py paints for the title page. */
public class TitleScene extends Hands {
	@Override Mode mode() { return Mode.SANDBOX; }
	@Override String name() { return "title"; }

	private void make(Consumer<ServerPlayer> f) { var s = c.computeOnClient(m -> m.getSingleplayerServer()); boolean[] done = {false}; s.execute(() -> { try { f.accept(s.getPlayerList().getPlayers().getFirst()); } finally { done[0] = true; } }); for (int i = 0; i < 100 && !done[0]; i++) c.waitTick(); }
	private void bare(String name) { hud(true); c.takeScreenshot(TestScreenshotOptions.of("bare-" + name).withSize(1920, 1080)); hud(false); }
	private void hud(boolean off) { c.runOnClient(m -> { if (m.gui.hud.isHidden() != off) m.gui.hud.toggle(); }); c.waitTick(); }
	private static void hour(ServerPlayer p, double h) { var s = p.level().getServer(); s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), "time set " + Math.round((h + 18) % 24 * 1000)); }
	private void stand(double x, double y, double z, Vec3 to) { make(p -> p.teleportTo(p.level(), x, y, z, Set.of(), 0, 0, true)); c.waitTicks(4); look(to); }
	private static Folk put(ServerPlayer p, String who, Vec3 at, float yaw, String mood) { Folk f = Town.now.spawn(who.equals("w1") ? Folk.Job.WIZARD : Folk.Job.PASSER, -1, who, at); f.mood(mood); f.setYRot(yaw); f.setYBodyRot(yaw); f.setYHeadRot(yaw); return f; }

	@Override void play() {
		until("title screen", m -> m.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen); c.waitTicks(5); click("PHYCE"); c.waitTicks(3);
		if (c.computeOnClient(m -> m.gui.screen().children().size() == 1)) { click("I understand"); c.waitTicks(3); }
		click("Sandbox"); until("the city", m -> m.level != null && PhyceClient.here() && m.gui.screen() == null && Town.now != null); c.runOnClient(m -> { Rules.set("dev.god", true); Rules.set("dev.ceasefire", true); Rules.set("dev.fly", true); m.options.renderDistance().set(14); }); c.waitTicks(260);
		make(p -> { hour(p, 18.0); for (Folk f : Town.now.folk(300, p.position())) f.discard(); put(p, "w1", new Vec3(3.1, 64.2, 41.2), 20, "stand"); }); stand(0.5, 64, 45, new Vec3(1.2, 66.2, 36)); c.runOnClient(m -> { Rules.set("dev.freezePeople", true); Trip.MIX.set("mandala", Trip.MIX.get("mandala").with("strength", 0.45), true); Trip.MIX.set("spirals", Trip.MIX.get("spirals").with("strength", 0.35), true); Trip.MIX.set("breathe", Trip.MIX.get("breathe").with("strength", 0.6), true); }); c.waitTicks(80); bare("story"); c.runOnClient(m -> { Trip.MIX.clear(); Rules.set("dev.freezePeople", false); });
		make(p -> { hour(p, 18.5); for (Car o : Town.now.cars(60)) o.discard(); Car k = new Car(Kit.CAR, p.level()).set("hyper", 0xff5520); k.wanted = true; k.snapTo(48.4, 64, -50.4, 150, 0); p.level().addFreshEntity(k); }); stand(43.4, 63.4, -44.6, new Vec3(51, 66.4, -62)); c.runOnClient(m -> Rules.set("dev.freezeTraffic", true)); c.waitTicks(100); look(new Vec3(51, 66.4, -62)); bare("sandbox"); make(p -> Town.now.clearPolice());
		make(p -> { hour(p, 13); Den.build(p.level()); String[] on = {"grow_plant_2", "grow_plant_5", "grow_plant_old_5", "grow_plant_4", "grow_plant_1", "grow_plant_5"}; for (int i = 0; i < 6; i++) ArtScene.put(p.level(), net.minecraft.core.BlockPos.containing(Den.pot(i)), on[i], i * 3); });
		stand(Den.at(-3.6, 0, 2.4).x, Den.at(0, 0, 0).y, Den.at(0, 0, 2.4).z, Den.at(1.6, 1.0, -3)); c.waitTicks(60); look(Den.at(1.6, 1.0, -3)); bare("dealer"); quit();
		click("PHYCE"); c.waitTicks(3); click("Trippy walk"); c.waitTicks(3); click("Cap Country"); until("the walk", m -> m.level != null && Walk.on() && m.gui.screen() == null); c.runOnClient(m -> { Walk.quiet = true; for (int k = 0; k < 60; k++) Walk.tick(m); }); c.waitTicks(20); bare("walk"); quit();
	}
}
