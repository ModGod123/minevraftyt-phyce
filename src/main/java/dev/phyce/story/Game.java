package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.*;
import dev.phyce.core.Progress;
import dev.phyce.play.*;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.clock.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** One of the mod's worlds while it is open: the save, the running act, and what the player can press F on. */
public abstract class Game {
	/** Null in every world that isn't the mod's. */
	public static Game now;
	/** True while a story decides what taking something does. The client sets it from what the server tells it. */
	public static volatile boolean telling;

	/** Something F does. look means the player has to face it. */
	record Prompt(Vec3 at, double r, String text, double seconds, boolean look, Runnable go) {}

	static final double TICK = 0.05;

	final Mode mode;
	final MinecraftServer server;
	final ServerLevel level;
	private final Path file;
	Save save;
	ServerPlayer player;
	Stage stage;
	/** Prompts the story has put up. They come before the place's own. */
	final List<Prompt> uses = new ArrayList<>();
	private Prompt offered, doing;
	private double left;
	private String shown = "";

	Game(MinecraftServer server, Mode mode) {
		this.server = server; this.mode = mode; level = server.overworld(); file = file(server.getWorldPath(LevelResource.ROOT));
		save = Save.read(file, mode);
	}

	public static Path file(Path world) { return world.resolve(Save.FILE); }

	public static void open(MinecraftServer server) {
		if (!Phyce.isCity(server.overworld())) return;
		Mode mode = Mode.of(server.getWorldData().getLevelName());
		if (mode == null) { Phyce.LOG.warn("This world has the city but isn't one of the mod's own; nothing will happen in it"); return; }
		now = switch (mode) { case STORY -> new StoryGame(server); case DEALER -> new DealerGame(server); default -> new FreeGame(server, mode); };
		telling = mode.words != null;
		GameRules rules = server.getGameRules();
		rules.set(GameRules.SPAWN_MOBS, false, server); rules.set(GameRules.SPAWN_PHANTOMS, false, server); rules.set(GameRules.SPAWN_WANDERING_TRADERS, false, server);
		rules.set(GameRules.SPAWN_PATROLS, false, server); rules.set(GameRules.ADVANCE_WEATHER, false, server); rules.set(GameRules.SHOW_ADVANCEMENT_MESSAGES, false, server);
		rules.set(GameRules.IMMEDIATE_RESPAWN, true, server); rules.set(GameRules.KEEP_INVENTORY, true, server); rules.set(GameRules.NATURAL_HEALTH_REGENERATION, mode.words == null, server);
		now.build();
	}

	public static void close() { if (now != null) { now.halt(); now = null; Cheats.end(); } Town.now = null; telling = false; }

	// What each mode decides

	/** Puts up the places this mode needs, and sets the clock's pace. */
	abstract void build();
	/** Stands the player where a step begins when it is loaded rather than walked into. */
	abstract void place();
	abstract Stage perform();
	abstract int steps(int act);
	/** A new save that looks as if every act before this one had been played. */
	abstract Progress before(int act);
	/** Prompts that are there whatever the story does. */
	abstract List<Prompt> room();
	abstract void every(double dt);
	abstract void show(JsonObject hud);
	/** The save, or a part of the game that follows it, has been replaced. */
	void loaded() {}
	/** Something the client says that only this mode knows. */
	boolean hears(String about, JsonObject o) { return false; }
	/** The player used an item. */
	public void take(ServerPlayer p, String item) {}

	Progress progress() { return save.progress; }

	void store() { save.write(file); }

	void halt() { if (stage != null) { stage.stop(); stage = null; } uses.clear(); doing = null; }

	// The clock

	Holder<WorldClock> clock() { return level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD); }
	double hour() { return (server.clockManager().getInstance(clock()).totalTicks() / 1000.0 + 6) % 24; }
	void hour(double h) { server.clockManager().setTotalTicks(clock(), Math.round((h + 18) % 24 * 1000)); }

	// The player

	public void join(ServerPlayer p) {
		if (save.owner.isEmpty()) save.owner = p.getStringUUID();
		p.setGameMode(GameType.ADVENTURE);
		ServerPlayer was = player; player = p; place();
		if (!save.owner.equals(p.getStringUUID())) { player = was; return; }
		shown = ""; loaded();
	}

	/** Minecraft makes a new player after a death. */
	public void again(ServerPlayer p) { if (player == null || !p.getUUID().equals(player.getUUID())) return; player = p; p.setGameMode(GameType.ADVENTURE); if (Town.now != null) { Town.now.player = p; Town.now.calm(); } wake(); }
	/** Where you come to. */
	void wake() { place(); }

	public void leave(ServerPlayer p) { if (p == player) { halt(); player = null; } }

	/** yaw as Minecraft has it: 0 is south, 90 is west. */
	void stand(Vec3 at, float yaw) { player.stopRiding(); player.teleportTo(level, at.x, at.y, at.z, Set.of(), yaw, 0, true); }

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
				case "use" -> { if (mode.words == null && player.getVehicle() instanceof dev.phyce.entity.Car) player.stopRiding(); else if (offered != null && doing == null) { doing = offered; left = doing.seconds; } }
				case "answer" -> { if (stage != null) stage.answer(o.get("n").getAsInt()); }
				default -> { if (!hears(msg.about(), o) && !Dev.hears(this, msg.about(), o)) Phyce.LOG.warn("Didn't understand \"{}\"", msg.about()); }
			}
		} catch (RuntimeException e) { Phyce.LOG.warn("Bad \"{}\" message", msg.about(), e); }
	}

	// Acts

	private boolean open(int act) { return mode.playable(act, progress()); }

	/** Starts an act from its beginning, with what the acts before it leave you. */
	private void start(int act) {
		if (!open(act)) return;
		halt();
		Set<Integer> done = progress().done;
		save.progress = before(act); progress().done.addAll(done); progress().act = act;
		loaded(); store(); place(); play();
	}

	/** Goes on from the last save, or begins. */
	private void resume() {
		if (progress().act == 0 && progress().step == 0 && progress().done.isEmpty()) { start(0); return; }
		if (open(progress().act)) { halt(); place(); play(); }
	}

	private void play() { stage = perform(); }

	/** One step over: the next one, the next act, or nothing left to play. */
	void next() {
		Progress d = progress(); d.step++;
		if (d.step >= steps(d.act)) { d.done.add(d.act); d.act++; d.step = 0; }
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
		every(TICK); if (Town.now != null) Town.now.tick();
		if (stage != null && stage.step(TICK)) { stage = null; uses.clear(); if (open(progress().act)) play(); }
		offered = pick();
		hud();
	}

	boolean near(Vec3 at, double r) { return player.getEyePosition().distanceTo(at) < r + 1 && player.position().multiply(1, 0, 1).distanceTo(at.multiply(1, 0, 1)) < r; }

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

	/** Sends the screen's state whenever it differs from what was last sent. */
	private void hud() {
		JsonObject o = json("mode", mode.name(), "money", progress().money); show(o); if (Town.now != null) { JsonObject t = Town.now.show(); if (t.get("stars").getAsInt() > 0) o.add("police", t); }
		if (stage != null && stage.goal != null) {
			o.addProperty("goal", stage.goal.get()); Vec3 mark = stage.mark == null ? null : stage.mark.get();
			if (mark != null) o.add("mark", json("x", mark.x, "y", mark.y, "z", mark.z));
			if (!stage.checks.isEmpty()) { JsonArray a = new JsonArray(); for (Stage.Check c : stage.checks) a.add(json("text", c.text(), "done", c.done().getAsBoolean())); o.add("checks", a); }
		}
		Prompt p = doing != null ? doing : offered;
		if (p != null) o.addProperty("prompt", p.text);
		if (doing != null && doing.seconds > 0) o.addProperty("busy", Math.round((1 - left / doing.seconds) * 20) / 20.0);
		if (!o.toString().equals(shown)) { shown = o.toString(); tell("hud", o); }
	}
}
