package dev.phyce.client;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.Car;
import dev.phyce.story.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

/** The dev menu before a game: chapters, money, walks and sandbox starts. */
final class TitleDevScreen extends Dock {
	private static final List<String> PAGES = List.of("Story", "Dealer", "Money", "Walks", "Sandbox");
	/** What the next sandbox begins with. */
	static final List<Object[]> START = new ArrayList<>();
	private final Screen back;
	TitleDevScreen(Screen back) { super("Dev menu"); this.back = back; }
	@Override List<String> pages() { return PAGES; }
	@Override boolean closes(KeyEvent e) { return false; }
	@Override public void onClose() { minecraft.gui.setScreen(back); }

	private Path file(Mode m) { return Game.file(minecraft.getLevelSource().getLevelPath(m.world)); }
	private boolean there(Mode m) { return Files.isDirectory(file(m).getParent()); }
	private void change(Mode m, java.util.function.Consumer<Progress> how) { Save s = Save.read(file(m), m); how.accept(s.progress); s.write(file(m)); redo(); }

	@Override void fill(int page) {
		switch (page) {
			case 0 -> chapters(Mode.STORY); case 1 -> chapters(Mode.DEALER);
			case 2 -> {
				flip("Skip the keypad in the stories", () -> Settings.more.has("free") && Settings.more.get("free").getAsBoolean(), v -> { Settings.more.addProperty("free", v); Settings.save(); });
				for (Mode m : new Mode[] {Mode.STORY, Mode.DEALER, Mode.SANDBOX}) { head(m.world); if (!there(m)) { text("Start it once first."); continue; } text("$" + Save.read(file(m), m).progress.money); tap("+$100", 1.0 / 3, () -> change(m, p -> p.money += 100)); tap("+$1,000", 1.0 / 3, () -> change(m, p -> p.money += 1000)); tap("Empty it", 1.0 / 3, () -> change(m, p -> p.money = 0)); }
			}
			case 3 -> { slide("How strong it gets", 0.2, 2, () -> Walk.strong, v -> Walk.strong = v); for (int i = 0; i < Woods.ALL.size(); i++) { int wood = i; tap(Woods.ALL.get(i).name(), 0.5, () -> { Walk.first = wood; PhyceClient.wanted = -1; ActsScreen.world(minecraft, Mode.WALK, this); }); } }
			default -> {
				text("Each of these opens your Sandbox as it is, and then does this to it.");
				tap("Every weapon and $5,000", 1, () -> sandbox(new Object[] {"all"}, new Object[] {"money", "n", 5000})); tap("No way to be hurt", 1, () -> { sandbox(); Rules.set("dev.god", true); }); tap("Everyone against you", 1, () -> { sandbox(); Rules.set("dev.riot", true); }); tap("Moon gravity", 1, () -> { sandbox(); if (!Rules.mixed("Low gravity")) Rules.mix("Low gravity"); });
				head("In a hyper car"); for (var e : Car.SPECS.entrySet()) if (e.getValue().get("notes").toString().contains("hyper")) tap(e.getValue().get("name").getAsString(), 0.5, () -> sandbox(new Object[] {"spawn", "id", e.getKey(), "paint", 0xb01818, "where", "drive", "n", 1}));
			}
		}
	}
	private void sandbox(Object[]... first) { START.clear(); START.addAll(List.of(first)); PhyceClient.wanted = -1; ActsScreen.world(minecraft, Mode.SANDBOX, this); }

	private void chapters(Mode m) {
		if (!there(m)) { text("Start it once first."); return; }
		Set<Integer> done = Save.read(file(m), m).progress.done; int n = m.words.acts();
		tap("Open all of them", 0.5, () -> change(m, p -> { for (int i = 0; i < n; i++) p.done.add(i); })); tap("Lock them again", 0.5, () -> change(m, p -> p.done.clear()));
		for (int i = 1; i < n; i++) { int act = i; flip((i + 1) + ". " + m.words.title(i), () -> done.contains(act - 1), v -> change(m, p -> { if (v) p.done.add(act - 1); else p.done.remove(act - 1); })); }
		text(m.built + (m.built == 1 ? " chapter" : " chapters") + " can be played so far; the others open when they are finished.");
	}
}
