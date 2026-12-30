package dev.phyce.entity;

import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Anybody the story puts somewhere: solid people, and the ones only you can see. */
public class Person extends Mob {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Person.class, EntityDataSerializers.STRING), ACT = SynchedEntityData.defineId(Person.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Float> TALL = SynchedEntityData.defineId(Person.class, EntityDataSerializers.FLOAT), SOLID = SynchedEntityData.defineId(Person.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> DYE = SynchedEntityData.defineId(Person.class, EntityDataSerializers.INT);
	private int leaving = -1;

	public Person(EntityType<? extends Person> type, Level level) { super(type, level); setNoAi(true); setNoGravity(true); setPersistenceRequired(); }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(KIND, "m1").define(ACT, "stand").define(TALL, 1f).define(SOLID, 1f).define(DYE, 0xffffff); }

	/** The original's name for the character model, or "you" for the player's own skin. */
	public String kind() { return entityData.get(KIND); }
	/** stand, float or dance. */
	public String act() { return entityData.get(ACT); }
	/** 1 is a person. */
	public float tall() { return entityData.get(TALL); }
	/** Under 1 you can see through them. */
	public float solid() { return entityData.get(SOLID); }
	public int dye() { return entityData.get(DYE); }

	public Person look(String kind, float tall, float solid, int dye) { entityData.set(KIND, kind); entityData.set(TALL, tall); entityData.set(SOLID, solid); entityData.set(DYE, dye); return this; }
	public void act(String act) { entityData.set(ACT, act); }

	public void face(Vec3 to) { float y = (float) Math.toDegrees(Math.atan2(getX() - to.x, to.z - getZ())); setYRot(y); setYBodyRot(y); setYHeadRot(y); }

	/** Fades, then goes. */
	public void leave() { act("gone"); leaving = 25; }

	@Override public void tick() { super.tick(); if (!level().isClientSide() && leaving >= 0 && leaving-- == 0) discard(); }
	@Override public boolean isPushable() { return false; }
	@Override protected void doPush(Entity other) {}
	/** The story's people can't be hurt; the city's can. */
	protected boolean mortal() { return false; }
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return mortal() && super.hurtServer(level, source, amount); }
	@Override public boolean removeWhenFarAway(double distance) { return false; }
}
