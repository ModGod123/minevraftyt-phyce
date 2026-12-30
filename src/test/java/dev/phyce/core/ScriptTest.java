package dev.phyce.core;

import static org.junit.Assert.*;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.junit.Test;

/** Every word of Appendices A and B must be in story.json and dealer.json, in order, to the character. */
public class ScriptTest {
	private static String file(String heading) throws Exception {
		String doc = Files.readString(Path.of("docs/PHYCE.md"));
		int a = doc.indexOf("```js", doc.indexOf("\n" + heading));
		return doc.substring(a + 5, doc.indexOf("\n```", a + 5));
	}

	/** Reads string literals out of JavaScript without understanding the rest. ${…} becomes {}; strings inside it follow. */
	private static int literals(String js, int i, boolean nested, List<String> out) {
		int depth = 0;
		for (; i < js.length(); i++) {
			char c = js.charAt(i);
			if (js.startsWith("/*", i)) i = js.indexOf("*/", i) + 1;
			else if (js.startsWith("//", i)) i = js.indexOf("\n", i);
			else if (c == '{') depth++;
			else if (c == '}') { if (nested && depth == 0) return i; depth--; }
			else if (c == '\'' || c == '`' || c == '"') {
				StringBuilder s = new StringBuilder(); List<String> inner = new ArrayList<>();
				for (i++; js.charAt(i) != c; i++) {
					if (js.charAt(i) == '\\') s.append(js.charAt(++i));
					else if (c == '`' && js.startsWith("${", i)) { i = literals(js, i + 2, true, inner); s.append("{}"); }
					else s.append(js.charAt(i));
				}
				out.add(s.toString()); out.addAll(inner);
			}
		}
		return i;
	}

	/** Words a player can see, as opposed to ids, colors and paths. */
	private static boolean seen(String s) { return s.matches("(?s).*[ “’].*") || s.matches("[A-Z].*"); }

	private static List<String> original(String heading) throws Exception {
		List<String> all = new ArrayList<>(); literals(file(heading), 0, false, all); all.removeIf(s -> !seen(s)); return all;
	}

	private static JsonObject data(String name) throws Exception { return JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/phyce/" + name + ".json"))).getAsJsonObject(); }

	private static void add(JsonArray from, List<String> to) { from.forEach(e -> to.add(e.getAsString())); }

	/** Chapters first to last (from 0) of the file under this heading, against the file. */
	private static void same(String heading, String name, String shared, int... chapters) throws Exception {
		JsonObject data = data(name); List<String> mine = new ArrayList<>(); add(data.getAsJsonObject("shared").getAsJsonArray(shared), mine);
		for (int c : chapters) {
			JsonObject act = data.getAsJsonArray("acts").get(c).getAsJsonObject(); mine.add(act.get("title").getAsString()); mine.add(act.get("about").getAsString());
			for (JsonElement s : act.getAsJsonArray("steps")) add(s.getAsJsonArray(), mine);
		}
		List<String> want = original(heading);
		assertTrue(want.size() > 100);
		for (int i = 0; i < Math.min(want.size(), mine.size()); i++) assertEquals(heading + " line " + i, want.get(i), mine.get(i));
		assertEquals(want.size(), mine.size());
	}

	@Test public void chapters1to6And18And29() throws Exception { same("### A1.", "story", "CHAPTERS", 0, 1, 2, 3, 4, 5, 17, 28); }
	@Test public void chapters7to12() throws Exception { same("### A2.", "story", "ERRANDS", 6, 7, 8, 9, 10, 11); }
	@Test public void chapters13to17() throws Exception { same("### A3.", "story", "NIGHTS", 12, 13, 14, 15, 16); }
	@Test public void chapters19to28() throws Exception { same("### A4.", "story", "TICKETS", 18, 19, 20, 21, 22, 23, 24, 25, 26, 27); }
	@Test public void dealer() throws Exception { same("### B1.", "dealer", "ACTS", java.util.stream.IntStream.range(0, 20).toArray()); }

	@Test public void counts() throws Exception {
		assertEquals(29, data("story").getAsJsonArray("acts").size());
		JsonArray acts = data("dealer").getAsJsonArray("acts"); int steps = 0;
		for (JsonElement a : acts) steps += a.getAsJsonObject().getAsJsonArray("steps").size();
		assertEquals(20, acts.size()); assertEquals(51, steps);
	}

	/** Guards the reader above: no spoken passage may slip past it. */
	@Test public void theReaderFindsEverySpokenPassage() throws Exception {
		for (String h : List.of("### A1.", "### A2.", "### A3.", "### A4.", "### B1."))
			assertEquals(h, file(h).chars().filter(c -> c == '“').count(), String.join("", original(h)).chars().filter(c -> c == '“').count());
	}
}
