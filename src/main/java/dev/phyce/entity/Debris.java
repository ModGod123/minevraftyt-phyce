package dev.phyce.entity;

import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;

/** A door, a hood or a wheel that has come off a car. It bounces, lies there for half a minute, and is gone. */
public class Debris extends Entity {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Debris.class, EntityDataSerializers.STRING), PART = SynchedEntityData.defineId(Debris.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(Debris.class, EntityDataSerializers.INT);
	/** How far it has tumbled, for the picture. */
	public float spin, spinO;
	public Debris(EntityType<? extends Debris> type, Level level) { super(type, level); }
	void set(String kind, String part, int paint) { entityData.set(KIND, kind); entityData.set(PART, part); entityData.set(PAINT, paint); }
	public String kind() { return entityData.get(KIND); }
	public String part() { return entityData.get(PART); }
	public int paint() { return entityData.get(PAINT); }
	@Override public void tick() {
		super.tick(); spinO = spin; if (!onGround()) spin += 14; applyGravity(); move(MoverType.SELF, getDeltaMovement());
		setDeltaMovement(getDeltaMovement().multiply(onGround() ? 0.7 : 0.98, onGround() ? -0.35 : 0.98, onGround() ? 0.7 : 0.98)); if (!level().isClientSide() && tickCount > 600) discard();
	}
	@Override protected double getDefaultGravity() { return 0.05; }
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND, "sedan").define(PART, "hood").define(PAINT, 0xffffff); }
	@Override protected void readAdditionalSaveData(ValueInput in) {}
	@Override protected void addAdditionalSaveData(ValueOutput out) {}
}
