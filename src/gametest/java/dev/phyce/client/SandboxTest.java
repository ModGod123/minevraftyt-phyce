package dev.phyce.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.story.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/** Section 15: starts Sandbox, presses every button and moves every slider of the dev menu, and reads the result back from the game. */
public class SandboxTest extends Hands {
	@Override Mode mode() { return Mode.SANDBOX; }
	/** The twelve pages take a while on a machine without a graphics card, so half of them have a test of their own. */
	int first() { return 0; }
	int last() { return 5; }
	public static class Second extends SandboxTest { @Override String name() { return "sandbox2"; } @Override int first() { return 6; } @Override int last() { return 11; } }

	/** Asks the server. It only moves while the test waits, so this may not be called from inside the client's own thread. */
	private <T> T there(Function<ServerPlayer, T> f) {
		var server = c.computeOnClient(m -> m.getSingleplayerServer()); Object[] got = new Object[2]; server.execute(() -> { try { got[0] = f.apply(server.getPlayerList().getPlayers().getFirst()); } catch (RuntimeException e) { got[1] = e; } if (got[0] == null && got[1] == null) got[1] = new RuntimeException("nothing"); });
		for (int i = 0; i < 200 && got[0] == null && got[1] == null; i++) c.waitTick(); if (got[1] != null) throw (RuntimeException) got[1]; if (got[0] == null) throw new AssertionError("The server doesn't answer");
		@SuppressWarnings("unchecked") T t = (T) got[0]; return t;
	}
	private void untilThere(String what, Predicate<ServerPlayer> test) { for (int i = 0; i < 900; i++) if (there(test::test)) return; shot("stuck"); throw new AssertionError("Waited too long for: " + what); }
	private void checkThere(String what, Predicate<ServerPlayer> test) { if (!there(test::test)) { shot("wrong"); throw new AssertionError("Not true: " + what); } }
	private void make(Consumer<ServerPlayer> f) { there(p -> { f.accept(p); return 0; }); }
	private static long count(ServerPlayer p, Class<? extends Entity> of) { return p.level().getEntitiesOfClass(of, p.getBoundingBox().inflate(300)).stream().filter(e -> !e.isRemoved()).count(); }
	private static Car car(ServerPlayer p) { return p.getVehicle() instanceof Car c ? c : null; }
	private DevScreen menu() { return (DevScreen) net.minecraft.client.Minecraft.getInstance().gui.screen(); }
	private int pressed, moved;

	/** Everything a button could change, as one line of text. */
	private String world() {
		return there(p -> {
			Car c = car(p); ItemStack held = p.getMainHandItem(); StringBuilder s = new StringBuilder();
			s.append(p.isCreative()).append(" hp ").append(p.getHealth()).append(" at ").append(Math.round(p.getX() / 4)).append(',').append(Math.round(p.getY() / 4)).append(',').append(Math.round(p.getZ() / 4)).append(" stars ").append(Town.stars(p)).append(" cars ").append(p.level().getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(300), e -> !e.isRemoved() && !e.driven()).size()).append(" choppers ").append(count(p, Chopper.class)).append(" held ").append(held.getOrDefault(Kit.PARTS, List.of()));
			int n = 0; for (ItemStack i : p.getInventory().getNonEquipmentItems()) n += i.getCount() + i.getOrDefault(Kit.SPARE, 0) * 100; s.append(" items ").append(n).append(" high ").append(Highs.of(p).body.save());
			List<Folk> near = Town.now.folk(14, p.position()); s.append(" folk ").append(near.size()).append(" down ").append(near.stream().filter(Folk::fallen).count()).append(" gangs ").append(near.stream().filter(f -> f.gang >= 0).count()).append(" wizards ").append(near.stream().filter(f -> f.job == Folk.Job.WIZARD).count()).append(" angry ").append(near.stream().filter(f -> f.foe() != null).count());
			if (c != null) s.append(" car ").append(c.kind()).append(c.tuned()).append(c.paint()).append(c.health()).append(c.dents()).append(' ').append(c.tilt()); return s.toString();
		}) + c.computeOnClient(m -> " money " + Hud.money() + " stains " + Stains.count() + " shaking " + (Sky.shaking() > 0.3) + " mix " + Trip.MIX.on() + " screen " + (m.gui.screen() == null ? "" : m.gui.screen().getClass().getSimpleName()));
	}

	private void page(int n) { c.runOnClient(m -> { if (!(m.gui.screen() instanceof DevScreen)) m.gui.setScreen(new DevScreen()); ((DevScreen) m.gui.screen()).open(n); }); c.waitTick(); }

	/** Presses one and waits until the world, a rule or its own light says something happened. */
	private void push(int page, int i, String name, String need) {
		String before = world(), rules = c.computeOnClient(m -> state(menu().taps().get(i)));
		c.runOnClient(m -> menu().taps().get(i).go.run());
		for (int t = 0; t < 60; t++) { c.waitTick(); String now = world(), light = c.computeOnClient(m -> m.gui.screen() instanceof DevScreen d && d.page == page && i < d.taps().size() ? state(d.taps().get(i)) : "gone"); if (!now.equals(before) && (need == null || now.contains(need)) || !light.equals(rules)) { pressed++; return; } }
		shot("dev-stuck"); throw new AssertionError("Page " + (page + 1) + ": \"" + name + "\" changed nothing. Was " + before);
	}
	private static String state(Dock.Tap t) { return t.lit() + " " + Rules.names().stream().map(k -> Rules.get(k).toString()).toList().hashCode(); }

	@Override void play() {
		until("title screen", m -> m.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen); c.waitTicks(5); click("PHYCE"); c.waitTicks(3);
		if (c.computeOnClient(m -> m.gui.screen().children().size() == 1)) { click("I understand"); c.waitTicks(3); }
		shot("title-page"); for (String o : new String[] {"Story", "Dealer", "Sandbox"}) { point(o); c.waitTicks(12); shot("title-" + o.toLowerCase()); }
		click("Settings"); c.waitTicks(3); shot("title-settings"); c.runOnClient(m -> { ((Dock) m.gui.screen()).press("Flash limiter"); }); check("the limiter goes off", m -> !Trip.limiter); c.runOnClient(m -> { ((Dock) m.gui.screen()).press("Flash limiter"); ((Dock) m.gui.screen()).open(1); }); c.waitTicks(2); shot("title-sound"); c.runOnClient(m -> m.gui.screen().onClose()); c.waitTicks(2);
		click("Sandbox"); until("the city", m -> m.level != null && PhyceClient.here() && m.gui.screen() == null && Game.now != null && Town.now != null); c.waitTicks(200); shot("sandbox-start");
		untilThere("people in the street", p -> count(p, Folk.class) > 12); untilThere("traffic", p -> p.level().getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(200), Car::driven).size() > 4);
		look(new net.minecraft.world.phys.Vec3(50, 65, 50)); shot("sandbox-street");
		make(p -> p.getInventory().clearContent());
		in.pressKey(PhyceClient.MENU); until("the dev menu", m -> m.gui.screen() instanceof DevScreen); c.waitTicks(4);
		// Nobody gets in the way of the counting.
		c.runOnClient(m -> { Rules.set("dev.god", true); Rules.set("dev.ceasefire", true); m.options.renderDistance().set(4); });

		
		for (int page = first(); page <= last(); page++) {
			int n = page; page(page); if (page == 3) { make(p -> { p.getInventory().clearContent(); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, Kit.stack(Catalog.of("pistol"))); }); c.waitTicks(5); page(page); }
			if (page == 4) make(p -> p.teleportTo(p.level(), 50, 64, 20.5, Set.of(), 180, 0, true));
			if (page == 5) { make(p -> { p.stopRiding(); p.teleportTo(p.level(), 0.5, 64, 48.5, Set.of(), 180, 0, true); }); c.waitTicks(3); page(page); shotPage(page, "-no-car"); make(p -> { Car k = new Car(Kit.CAR, p.level()).set("coupe", 0x123456); k.wanted = true; k.snapTo(0.5, 64.1, 46, 0, 0); p.level().addFreshEntity(k); p.startRiding(k, true, true); }); until("sitting in it", m -> m.player.getVehicle() instanceof Car); page(page); }
			c.waitTicks(3); shotPage(page, "");
			int taps = c.computeOnClient(m -> menu().taps().size());
			for (int i = 0; i < taps; i++) {
				int k = i; if (!c.computeOnClient(m -> m.gui.screen() instanceof DevScreen)) page(n); if (c.computeOnClient(m -> menu().page) != n) page(n);
				if (c.computeOnClient(m -> k >= menu().taps().size())) break;
				String name = c.computeOnClient(m -> menu().taps().get(k).getMessage().getString()); boolean lit = c.computeOnClient(m -> menu().taps().get(k).lit()), side = c.computeOnClient(m -> menu().taps().get(k).name());
				if (side || Set.of("Close", "Dev menu").contains(name) || lit && !c.computeOnClient(m -> menu().taps().get(k).knob()) && !Rules.mixes().contains(name)) continue;
				before(n, name); push(n, i, name, null); after(n, name);
			}
			int slides = c.computeOnClient(m -> { if (!(m.gui.screen() instanceof DevScreen d) || d.page != n) { m.gui.setScreen(new DevScreen()); menu().open(n); } return menu().slides().size(); });
			for (int i = 0; i < slides; i++) {
				int k = i; double[] r = c.computeOnClient(m -> { Dock.Slide s = menu().slides().get(k); return new double[] {s.is.getAsDouble(), s.low, s.high}; }); String name = c.computeOnClient(m -> menu().slides().get(k).name());
				for (double to : new double[] {r[1] + (r[2] - r[1]) * 0.8, r[1] + (r[2] - r[1]) * 0.25}) { c.runOnClient(m -> menu().slides().get(k).put(to)); boolean ok = false; for (int t = 0; t < 40 && !ok; t++) { c.waitTick(); ok = c.computeOnClient(m -> Math.abs(menu().slides().get(k).is.getAsDouble() - to) < (r[2] - r[1]) * 0.06); } if (!ok) throw new AssertionError("Page " + (n + 1) + ": the slider \"" + name + "\" didn't move to " + to); }
				moved++; double was = r[0]; if (name.equals("Game speed")) works(n); c.runOnClient(m -> menu().slides().get(k).put(was));
			}
			c.runOnClient(m -> { for (String g : List.of("gunFeel", "gore", "crash", "people", "police", "substance", "boom", "world")) Rules.reset(g); Rules.reset("dev"); Rules.set("dev.god", true); Rules.set("dev.ceasefire", true); }); c.waitTicks(3);
		}
		dev.phyce.Phyce.LOG.info("Dev menu: {} buttons pressed, {} sliders moved", pressed, moved);
		if (pressed < (first() == 0 ? 170 : 90) || moved < (first() == 0 ? 20 : 80)) throw new AssertionError("Only " + pressed + " buttons and " + moved + " sliders");
		c.runOnClient(m -> m.gui.setScreen(null)); c.waitTicks(3); if (first() > 0) effects(); else quit();
	}

	private void shotPage(int page, String more) { shot(String.format("dev-%02d%s", page + 1, more)); }

	/** Some buttons need something to work on. */
	private void before(int page, String name) {
		make(p -> {
			switch (page + name) {
				case "1Heal me" -> p.setHealth(4); case "1Clear my wanted level", "8None" -> Town.now.heat.set(3);
				case "8Calm everyone", "7Calm everyone" -> Town.now.heat.set(2); case "4Repair", "4Repair every car", "4Flip upright", "4Launch it", "4Blow it up" -> { if (car(p) == null) { Car k = new Car(Kit.CAR, p.level()).set("coupe", 0x123456); k.wanted = true; k.snapTo(0.5, 64.1, 46, 0, 0); p.level().addFreshEntity(k); p.startRiding(k, true, true); } car(p).dent(Car.FRONT, 0.5); car(p).tip(2); }
				default -> {}
			}
			if (page == 0) p.getInventory().clearContent();
			if (page == 10) { Highs.of(p).body.clear(); if (name.equals("Clear my head")) Highs.of(p).body.now("lsd"); }
			if (page == 8 && name.equals("Call a helicopter")) p.level().getEntitiesOfClass(Chopper.class, p.getBoundingBox().inflate(300)).forEach(Entity::discard);
			if (page == 5 && car(p) != null && name.equals("Stock")) car(p).tune("power", new com.google.gson.JsonPrimitive(2));
			if (page == 7) for (Folk f : Town.now.folk(16, p.position())) if (name.startsWith("Knock") || name.startsWith("Calm")) { if (name.startsWith("Calm")) f.fight(p); } else f.discard();
			if (page == 7 && (name.startsWith("Knock") || name.startsWith("Calm"))) Town.now.spawn(Folk.Job.PASSER, -1, "p02", p.position().add(3, 0, 0)).fight(p);
			if (page == 4 && (name.startsWith("Remove") || name.startsWith("Repair every"))) { Car k = new Car(Kit.CAR, p.level()).set("sedan", 1); k.addTag("phyce_spawned"); k.wanted = true; k.snapTo(p.getX() + 6, p.getY(), p.getZ(), 0, 0); p.level().addFreshEntity(k); }
			if (page == 4 && Car.SPECS.values().stream().anyMatch(v -> v.get("name").getAsString().equals(name))) for (Entity e : p.level().getAllEntities()) if (e instanceof Car k && !k.driven() && k != p.getVehicle()) e.discard();
		});
		c.runOnClient(m -> {
			if (name.equals("My waypoint")) MapScreen.waypoint = new net.minecraft.world.phys.Vec3(230, 64, 236);
			if (page == 9 && name.equals("None")) Rules.set("gore.on", true);
			if (name.equals("Realistic")) Rules.set(page == 3 ? "gunFeel.recoil" : page == 6 ? "crash.soft" : "gore.blood", 2.7);
			if (name.equals("Clean up the city")) Stains.hear(com.google.gson.JsonParser.parseString("{x:0,y:64,z:40,nx:0,ny:1,nz:0,size:1,c:4325376}").getAsJsonObject());
		}); c.waitTicks(page == 6 ? 30 : 3);
	}
	private void after(int page, String name) {
		if (page == 7 && (name.startsWith("Bring") || name.startsWith("Knock"))) make(p -> { for (Folk f : Town.now.folk(12, p.position())) if (f.job == Folk.Job.PASSER) f.discard(); });
		if (page == 1 && name.equals("Creative mode")) make(p -> p.setGameMode(net.minecraft.world.level.GameType.ADVENTURE));
		if (page == 8) c.runOnClient(m -> { Rules.set("police.on", true); Rules.set("dev.neverWanted", false); });
	}

	/** With game speed at a quarter, the world really runs slower. */
	private void works(int page) { check("slow motion", m -> m.level.tickRateManager().tickrate() < 20); }

	/** What the switches are for, seen from the outside. */
	private void effects() {
		c.runOnClient(m -> { m.gui.setScreen(null); Rules.reset("dev"); Trip.MIX.clear(); }); make(p -> { p.stopRiding(); p.setGameMode(net.minecraft.world.level.GameType.ADVENTURE); p.teleportTo(p.level(), 0.5, 64, 48.5, Set.of(), 180, 0, true); p.setHealth(20); }); c.waitTicks(5);
		rule("dev.god", true); make(p -> p.hurtServer(p.level(), p.damageSources().generic(), 5)); checkThere("nothing hurts", p -> p.getHealth() >= 20); rule("dev.god", false); make(p -> { p.setInvulnerableTime(0); p.hurtServer(p.level(), p.damageSources().generic(), 5); }); checkThere("and now it does", p -> p.getHealth() < 16);
		for (String[] a : new String[][] {{"dev.speed", "4"}, {"dev.gravity", "0.3"}}) { c.runOnClient(m -> Rules.set(a[0], Double.parseDouble(a[1]))); c.waitTicks(6); }
		checkThere("running speed", p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.35); checkThere("gravity", p -> p.getAttributeValue(Attributes.GRAVITY) < 0.03); c.runOnClient(m -> Rules.reset("dev")); c.waitTicks(4); checkThere("both undone", p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.15 && p.getAttributeValue(Attributes.GRAVITY) > 0.07);
		// Shooting somebody brings the police.
		make(p -> { Town.now.clearPolice(); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, Kit.stack(Catalog.of("rifle"))); Town.now.spawn(Folk.Job.PASSER, -1, "p01", p.position().add(0, 0, -6)); }); c.waitTicks(4); look(new net.minecraft.world.phys.Vec3(0.5, 65.2, 42.5)); in.holdMouseFor(InputConstants.MOUSE_BUTTON_LEFT, 30); until("a wanted star", m -> Hud.stars() > 0); shot("sandbox-wanted");
		make(p -> Town.now.heat.set(4)); untilThere("the helicopter and the response", p -> count(p, Chopper.class) > 0 && p.level().getEntitiesOfClass(Folk.class, p.getBoundingBox().inflate(120), f -> f.job == Folk.Job.COP || f.job == Folk.Job.SWAT).size() > 2); c.waitTicks(60); shot("sandbox-four-stars"); make(p -> Town.now.clearPolice()); c.waitTicks(4); check("forgotten", m -> Hud.stars() == 0);
		quit(); click("PHYCE"); c.waitTicks(3); click("Continue sandbox"); until("the city again", m -> m.level != null && PhyceClient.here() && m.gui.screen() == null && Town.now != null); c.waitTicks(20); check("the rifle is still there", m -> m.player.getInventory().countItem(Kit.ITEMS.get("rifle")) > 0); quit();
		click("PHYCE"); c.waitTicks(3); shot("title-continue"); click("Sandbox"); c.waitTicks(3); click("Start over? Click again"); until("a new sandbox", m -> m.level != null && PhyceClient.here() && m.gui.screen() == null && Town.now != null); c.waitTicks(20); check("empty pockets and $60", m -> m.player.getInventory().isEmpty() && Hud.money() == 60); quit();
	}
	private void rule(String k, boolean v) { c.runOnClient(m -> Rules.set(k, v)); c.waitTicks(2); }
}
