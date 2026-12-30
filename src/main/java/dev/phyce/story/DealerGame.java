package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.world.Den;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;

/** Dealer Mode: the back room and the trade. */
final class DealerGame extends Game {
	private Business biz;

	DealerGame(MinecraftServer server) { super(server, Mode.DEALER); loaded(); }

	Deal deal() { return (Deal) save.progress; }

	@Override void build() { server.clockManager().setRate(clock(), 20f / 24); /* a day is 24 real minutes, not 20 */ Den.build(level); }
	@Override void loaded() { biz = new Business(deal(), new Random()); if (player != null) hour(deal().hour); }
	@Override void store() { deal().hour = hour(); super.store(); }
	@Override void place() { stand(Den.ENTER, -90); }
	@Override Stage perform() { return new DealerStage(this); }
	@Override int steps(int act) { return DealerActs.steps(act); }

	@Override Progress before(int act) {
		Deal d = Deal.read(null); for (int i = 0; i < act; i++) DealerActs.after(i, d);
		if (mode.words.start(act, "hour") >= 0) d.hour = mode.words.start(act, "hour");
		return d;
	}

	@Override void every(double dt) { biz.quiet = stage == null || stage.quiet; deal().hour = hour(); biz.tick(dt); Den.show(level, deal()); }

	@Override void show(JsonObject o) {
		JsonObject goods = new JsonObject(); deal().goods.forEach((k, l) -> { if (l.n() > 0) goods.addProperty(k, l.n()); });
		o.add("goods", goods); o.addProperty("leaf", deal().raw.n()); o.addProperty("seeds", deal().seeds);
	}

	@Override boolean hears(String about, JsonObject o) {
		if (!about.equals("trimmed")) return false;
		JsonArray a = o.getAsJsonArray("parts"); double[] parts = new double[a.size()];
		for (int i = 0; i < parts.length; i++) { parts[i] = a.get(i).getAsDouble(); if (!Double.isFinite(parts[i])) return true; }
		if (near(Den.TRIM, 3) && biz.trimmed(Scoring.TRIM.score(parts))) sound(SoundEvents.ITEM_FRAME_ADD_ITEM, Den.TRIM);
		return true;
	}

	@Override List<Prompt> room() {
		List<Prompt> all = new ArrayList<>(); Deal d = deal();
		for (int i = 0; i < d.pots.size(); i++) {
			int pot = i; Pot p = d.pots.get(i); Business.Need need = biz.need(i);
			String text = switch (need) {
				case PLANT -> "Plant a seed"; case NO_SEEDS -> "Empty pot. No seeds left"; case CUT -> "Cut it"; case BRUSH -> "Brush the moths off"; case WATER -> "Water it";
				case FEED -> "Feed it"; case PINCH -> "Pinch out the small shoots"; case NOTHING -> (int) (p.g * 100) + "% grown. Leave it be";
			};
			boolean idle = need == Business.Need.NOTHING || need == Business.Need.NO_SEEDS;
			all.add(new Prompt(Den.pot(i), 2.4, text, idle ? 0 : need == Business.Need.CUT ? 1.9 : 1.1, true, () -> {
				if (!idle && biz.need(pot) == need && biz.tend(pot)) sound(switch (need) { case WATER -> SoundEvents.BOTTLE_EMPTY; case CUT, PINCH -> SoundEvents.GROWING_PLANT_CROP; default -> SoundEvents.CROP_PLANTED.value(); }, Den.pot(pot));
			}));
		}
		if (d.raw.n() > 0) all.add(new Prompt(Den.TRIM, 2, "Trim the leaf", 0, true, () -> tell("trim", json("n", d.raw.n(), "q", d.raw.q()))));
		all.add(new Prompt(Den.COT, 2, "Sleep", 0, true, () -> { tell("black", json()); biz.sleep(); hour(d.hour); }));
		all.add(new Prompt(Den.DOOR.add(0, 1, 0), 1.8, "Go outside", 0, true, () -> tell("toast", json("text", stage != null && stage.locked != null ? stage.locked : "The street isn’t there yet. Come back when it is."))));
		return all;
	}
}
