package dev.phyce.client;

import dev.phyce.core.*;
import java.util.*;
import net.minecraft.client.input.KeyEvent;

/** The hallucination editor: every effect in its group, presets, and the knobs of the one that is open. */
final class EditorScreen extends Dock {
	private static String open = "fractal", search = "";
	private static final List<String> PAGES = new ArrayList<>(List.of("Presets"));
	static { PAGES.addAll(Mixer.GROUPS); PAGES.add("Search"); }

	EditorScreen() { super("Hallucination"); }
	@Override List<String> pages() { return PAGES; }
	@Override boolean closes(KeyEvent e) { return PhyceClient.EDITOR.matches(e); }

	@Override void fill(int page) {
		Mixer m = Trip.MIX;
		if (page == 0) {
			slide("Overall strength", 0, 1.5, () -> m.dose, v -> m.dose = v); flip("Normal vision", m::normal, m::normal); flip("Flash limiter", () -> Trip.limiter, v -> { Trip.limiter = v; Settings.save(); });
			head("Presets"); for (int i = 0; i < Mixer.presets(); i++) { int p = i; tap(Mixer.presetName(i), 0.5, () -> { m.normal(false); m.preset(p); redo(); }, () -> m.name().equals(Mixer.presetName(p))); }
			tap("Random mix", 0.5, () -> { m.normal(false); m.randomize(new Random()); redo(); }); tap("Clear", 0.5, () -> { m.clear(); redo(); });
			head("Your own"); for (String name : Settings.presets().keySet()) { tap(name, 0.75, () -> { m.normal(false); m.read(Settings.presets().get(name)); redo(); }, () -> m.name().equals(name)); tap("Forget", 0.25, () -> { Settings.presets().remove(name); Settings.save(); redo(); }); }
			String[] name = {m.name()}; box("A name for this mix", m.name(), s -> name[0] = s); tap("Save as my preset", 1, () -> { if (name[0].isBlank()) return; m.rename(name[0].strip()); Settings.presets().put(name[0].strip(), m.text()); Settings.save(); redo(); });
			tap("Copy as text", 0.5, () -> minecraft.keyboardHandler.setClipboard(m.text())); tap("Paste text", 0.5, () -> { if (m.read(minecraft.keyboardHandler.getClipboard())) redo(); else Hud.toast("That isn't a mix"); });
			head("On now"); for (String id : List.copyOf(m.on())) effect(id);
			if (m.on().isEmpty()) text("Nothing of your own. Pick a preset, or switch effects on in the groups.");
			return;
		}
		boolean searching = page == PAGES.size() - 1; if (searching) { var b = box("Part of a name", search, s -> { if (!s.equals(search)) { search = s; redo(); } }); setFocused(b); b.setCursorPosition(search.length()); }
		for (Mixer.Effect e : Mixer.EFFECTS) if (searching ? (e.name() + " " + e.text()).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)) : e.group().equals(PAGES.get(page))) effect(e.id());
	}

	private void effect(String id) {
		Mixer m = Trip.MIX; Mixer.Effect e = Mixer.EFFECTS.get(Mixer.IDS.indexOf(id)); boolean on = m.on().contains(id);
		tap((on ? "● " : "○ ") + e.name(), 0.8, () -> { m.normal(false); m.set(id, m.get(id), !on); open = id; redo(); }, () -> m.on().contains(id)); tap(open.equals(id) ? "Close" : "Knobs", 0.2, () -> { open = open.equals(id) ? "" : id; redo(); });
		if (!open.equals(id)) return;
		text(e.text());
		for (String k : List.of("strength", "speed", "scale", "frequency", "direction", "wander", "seed")) { double[] r = Mixer.RANGES.get(k); slide(Character.toUpperCase(k.charAt(0)) + k.substring(1), r[0], r[1], () -> m.get(id).get(k), v -> m.set(id, m.get(id).with(k, v), m.on().contains(id))); }
		slide("Style", 0, 5, v -> Mixer.STYLES.get((int) Math.round(v)), () -> m.get(id).style(), v -> m.set(id, m.get(id).with("style", v), m.on().contains(id)));
		slide("Blend", 0, 7, v -> Mixer.BLENDS.get((int) Math.round(v)), () -> m.get(id).blend(), v -> m.set(id, m.get(id).with("blend", v), m.on().contains(id)));
		slide("Palette", 0, Mixer.PALETTES.size() - 1, v -> Mixer.PALETTES.get((int) Math.round(v)), () -> Mixer.PALETTES.indexOf(m.get(id).palette()), v -> { var s = m.get(id); m.set(id, s.colors(s.a(), s.b(), Mixer.PALETTES.get((int) Math.round(v))), m.on().contains(id)); });
		if (m.get(id).palette().equals("own")) { var s = m.get(id); box("First color, #rrggbb", s.a(), t -> m.set(id, m.get(id).colors(t, m.get(id).b(), "own"), m.on().contains(id))); box("Second color, #rrggbb", s.b(), t -> m.set(id, m.get(id).colors(m.get(id).a(), t, "own"), m.on().contains(id))); }
		tap("Random", 0.5, () -> { m.set(id, Mixer.random(id, new Random()), true); redo(); }); tap("As it was", 0.5, () -> { m.set(id, Mixer.Setting.plain(id), m.on().contains(id)); redo(); });
	}
}
