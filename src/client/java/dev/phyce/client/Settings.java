package dev.phyce.client;

import com.google.gson.*;
import dev.phyce.Phyce;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

/** What is kept between games in config/phyce.json: your presets, the flash limiter, and the sliders the plan wants saved. */
final class Settings {
	private Settings() {}
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("phyce.json");
	private static final Map<String, String> PRESETS = new LinkedHashMap<>();
	/** Everything else, by name. */
	static JsonObject more = new JsonObject();
	static {
		if (Files.exists(FILE)) try {
			JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject(); Trip.limiter = !o.has("limiter") || o.get("limiter").getAsBoolean(); Trip.MIX.dose = o.has("dose") ? o.get("dose").getAsDouble() : 1;
			if (o.has("presets")) for (var e : o.getAsJsonObject("presets").entrySet()) PRESETS.put(e.getKey(), e.getValue().getAsString());
			if (o.has("more")) more = o.getAsJsonObject("more");
		} catch (IOException | RuntimeException e) { Phyce.LOG.error("Can't read {}; starting with the usual settings", FILE, e); }
	}
	static void load() { if (more.has("rules")) dev.phyce.core.Rules.keep(more.getAsJsonObject("rules")); }
	/** Crash, gore, gun feel and substance settings are kept; cheats aren't. */
	static void rules() { more.add("rules", dev.phyce.core.Rules.kept()); save(); }
	static Map<String, String> presets() { return PRESETS; }
	static void save() {
		JsonObject o = new JsonObject(), p = new JsonObject(); o.addProperty("limiter", Trip.limiter); o.addProperty("dose", Trip.MIX.dose); PRESETS.forEach(p::addProperty); o.add("presets", p); o.add("more", more);
		try { Files.writeString(FILE, o.toString()); } catch (IOException e) { Phyce.LOG.error("Can't save the settings", e); }
	}
}
