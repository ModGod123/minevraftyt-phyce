package dev.phyce.dealer.story;

import static dev.phyce.dealer.story.Game.json;

import dev.phyce.dealer.core.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.sounds.*;
import net.minecraft.world.phys.Vec3;

/** What the script calls s: the words an act is written in. Its methods run on the story's thread, a step at a time. */
final class Stage {
	private final Game g;
	private final Script script;
	private final int act, step;
	private int answered = -1;
	private boolean talking;

	boolean quiet;
	/** Why the door won't open, or null. */
	String locked;
	Supplier<String> goal;
	Vec3 mark;

	Stage(Game g) {
		this.g = g; act = g.deal().act; step = g.deal().step;
		script = new Script(me -> {
			if (step == 0) { tell("title", "title", Words.title(act), "about", Words.about(act)); wait(3.5); }
			Acts.run(act, step, this);
			me.host(() -> { g.next(); return null; });
		});
	}

	boolean step(double dt) { return script.step(dt); }
	void stop() { script.stop(); tell("close"); }
	boolean talking() { return talking; }
	void answer(int n) { if (talking) answered = n; }

	private void tell(String about, Object... pairs) { g.tell(about, json(pairs)); }

	Deal st() { return g.deal(); }
	String t(int n, Object... values) { return Words.line(act, step, n, values); }

	// Waiting

	void until(BooleanSupplier test) { while (!test.getAsBoolean()) script.pause(); }
	void wait(double s) { while (s > 0) s -= script.pause(); }

	// Talking

	/** at is who or what the camera turns to, or null. */
	int say(Vec3 at, String who, String text, String... choices) {
		answered = -1; talking = true;
		tell("say", "who", who, "text", text, "choices", choices, "at", at == null ? null : new double[] {at.x, at.y, at.z});
		until(() -> answered >= 0 && answered < Math.max(1, choices.length));
		return answered;
	}
	void lines(Vec3 at, String who, String... text) { for (String s : text) say(at, who, s); }
	void close() { talking = false; tell("close"); }
	void whisper(String text, double s) { tell("caption", "text", text, "s", s); wait(s); }

	// Doing

	void goal(String text, Vec3 at) { goal(() -> text, at); }
	void goal(Supplier<String> text, Vec3 at) { goal = text; mark = at; }
	void goal() { goal = null; mark = null; }

	void use(Vec3 at, String text, double r) {
		boolean[] hit = {false}; Game.Prompt p = new Game.Prompt(at, r, text, 0, false, () -> hit[0] = true);
		g.uses.add(p); until(() -> hit[0]); g.uses.remove(p);
	}

	void sound(SoundEvent s, Vec3 at) { script.host(() -> { g.sound(s, at); return null; }); }
}
