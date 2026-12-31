package dev.phyce.client;

import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.story.*;
import dev.phyce.world.Home;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;

/** Not a test so much as a tour: a picture of every part of the city, to be looked at. */
public class CityScene extends Hands {
	@Override Mode mode() { return Mode.SANDBOX; }
	@Override String name() { return "city"; }

	private void make(Consumer<ServerPlayer> f) { var s = c.computeOnClient(m -> m.getSingleplayerServer()); boolean[] done = {false}; s.execute(() -> { try { f.accept(s.getPlayerList().getPlayers().getFirst()); } finally { done[0] = true; } }); for (int i = 0; i < 100 && !done[0]; i++) c.waitTick(); }
	private void view(String name, double x, double y, double z, double tx, double ty, double tz) { view(name, x, y, z, tx, ty, tz, 60); }
	private void view(String name, double x, double y, double z, double tx, double ty, double tz, int wait) {
		make(p -> { p.stopRiding(); p.teleportTo(p.level(), x, y, z, Set.of(), 0, 0, true); }); c.waitTicks(4); look(new Vec3(tx, ty, tz)); c.waitTicks(wait); look(new Vec3(tx, ty, tz)); shot("city-" + name);
	}
	private static void hour(ServerPlayer p, double h) { var s = p.level().getServer(); s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), "time set " + Math.round((h + 18) % 24 * 1000)); }
	private Car car(ServerPlayer p, String kind, int paint, Vec3 at, float yaw) { Car k = new Car(Kit.CAR, p.level()).set(kind, paint); k.wanted = true; k.snapTo(at.x, at.y, at.z, yaw, 0); p.level().addFreshEntity(k); return k; }

	@Override void play() {
		until("title screen", m -> m.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen); c.waitTicks(5); click("PHYCE"); c.waitTicks(3);
		if (c.computeOnClient(m -> m.gui.screen().children().size() == 1)) { click("I understand"); c.waitTicks(3); }
		shot("title-modes"); click("Sandbox"); until("the city", m -> m.level != null && PhyceClient.here() && m.gui.screen() == null && Town.now != null); c.runOnClient(m -> { Rules.set("dev.god", true); Rules.set("dev.fly", true); m.options.renderDistance().set(10); }); c.waitTicks(100);
		String only = System.getProperty("phyce.part", "");
		if (only.equals("3")) {
			view("signal", 55, 64, 78, 53, 69, 58, 40); for (int i = 0; i < 4; i++) { c.waitTicks(88); shot("signal-" + i); }
			make(p -> { hour(p, 21); p.level().getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(90)).forEach(Entity::discard); p.startRiding(car(p, "bike", 0x2050c0, new Vec3(45.4, 64, 100), 0), true, true); }); c.runOnClient(m -> { Rules.set("dev.freezeTraffic", true); Rules.set("dev.fly", false); m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); m.player.setYRot(60); }); c.waitTicks(20);
			in.holdKey(o -> o.keyUp); c.waitTicks(20); in.holdKey(o -> o.keySprint); until("the front wheel up", m -> m.player.getVehicle() instanceof Car k && k.rear > 25); shot("wheelie"); in.releaseKey(o -> o.keyUp); in.holdKey(o -> o.keyDown); until("the back wheel up", m -> m.player.getVehicle() instanceof Car k && k.rear < -8); shot("stoppie"); in.releaseKey(o -> o.keyDown); in.releaseKey(o -> o.keySprint); make(p -> { p.stopRiding(); Car k = car(p, "coupe", 0xb01818, new Vec3(45.4, 64, 160), 180); k.tune("nitro", new com.google.gson.JsonPrimitive(true)); p.startRiding(k, true, true); }); c.waitTicks(10); in.holdKey(o -> o.keyUp); in.holdKey(o -> o.keySprint); until("nitro", m -> m.player.getVehicle() instanceof Car k && k.blowing); c.waitTicks(20); shot("nitro"); in.releaseKey(o -> o.keySprint); in.releaseKey(o -> o.keyUp); c.runOnClient(m -> m.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			make(p -> { p.stopRiding(); Vec3 h = Home.COUCH; p.teleportTo(p.level(), Home.ENTER.x, Home.ENTER.y, Home.ENTER.z, Set.of(), -90, 0, true); Highs.of(p).body.clear(); Highs.of(p).body.haze = 0; p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, Kit.stack(Catalog.of("joint"))); }); c.waitTicks(20); shot("home-clear");
			in.holdMouseFor(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT, 80); until("smoke in the room", m -> Trip.haze() > 0.05); make(p -> { Highs.of(p).body.clear(); Highs.of(p).body.haze = 0.7; }); until("high from the air alone", m -> Trip.strength() > 0.05); c.waitTicks(100); shot("home-hazy"); make(p -> { Highs.of(p).body.clear(); Highs.of(p).body.haze = 0; Highs.of(p).body.now("down"); }); until("heavy eyes", m -> Trip.lids() > 0.15 && Trip.sway() != null); check("slow time", m -> m.level.tickRateManager().tickrate() < 17); shot("eyelids"); in.pressKey(PhyceClient.NORMAL); c.waitTicks(3); check("N opens them", m -> Trip.lids() == 0 && Trip.sway() == null); in.pressKey(PhyceClient.NORMAL); make(p -> Highs.of(p).body.clear()); c.waitTicks(5); quit(); return;
		}
		if (only.isEmpty() || only.equals("1")) {
			view("park", 0.5, 64, 48.5, 0, 66, 20); view("corner", 41, 64, -52, 75, 68, -20, 120); view("street", 50, 64, -30, 50, 67, -140); view("tower", 45, 66, 40, 84, 130, 0); view("plaza", 20, 66, -58, 0, 65, -80); view("carpark", 48, 67, -72, 82, 69, -100);
			view("shop", -119, 64, 56, -119, 66, 66); view("shop2", 112, 64, 54, 109, 66, 66); view("rows", 250, 64, 330, 285, 72, 390); view("strip", 50, 64, -520, 80, 72, -600); view("suburbs", 40, 70, 545, -40, 66, 600); view("yards", -350, 72, 250, -300, 66, 210); view("harbor", 545, 74, 40, 600, 66, 100);
			view("beach", 45, 66, -660, 0, 86, -705); view("farm", 45, 72, 700, 80, 64, 770); view("airfield", -800, 70, 445, -800, 64, 300); view("above", 160, 130, 160, 0, 70, 0, 100); view("roof", 84, 253, 0, -100, 180, 200); view("alley", 100.5, 64, -72, 100.5, 65, -100);
		}
		if (only.isEmpty() || only.equals("2")) {
			make(p -> p.teleportTo(p.level(), -119, 64, 63.5, Set.of(), 0, 0, true)); c.runOnClient(m -> Rules.set("dev.fly", false)); c.waitTicks(20); look(new Vec3(-118.5, 65, 66)); prompt("Go into LUCKY CARTON"); c.waitTicks(30); shot("room-wok"); view("room-wok2", 220, 20, 109, 214, 21, 102, 20); view("room-corner", 172.5, 20, 109, 168, 21, 102, 20); view("room-liquor", 198, 20, 109, 194, 21, 102, 20);
			make(p -> p.teleportTo(p.level(), 172.5, 20, 106.4, Set.of(), 180, 0, true)); c.waitTicks(10); look(new Vec3(172.5, 21.1, 104.5)); prompt("Buy something"); c.waitTicks(6); shot("room-buying"); int had = c.computeOnClient(m -> Hud.money()); c.runOnClient(m -> ((ShopScreen) m.gui.screen()).press("Soda")); until("a soda for $2", m -> Hud.money() == had - 2 && m.player.getInventory().countItem(Kit.ITEMS.get("soda")) > 0); c.runOnClient(m -> m.gui.setScreen(null));
			view("home", 69, 20, 107.9, 73, 21, 104, 20); view("home2", 74.6, 20, 104.4, 69, 21, 108, 20);
			make(p -> { p.teleportTo(p.level(), 60, 64, -44, Set.of(), 0, 0, true); Vec3 at = new Vec3(68, 64, -46); String[] who = {"p01", "p08", "p12", "p20", "cop", "swat", "gang0a", "gang1b", "gang2c", "gang3a"}; for (int i = 0; i < who.length; i++) { Folk f = Town.now.spawn(Folk.Job.PASSER, -1, who[i], at.add(i * 0.9 - 6.5, 0, 6)); f.mood(i == 2 ? "dance" : i == 3 ? "hands" : "stand"); f.setYRot(180); f.setYBodyRot(180); f.setYHeadRot(180); } });
			c.runOnClient(m -> Rules.set("dev.freezePeople", true)); c.waitTicks(10); look(new Vec3(64, 65, -39)); c.waitTicks(20); shot("people");
			make(p -> { for (Folk f : Town.now.folk(20, p.position())) f.discard(); p.teleportTo(p.level(), 50, 64, -30, Set.of(), 0, 0, true); Car a = car(p, "sedan", 0xb01818, new Vec3(46, 64, -22), 60); a.crash(p.level(), a.position().add(-1.7, 0, 1), 4, null); Car b = car(p, "coupe", 0x3f7f8c, new Vec3(53, 64, -21), -30); b.crash(p.level(), b.position().add(0, 2, 0), 5, null); b.dent(Car.LEFT, 0.8); Car d = car(p, "police", 0xffffff, new Vec3(50, 64, -15), 200); Car e = car(p, "muscle", 0xc9a227, new Vec3(42, 64, -14), 0); e.tip(2); });
			c.waitTicks(30); look(new Vec3(49.5, 64.6, -21)); c.waitTicks(10); shot("crashed"); make(p -> { for (Entity e : p.level().getAllEntities()) if (e instanceof Car k && !k.driven()) e.discard(); Chopper h = Town.now.chopper(); h.snapTo(p.getX() + 9, p.getY() + 8, p.getZ() + 14, 40, 0); }); c.waitTicks(3); c.runOnClient(m -> { for (Entity e : m.level.entitiesForRendering()) if (e instanceof Chopper) { Vec3 d = e.position().subtract(m.player.getEyePosition()); m.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); m.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); } }); c.waitTicks(2); shot("helicopter");
			// Driving, with the keys.
			make(p -> { p.level().getEntitiesOfClass(Chopper.class, p.getBoundingBox().inflate(300)).forEach(Entity::discard); Car k = car(p, "coupe", 0xb01818, new Vec3(45.4, 64, 100), 0); p.startRiding(k, true, true); }); c.runOnClient(m -> { Rules.set("dev.freezePeople", false); Rules.set("dev.freezeTraffic", true); }); c.waitTicks(20); c.runOnClient(m -> { m.player.setYRot(0); m.player.setXRot(8); }); shot("driving-still"); double from = c.computeOnClient(m -> m.player.getZ()); in.holdKey(o -> o.keyUp); c.waitTicks(50); shot("driving"); c.runOnClient(m -> m.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)); c.waitTicks(10); shot("driving-behind"); in.releaseKey(o -> o.keyUp); check("the car drove", m -> m.player.getZ() > from + 15); c.runOnClient(m -> m.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON)); in.pressKey(PhyceClient.USE); until("out of the car", m -> m.player.getVehicle() == null);
			make(p -> p.teleportTo(p.level(), 50, 64, 200, Set.of(), 0, 0, true)); c.waitTicks(30); in.pressKey(PhyceClient.GARAGE); c.waitTicks(30); shot("garage"); in.pressKey(PhyceClient.GARAGE); c.waitTicks(5); in.pressKey(PhyceClient.MAP); c.waitTicks(5); shot("map"); in.pressKey(PhyceClient.MAP);
			make(p -> { p.teleportTo(p.level(), 160, 64, -137, Set.of(), 0, 0, true); }); c.waitTicks(80); Vec3 g = Town.corner(1); look(g.add(0, 1, 0)); shot("gang");
		}
		quit();
	}
}
