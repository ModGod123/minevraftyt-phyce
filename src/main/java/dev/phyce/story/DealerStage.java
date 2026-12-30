package dev.phyce.story;

import dev.phyce.core.Deal;

final class DealerStage extends Stage {
	private final DealerGame g;
	DealerStage(DealerGame g) { super(g); this.g = g; }
	Deal st() { return g.deal(); }
	@Override void run(int act, int step) { DealerActs.run(act, step, this); }
}
