package dev.phyce.entity;

import dev.phyce.core.*;
import dev.phyce.play.*;
import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

/** Somebody who lives in the city: a passer-by, a wizard, a police officer, a gang member. */
public class Folk extends Person {
	public enum Job { PASSER, WIZARD, COP, SWAT, GANG }
	private static final EntityDataAccessor<Integer> LOST = SynchedEntityData.defineId(Folk.class, EntityDataSerializers.INT);
	/** Which limbs are gone: 1 head, 2 and 4 arms, 8 and 16 legs. */
	public int lost() { return entityData.get(LOST); }

	public Job job = Job.PASSER; public int gang = -1;
	/** Which entry of the People tab this is, or "" for one of the crowd. */
	public String who = "";
	/** Only these are saved with the world; the crowd comes back by itself. */
	public boolean kept;
	private String mood = "stroll"; private int since, shot, block; private double way = 1, pace = 1; private Vec3 goal; private LivingEntity foe;
	/** Seconds left on the ground. */
	private double down;

	public Folk(EntityType<? extends Folk> type, Level level) { super(type, level); setNoAi(false); setNoGravity(false); setCanPickUpLoot(false); }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(LOST, 0); }
	@Override protected boolean mortal() { return true; }
	@Override public boolean isPushable() { return true; }
	@Override protected void doPush(Entity other) { other.push(this); }
	@Override public float maxUpStep() { return 1.05f; }
	@Override public boolean removeWhenFarAway(double d) { return false; }
	@Override protected double getDefaultGravity() { return super.getDefaultGravity() * Rules.num("dev.gravity"); }

	public Folk as(Job job, int gang, String kind) {
		this.job = job; this.gang = gang; look(kind, 0.93f + random.nextFloat() * 0.13f, 1, 0xffffff); pace = 0.85 + random.nextDouble() * 0.35; way = random.nextBoolean() ? 1 : -1;
		if (job == Job.PASSER) { int r = random.nextInt(20); mood = r == 0 ? "dance" : r < 3 ? "stand" : r < 5 ? "jog" : "stroll"; }
		if (job == Job.GANG || job == Job.WIZARD) mood = "stand";
		if (job == Job.COP || job == Job.SWAT) mood = "patrol";
		return this;
	}
	public void strong(float health) { getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(health); setHealth(health); }
	@Override public boolean shouldBeSaved() { return kept && super.shouldBeSaved(); }
	@Override protected void addAdditionalSaveData(ValueOutput out) { super.addAdditionalSaveData(out); out.putString("job", job.name()); out.putInt("gang", gang); out.putString("skin", kind()); out.putFloat("tall", tall()); out.putString("mood", mood.equals("fight") ? "stand" : mood); out.putString("who", who); }
	@Override protected void readAdditionalSaveData(ValueInput in) { super.readAdditionalSaveData(in); Job j = Job.PASSER; for (Job k : Job.values()) if (k.name().equals(in.getStringOr("job", ""))) j = k; as(j, Math.clamp(in.getIntOr("gang", -1), -1, Town.GANGS.size() - 1), in.getStringOr("skin", "m1")); look(kind(), in.getFloatOr("tall", 1), 1, 0xffffff); mood = in.getStringOr("mood", "stand"); who = in.getStringOr("who", ""); kept = true; }
	public String mood() { return mood; }
	public void mood(String m) { if (!mood.equals(m)) { mood = m; since = 0; } }
	public LivingEntity foe() { return foe; }

	/** Comes for somebody. A gun answers a gun; otherwise what the job carries for close up. */
	public void fight(LivingEntity who) {
		if (who == this || job == Job.WIZARD || down > 0) return;
		foe = who; mood("fight"); boolean armed = !(who instanceof Player p) || p.getMainHandItem().getItem() instanceof Gun || Town.stars(who) > 1; List<String> has = switch (job) { case GANG -> Town.GANGS.get(gang).carries(); case COP -> armed ? List.of(Town.stars(who) > 2 ? "shotgun" : "pistol") : List.of("bat"); case SWAT -> List.of("smg", "rifle"); default -> List.of(); };
		List<String> fits = has.stream().filter(i -> armed == Kit.ITEMS.get(i) instanceof Gun).toList(); if (fits.isEmpty()) fits = has;
		setItemSlot(EquipmentSlot.MAINHAND, fits.isEmpty() ? ItemStack.EMPTY : Kit.stack(Catalog.of(fits.get(random.nextInt(fits.size()))))); setDropChance(EquipmentSlot.MAINHAND, job == Job.GANG ? 1 : 0);
	}
	public void calm() { foe = null; setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); mood(who.startsWith("dealer") || who.equals("clerk") ? "keep" : job == Job.PASSER ? "stroll" : job == Job.COP || job == Job.SWAT ? "patrol" : "stand"); act("stand"); }
	public void flee(Vec3 from) { if (job != Job.PASSER || mood.equals("fight") || down > 0) return; mood("flee"); Vec3 d = position().subtract(from).multiply(1, 0, 1); goal = position().add((d.lengthSqr() < 0.1 ? new Vec3(1, 0, 0) : d.normalize()).scale(26)); }
	public void handsUp(LivingEntity who) { if (job != Job.PASSER || down > 0 || !Set.of("stroll", "stand", "jog", "dance").contains(mood)) return; if (random.nextDouble() < Rules.num("people.gun")) fight(who); else if (random.nextInt(3) > 0) { mood("hands"); foe = who; } else flee(who.position()); }
	/** Knocked off their feet. */
	public void fall(double seconds) { if (isAlive()) { down = Rules.on("people.stay") || Rules.on("dev.ragdollCalm") ? 9999 : seconds; getNavigation().stop(); act("down"); } }
	public boolean fallen() { return down > 0; }

	@Override protected void customServerAiStep(ServerLevel level) {
		since++; double dt = 0.05; if (isPassenger()) { act("drive"); return; }
		if (Rules.on("dev.freezePeople")) { getNavigation().stop(); setDeltaMovement(0, getDeltaMovement().y, 0); return; }
		if (down > 0) { if ((down -= dt) <= 0) { act("stand"); if (foe == null && job == Job.PASSER) flee(position().add(1, 0, 0)); } else return; }
		if (foe != null && (!foe.isAlive() || foe.isRemoved() || foe instanceof Player p && (p.isSpectator() || Rules.on("dev.ceasefire") && job != Job.PASSER))) calm();
		if (Rules.on("dev.riot") && foe == null && tickCount % 20 == 0) { Player p = level.getNearestPlayer(this, 40); if (p != null) fight(p); }
		switch (mood) {
			case "stroll", "jog" -> stroll();
			case "flee" -> { act("run"); if (goal != null) go(goal, 1.75); if (since > 140 || goal == null || distanceToSqr(goal) < 4) calm(); }
			case "hands" -> { getNavigation().stop(); act("hands"); if (foe != null) face(foe.position()); if (since > 120 && (foe == null || !(foe.getMainHandItem().getItem() instanceof Gun) || distanceToSqr(foe) > 200)) flee(foe == null ? position() : foe.position()); }
			case "fight" -> { if (foe != null) attack(level); else calm(); }
			case "dance" -> act("dance");
			case "keep" -> { act("stand"); Player p = level.getNearestPlayer(this, 7); if (p != null) { face(p.position()); } }
			case "patrol" -> patrol();
			default -> { act("stand"); if (tickCount % 90 == getId() % 90) { setYRot(getYRot() + random.nextInt(120) - 60); setYBodyRot(getYRot()); setYHeadRot(getYRot()); } }
		}
	}

	private void go(Vec3 to, double speed) { getMoveControl().setWantedPosition(to.x, to.y, to.z, speed * pace); }

	/** Round the block on the pavement, from corner to corner. */
	private void stroll() {
		if (!dev.phyce.Phyce.isCity(level())) { act("stand"); if (goal == null || distanceToSqr(goal.x, getY(), goal.z) < 2 || since % 200 == 0) goal = position().add(random.nextGaussian() * 9, 0, random.nextGaussian() * 9); go(goal, 0.62); return; }
		act("stand"); double i = Math.floor((getX() + 50) / 100) * 100, j = Math.floor((getZ() + 50) / 100) * 100;
		if (goal == null || distanceToSqr(goal.x, getY(), goal.z) < 3) {
			if (goal != null) block = Math.floorMod(block + (int) way, 4); else { double lx = getX() - i, lz = getZ() - j; block = Math.abs(lx) > Math.abs(lz) ? lx > 0 ? 1 : 3 : lz > 0 ? 2 : 0; }
			double r = 36.2 + (getId() % 7) * 0.2; double[][] c = {{-r, -r}, {r, -r}, {r, r}, {-r, r}}; goal = new Vec3(i + c[block][0], getY(), j + c[block][1]);
		}
		if (random.nextInt(400) == 0) { mood("stand"); return; }
		go(goal, mood.equals("jog") ? 1.35 : 0.62); if (horizontalCollision && random.nextInt(10) == 0) { goal = null; way = -way; }
		if (since > 60 && mood.equals("stand")) mood("stroll");
	}

	private void patrol() {
		ServerPlayer p = level().getNearestPlayer(this, 70) instanceof ServerPlayer q ? q : null; act("stand");
		if (p != null && Town.stars(p) > 0 && !Rules.on("dev.ceasefire") && (distanceToSqr(p) < 1600 || hasLineOfSight(p))) fight(p); else stroll();
	}

	private void attack(ServerLevel level) {
		double d = distanceTo(foe); boolean sees = hasLineOfSight(foe); ItemStack held = getMainHandItem(); Gun gun = held.getItem() instanceof Gun g ? g : null; lookAt(foe, 40, 40);
		double close = gun == null ? 1.6 : 9 + getId() % 6; act(gun == null ? "guard" : sees && d < 40 ? "aim" : "run");
		if (job == Job.COP && Town.stars(foe) == 1 && !(foe.getMainHandItem().getItem() instanceof Gun)) { close = 1.2; if (d < 2 && foe instanceof ServerPlayer p && p.getDeltaMovement().horizontalDistanceSqr() < 0.002) { Town.bust(p); calm(); return; } }
		if (d > close || !sees) { if (tickCount % 10 == 0 || getNavigation().isDone()) getNavigation().moveTo(foe, 1.45 * pace); } else { getNavigation().stop(); if (gun != null && tickCount % 60 < 20) getMoveControl().strafe(0, (getId() & 1) == 0 ? 0.4f : -0.4f); }
		if (shot > 0) { shot--; return; }
		if (gun != null && sees && d < 45 && !Rules.on("dev.ceasefire")) { gun.shoot(level, this, held, foe.getBoundingBox().getCenter().subtract(getEyePosition()).normalize(), 0.045 + Math.min(0.05, d * 0.0015)); shot = (int) Math.max(6, 1200 / gun.stats(held).rpm() * 2.2 + random.nextInt(8)); }
		else if (gun == null && d < 2.2) { swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); foe.hurtServer(level, damageSources().mobAttack(this), held.isEmpty() ? 1.6f : 4); shot = 16 + random.nextInt(10); }
		if (job == Job.PASSER && since > 400) flee(foe.position());
		if (job == Job.GANG && d > 70) calm();
	}

	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (job == Job.WIZARD) { level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 40, 0.3, 0.8, 0.3, 0.02); discard(); return true; }
		if (Rules.on("dev.oneHit") && source.getEntity() instanceof Player) amount = 1000;
		boolean was = isAlive(), hit = super.hurtServer(level, source, amount); if (!hit) return false;
		Vec3 from = source.getSourcePosition() == null ? position() : source.getSourcePosition(); Gore.hit(level, this, from, amount);
		if (source.getEntity() instanceof LivingEntity who && who != this) {
			boolean fists = !(who.getMainHandItem().getItem() instanceof Gun); Town.crime(who, this, was && !isAlive(), fists);
			if (isAlive()) {
				if (who instanceof Player && Rules.on("dev.superPunch") && fists) { Vec3 d = position().subtract(who.position()).multiply(1, 0, 1).normalize(); setDeltaMovement(d.x * 2.4, 1.1, d.z * 2.4); needsSync = true; fall(6); }
				else if (fists && random.nextInt(4) == 0 || !fists && random.nextDouble() < 0.12 * Rules.num("people.react")) fall(3.5);
				if (job != Job.PASSER) fight(who); else if (fists && random.nextDouble() < Rules.num("people.fight")) fight(who); else if (!mood.equals("fight")) flee(who.position());
			}
		}
		if (!isAlive() && Rules.on("gore.on") && Rules.on("gore.limbs") && (source.is(DamageTypeTags.IS_EXPLOSION) || amount * (0.4 + Rules.num("gore.ease")) > 9)) { entityData.set(LOST, source.is(DamageTypeTags.IS_EXPLOSION) ? 1 + random.nextInt(30) : 1 << random.nextInt(5)); Gore.chunks(level, position().add(0, 1, 0), source.is(DamageTypeTags.IS_EXPLOSION) ? 10 : 4); }
		return true;
	}

	/** Bodies lie where they fell for a while. */
	@Override protected void tickDeath() { act("down"); if (++deathTime >= 200 && !level().isClientSide()) discard(); }
	@Override public void die(DamageSource source) { super.die(source); act("down"); if (level() instanceof ServerLevel l) { Gore.pool(l, position()); if (source.getEntity() instanceof ServerPlayer p) { if (Rules.on("dev.vampire")) p.heal(6); if (job == Job.GANG) Town.money(p, 10 + random.nextInt(40)); } } }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PLAYER_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.PLAYER_DEATH; }
	@Override public float getVoicePitch() { return (kind().startsWith("f") || Mth.positiveModulo(getId(), 2) == 0 ? 1.25f : 0.9f) + random.nextFloat() * 0.1f; }
}
