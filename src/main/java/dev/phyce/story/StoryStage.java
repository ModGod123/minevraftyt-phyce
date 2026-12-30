package dev.phyce.story;

import dev.phyce.core.Tale;
import dev.phyce.entity.Person;
import dev.phyce.world.Home;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.world.phys.Vec3;

final class StoryStage extends Stage {
	static final String M = "Mirrow", H = "The Host";
	final StoryGame g;
	/** Everybody this step has brought into the room. */
	private final List<Person> company = new ArrayList<>();

	StoryStage(StoryGame g) { super(g); this.g = g; }

	Tale st() { return g.tale(); }
	@Override void run(int act, int step) { StoryActs.run(act, step, this); }
	@Override void ended() { company.forEach(Person::leave); company.clear(); Home.shut(g.level); }

	boolean home() { return Home.inside(g.player.position()); }

	/** Walk to Mirrow and press F. */
	void meet(String goal) { goal(goal, g.mirrow.position().add(0, 2.6, 0)); use(g.mirrow.position().add(0, 1.4, 0), "Talk to the wizard", 3); goal(); }
	int mirrow(String text, String... choices) { return say(g.mirrow.getEyePosition(), M, text, choices); }

	void gift(String item, int n) { host(() -> { st().items.merge(item, n, Integer::sum); g.pockets(); }); }
	/** Makes sure the player has at least this many. */
	void need(String item, int n) { int short_ = n - st().items.getOrDefault(item, 0); if (short_ > 0) gift(item, short_); }

	/** Waits until the player sits on the couch. */
	void couch(String goal, Check... also) { goal(goal, Home.COUCH.add(0, 1, 0)); checks = List.of(also); use(Home.COUCH, "Sit down", 2.6); host(g::sit); goal(); }

	void walls(int n) { host(() -> Home.eyes(g.level, n, new Random())); }

	/** Somebody only you can see, measured from the middle of the room. */
	Person ghost(String kind, double x, double z, float tall, float solid, int dye, String act) {
		return script.host(() -> {
			Person p = g.person(kind, Home.at(x, 0, z), tall, solid, dye); p.act(act); p.face(g.player.position()); company.add(p); return p;
		});
	}
	void act(String act) { host(() -> company.forEach(p -> { p.act(act); p.face(g.player.position()); })); }
	void gone() { host(() -> { company.forEach(Person::leave); company.clear(); }); }

	static Vec3 eyes(Person p) { return p.position().add(0, 1.62 * p.tall(), 0); }
	static Check check(String text, BooleanSupplier done) { return new Check(text, done); }
}
