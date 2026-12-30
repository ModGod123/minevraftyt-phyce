package dev.phyce.dealer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The one message there is, both ways: what it is about, and a JSON object. */
public record Msg(String about, String json) implements CustomPacketPayload {
	public static final Type<Msg> TYPE = new Type<>(DealerMod.id("msg"));
	public static final StreamCodec<RegistryFriendlyByteBuf, Msg> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Msg::about, ByteBufCodecs.STRING_UTF8, Msg::json, Msg::new);

	public static Msg of(String about, JsonObject o) { return new Msg(about, o.toString()); }

	/** Throws when the text isn't a JSON object. */
	public JsonObject read() { return JsonParser.parseString(json).getAsJsonObject(); }

	@Override public Type<Msg> type() { return TYPE; }
}
