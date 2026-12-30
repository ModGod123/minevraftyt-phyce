package dev.phyce.dealer.story;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** story.json: every word of the script. */
public final class Words {
	private Words() {}

	private static final JsonObject ALL = load();

	private static JsonObject load() {
		try (Reader r = new InputStreamReader(Words.class.getResourceAsStream("/data/phyce_dealer/story.json"), StandardCharsets.UTF_8)) { return JsonParser.parseReader(r).getAsJsonObject(); }
		catch (IOException e) { throw new UncheckedIOException(e); }
	}

	private static JsonObject act(int act) { return ALL.getAsJsonArray("acts").get(act).getAsJsonObject(); }

	public static int acts() { return ALL.getAsJsonArray("acts").size(); }
	public static String title(int act) { return act(act).get("title").getAsString(); }
	public static String about(int act) { return act(act).get("about").getAsString(); }
	/** The hour an act starts at, or -1 to leave the clock alone. */
	public static double hour(int act) { return act(act).has("hour") ? act(act).get("hour").getAsDouble() : -1; }

	/** The n-th string of a step, in the order the script has them. Values fill the {}. */
	public static String line(int act, int step, int n, Object... values) {
		String s = act(act).getAsJsonArray("steps").get(step).getAsJsonArray().get(n).getAsString();
		for (Object v : values) { int i = s.indexOf("{}"); s = s.substring(0, i) + v + s.substring(i + 2); }
		return s;
	}
}
