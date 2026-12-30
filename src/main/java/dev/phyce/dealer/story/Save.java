package dev.phyce.dealer.story;

import com.google.gson.*;
import dev.phyce.dealer.DealerMod;
import dev.phyce.dealer.core.Deal;
import java.io.IOException;
import java.nio.file.*;

/** phyce_dealer.json in the world's folder: whose story it is, and the story. */
public final class Save {
	public static final String FILE = "phyce_dealer.json";
	/** The player's UUID, or "" until somebody starts. */
	public String owner = "";
	public Deal deal = Deal.read(null);

	public static Save read(Path file) {
		Save s = new Save();
		if (!Files.exists(file)) return s;
		try {
			JsonObject o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			s.owner = o.get("owner").getAsString(); s.deal = Deal.read(o.get("deal"));
		} catch (IOException | RuntimeException e) {
			DealerMod.LOG.error("Can't read {}. Keeping a copy and starting again.", file, e);
			try { Files.copy(file, file.resolveSibling(FILE + ".broken"), StandardCopyOption.REPLACE_EXISTING); } catch (IOException x) { DealerMod.LOG.error("Can't copy it either", x); }
		}
		return s;
	}

	/** Written beside the old file first, so a crash can't lose both. */
	public void write(Path file) {
		JsonObject o = new JsonObject(); o.addProperty("owner", owner); o.add("deal", deal.write());
		Path next = file.resolveSibling(FILE + ".new");
		try { Files.writeString(next, o.toString()); Files.move(next, file, StandardCopyOption.REPLACE_EXISTING); }
		catch (IOException e) { DealerMod.LOG.error("Can't save the story", e); }
	}
}
