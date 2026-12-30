package dev.phyce.story;

import com.google.gson.*;
import dev.phyce.Phyce;
import dev.phyce.core.*;
import java.io.IOException;
import java.nio.file.*;

/** phyce.json in the world's folder: whose story it is, and the story. */
public final class Save {
	public static final String FILE = "phyce.json";
	/** The player's UUID, or "" until somebody starts. */
	public String owner = "";
	public Progress progress;

	public static Save read(Path file, Mode mode) {
		Save s = new Save(); s.progress = mode.read.apply(null);
		if (!Files.exists(file)) return s;
		try {
			JsonObject o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			s.owner = o.get("owner").getAsString(); s.progress = mode.read.apply(o.get("progress"));
		} catch (IOException | RuntimeException e) {
			Phyce.LOG.error("Can't read {}. Keeping a copy and starting again.", file, e);
			try { Files.copy(file, file.resolveSibling(FILE + ".broken"), StandardCopyOption.REPLACE_EXISTING); } catch (IOException x) { Phyce.LOG.error("Can't copy it either", x); }
		}
		return s;
	}

	/** Written beside the old file first, so a crash can't lose both. */
	public void write(Path file) {
		JsonObject o = new JsonObject(); o.addProperty("owner", owner); o.add("progress", progress.write());
		Path next = file.resolveSibling(FILE + ".new");
		try { Files.writeString(next, o.toString()); Files.move(next, file, StandardCopyOption.REPLACE_EXISTING); }
		catch (IOException e) { Phyce.LOG.error("Can't save the story", e); }
	}
}
