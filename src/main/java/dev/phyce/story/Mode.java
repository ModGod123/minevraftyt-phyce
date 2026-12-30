package dev.phyce.story;

import com.google.gson.JsonElement;
import dev.phyce.core.*;
import java.util.function.Function;

/** The ways to play. Each has its own world, and money, items and progress never cross over. */
public enum Mode {
	STORY("PHYCE Story", Words.STORY, Tale::read, StoryActs.BUILT), DEALER("PHYCE Dealer", Words.DEALER, Deal::read, DealerActs.BUILT),
	SANDBOX("PHYCE Sandbox", null, Tale::read, 0), WALK("PHYCE Walk", null, Tale::read, 0);

	/** The world's name, and its folder's. */
	public final String world;
	/** Null in the two that tell no story. */
	public final Words words;
	public final Function<JsonElement, ? extends Progress> read;
	/** How many acts can be played so far. */
	public final int built;

	Mode(String world, Words words, Function<JsonElement, ? extends Progress> read, int built) { this.world = world; this.words = words; this.read = read; this.built = built; }

	/** Finished acts and the next one, as far as they are built. */
	public boolean playable(int act, Progress p) { return act >= 0 && act < built && (act == 0 || p.done.contains(act - 1)); }

	static Mode of(String world) { for (Mode m : values()) if (m.world.equals(world)) return m; return null; }
}
