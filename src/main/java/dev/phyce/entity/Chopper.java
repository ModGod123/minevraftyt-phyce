package dev.phyce.entity;

import dev.phyce.core.*;
import dev.phyce.play.*;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

/** The police helicopter. It circles whoever they are after, and shoots at five stars. */
public class Chopper extends Entity {
	public LivingEntity after; private float health = 60; private int shot;
	public Chopper(EntityType<? extends Chopper> type, Level level) { super(type, level); setNoGravity(true); }
	@Override public void tick() {
		super.tick(); if (!(level() instanceof ServerLevel level)) return;
		if (after == null || after.isRemoved() || tickCount > 200 && Town.stars(after) < 4 && tickCount % 1200 == 0) { discard(); return; }
		double a = tickCount * 0.018; Vec3 want = after.position().add(Math.cos(a) * 20, 23, Math.sin(a) * 20), d = want.subtract(position()); Vec3 v = d.scale(Math.min(1, 1.1 / Math.max(0.01, d.length()))); setPos(position().add(v)); Vec3 to = after.position().subtract(position()); setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
		if (tickCount % 5 == 0) level.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 1.7f);
		if (Town.stars(after) >= 5 && ++shot > 12 && d.length() < 30 && !Rules.on("dev.ceasefire")) { shot = 0; ((Gun) Kit.ITEMS.get("rifle")).shoot(level, this, new net.minecraft.world.item.ItemStack(Kit.ITEMS.get("rifle")), after.getBoundingBox().getCenter().subtract(position()).normalize(), 0.05); }
	}
	@Override public boolean isPickable() { return true; }
	@Override protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { if ((health -= amount) <= 0 && !isRemoved()) { if (source.getEntity() instanceof LivingEntity l) Town.trouble(l, 9); discard(); Boom.at(level, null, position(), 4); } return true; }
	@Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
	@Override protected void readAdditionalSaveData(ValueInput in) {}
	@Override protected void addAdditionalSaveData(ValueOutput out) {}
}
