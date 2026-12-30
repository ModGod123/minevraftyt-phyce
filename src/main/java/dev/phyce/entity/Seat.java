package dev.phyce.entity;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;

/** Where somebody sits on a couch. Nobody sees it, and it goes when they get up. */
public class Seat extends Entity {
	public Seat(EntityType<? extends Seat> type, Level level) { super(type, level); setNoGravity(true); }
	@Override public void tick() { super.tick(); if (!level().isClientSide() && getPassengers().isEmpty() && tickCount > 2) discard(); }
	@Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
	@Override protected void readAdditionalSaveData(ValueInput in) {}
	@Override protected void addAdditionalSaveData(ValueOutput out) {}
}
