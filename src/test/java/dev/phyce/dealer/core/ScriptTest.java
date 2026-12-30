package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.junit.Test;

/** Every word of Appendix A must be in story.json, in order, to the character. */
public class ScriptTest {
	private static String appendix() throws Exception {
		String doc = Files.readString(Path.of("docs/DEALER.md"));
		int a = doc.indexOf("```js", doc.indexOf("## Appendix A."));
		return doc.substring(a + 5, doc.indexOf("\n```", a + 5));
	}

	/** Reads string literals out of JavaScript without understanding the rest. ${…} becomes {}; strings inside it follow. */
	private static int literals(String js, int i, boolean nested, List<String> out) {
		int depth = 0;
		for (; i < js.length(); i++) {
			char c = js.charAt(i);
			if (js.startsWith("/*", i)) i = js.indexOf("*/", i) + 1;
			else if (c == '{') depth++;
			else if (c == '}') { if (nested && depth == 0) return i; depth--; }
			else if (c == '\'' || c == '`') {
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

	private static List<String> original() throws Exception {
		List<String> all = new ArrayList<>(); literals(appendix(), 0, false, all); all.removeIf(s -> !seen(s)); return all;
	}

	private static JsonObject story() throws Exception {
		return JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/phyce_dealer/story.json"))).getAsJsonObject();
	}

	private static void add(JsonArray from, List<String> to) { from.forEach(e -> to.add(e.getAsString())); }

	@Test public void theScriptIsAllThereInOrder() throws Exception {
		List<String> mine = new ArrayList<>(); JsonObject story = story(); add(story.getAsJsonArray("shared"), mine);
		for (JsonElement a : story.getAsJsonArray("acts")) {
			JsonObject act = a.getAsJsonObject(); mine.add(act.get("title").getAsString()); mine.add(act.get("about").getAsString());
			for (JsonElement s : act.getAsJsonArray("steps")) add(s.getAsJsonArray(), mine);
		}
		List<String> want = original();
		for (int i = 0; i < Math.min(want.size(), mine.size()); i++) assertEquals("line " + i, want.get(i), mine.get(i));
		assertEquals(want.size(), mine.size());
	}

	@Test public void twentyActsFiftyOneSteps() throws Exception {
		JsonArray acts = story().getAsJsonArray("acts"); int steps = 0;
		for (JsonElement a : acts) steps += a.getAsJsonObject().getAsJsonArray("steps").size();
		assertEquals(20, acts.size()); assertEquals(51, steps);
	}

	/** Guards the reader above: the document says how many curly-quoted passages there are. */
	@Test public void theReaderFindsEverySpokenPassage() throws Exception {
		long inSource = appendix().chars().filter(c -> c == '“').count(), read = String.join("", original()).chars().filter(c -> c == '“').count();
		assertEquals(inSource, read);
	}
}
