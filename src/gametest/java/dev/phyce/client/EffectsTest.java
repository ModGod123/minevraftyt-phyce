package dev.phyce.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.phyce.core.*;
import dev.phyce.play.*;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.core.BlockPos;

/** Section 12: every one of the 66 effects changes the picture, and N clears them all. */
public class EffectsTest implements FabricClientGameTest {
	@Override public void runTest(ClientGameTestContext c) {
		if (Hands.skipped("effects")) return;
		try (TestSingleplayerContext world = c.worldBuilder().create()) {
			world.getConnection().waitForChunksRender(); var server = world.getServer(); server.runCommand("gamemode creative @a"); server.runCommand("time set 2000"); server.runCommand("gamerule minecraft:advance_time false");
			server.runOnServer(s -> {
				var p = s.getPlayerList().getPlayers().getFirst(); var level = p.level(); BlockPos at = p.blockPosition(); p.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180, -4);
				var bricks = net.minecraft.world.level.block.Blocks.BRICKS.defaultBlockState(); var stone = net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState();
				for (int x = -22; x <= 22; x++) for (int z = -46; z <= 4; z++) level.setBlock(at.offset(x, -1, z), Math.abs(x) < 5 ? net.minecraft.world.level.block.Blocks.CONCRETE.gray().defaultBlockState() : stone, 2);
				for (int z = -44; z < 0; z++) for (int y = 0; y < 14; y++) for (int x : new int[] {-12, 12}) level.setBlock(at.offset(x, y, z), y % 4 > 1 && z % 4 != 0 ? net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState() : bricks, 2);
				for (int x = -12; x <= 12; x++) for (int y = 0; y < 18; y++) level.setBlock(at.offset(x, y, -44), bricks, 2);
				ArtScene.put(level, at.offset(-7, 0, -12), "wood_oak", 3); ArtScene.put(level, at.offset(7, 0, -9), "street_lamp", 0); ArtScene.put(level, at.offset(-6, 0, -5), "street_bench", 2);
				var car = new dev.phyce.entity.Car(Kit.CAR, level).set("taxi", 0xe6a817); car.wanted = true; car.snapTo(at.getX() + 3, at.getY(), at.getZ() - 9, 200, 0); level.addFreshEntity(car);
			});
			// Minecraft darkens the corners at first and shows a line of chat; both have to be gone before the picture of nothing.
			c.waitTicks(400); world.getConnection().waitForChunksRender(); ArtScene.big(c, "fx-00-clear"); int[] clear = picture(c, "clear"), again = picture(c, "clear-again"); double still = apart(clear, again);
			if (server.computeOnServer(l -> l.getPlayerList().getPlayers().getFirst().level().getEntitiesOfClass(dev.phyce.entity.Car.class, l.getPlayerList().getPlayers().getFirst().getBoundingBox().inflate(40)).size()) != 1) throw new AssertionError("The parked taxi is gone");
			List<String> same = new ArrayList<>(); String only = System.getProperty("phyce.fx", "");
			for (String id : Mixer.IDS) {
				if (!only.isEmpty() && !List.of(only.split(",")).contains(id)) continue;
				c.runOnClient(m -> { Trip.MIX.clear(); Trip.MIX.set(id, Trip.MIX.get(id).with("strength", 1), true); });
				// Effects of time only show while something moves.
				boolean moves = Mixer.EFFECTS.get(Mixer.IDS.indexOf(id)).stage().equals("time") || id.equals("motionwarp"); int most = moves ? 24 : 34;
				for (int i = 0; i < most; i++) { if (moves) c.runOnClient(m -> m.player.turn(18, 0)); c.waitTick(); }
				if (moves) c.runOnClient(m -> m.player.setYRot(180 - 18 * 0.15f));
				int[] now = picture(c, "fx-" + String.format("%02d", Mixer.IDS.indexOf(id) + 1) + "-" + id); double d = apart(clear, now); if (d < still + 0.6) same.add(id + " " + Math.round(d * 100) / 100.0);
				c.runOnClient(m -> { Trip.MIX.clear(); m.player.setYRot(180); m.player.yRotO = 180; }); c.waitTicks(moves ? 6 : 2);
			}
			c.runOnClient(m -> Trip.MIX.preset(1)); c.waitTicks(60); picture(c, "fx-preset-lsd"); c.getInput().pressKey(PhyceClient.NORMAL); c.waitTicks(14); double left = apart(clear, picture(c, "fx-normal"));
			if (!same.isEmpty()) throw new AssertionError("These don't change the picture: " + same + ", and two pictures of nothing differ by " + still);
			if (left > still + 1.5) throw new AssertionError("N leaves something behind: " + left);
		}
	}

	private static int[] picture(ClientGameTestContext c, String name) {
		Path file = c.takeScreenshot(name);
		try (NativeImage i = NativeImage.read(java.nio.file.Files.newInputStream(file))) { int w = i.getWidth(), h = i.getHeight(), n = 0; int[] out = new int[96 * 54]; for (int y = 0; y < 54; y++) for (int x = 0; x < 96; x++) out[n++] = i.getPixel(x * w / 96, y * h * 8 / 10 / 54); return out; } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
	}
	/** The mean difference of all colors, 0 to 255. */
	private static double apart(int[] a, int[] b) { double sum = 0; for (int i = 0; i < a.length; i++) for (int s = 0; s < 24; s += 8) sum += Math.abs((a[i] >> s & 255) - (b[i] >> s & 255)); return sum / a.length / 3; }
}
