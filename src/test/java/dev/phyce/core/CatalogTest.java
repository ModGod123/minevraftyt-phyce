package dev.phyce.core;

import static org.junit.Assert.*;

import dev.phyce.core.Catalog.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import org.junit.Test;

/** Section 26: the one list of everything you can hold. */
public class CatalogTest {
	private static final Path ASSETS = Path.of("src/main/resources/assets/phyce");
	private static List<Entry> of(Tab t) { return Catalog.ALL.stream().filter(e -> e.tab() == t).toList(); }

	@Test public void everyTabHasWhatThePlanSays() {
		assertEquals(22 + 14 + 3 + 2, of(Tab.GUNS).size());
		assertEquals(2 + 2 + 18, of(Tab.YARTS).size());
		assertEquals(11, of(Tab.FOOD).size());
		assertEquals(42, of(Tab.VEHICLES).size());
		assertEquals("a plain joint and one for each flower", 19, of(Tab.SMOKES).stream().filter(e -> e.item().equals("joint")).count());
		assertEquals("every plant in three sizes, and 19 bottles", 31 * 3 + 19, of(Tab.WOODS).size()); assertEquals("nine tabs", 9, Tab.values().length);
		Set<String> people = of(Tab.PEOPLE).stream().map(Entry::name).collect(Collectors.toSet()); for (var b : Goods.PEOPLE) assertTrue(b.name(), people.contains(b.name())); for (var d : Goods.DRIFTERS) assertTrue(d.name(), people.contains(d.name())); for (String s : new String[] {"Wizard", "Officer", "Armored officer", "Mr. Sunday", "Glowing stag", "Sky whale", "Giant"}) assertTrue(s, people.contains(s));
	}

	@Test public void everyItemOfTheDataIsInSomeTab() {
		Set<String> items = Catalog.ALL.stream().map(Entry::item).collect(Collectors.toSet());
		for (String file : List.of("items", "guns")) for (var e : Data.read(file).getAsJsonArray()) assertTrue(e.toString(), items.contains(e.getAsJsonObject().get("id").getAsString()));
	}

	@Test public void everythingHasANameATextAPictureAndAModel() {
		for (Entry e : Catalog.ALL) {
			assertFalse(e + " has no name", e.name().isBlank()); assertFalse(e + " has no text", e.text().isBlank());
			assertTrue(e + " has no picture", Files.exists(ASSETS.resolve("textures/item/" + e.icon() + ".png")));
			assertTrue(e + " has no model", e.mesh().isEmpty() && Set.of("person", "sign", "block").contains(e.kind()) || Files.exists(ASSETS.resolve("meshes/" + e.mesh() + ".glb")));
		}
	}

	@Test public void nothingIsThereTwice() {
		Set<String> seen = new HashSet<>(); for (Entry e : Catalog.ALL) assertTrue("twice: " + e, seen.add(e.item() + "/" + e.variant()));
	}

	@Test public void everyModelInTheKitIsUsed() throws Exception {
		Set<String> used = Catalog.ALL.stream().map(Entry::mesh).collect(Collectors.toSet());
		try (var files = Files.walk(ASSETS.resolve("meshes"))) {
			for (Path p : files.filter(f -> f.toString().endsWith(".glb")).toList()) {
				String n = ASSETS.resolve("meshes").relativize(p).toString().replace('\\', '/').replace(".glb", "").replaceAll("_(low|mid|far)$", "");
				if (!n.matches("(wheel|steering|hand)/.*|item/(lomein|orange|friedrice)_\\d|item/yart(pen)?_empty")) assertTrue(n + " is in no tab", used.contains(n));
			}
		}
	}

	@Test public void nothingIsCalledAHack() { for (Entry e : Catalog.ALL) assertFalse((e.item() + e.name() + e.text()).toLowerCase().contains("hack")); }

	@Test public void numbersInTheDetailsCanBeRead() {
		Map<String, String> d = Catalog.details("puffs 9, gain 1.6, acts as cigarette, forever");
		assertEquals("9", d.get("puffs")); assertEquals("cigarette", d.get("acts")); assertTrue(d.containsKey("forever"));
	}
}
