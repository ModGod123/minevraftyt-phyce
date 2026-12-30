package dev.phyce.dealer.story;

import com.google.gson.*;
import dev.phyce.dealer.*;
import dev.phyce.dealer.core.*;
import dev.phyce.dealer.world.Den;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.clock.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** One dealer world while it is open: the save, the running act, and what the player can press F on. */
public final class Game {
	/** Null in every world that isn't the dealer's. */
	public static Game now;

	/** Something F does. look means the player has to face it. */
	record Prompt(Vec3 at, double r, String text, double seconds, boolean look, Runnable go) {}

	private static final double TICK = 0.05;

	final MinecraftServer server;
	final ServerLevel level;
	private final Path file;
	Save save;
	Business biz;
	private ServerPlayer player;
	private Stage stage;
	/** Prompts the story has put up. They come before the room's own. */
	final List<Prompt> uses = new ArrayList<>();
	private Prompt offered, doing;
	private double left;
	private String shown = "";

	private Game(MinecraftServer server) {
		this.server = server; level = server.overworld(); file = file(server.getWorldPath(LevelResource.ROOT));
		take(Save.read(file));
	}

	public static Path file(Path world) { return world.resolve(Save.FILE); }

	public static void open(MinecraftServer server) {
		if (!DealerMod.isCity(server.overworld())) return;
		now = new Game(server);
		GameRules rules = server.getGameRules();
		rules.set(GameRules.SPAWN_MOBS, false, server); rules.set(GameRules.SPAWN_PHANTOMS, false, server); rules.set(GameRules.SPAWN_WANDERING_TRADERS, false, server);
		rules.set(GameRules.SPAWN_PATROLS, false, server); rules.set(GameRules.ADVANCE_WEATHER, false, server); rules.set(GameRules.SHOW_ADVANCEMENT_MESSAGES, false, server);
		rules.set(GameRules.IMMEDIATE_RESPAWN, true, server); rules.set(GameRules.KEEP_INVENTORY, true, server); rules.set(GameRules.NATURAL_HEALTH_REGENERATION, false, server);
		server.clockManager().setRate(now.clock(), 20f / 24); // a day is 24 real minutes, not 20
		Den.build(now.level);
	}

	public static void close() { if (now != null) { now.halt(); now = null; } }

	private void take(Save s) { save = s; biz = new Business(s.deal, new Random()); }

	Deal deal() { return save.deal; }

	/** Goes back to what was saved when this step began. */
	void reload() { take(Save.read(file)); }

	void store() { deal().hour = hour(); save.write(file); }

	private void halt() { if (stage != null) { stage.stop(); stage = null; } uses.clear(); doing = null; }

	// The clock

	private Holder<WorldClock> clock() { return level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD); }

	double hour() { return (server.clockManager().getInstance(clock()).totalTicks() / 1000.0 + 6) % 24; }

	void hour(double h) { deal().hour = h; server.clockManager().setTotalTicks(clock(), Math.round((h + 18) % 24 * 1000)); }

	// The player

	public void join(ServerPlayer p) {
		if (save.owner.isEmpty()) save.owner = p.getStringUUID();
		p.setGameMode(GameType.ADVENTURE);
		enter(p);
		if (!save.owner.equals(p.getStringUUID())) return;
		player = p; shown = "";
	}

	public void leave(ServerPlayer p) { if (p == player) { halt(); player = null; } }

	private void enter(ServerPlayer p) { p.teleportTo(level, Den.ENTER.x, Den.ENTER.y, Den.ENTER.z, Set.of(), -90, 0, true); }

	/** Puts the player just inside the back room's door. */
	void home() { enter(player); }

	Vec3 feet() { return player.position(); }

	void sound(SoundEvent s, Vec3 at) { level.playSound(null, at.x, at.y, at.z, s, SoundSource.BLOCKS, 1, 1); }

	void tell(String about, JsonObject o) { if (player != null) ServerPlayNetworking.send(player, Msg.of(about, o)); }

	static JsonObject json(Object... pairs) {
		JsonObject o = new JsonObject();
		for (int i = 0; i < pairs.length; i += 2) o.add((String) pairs[i], GSON.toJsonTree(pairs[i + 1]));
		return o;
	}
	private static final Gson GSON = new Gson();

	/** Anything the client says. It only ever says what was pressed; everything is checked here. */
	public void hear(ServerPlayer from, Msg msg) {
		if (from != player) return;
		try {
			JsonObject o = msg.read();
			switch (msg.about()) {
				case "start" -> start(o.get("act").getAsInt());
				case "resume" -> resume();
				case "use" -> { if (offered != null && doing == null) { doing = offered; left = doing.seconds; } }
				case "answer" -> { if (stage != null) stage.answer(o.get("n").getAsInt()); }
				case "trimmed" -> {
					JsonArray a = o.getAsJsonArray("parts"); double[] parts = new double[a.size()];
					for (int i = 0; i < parts.length; i++) { parts[i] = a.get(i).getAsDouble(); if (!Double.isFinite(parts[i])) return; }
					if (near(Den.TRIM, 3) && biz.trimmed(Scoring.TRIM.score(parts))) sound(SoundEvents.ITEM_FRAME_ADD_ITEM, Den.TRIM);
				}
				default -> DealerMod.LOG.warn("Didn't understand \"{}\"", msg.about());
			}
		} catch (RuntimeException e) { DealerMod.LOG.warn("Bad \"{}\" message", msg.about(), e); }
	}

	// Acts

	/** Finished acts and the next one, as far as they are built. */
	public static boolean playable(int act, Deal d) { return act >= 0 && act < Acts.BUILT && (act == 0 || d.done.contains(act - 1)); }

	private boolean open(int act) { return playable(act, deal()); }

	/** Starts an act from its beginning, with what the acts before it leave you. */
	private void start(int act) {
		if (!open(act)) return;
		halt();
		Set<Integer> done = deal().done;
		save.deal = Deal.read(null); deal().done.addAll(done); take(save);
		for (int i = 0; i < act; i++) Acts.after(i, deal());
		deal().act = act;
		if (Words.hour(act) >= 0) hour(Words.hour(act));
		store(); home(); play();
	}

	/** Goes on from the last save, or begins. */
	private void resume() {
		if (deal().act == 0 && deal().step == 0 && deal().done.isEmpty()) { start(0); return; }
		hour(deal().hour);
		if (open(deal().act)) { halt(); home(); play(); }
	}

	private void play() { stage = new Stage(this); }

	/** One step over: the next one, the next act, or nothing left to play. */
	void next() {
		Deal d = deal(); d.step++;
		if (d.step >= Acts.steps(d.act)) { d.done.add(d.act); d.act++; d.step = 0; }
		store();
	}

	// Every tick

	public void tick() {
		if (player == null) return;
		player.getFoodData().setFoodLevel(20);
		if (doing != null) {
			if (!near(doing.at, doing.r + 0.6)) doing = null;
			else if ((left -= TICK) <= 0) { Runnable go = doing.go; doing = null; go.run(); }
		}
		biz.quiet = stage == null || stage.quiet; deal().hour = hour();
		biz.tick(TICK);
		if (stage != null && stage.step(TICK)) { stage = null; uses.clear(); if (open(deal().act)) play(); }
		Den.show(level, deal());
		offered = pick();
		hud();
	}

	private boolean near(Vec3 at, double r) { return player.getEyePosition().distanceTo(at) < r + 1 && player.position().multiply(1, 0, 1).distanceTo(at.multiply(1, 0, 1)) < r; }

	/** The prompt the player means: the story's own first, then whatever they look at most directly. */
	private Prompt pick() {
		if (stage != null && stage.talking()) return null;
		for (Prompt p : uses) if (near(p.at, p.r)) return p;
		Prompt best = null; double most = 0.75;
		for (Prompt p : room()) {
			double facing = player.getViewVector(1).dot(p.at.subtract(player.getEyePosition()).normalize());
			if (near(p.at, p.r) && facing > most) { best = p; most = facing; }
		}
		return best;
	}

	private List<Prompt> room() {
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

	/** Sends the screen's state whenever it differs from what was last sent. */
	private void hud() {
		Deal d = deal(); JsonObject goods = new JsonObject();
		d.goods.forEach((k, l) -> { if (l.n() > 0) goods.addProperty(k, l.n()); });
		JsonObject o = json("money", d.money, "goods", goods, "leaf", d.raw.n(), "seeds", d.seeds);
		if (stage != null && stage.goal != null) { o.addProperty("goal", stage.goal.get()); if (stage.mark != null) o.add("mark", json("x", stage.mark.x, "y", stage.mark.y, "z", stage.mark.z)); }
		Prompt p = doing != null ? doing : offered;
		if (p != null) o.addProperty("prompt", p.text);
		if (doing != null && doing.seconds > 0) o.addProperty("busy", Math.round((1 - left / doing.seconds) * 20) / 20.0);
		if (!o.toString().equals(shown)) { shown = o.toString(); tell("hud", o); }
	}
}
