package dev.phyce.client;

import com.google.gson.*;
import dev.phyce.core.Catalog;
import dev.phyce.play.Kit;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.ItemStack;

/** Across a counter, or out of somebody's coat: shelves down the side, goods with their price. */
final class ShopScreen extends Dock {
	private final JsonObject offer;
	ShopScreen(JsonObject offer) { super(offer.get("title").getAsString()); this.offer = offer; if (page >= offer.getAsJsonArray("shelves").size()) page = 0; }
	@Override List<String> pages() { List<String> p = new ArrayList<>(); for (JsonElement s : offer.getAsJsonArray("shelves")) p.add(s.getAsJsonObject().get("name").getAsString()); return p; }
	@Override boolean closes(KeyEvent e) { return PhyceClient.USE.matches(e); }
	@Override void fill(int page) {
		text("You have $" + Hud.money()); int n = 0;
		for (JsonElement e : offer.getAsJsonArray("shelves").get(page).getAsJsonObject().getAsJsonArray("goods")) {
			JsonObject g = e.getAsJsonObject(); String[] id = g.get("item").getAsString().split("/"); ItemStack s = Kit.stack(Catalog.of(id[0], id.length > 1 ? id[1] : "")); String name = g.get("name").getAsString() + (g.get("n").getAsInt() > 1 ? " × " + g.get("n").getAsInt() : ""); int price = g.get("price").getAsInt(), good = n++;
			picture(0.5, 50, (d, b) -> { DevScreen.icon(d, s, b, 26); fit(d, name, b[0] + 4, b[1] + 29, b[2] - 8, Hud.TEXT, true); fit(d, "$" + price, b[0] + 4, b[1] + 39, b[2] - 8, Hud.money() >= price ? Hud.TEAL : Hud.RED, true); }, name, () -> PhyceClient.say("buy", "shop", offer.get("shop").getAsInt(), "dealer", offer.get("dealer").getAsInt(), "shelf", page, "n", good));
		}
		pictures(50);
	}
	private int seen = -1;
	@Override public void tick() { super.tick(); if (seen != Hud.money()) { seen = Hud.money(); rebuildWidgets(); } }
}
