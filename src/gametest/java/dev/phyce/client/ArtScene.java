package dev.phyce.client;

import dev.phyce.core.Catalog;
import dev.phyce.play.*;
import dev.phyce.world.ModelBlock;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

/** An ordinary creative world with a gun, a car and a tree in it, for looking at. Set -Dphyce.only=art to run it alone. */
public class ArtScene implements FabricClientGameTest {
	@Override public void runTest(ClientGameTestContext c) {
		if (Hands.skipped("art")) return;
		try (TestSingleplayerContext world = c.worldBuilder().create()) {
			world.getConnection().waitForChunksRender(); var server = world.getServer();
			server.runCommand("gamemode creative @a"); server.runCommand("time set 2000"); server.runCommand("weather clear");
			server.runOnServer(s -> {
				var p = s.getPlayerList().getPlayers().getFirst(); var level = p.level(); BlockPos at = p.blockPosition(); p.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180, 4);
				p.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180, 4);
				p.setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(Catalog.of("pistol")));
				var car = new dev.phyce.entity.Car(Kit.CAR, level).set("sedan", 0x1d3f73); car.snapTo(at.getX() + 3.6, at.getY(), at.getZ() - 6.5, 235, 0); level.addFreshEntity(car);
				put(level, at.offset(-6, 0, -11), "wood_oak", 3); put(level, at.offset(-1, 0, -13), "street_lamp", 0); put(level, at.offset(-4, 0, -6), "home_couch", 1); put(level, at.offset(-2, 0, -8), "street_hydrant", 1); put(level, at.offset(8, 0, -16), "wood_shrooma", 1);
			});
			c.waitTicks(30); world.getConnection().waitForChunksRender(); big(c, "art-first");
			dev.phyce.client.mesh.Held.back = 0.12f;
			for (String gun : new String[] {"pistol", "rifle"}) {
				server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(Catalog.of(gun)))); c.waitTicks(20);
				for (int i = 0; i < 4; i++) { float yaw = i * 1.571f; c.runOnClient(m -> { dev.phyce.client.mesh.Held.orbitYaw = yaw; dev.phyce.client.mesh.Held.orbitPitch = 0.25f; }); c.waitTicks(1); big(c, "orbit-" + gun + i); }
			}
			dev.phyce.client.mesh.Held.back = 0;
			for (String it : new String[] {"pistol", "rifle", "shotgun", "minigun", "chowmein", "launcher", "joint", "soda", "lomein", "knife", "grenade", "vehicle_taxi", "home_couch", "yart", "bong", "lsd"}) { server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(Catalog.of(it)))); c.waitTicks(16); big(c, "held-" + it); }
		}
	}
	static void big(ClientGameTestContext c, String name) { c.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions.of(name).withSize(1366, 768)); }
	static void put(net.minecraft.server.level.ServerLevel level, BlockPos at, String item, int turn) { level.setBlockAndUpdate(at, net.minecraft.world.level.block.Block.byItem(Kit.ITEMS.get(item)).defaultBlockState().setValue(ModelBlock.TURN, turn)); }
}
