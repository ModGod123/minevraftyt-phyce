package dev.phyce.client;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.Car;
import dev.phyce.play.*;
import dev.phyce.client.mesh.CarRenderer;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.ItemStack;

/** Twelve pages of everything that can be changed while the city runs. Section 15 of the plan lists every control. */
final class DevScreen extends Dock {
	static final List<String> PAGES = List.of("Items", "Cheats", "Go to", "Gun feel", "Spawn vehicles", "Tune my car", "Crashes", "People", "Police and gangs", "Blood and gore", "Substances", "Visuals");
	private static final JsonObject VEHICLES = Data.read("vehicles").getAsJsonObject(), PLACES = Data.read("places").getAsJsonObject();
	private static int paint = 0xb01818, many = 1; private static boolean own; private static String where = "drive";
	static final List<Integer> PAINTS = new ArrayList<>(); static { VEHICLES.getAsJsonArray("paints").forEach(p -> PAINTS.add(Integer.parseInt(p.getAsString().substring(1), 16))); }

	DevScreen() { super("Dev menu"); }
	@Override List<String> pages() { return PAGES; }
	@Override boolean closes(KeyEvent e) { return PhyceClient.MENU.matches(e); }
	@Override void top() { corner("Inventory", 0, 62, () -> minecraft.gui.setScreen(new InventoryScreen(minecraft.player)), false); corner("Dev menu", 64, 58, () -> {}, true); }
	@Override public void removed() { super.removed(); Settings.rules(); }

	private static void act(String a, Object... more) { Object[] all = new Object[more.length + 2]; all[0] = "a"; all[1] = a; System.arraycopy(more, 0, all, 2, more.length); PhyceClient.say("do", all); }
	private void rule(String name, String key) { rule(name, key, null); }
	/** A switch or a slider for one of the rules, whichever it is. */
	private void rule(String name, String key, DoubleFunction<String> say) {
		double[] r = Rules.range(key); if (r == null) flip(name, () -> Rules.on(key), v -> Rules.set(key, v)); else if (say == null) slide(name, r[0], r[1], v -> "×" + Math.round(v * 100) / 100.0, () -> Rules.num(key), v -> Rules.set(key, v)); else slide(name, r[0], r[1], say, () -> Rules.num(key), v -> Rules.set(key, v));
	}
	private static String percent(double v) { return Math.round(v * 100) + "%"; }
	private void presets(String group) { for (String p : Rules.presets(group)) tap(p, 1.0 / 3, () -> { Rules.preset(group, p); redo(); }); }

	static void icon(GuiGraphicsExtractor g, ItemStack s, int[] b, int size) { g.pose().pushMatrix(); g.pose().translate(b[0] + b[2] / 2f - size / 2f, b[1] + 2); g.pose().scale(size / 16f, size / 16f); g.item(s, 0, 0); g.pose().popMatrix(); }

	@Override void fill(int page) {
		switch (page) { case 0 -> items(); case 1 -> cheats(); case 2 -> places(); case 3 -> gunFeel(); case 4 -> spawn(); case 5 -> tune(); case 6 -> crashes(); case 7 -> people(); case 8 -> police(); case 9 -> gore(); case 10 -> substances(); default -> visuals(); }
	}

	// 1

	private void items() {
		tap("Give me everything", 0.5, () -> act("all")); tap("Open inventory", 0.5, () -> minecraft.gui.setScreen(new InventoryScreen(minecraft.player)));
		List<Catalog.Entry> all = new ArrayList<>(); Data.read("guns").getAsJsonArray().forEach(e -> all.add(Catalog.of(e.getAsJsonObject().get("id").getAsString()))); Data.read("items").getAsJsonArray().forEach(e -> all.add(Catalog.of(e.getAsJsonObject().get("id").getAsString())));
		group("Guns", all, e -> e.kind().equals("gun")); group("Close combat and thrown", all, e -> e.kind().equals("melee") || e.kind().equals("throw")); group("Smokes, substances and gear", all, e -> !Set.of("gun", "melee", "throw").contains(e.kind()));
	}
	private void group(String name, List<Catalog.Entry> all, Predicate<Catalog.Entry> in) {
		head(name);
		for (Catalog.Entry e : all) if (e != null && in.test(e)) { ItemStack s = Kit.stack(e); picture(1.0 / 3, 44, (g, b) -> { icon(g, s, b, 22); fit(g, e.name(), b[0] + 4, b[1] + 25, b[2] - 7, Hud.TEXT, false); fit(g, has(e), b[0] + 4, b[1] + 33, (b[2] - 7) * 4 / 5, Hud.DIM, false); }, e.name(), () -> act("give", "id", e.item(), "v", e.variant())); }
		pictures(44);
	}
	private String has(Catalog.Entry e) {
		int n = 0; for (ItemStack s : minecraft.player.getInventory().getNonEquipmentItems()) if (Kit.entry(s) == e) { if (s.getItem() instanceof Gun g) return g.spare(s) + " spare rounds"; n += s.getCount(); }
		return n == 0 ? "Click to add" : "You have " + n;
	}

	// 2

	private void cheats() {
		head("One tap"); for (String m : Rules.mixes()) tap(m, 1.0 / 3, () -> { Rules.mix(m); redo(); }, () -> Rules.mixed(m));
		tap("Heal me", 0.5, () -> act("heal")); tap("$500", 0.5, () -> act("money", "n", 500)); tap("Clear my wanted level", 0.5, () -> act("clear")); tap("Turn off every cheat", 0.5, () -> { Rules.reset("dev"); redo(); });
		tap("Creative mode", 1, () -> act("creative"), () -> minecraft.player.isCreative());
		head("You"); rule("Can’t be hurt", "dev.god"); rule("Fly through walls", "dev.fly"); text("Jump goes up, walk slowly goes down"); rule("Heal on every kill", "dev.vampire"); rule("Running speed", "dev.speed"); rule("Jump height", "dev.jump");
		head("Fighting"); rule("One-hit kills", "dev.oneHit"); rule("Super punch", "dev.superPunch"); text("Sends people and cars flying"); rule("Rapid fire", "dev.rapid"); text("Every gun shoots three times faster"); rule("Endless ammo", "dev.ammo"); rule("Never reload", "dev.noReload"); rule("Explosive bullets", "dev.explosive");
		head("In a vehicle"); rule("Hover drive", "dev.hover"); text("Hold jump to lift off, then steer and accelerate as usual"); rule("Force field", "dev.field"); text("Throws traffic out of your way"); rule("Endless nitro", "dev.nitro"); rule("My car can’t be damaged", "dev.carProof");
		head("World"); rule("Reckless traffic", "dev.rush"); rule("Gravity", "dev.gravity"); rule("Game speed", "dev.time");
	}

	// 3

	private void places() {
		text("You arrive on foot. To drive there instead, set a waypoint on the map.");
		for (JsonElement e : PLACES.getAsJsonArray("landmarks")) { JsonObject p = e.getAsJsonObject(); tap(p.get("name").getAsString(), 1, () -> act("go", "x", p.get("x").getAsDouble(), "z", p.get("z").getAsDouble())); }
		tap("Top of the tower", 1, () -> act("go", "x", 84, "z", 0, "y", 188)); tap("My waypoint", 1, () -> { if (MapScreen.waypoint == null) Hud.toast("No waypoint yet. Set one on the map."); else act("go", "x", MapScreen.waypoint.x, "z", MapScreen.waypoint.z); }); tap("Open the map", 1, () -> minecraft.gui.setScreen(new MapScreen()));
	}

	// 4

	private void gunFeel() {
		presets("gunFeel"); rule("Recoil", "gunFeel.recoil"); rule("Recovery", "gunFeel.settle"); rule("Kick", "gunFeel.kick"); rule("Bullet spread", "gunFeel.spread"); rule("Scope sway", "gunFeel.sway");
		ItemStack s = minecraft.player.getMainHandItem(); head("Parts"); if (!(s.getItem() instanceof Gun)) { text("Hold a gun to see what fits on it."); return; }
		text(s.getHoverName().getString()); List<GunPart> fit = GunPart.fitting(s); if (fit.isEmpty()) text("Nothing fits on this one.");
		for (GunPart p : fit) tap(p.entry.name(), 0.5, () -> act("part", "id", p.id), () -> minecraft.player.getMainHandItem().getOrDefault(Kit.PARTS, List.of()).contains(p.id));
	}

	// 5

	private void spawn() {
		for (boolean hyper : new boolean[] {true, false}) {
			head(hyper ? "Hyper cars, only from here" : "Everything else");
			for (var e : Car.SPECS.entrySet()) if (e.getValue().get("notes").toString().contains("hyper") == hyper) { ItemStack s = Kit.stack(Catalog.of("vehicle_" + e.getKey())); String name = e.getValue().get("name").getAsString(); picture(1.0 / 3, 38, (g, b) -> { icon(g, s, b, 26); fit(g, name, b[0] + 4, b[1] + 28, b[2] - 7, Hud.TEXT, true); }, name, () -> act("spawn", "id", e.getKey(), "paint", color(e.getKey()), "where", where, "n", many)); }
			pictures(38);
		}
		swatches("Paint", () -> paint, c -> { paint = c; own = true; });
		head("Where"); for (String[] w : new String[][] {{"drive", "Drive it"}, {"ahead", "In front of me"}, {"sky", "From the sky"}}) tap(w[1], 1.0 / 3, () -> where = w[0], () -> where.equals(w[0]));
		slide("How many", 1, 12, v -> String.valueOf(Math.round(v)), () -> many, v -> many = (int) Math.round(v));
		head("The vehicle you’re in"); tap("Repair", 0.5, () -> act("repair")); tap("Flip upright", 0.5, () -> act("upright")); tap("Launch it", 0.5, () -> act("launch")); tap("Blow it up", 0.5, () -> act("blow")); rule("Color-changing paint", "dev.rainbow");
		head("Everyone else"); rule("Stop all traffic", "dev.freezeTraffic"); tap("Repair every car", 0.5, () -> act("repairs")); tap("Remove what I spawned", 0.5, () -> act("remove"));
	}
	/** Without a choice of your own every car comes in its usual paint. */
	private static int color(String kind) { return own && !Car.SPECS.get(kind).get("notes").toString().contains("fixed") ? paint : CarItem.anyPaint(kind, net.minecraft.util.RandomSource.create(kind.hashCode())); }
	void swatches(String name, IntSupplier is, IntConsumer set) {
		head(name); for (int c : PAINTS) picture(1.0 / 6, 16, (g, b) -> { g.fill(b[0] + 3, b[1] + 3, b[0] + b[2] - 3, b[1] + 13, 0xff000000 | c); if (is.getAsInt() == c) g.outline(b[0] + 1, b[1] + 1, b[2] - 2, 14, 0xffffffff); }, String.format("#%06x", c), () -> set.accept(c), () -> is.getAsInt() == c); pictures(16);
		box("Any color, #rrggbb", String.format("#%06x", is.getAsInt()), t -> { if (t.matches("#[0-9a-fA-F]{6}")) set.accept(Integer.parseInt(t.substring(1), 16)); });
	}

	// 6

	private Car car() { return minecraft.player.getVehicle() instanceof Car c ? c : null; }
	private void dial(String name, String key, DoubleFunction<String> say) { JsonArray r = VEHICLES.getAsJsonObject("tuning").getAsJsonArray(key); slide(name, r.get(0).getAsDouble(), r.get(1).getAsDouble(), say == null ? v -> "×" + Math.round(v * 100) / 100.0 : say, () -> car() == null ? 1 : car().tune(key), v -> PhyceClient.say("tune", "k", key, "v", v)); }
	private void tune() {
		if (car() == null) { text("Sit in the vehicle you want to work on, or spawn one."); tap("Spawn vehicles", 0.6, () -> open(4)); return; }
		JsonObject spec = Car.SPECS.get(car().kind()); text(spec.get("name").getAsString() + " with " + spec.get("torque").getAsInt() + " Nm in " + spec.get("mass").getAsInt() + " kg, geared for " + spec.get("top").getAsInt() + " km/h");
		for (JsonElement e : VEHICLES.getAsJsonArray("setups")) { String n = e.getAsJsonObject().get("name").getAsString(); tap(n, 1.0 / 3, () -> PhyceClient.say("tune", "setup", n)); }
		head("Engine"); dial("Power", "power", null); dial("Gearing", "top", null); text("Longer gears trade pull for top speed"); dial("Weight", "weight", null);
		for (String[] d : new String[][] {{"standard", "Standard"}, {"front", "Front"}, {"rear", "Rear"}, {"all", "All"}}) tap(d[1], 0.25, () -> PhyceClient.say("tune", "k", "drive", "v", d[0].equals("standard") ? null : d[0]), () -> car() != null && car().fitted("drive", "standard").equals(d[0]));
		flip("Nitro", () -> car() != null && car().hasNitro(), v -> PhyceClient.say("tune", "k", "nitro", "v", v)); text("Hold sprint with the throttle down");
		head("Tyres and brakes"); dial("Grip", "grip", null); dial("Downforce", "down", null); dial("Brakes", "brake", null); dial("Brake balance", "balance", v -> percent(v) + " front"); flip("Driver aids", () -> car() == null || !car().fitted("assist", "true").equals("false"), v -> PhyceClient.say("tune", "k", "assist", "v", v)); text("Anti-lock brakes, traction and stability control. Off makes it easier to slide");
		head("Suspension and steering"); dial("Spring stiffness", "stiff", null); dial("Dampers", "damp", null); dial("Ride height", "height", v -> Math.round(v * 100) + " cm"); dial("Steering lock", "steer", null);
		swatches("Paint", () -> car() == null ? 0 : car().paint(), c -> PhyceClient.say("tune", "k", "paint", "v", c));
		head("Wheels"); List<String> w = new ArrayList<>(List.of("Standard")); w.addAll(CarRenderer.WHEELS); for (String n : w) tap(n, 1.0 / 3, () -> PhyceClient.say("tune", "k", "wheels", "v", n.equals("Standard") ? null : n), () -> car() != null && car().fitted("wheels", "Standard").equals(n));
		head("Underglow"); for (String[] g : new String[][] {{"None", ""}, {"Pink", "#ff4fa3"}, {"Cyan", "#2fd3ff"}, {"Violet", "#8d5bff"}, {"Green", "#4dff88"}, {"Orange", "#ff9a2f"}}) tap(g[0], 1.0 / 3, () -> PhyceClient.say("tune", "k", "glow", "v", g[1].isEmpty() ? null : g[1]), () -> car() != null && car().fitted("glow", "").equals(g[1]));
	}

	// 7

	private void crashes() {
		rule("Cars bend and break", "crash.on"); presets("crash");
		rule("Softness", "crash.soft"); rule("Strength", "crash.resist"); rule("Springiness", "crash.elastic", DevScreen::percent); rule("Dent size", "crash.spread"); rule("Fragility", "crash.fragile"); rule("Cabin weakness", "crash.cabin"); rule("Creasing", "crash.crease"); rule("Shove", "crash.shove"); rule("Injury", "crash.hurt"); rule("Sparks", "crash.sparks");
		head("What can break"); rule("Glass cracks and shatters", "crash.glass"); rule("Doors, hood and bumpers tear off", "crash.parts"); rule("Wheels break off", "crash.wheels"); rule("Engine loses power", "crash.engine"); rule("Wrecks catch fire and explode", "crash.fire");
		head("Explosions"); rule("Size", "boom.size"); rule("Rubble", "boom.debris"); rule("Smoke", "boom.smoke"); rule("Camera shake", "boom.shake"); rule("Shock wave", "boom.wave"); tap("Set one off ahead of me", 1, () -> act("boom"));
	}

	// 8

	private void people() {
		head("In a fight"); rule("Chance they fight back", "people.fight", DevScreen::percent); text("Rolled each time you punch someone"); rule("Stand up to a gun", "people.gun", DevScreen::percent); rule("Everyone nearby attacks you", "dev.riot");
		head("Bodies"); rule("Reactions to being shot", "people.react"); rule("Stay down", "people.stay"); rule("Head size", "dev.heads"); rule("Freeze people", "dev.freezePeople");
		head("The crowd"); tap("Bring 10 people here", 0.5, () -> act("people", "n", 10)); tap("Bring 30", 0.5, () -> act("people", "n", 30)); tap("Knock everyone over", 0.5, () -> act("knock")); tap("Bring a wizard here", 0.5, () -> act("wizard")); tap("Go to a wizard", 0.5, () -> act("to wizard")); tap("Calm everyone", 0.5, () -> { Rules.set("dev.riot", false); act("calm"); });
	}

	// 9

	private void police() {
		head("Police"); flip("Police", () -> Rules.on("police.on"), v -> { Rules.set("police.on", v); if (!v) act("police off"); }); text("Off clears every officer, car and helicopter from the city");
		text("Wanted level"); for (int i = 0; i <= 5; i++) { int n = i; tap(i == 0 ? "None" : "★".repeat(i), i == 0 ? 0.5 : i == 1 ? 0.5 : 0.25, () -> act("stars", "n", n), () -> Hud.stars() == n); }
		rule("Never wanted", "dev.neverWanted"); text("Patrols stay, but ignore whatever you do"); tap("Call a helicopter", 0.5, () -> act("helicopter")); tap("Drive a patrol car", 0.5, () -> act("patrol"));
		head("Gangs"); rule("Gangs", "police.gangs"); text("Four crews, each on its own corner");
		for (int i = 0; i < Town.GANGS.size(); i++) { int n = i; String name = Town.GANGS.get(i).name(); text(name); tap("Bring here", 1.0 / 3, () -> act("gang here", "n", n)); tap("Go there", 1.0 / 3, () -> act("gang go", "n", n)); tap("Start a fight", 1.0 / 3, () -> act("gang fight", "n", n)); }
		head("Fighting"); rule("Nobody shoots", "dev.ceasefire"); text("Gangs and police aim but never fire"); tap("Calm everyone", 0.5, () -> act("calm"));
	}

	// 10

	private void gore() {
		rule("Blood and gore", "gore.on"); presets("gore");
		head("Blood"); rule("Amount", "gore.blood"); rule("Spray distance", "gore.spray"); rule("Splat size", "gore.size"); rule("Stains last", "gore.last", v -> Math.round(v) + " s"); for (String s : new String[] {"real", "paint"}) tap(s.equals("real") ? "Real" : "Paint colors", 0.5, () -> Rules.set("gore.style", s), () -> Rules.get("gore.style").getAsString().equals(s)); box("A color of its own, #rrggbb", Rules.get("gore.color").getAsString(), t -> { if (t.matches("#[0-9a-fA-F]{6}")) Rules.set("gore.color", t); });
		head("Bodies"); rule("Arms, legs and heads come off", "gore.limbs"); rule("How easily limbs come off", "gore.ease", DevScreen::percent); rule("Wounds and stained clothes", "gore.wounds"); rule("Chunks from explosions", "gore.chunks"); rule("How much bodies bleed", "gore.bleed");
		head("Liquid"); rule("Flowing liquid", "gore.liquid"); text("Pools spread, run down walls and dry. Off uses flat stains"); rule("Runniness", "gore.flow"); rule("Time to dry", "gore.dry", v -> Math.round(v) + " s"); rule("Footprints and tyre tracks", "gore.prints"); rule("Pools under bodies", "gore.pools"); rule("Splatter on walls and cars", "gore.walls"); rule("Blood on the camera when you’re hurt", "gore.lens");
		tap("Clean up the city", 1, () -> { Stains.clear(); act("clean"); });
	}

	// 11

	private void substances() {
		tap("Clear my head", 1, () -> { act("sober"); Trip.MIX.clear(); });
		for (JsonElement e : Data.read("substances").getAsJsonArray()) { JsonObject s = e.getAsJsonObject(); String id = s.get("id").getAsString(), k = "substance." + id; head(s.get("name").getAsString()); rule("Strength", k + ".strength", DevScreen::percent); rule("Length", k + ".length"); tap("Feel it now", 0.5, () -> { Trip.MIX.normal(false); act("feel", "id", id); }); }
	}

	// 12

	private void effect(String id) {
		Mixer.Effect e = Mixer.EFFECTS.get(Mixer.IDS.indexOf(id)); flip(e.name(), () -> Trip.MIX.on().contains(id), v -> { Trip.MIX.normal(false); Trip.MIX.set(id, Trip.MIX.get(id), v); }); double[] r = Mixer.RANGES.get("strength");
		slide("Strength of " + e.name().toLowerCase(Locale.ROOT), r[0], r[1], () -> Trip.MIX.get(id).strength(), v -> Trip.MIX.set(id, Trip.MIX.get(id).with("strength", v), Trip.MIX.on().contains(id)));
	}
	private void visuals() {
		head("Filters"); for (String id : List.of("pixel", "vhs", "nightvis", "thermal", "comic", "noir")) effect(id); text("These stack with everything in the hallucination editor, where each one has full controls.");
		head("World looks"); rule("Wireframe", "dev.wire"); for (String id : List.of("scale", "fold", "floating")) effect(id);
		head("Time and weather"); slide("Time of day", 0, 23.99, v -> String.format("%02d:%02d", (int) v, (int) (v % 1 * 60)), PhyceClient::hour, v -> act("hour", "h", v));
		JsonArray w = PLACES.getAsJsonArray("weather"); for (int i = 0; i < w.size(); i++) { int n = i; tap(w.get(i).getAsString(), 1.0 / 3, () -> Rules.set("world.weather", n), () -> (int) Rules.num("world.weather") == n); }
		slide("Field of view", 40, 120, v -> Math.round(v) + "°", () -> Rules.num("world.fov") > 0 ? Rules.num("world.fov") : minecraft.options.fov().get(), v -> Rules.set("world.fov", v));
	}
}
