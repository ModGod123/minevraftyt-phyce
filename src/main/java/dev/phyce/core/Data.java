package dev.phyce.core;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** The data files made by tools/convert.mjs. */
public final class Data {
	private Data() {}

	public static JsonElement read(String name) {
		try (Reader r = new InputStreamReader(Data.class.getResourceAsStream("/data/phyce/" + name + ".json"), StandardCharsets.UTF_8)) { return JsonParser.parseReader(r); }
		catch (IOException e) { throw new UncheckedIOException(e); }
	}
}
