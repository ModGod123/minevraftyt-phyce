package dev.phyce.entity;

import dev.phyce.play.Kit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;

/** A grenade, a bottle that burns, or what a launcher sends. None of them breaks blocks. */
public class Thrown extends ThrowableItemProjectile {
	private String kind = "grenade";
	private int fuse = 50;

	public Thrown(EntityType<? extends Thrown> type, Level level) { super(type, level); }
	public Thrown(ServerLevel level, LivingEntity who, ItemStack item, String kind) { super(Kit.THROWN, who, level, item); this.kind = kind; }

	@Override protected Item getDefaultItem() { return Kit.ITEMS.get("grenade"); }
	@Override protected double getDefaultGravity() { return kind.equals("rocket") ? 0.002 : 0.045; }

	@Override public void tick() {
		super.tick();
		if (level() instanceof ServerLevel world) {
			if (kind.equals("rocket")) world.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.01);
			if (kind.equals("grenade") && --fuse <= 0) bang(world, 3.4f);
			else if (tickCount > 200) discard();
		}
	}

	private void bang(ServerLevel world, float size) { world.explode(this, getX(), getY() + 0.1, getZ(), size, Level.ExplosionInteraction.NONE); discard(); }

	@Override protected void onHit(HitResult hit) {
		if (!(level() instanceof ServerLevel world) || isRemoved()) return;
		switch (kind) {
			case "grenade" -> {
				// It bounces and rolls until the fuse is out.
				Vec3 v = getDeltaMovement();
				if (hit instanceof BlockHitResult b) { var n = b.getDirection().getUnitVec3(); setDeltaMovement(v.subtract(n.scale(1.45 * v.dot(n))).scale(0.62)); setPos(b.getLocation().add(n.scale(0.12))); }
				else setDeltaMovement(v.scale(-0.2));
				needsSync = true;
			}
			case "molotov" -> {
				BlockPos at = BlockPos.containing(hit.getLocation().add(0, 0.2, 0));
				for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) if (p.distSqr(at) < 6 && world.isEmptyBlock(p) && BaseFireBlock.canBePlacedAt(world, p, net.minecraft.core.Direction.UP) && random.nextInt(4) > 0) world.setBlockAndUpdate(p, BaseFireBlock.getState(world, p));
				for (LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, new AABB(at).inflate(2.5))) e.igniteForSeconds(7);
				world.levelEvent(2002, at, 0xff7a1a); discard();
			}
			default -> bang(world, kind.equals("rocket") ? 4.5f : 3.2f);
		}
	}
}
