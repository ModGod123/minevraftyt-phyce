package dev.phyce.client;

import dev.phyce.core.*;
import dev.phyce.entity.Car;
import dev.phyce.play.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.ItemStack;

/** The garage: 36 vehicles, any color. The one you look at stands in the street before you, or you sit in it. */
final class GarageScreen extends Dock {
	private static final Map<String, List<String>> GROUPS = new LinkedHashMap<>();
	static {
		GROUPS.put("Everyday", List.of("sedan", "hatch", "suv", "van", "wagon", "kei", "volt", "taxi", "camper")); GROUPS.put("Fast", List.of("coupe", "muscle", "roadster", "wedge", "gt", "drag", "rally")); GROUPS.put("Classics", List.of("vintage", "lowrider", "hearse", "limo"));
		GROUPS.put("Off-road", List.of("pickup", "monster", "buggy", "boulder", "trophy")); GROUPS.put("Work", List.of("police", "swat", "truck", "bus", "ambulance", "icecream", "vault", "fire", "tow")); GROUPS.put("Bikes", List.of("chopper", "bike"));
	}
	private static String kind = "coupe"; private static int paint = 0xb01818; private static boolean inside; private boolean taken;

	GarageScreen() { super("Garage"); }
	static List<String> cars() { return GROUPS.values().stream().flatMap(List::stream).toList(); }
	@Override List<String> pages() { List<String> p = new ArrayList<>(List.of("All")); p.addAll(GROUPS.keySet()); return p; }
	@Override boolean closes(KeyEvent e) { return PhyceClient.GARAGE.matches(e); }
	@Override public void added() { super.added(); show(); }
	@Override public void removed() { super.removed(); if (!taken) PhyceClient.say("do", "a", "take", "n", 0); }

	private void show() { PhyceClient.say("do", "a", "garage", "id", kind, "paint", fixed() ? CarItem.anyPaint(kind, net.minecraft.util.RandomSource.create(1)) : paint, "in", inside); }
	private static boolean fixed() { return Car.SPECS.get(kind).get("notes").toString().contains("fixed"); }

	@Override void fill(int page) {
		var s = Car.SPECS.get(kind); head(s.get("name").getAsString()); text(s.get("text").getAsString() + ". " + s.get("torque").getAsInt() + " Nm, " + s.get("mass").getAsInt() + " kg, geared for " + s.get("top").getAsInt() + " km/h.");
		tap("Drive it", 1.0 / 3, () -> { taken = true; PhyceClient.say("do", "a", "take", "n", 1); onClose(); }); tap("Outside", 1.0 / 3, () -> { inside = false; show(); }, () -> !inside); tap("Inside", 1.0 / 3, () -> { inside = true; show(); }, () -> inside);
		if (fixed()) text("This one always has the same paint."); else { for (int c : DevScreen.PAINTS) picture(1.0 / 6, 16, (g, b) -> { g.fill(b[0] + 3, b[1] + 3, b[0] + b[2] - 3, b[1] + 13, 0xff000000 | c); if (paint == c) g.outline(b[0] + 1, b[1] + 1, b[2] - 2, 14, 0xffffffff); }, String.format("#%06x", c), () -> { paint = c; show(); }); pictures(16); box("Any color, #rrggbb", String.format("#%06x", paint), t -> { if (t.matches("#[0-9a-fA-F]{6}")) { paint = Integer.parseInt(t.substring(1), 16); show(); } }); }
		for (var g : GROUPS.entrySet()) if (page == 0 || pages().get(page).equals(g.getKey())) { head(g.getKey()); for (String id : g.getValue()) { ItemStack one = Kit.stack(Catalog.of("vehicle_" + id)); String name = Car.SPECS.get(id).get("name").getAsString(); picture(1.0 / 3, 38, (d, b) -> { DevScreen.icon(d, one, b, 26); fit(d, name, b[0] + 4, b[1] + 28, b[2] - 7, id.equals(kind) ? Hud.YELLOW : Hud.TEXT, true); }, name, () -> { kind = id; show(); redo(); }); } pictures(38); }
	}
}
