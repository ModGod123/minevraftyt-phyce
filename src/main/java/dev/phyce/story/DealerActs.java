package dev.phyce.story;

import dev.phyce.core.*;
import dev.phyce.world.Den;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.sounds.SoundEvents;

/** The acts, step by step, as in Appendix B. The words are in dealer.json: s.t(n) is the n-th string of the step. */
final class DealerActs {
	private DealerActs() {}

	private static final String O = "Odile";

	private static final List<List<Consumer<DealerStage>>> ALL = List.of(List.of(DealerActs::telephone, DealerActs::seed, DealerActs::trim));

	/** How many acts can be played so far. */
	static final int BUILT = ALL.size();

	static int steps(int act) { return ALL.get(act).size(); }
	static void run(int act, int step, DealerStage s) { ALL.get(act).get(step).accept(s); }

	/** What skipping an act should leave you with. */
	static void after(int act, Deal d) {
		if (act == 0) { d.flags.put("trade", 1); d.goods.put("nightjar", new Lot(6, 0.6)); }
	}

	// 1. Marsh Flowers

	private static void telephone(DealerStage s) {
		s.quiet = true; s.locked = s.t(0);
		s.whisper(s.t(1), 5);
		s.goal(s.t(2), Den.DESK); s.sound(SoundEvents.NOTE_BLOCK_BELL.value(), Den.DESK);
		s.use(Den.DESK, s.t(3), 1.7); s.goal();
		s.lines(Den.DESK, O, s.t(4), s.t(5), s.t(6));
		int a = s.say(Den.DESK, O, s.t(7), s.t(8), s.t(9));
		s.lines(Den.DESK, O, a == 1 ? s.t(10) : s.t(11), s.t(12));
		s.close();
		s.st().seeds = Math.max(2, s.st().seeds); s.st().flags.put("quick", 1);
	}

	private static void seed(DealerStage s) {
		s.quiet = true; s.locked = s.t(0);
		if (!planted(s)) { s.st().seeds = Math.max(1, s.st().seeds); s.goal(s.t(1), Den.pot(0)); s.until(() -> planted(s)); }
		s.goal(s.t(2), Den.pot(0)); s.until(() -> s.st().pots.stream().anyMatch(p -> p.crop != null && p.w > 0.6)); s.goal();
		s.lines(Den.DESK, O, s.t(3), s.t(4)); s.close();
		s.goal(() -> { Pot p = s.st().pots.stream().filter(q -> q.crop != null).findFirst().orElse(null); return p != null && p.g < 1 ? s.t(5, (int) (p.g * 100)) : s.t(6); }, Den.pot(0));
		s.until(() -> s.st().raw.n() > 0 || bags(s) > 0); s.goal();
	}

	private static void trim(DealerStage s) {
		s.quiet = true; s.locked = s.t(0);
		if (bags(s) == 0) {
			if (s.st().raw.n() == 0) s.st().raw = new Lot(5, 0.6);
			s.goal(s.t(1), Den.TRIM); s.until(() -> bags(s) > 0);
		}
		s.goal(); s.rest(0.6);
		s.lines(Den.DESK, O, s.t(2), s.st().goods.get("nightjar").q() > 0.7 ? s.t(3) : s.t(4), s.t(5)); s.close();
		s.st().flags.put("trade", 1);
	}

	private static boolean planted(DealerStage s) { return s.st().pots.stream().anyMatch(p -> p.crop != null); }
	private static int bags(DealerStage s) { return s.st().goods.get("nightjar").n(); }
}
