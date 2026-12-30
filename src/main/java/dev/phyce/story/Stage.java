package dev.phyce.story;

import static dev.phyce.story.Game.json;

import dev.phyce.core.Script;
import java.util.*;
import java.util.function.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;

/** What the scripts call s: the words an act is written in. Its methods run on the story's thread, a step at a time. */
abstract class Stage {
	record Check(String text, BooleanSupplier done) {}

	private final Game game;
	final Script script;
	private final int act, step;
	private int answered = -1;
	private boolean talking;

	boolean quiet;
	/** Why the door won't open, or null. */
	String locked;
	Supplier<String> goal;
	Supplier<Vec3> mark;
	/** Small things to tick off under the goal. */
	List<Check> checks = List.of();

	Stage(Game g) {
		game = g; act = g.progress().act; step = g.progress().step;
		script = new Script(me -> {
			if (step == 0) { tell("title", "title", g.mode.words.title(act), "about", g.mode.words.about(act)); rest(3.5); }
			run(act, step);
			me.host(() -> { ended(); g.next(); return null; });
		});
	}

	abstract void run(int act, int step);
	/** Clears away whatever the step put into the world. Runs on the server's thread, also when it is cut short. */
	void ended() {}

	boolean step(double dt) { return script.step(dt); }
	void stop() { script.stop(); ended(); tell("close"); }
	boolean talking() { return talking; }
	void answer(int n) { if (talking) answered = n; }

	void tell(String about, Object... pairs) { game.tell(about, json(pairs)); }

	String t(int n, Object... values) { return game.mode.words.line(act, step, n, values); }

	/** Does something on the server's thread, now. */
	void host(Runnable what) { script.host(() -> { what.run(); return null; }); }

	// Waiting

	void until(BooleanSupplier test) { while (!test.getAsBoolean()) script.pause(); }
	void rest(double s) { while (s > 0) s -= script.pause(); }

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
	void whisper(String text, double s) { tell("caption", "text", text, "s", s); rest(s); }

	/** Does something behind a quick fade. */
	void black(Runnable what) { tell("black"); rest(0.4); host(what); rest(0.4); }

	// Doing

	void goal(String text, Vec3 at) { goal(() -> text, at); }
	void goal(Supplier<String> text, Vec3 at) { goal(text, () -> at); }
	void goal(Supplier<String> text, Supplier<Vec3> at) { goal = text; mark = at; }
	void goal() { goal = null; mark = null; checks = List.of(); }

	void use(Vec3 at, String text, double r) {
		boolean[] hit = {false}; Game.Prompt p = new Game.Prompt(at, r, text, 0, false, () -> hit[0] = true);
		game.uses.add(p); until(() -> hit[0]); game.uses.remove(p);
	}

	void sound(SoundEvent s, Vec3 at) { host(() -> game.sound(s, at)); }
}
