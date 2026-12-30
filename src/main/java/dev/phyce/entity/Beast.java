package dev.phyce.entity;

import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;

/** The walk's creatures, let out into the ordinary world: the stag wanders, the whale and the jellyfish drift about where they were put. */
public class Beast extends Entity {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Beast.class, EntityDataSerializers.STRING);
	private Vec3 home, goal; public float phase, phaseO;
	public Beast(EntityType<? extends Beast> type, Level level) { super(type, level); }
	public Beast of(String kind) { entityData.set(KIND, kind); return this; }
	public String kind() { return entityData.get(KIND); }
	private boolean walks() { return kind().equals("stag"); }

	@Override public void tick() {
		super.tick(); double fromX = getX(), fromZ = getZ(); if (home == null) home = position();
		if (!level().isClientSide()) {
			if (goal == null || position().multiply(1, 0, 1).distanceTo(goal.multiply(1, 0, 1)) < 1 || tickCount % 300 == 0) { double r = kind().equals("whale") ? 30 : 9; goal = home.add(random.nextGaussian() * r, walks() ? 0 : random.nextGaussian() * 1.5, random.nextGaussian() * r); }
			Vec3 d = goal.subtract(position()); double speed = kind().equals("whale") ? 0.14 : walks() ? 0.09 : 0.02, want = Math.toDegrees(Math.atan2(-d.x, d.z)); setYRot((float) (getYRot() + net.minecraft.util.Mth.wrapDegrees(want - getYRot()) * 0.04)); double a = Math.toRadians(getYRot());
			setDeltaMovement(-Math.sin(a) * speed, walks() ? getDeltaMovement().y - 0.06 : d.y * 0.004, Math.cos(a) * speed); move(MoverType.SELF, getDeltaMovement()); if (horizontalCollision) goal = null; if (onGround()) setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
		} else { phaseO = phase; phase += (float) Math.hypot(getX() - fromX, getZ() - fromZ) * 2.3f + (walks() ? 0 : 0.05f); }
	}
	@Override public float maxUpStep() { return 1.1f; }
	@Override protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }
	@Override public boolean isPickable() { return true; }
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 40, 0.6, 0.8, 0.6, 0.05); discard(); return true; }
	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND, "stag"); }
	@Override protected void readAdditionalSaveData(ValueInput in) { of(in.getStringOr("kind", "stag")); }
	@Override protected void addAdditionalSaveData(ValueOutput out) { out.putString("kind", kind()); }
}
