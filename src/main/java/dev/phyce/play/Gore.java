package dev.phyce.play;

import com.google.gson.JsonObject;
import dev.phyce.Msg;
import dev.phyce.core.Rules;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;

/** Blood, as much or as little as the dev menu says. The stains themselves are drawn and dried by the client. */
public final class Gore {
	private Gore() {}

	public static int color() { return Rules.get("gore.style").getAsString().equals("paint") ? java.awt.Color.HSBtoRGB((float) Math.random(), 0.85f, 1) & 0xffffff : Integer.parseInt(Rules.get("gore.color").getAsString().substring(1), 16); }

	private static void stain(ServerLevel level, Vec3 at, Vec3 out, double size, int color) {
		JsonObject o = new JsonObject(); o.addProperty("x", at.x); o.addProperty("y", at.y); o.addProperty("z", at.z); o.addProperty("nx", out.x); o.addProperty("ny", out.y); o.addProperty("nz", out.z); o.addProperty("size", size * Rules.num("gore.size")); o.addProperty("c", color); Msg m = Msg.of("stain", o);
		for (ServerPlayer p : PlayerLookup.around(level, at, 80)) if (ServerPlayNetworking.canSend(p, Msg.TYPE)) ServerPlayNetworking.send(p, m);
	}

	public static void hit(ServerLevel level, LivingEntity who, Vec3 from, float amount) {
		if (!Rules.on("gore.on")) return;
		Vec3 at = who.getBoundingBox().getCenter().add(0, 0.25, 0), way = at.subtract(from).multiply(1, 0.3, 1).normalize(); int color = color(), n = (int) Math.min(60, (4 + amount * 2) * Rules.num("gore.blood"));
		level.sendParticles(new DustParticleOptions(color, (float) (0.9 * Rules.num("gore.size"))), at.x, at.y, at.z, n, 0.16, 0.22, 0.16, 0.12 * Rules.num("gore.spray"));
		if (!Rules.on("gore.walls") || who.getRandom().nextDouble() > 0.5 * Rules.num("gore.blood")) return;
		var r = who.getRandom(); Vec3 end = at.add(way.scale(3.2 * Rules.num("gore.spray"))).add(r.nextGaussian() * 0.6, -0.6 - r.nextDouble() * 1.6, r.nextGaussian() * 0.6); BlockHitResult wall = level.clip(new ClipContext(at, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who));
		if (wall.getType() == HitResult.Type.BLOCK) stain(level, wall.getLocation(), wall.getDirection().getUnitVec3(), 0.35 + r.nextDouble() * 0.5, color);
	}

	public static void pool(ServerLevel level, Vec3 at) { if (Rules.on("gore.on") && Rules.on("gore.pools")) { BlockHitResult f = level.clip(new ClipContext(at.add(0, 0.5, 0), at.add(0, -3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())); if (f.getType() == HitResult.Type.BLOCK) stain(level, f.getLocation(), new Vec3(0, 1, 0), 1.1 * Rules.num("gore.bleed"), color()); } }

	public static void chunks(ServerLevel level, Vec3 at, int n) { if (Rules.on("gore.on") && Rules.on("gore.chunks")) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), at.x, at.y, at.z, n * 3, 0.3, 0.4, 0.3, 0.3); }
}
