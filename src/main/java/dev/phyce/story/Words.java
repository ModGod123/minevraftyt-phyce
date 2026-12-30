package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.Data;

/** story.json or dealer.json: every word of a script. */
public final class Words {
	public static final Words STORY = new Words("story"), DEALER = new Words("dealer");

	private final JsonArray acts;

	private Words(String file) { acts = Data.read(file).getAsJsonObject().getAsJsonArray("acts"); }

	private JsonObject act(int act) { return acts.get(act).getAsJsonObject(); }

	public int acts() { return acts.size(); }
	public String title(int act) { return act(act).get("title").getAsString(); }
	public String about(int act) { return act(act).get("about").getAsString(); }
	/** A number the chapter starts with, such as its hour, or -1. */
	public double start(int act, String key) { return act(act).has(key) ? act(act).get(key).getAsDouble() : -1; }

	/** The n-th string of a step, in the order the script has them. Values fill the {}. */
	public String line(int act, int step, int n, Object... values) {
		String s = act(act).getAsJsonArray("steps").get(step).getAsJsonArray().get(n).getAsString();
		for (Object v : values) { int i = s.indexOf("{}"); s = s.substring(0, i) + v + s.substring(i + 2); }
		return s;
	}
}
