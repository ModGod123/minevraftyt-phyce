package dev.phyce.dealer.client;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Somebody speaking, one line at a time. Escape pauses; the line is still there afterwards. */
final class TalkScreen extends Screen {
	private boolean sent;

	TalkScreen() { super(Component.empty()); }

	void next() { sent = false; rebuildWidgets(); }

	private JsonArray choices() { return DealerClient.line == null ? new JsonArray() : DealerClient.line.getAsJsonArray("choices"); }

	private int top() { return height - 86; }

	@Override
	protected void init() {
		JsonArray c = choices(); int w = Math.min(190, (width - 50) / 2);
		for (int i = 0; i < c.size(); i++) { int n = i; addRenderableWidget(Button.builder(Component.literal(c.get(i).getAsString()), b -> answer(n)).bounds(width / 2 - c.size() * (w + 8) / 2 + i * (w + 8) + 4, height - 32, w, 20).build()); }
	}

	private void answer(int n) { if (!sent) { sent = true; DealerClient.say("answer", "n", n); } }

	@Override
	public void tick() {
		var p = Minecraft.getInstance().player;
		if (p == null || DealerClient.line == null || !DealerClient.line.get("at").isJsonArray()) return;
		JsonArray a = DealerClient.line.getAsJsonArray("at");
		double x = a.get(0).getAsDouble() - p.getX(), y = a.get(1).getAsDouble() - p.getEyeY(), z = a.get(2).getAsDouble() - p.getZ();
		p.setYRot(Mth.rotLerp(0.18f, p.getYRot(), (float) Math.toDegrees(Math.atan2(-x, z))));
		p.setXRot(Mth.lerp(0.18f, p.getXRot(), (float) -Math.toDegrees(Math.atan2(y, Math.hypot(x, z)))));
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.key() == InputConstants.KEY_ESCAPE) { minecraft.gui.setScreen(new PauseScreen(true)); return true; }
		int n = e.key() - InputConstants.KEY_1;
		if (n >= 0 && n < choices().size()) { answer(n); return true; }
		if (choices().isEmpty() && !e.repeat() && (e.key() == InputConstants.KEY_SPACE || e.key() == InputConstants.KEY_RETURN || DealerClient.USE.matches(e))) { answer(0); return true; }
		return super.keyPressed(e);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		if (choices().isEmpty()) { answer(0); return true; }
		return super.mouseClicked(e, twice);
	}

	@Override public void extractBackground(GuiGraphicsExtractor g) {}
	@Override public boolean isPauseScreen() { return false; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (DealerClient.line != null) {
			int w = Math.min(420, width - 24), x = width / 2 - w / 2, y = top();
			g.fill(x, y, x + w, height - 6, Hud.PANEL); g.fill(x, y, x + 2, height - 6, Hud.PINK);
			g.text(font, DealerClient.line.get("who").getAsString(), x + 12, y + 8, Hud.PINK);
			List<FormattedCharSequence> rows = font.split(Component.literal(DealerClient.line.get("text").getAsString()), w - 24);
			for (int i = 0; i < rows.size(); i++) g.text(font, rows.get(i), x + 12, y + 21 + i * 10, Hud.TEXT);
			if (choices().isEmpty()) g.text(font, "Space", x + w - 10 - font.width("Space"), height - 18, Hud.DIM);
		}
		super.extractRenderState(g);
	}
}
