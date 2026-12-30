package dev.phyce.play;

import com.google.gson.JsonObject;
import dev.phyce.Msg;
import dev.phyce.core.Rules;
import dev.phyce.entity.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;

/** Every explosion of the mod. It throws people and cars about but leaves the world's blocks alone. */
public final class Boom {
	private Boom() {}

	public static void at(ServerLevel level, Entity by, Vec3 at, double size) {
		double s = size * Rules.num("boom.size"); level.explode(by, at.x, at.y, at.z, (float) s, Level.ExplosionInteraction.NONE);
		int rubble = (int) (24 * s * Rules.num("boom.debris")), smoke = (int) (14 * s * Rules.num("boom.smoke")); level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), at.x, at.y + 0.5, at.z, rubble, 0.6, 0.5, 0.6, 0.6); level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.x, at.y + 0.5, at.z, smoke, s * 0.4, s * 0.25, s * 0.4, 0.03); level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.5, at.z, (int) (20 * s), s * 0.3, s * 0.3, s * 0.3, 0.12);
		double reach = s * (Rules.on("boom.wave") ? 4 : 2);
		for (Entity e : level.getEntities(by, new AABB(at, at).inflate(reach))) {
			Vec3 d = e.position().add(0, 0.6, 0).subtract(at); double far = d.length(); if (far > reach || far < 0.01) continue;
			if (e instanceof Car c) c.crash(level, at, (1 - far / reach) * s * 9, by); else if (e instanceof Folk f) { f.fall(5); f.push(d.normalize().scale((1 - far / reach) * s * 0.35).add(0, 0.25, 0)); }
		}
		JsonObject o = new JsonObject(); o.addProperty("s", s * Rules.num("boom.shake")); o.addProperty("x", at.x); o.addProperty("y", at.y); o.addProperty("z", at.z);
		for (ServerPlayer p : PlayerLookup.around(level, at, 60)) if (ServerPlayNetworking.canSend(p, Msg.TYPE)) ServerPlayNetworking.send(p, Msg.of("shake", o));
		if (by instanceof ServerPlayer p) Town.trouble(p, 2.5);
	}
}
