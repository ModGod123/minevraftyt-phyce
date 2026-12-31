package dev.phyce.story;

import static dev.phyce.story.StoryStage.*;

import dev.phyce.core.Tale;
import dev.phyce.entity.Person;
import dev.phyce.world.Home;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** The chapters, step by step, as in Appendix A. The words are in story.json: s.t(n) is the n-th string of the step. */
final class StoryActs {
	private StoryActs() {}

	/** at puts the player where the step begins when it is loaded. */
	private record Step(Consumer<StoryGame> at, Consumer<StoryStage> run) {}

	private static final Consumer<StoryGame> ROOM = g -> g.stand(Home.ENTER, -90);

	private static final List<List<Step>> ALL = List.of(List.of(
		new Step(g -> g.street(38, 22, 1.2), StoryActs::wizard), new Step(g -> g.street(6, 64, -1.5), StoryActs::walk), new Step(ROOM, StoryActs::company)));

	static final int BUILT = ALL.size();

	static int steps(int act) { return ALL.get(act).size(); }
	static void run(int act, int step, StoryStage s) { ALL.get(act).get(step).run.accept(s); }
	static void place(int act, int step, StoryGame g) { if (act < BUILT) ALL.get(act).get(step).at.accept(g); else ROOM.accept(g); }

	/** What skipping a chapter should leave you with. */
	static void after(int act, Tale t) { if (act == 0) t.items.put("joint", 3); }

	// 1. First Tab

	private static void wizard(StoryStage s) {
		s.meet(s.t(0));
		s.mirrow(s.t(1));
		int a = s.mirrow(s.t(2), s.t(3), s.t(4));
		s.mirrow(a == 1 ? s.t(5) : s.t(6));
		if (s.mirrow(s.t(7), s.t(8), s.t(9)) == 1) { s.mirrow(s.t(10)); s.mirrow(s.t(11), s.t(12)); }
		s.st().money = 0;
		s.gift("lsd", 1); s.gift("joint", 3);
		s.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), s.g.mirrow.position());
		s.mirrow(s.t(13)); s.mirrow(s.t(14));
		s.close();
	}

	private static void walk(StoryStage s) {
		s.need("lsd", s.st().took.contains("lsd") ? 0 : 1);
		boolean[] high = {false};
		s.goal(s.t(0), Home.RED_DOOR.add(0, 1.5, 0));
		s.checks = List.of(check(s.t(1), () -> high[0]), check(s.t(2), s::home));
		s.until(() -> {
			if (s.st().took.contains("lsd")) { high[0] = true; s.g.body.pin = "lsd"; }
			return high[0] && s.home();
		});
		s.goal(); s.g.still = true;
	}

	private static void company(StoryStage s) {
		s.g.body.pin = "lsd"; s.g.still = true;
		s.locked = s.t(0);
		s.couch(s.t(1), check(s.t(2), () -> s.g.body.haze > 0.1));
		s.g.still = false;
		s.whisper(s.t(3), 6);
		s.walls(6);
		double[][] row = {{-2.6, 1.7}, {-1.5, 2.05}, {2.3, 1.9}}, floor = {{2.5, -0.4}, {-2.4, -0.7}, {1.9, 1.2}};
		int[] dye = {0x7a3fd0, 0xe0457a, 0x2fd3c2}; String[] who = {"f1", "m5", "f4"};
		for (int i = 0; i < 3; i++) s.ghost("w1", row[i][0], row[i][1], 0.95f + i * 0.07f, 0.6f, dye[i], "float");
		s.whisper(s.t(4), 5);
		s.whisper(s.t(5), 5);
		s.walls(9);
		for (int i = 0; i < 3; i++) s.ghost(who[i], floor[i][0], floor[i][1], 1, 0.6f, 0xffffff, "dance");
		s.whisper(s.t(6), 6);
		s.rest(5);
		s.whisper(s.t(7), 4);
		s.whisper(s.t(8), 2.4);
		s.rest(2.4);
		s.act("stand");
		s.whisper(s.t(9), 3.2);
		s.walls(14);
		Person host = s.ghost("you", 0.3, 1.5, 1.44f, 1, 0xffffff, "stand");
		s.sound(SoundEvents.WARDEN_HEARTBEAT, host.position());
		s.rest(3.4);
		Vec3 at = eyes(host);
		s.say(at, H, s.t(10));
		int a = s.say(at, H, s.t(11), s.t(12), s.t(13));
		s.lines(at, H, a == 1 ? s.t(14) : s.t(15), s.t(16), s.t(17));
		s.close();
		s.gone();
		s.rest(1.5);
		s.g.body.pin = null;
		s.black(() -> { s.g.body.clear(); s.g.body.haze = 0; Home.shut(s.g.level); });
	}
}
