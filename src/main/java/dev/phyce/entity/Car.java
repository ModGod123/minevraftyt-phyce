package dev.phyce.entity;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.play.*;
import java.util.*;
import java.util.function.DoubleConsumer;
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
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

/** Any of the 42. Whoever sits at the wheel drives it on their own computer, the way boats work; the city's drivers drive on the server. */
public class Car extends VehicleEntity {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Car.class, EntityDataSerializers.STRING), TUNE = SynchedEntityData.defineId(Car.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT), DENTS = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT), LOST = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT), TILT = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(Car.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> BURNS = SynchedEntityData.defineId(Car.class, EntityDataSerializers.BOOLEAN), SIREN = SynchedEntityData.defineId(Car.class, EntityDataSerializers.BOOLEAN);
	public static final Map<String, JsonObject> SPECS = new LinkedHashMap<>();
	private static double fastest, fastestHyper;
	static { for (JsonElement v : Data.read("vehicles").getAsJsonObject().getAsJsonArray("vehicles")) { JsonObject o = v.getAsJsonObject(); SPECS.put(o.get("id").getAsString(), o); if (hyper(o)) fastestHyper = Math.max(fastestHyper, o.get("top").getAsDouble()); else fastest = Math.max(fastest, o.get("top").getAsDouble()); } }
	private static boolean hyper(JsonObject o) { return o.get("notes").toString().contains("hyper"); }

	public static final int FRONT = 0, REAR = 1, LEFT = 2, RIGHT = 3, ROOF = 4;
	/** What can come off, in the order of the bits of {@link #lost()}; wheels are the last four. */
	public static final List<String> PARTS = List.of("hood", "trunk", "front", "rear", "doorL", "doorR", "mirrorL", "mirrorR", "glass", "wheel0", "wheel1", "wheel2", "wheel3");
	/** The client hears here how hard the car it drives ran into something. */
	public static DoubleConsumer hit = f -> {};
	/** Whether the driver at this computer holds the sprint key. Minecraft itself never lets a rider sprint. */
	public static java.util.function.BooleanSupplier push = () -> false;

	/** Blocks a tick along where it points, and sideways while it slides. */
	private double speed, slide, pace;
	private Vec3 shove = Vec3.ZERO;
	/** Nitro left, 0 to 1. */
	public double nitro = 1; public boolean blowing;
	/** For the picture only: how far the wheels have rolled, how far they are turned, and how the body leans on its springs. */
	public float roll, rollO, steer, steerO, sway, swayO, dive, diveO;
	/** A bike standing on one wheel: degrees up at the front, or at the back below zero. */
	public float rear, rearO;
	private double wasSpeed; private int burning, sore;
	/** Somebody asked for this one, so the city doesn't take it away. */
	public boolean wanted;

	public Car(EntityType<? extends Car> type, Level level) { super(type, level); }

	public Car set(String kind, int paint) { entityData.set(KIND, kind); entityData.set(PAINT, paint); refreshDimensions(); return this; }
	public String kind() { return entityData.get(KIND); }
	public int paint() { return entityData.get(PAINT); }
	public void paint(int color) { entityData.set(PAINT, color); }
	private double spec(String k) { return SPECS.get(kind()).get(k).getAsDouble(); }
	public JsonObject info() { return Kit.MODELS.getAsJsonObject("vehicle/" + kind()).getAsJsonObject("info"); }
	public boolean bike() { return SPECS.get(kind()).get("notes").toString().contains("motorbike"); }
	public float health() { return entityData.get(HEALTH); }
	public int lost() { return entityData.get(LOST); }
	public boolean burns() { return entityData.get(BURNS); }
	public boolean siren() { return entityData.get(SIREN); }
	/** 0 on its wheels, 1 on its side, 2 on its roof. */
	public int tilt() { return entityData.get(TILT); }
	/** How far one side is pushed in, 0 to 1. */
	public float dent(int side) { return (entityData.get(DENTS) >> side * 5 & 31) / 31f; }
	public int dents() { return entityData.get(DENTS); }
	/** The table's top speed becomes at most 35 blocks a second for ordinary cars and 60 for hyper cars. */
	private double top() { return (hyper(SPECS.get(kind())) ? spec("top") / fastestHyper * 3 : spec("top") / fastest * 1.75) * tune("top"); }
	public double kmh() { return Math.abs(isLocalInstanceAuthoritative() ? speed : pace) / (top() / tune("top")) * spec("top"); }
	public double pace() { return pace; }

	// What the tuning shop did

	private String read; private JsonObject tuned = new JsonObject();
	public JsonObject tuned() { String s = entityData.get(TUNE); if (!s.equals(read)) { read = s; tuned = JsonParser.parseString(s).getAsJsonObject(); } return tuned; }
	private static final Map<String, Double> STOCK = Map.of("down", 0.0, "height", 0.0, "balance", 0.5);
	public double tune(String k) { return tuned().has(k) ? tuned().get(k).getAsDouble() : STOCK.getOrDefault(k, 1.0); }
	public String fitted(String k, String otherwise) { return tuned().has(k) ? tuned().get(k).getAsString() : otherwise; }
	public boolean hasNitro() { return tuned().has("nitro") && tuned().get("nitro").getAsBoolean(); }
	/** Ranges come from Appendix D6; anything outside them stops at the end. */
	public void tune(String k, JsonElement v) {
		JsonObject t = tuned().deepCopy(), v2 = Data.read("vehicles").getAsJsonObject().getAsJsonObject("tuning"); if (v == null || v.isJsonNull()) t.remove(k);
		else if (v2.has(k)) t.addProperty(k, Goods.clamp(v.getAsDouble(), v2.getAsJsonArray(k).get(0).getAsDouble(), v2.getAsJsonArray(k).get(1).getAsDouble())); else if (Set.of("drive", "nitro", "assist", "wheels", "glow").contains(k)) t.add(k, v); else return;
		entityData.set(TUNE, t.toString());
	}
	public void setup(JsonObject changes) { entityData.set(TUNE, "{}"); for (var e : changes.entrySet()) tune(e.getKey(), e.getValue()); }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(KIND, "sedan").define(PAINT, 0xffffff).define(TUNE, "{}").define(DENTS, 0).define(LOST, 0).define(TILT, 0).define(HEALTH, 1f).define(BURNS, false).define(SIREN, false); }
	@Override public void onSyncedDataUpdated(EntityDataAccessor<?> what) { super.onSyncedDataUpdated(what); if (KIND.equals(what)) refreshDimensions(); }
	@Override protected void addAdditionalSaveData(ValueOutput out) { out.putString("kind", kind()); out.putInt("paint", paint()); out.putString("tune", tuned().toString()); out.putInt("dents", dents()); out.putInt("lost", lost()); out.putFloat("health", health()); out.putBoolean("wanted", wanted); }
	@Override protected void readAdditionalSaveData(ValueInput in) {
		String k = in.getStringOr("kind", "sedan"); set(SPECS.containsKey(k) ? k : "sedan", in.getIntOr("paint", 0xffffff)); entityData.set(DENTS, in.getIntOr("dents", 0)); entityData.set(LOST, in.getIntOr("lost", 0)); entityData.set(HEALTH, in.getFloatOr("health", 1)); wanted = in.getBooleanOr("wanted", true);
		try { setup(JsonParser.parseString(in.getStringOr("tune", "{}")).getAsJsonObject()); } catch (RuntimeException e) { entityData.set(TUNE, "{}"); }
	}
	// shortcut: Minecraft's boxes are square and don't turn, so a long car's ends pass through things until it gets its own collision
	@Override public EntityDimensions getDimensions(Pose pose) { return SPECS.containsKey(kind()) ? EntityDimensions.scalable((float) Math.max(0.8, spec("width") * 1.05), (float) spec("height")) : super.getDimensions(pose); }

	/** The city makes its own traffic again next time. */
	@Override public boolean shouldBeSaved() { return wanted && super.shouldBeSaved(); }
	@Override public boolean isPickable() { return !isRemoved(); }
	@Override public boolean canBeCollidedWith(Entity other) { return !(other instanceof Folk); }
	@Override public boolean isPushable() { return true; }
	@Override public void push(Entity other) {}
	@Override public float maxUpStep() { return 1.05f; }
	@Override protected double getDefaultGravity() { return 0.06 * Rules.num("dev.gravity"); }
	@Override protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }
	@Override protected Item getDropItem() { return Kit.ITEMS.get("vehicle_" + kind()); }
	@Override public ItemStack getPickResult() { ItemStack s = new ItemStack(getDropItem()); s.set(Kit.PAINT, paint()); return s; }

	// Getting in and out

	/** Takes the wheel. Whoever sits there now is put out on the street. */
	public boolean enter(ServerPlayer p) {
		if (getFirstPassenger() instanceof Folk f) { boolean cop = f.job == Folk.Job.COP || f.job == Folk.Job.SWAT; f.stopRiding(); f.act("stand"); if (cop) f.fight(p); else f.flee(position()); Town.trouble(p, 0.8); }
		target = null; entityData.set(SIREN, false); wanted = true; return p.startRiding(this);
	}
	@Override public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
		if (p.isSecondaryUseActive()) return InteractionResult.PASS;
		return level().isClientSide() ? InteractionResult.SUCCESS : enter((ServerPlayer) p) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}
	@Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < 2; }
	@Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger(); }

	/** Where the kit says the driver and the passenger sit. The model faces -z, Minecraft's 0 degrees faces +z. */
	@Override protected Vec3 getPassengerAttachmentPoint(Entity who, EntityDimensions d, float scale) {
		JsonArray s = info().getAsJsonObject("seats").getAsJsonArray(getPassengers().indexOf(who) > 0 ? "passenger" : "driver");
		// The original's driver looks from just behind and above the wheel, with the roof 0.17 over his eyes.
		if (who instanceof Player && !bike() && getPassengers().indexOf(who) == 0 && info().has("steeringAt")) {
			JsonArray w = info().getAsJsonArray("steeringAt"); boolean open = java.util.Set.of("roadster", "buggy", "mantis").contains(kind()); double eye = Math.min(spec("height") - (open ? 0 : 0.17), w.get(1).getAsDouble() + (open ? 0.455 : 0.375));
			return new Vec3(-w.get(0).getAsDouble(), eye - 1.62 + who.getVehicleAttachmentPoint(this).y, -w.get(2).getAsDouble() - 0.31).yRot((float) Math.toRadians(-getYRot()));
		}
		// The kit measures where you sit. Minecraft moves your feet: eyes are 1.62 above them, hips 0.75.
		double feet = s.get(1).getAsDouble() + Math.sin(Math.toRadians(Math.abs(rear))) * 0.5 - (bike() ? 0.75 : 1.07) + who.getVehicleAttachmentPoint(this).y;
		return new Vec3(-s.get(0).getAsDouble(), feet, -s.get(2).getAsDouble()).yRot((float) Math.toRadians(-getYRot()));
	}
	@Override protected void positionRider(Entity who, Entity.MoveFunction move) { super.positionRider(who, move); if (who instanceof Folk f) { f.setYRot(getYRot()); f.setYBodyRot(getYRot()); f.setYHeadRot(getYRot()); } }

	// Every tick

	@Override public void tick() {
		if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
		if (getDamage() > 0) setDamage(getDamage() - 1);
		rollO = roll; steerO = steer; swayO = sway; diveO = dive; rearO = rear; double fromX = getX(), fromZ = getZ(); float yaw = getYRot();
		super.tick();
		if (isLocalInstanceAuthoritative()) {
			drive(); double before = Math.hypot(getDeltaMovement().x, getDeltaMovement().z), fell = getDeltaMovement().y; boolean air = !onGround(); move(MoverType.SELF, getDeltaMovement());
			if (horizontalCollision) { if (before > 0.18) { double f = before; if (level() instanceof ServerLevel l) crash(l, position().add(getDeltaMovement().scale(4).add(nose())), f * 3, null); else hit.accept(f * 3); } speed *= before > 0.18 ? -Rules.num("crash.elastic") : 0.35; slide = 0; shove = Vec3.ZERO; }
			if (air && onGround() && fell < -0.75) { if (level() instanceof ServerLevel l) crash(l, position(), -fell * 1.6, null); else hit.accept(-fell * 1.6); }
		} else setDeltaMovement(Vec3.ZERO);
		double a = Math.toRadians(getYRot()), gone = (getX() - fromX) * -Math.sin(a) + (getZ() - fromZ) * Math.cos(a);
		pace += (Math.hypot(getX() - fromX, getZ() - fromZ) - pace) * 0.4;
		roll += (float) (gone / info().get("wheelRadius").getAsFloat());
		float turned = Mth.wrapDegrees(getYRot() - yaw), want = Math.abs(gone) > 0.02 ? Math.clamp((float) (turned / gone) * 2.2f, -34f, 34f) : getControllingPassenger() instanceof Player p ? -p.xxa * 30 : 0;
		steer += (want - steer) * 0.35f;
		float soft = (float) (1 / (tune("stiff") * 1.0)), settle = (float) Math.clamp(0.3 * tune("damp"), 0.08, 0.7); boolean bike = bike();
		sway += ((bike ? Math.clamp(turned * 9f, -42f, 42f) : Math.clamp(-turned * (float) Math.abs(gone) * 1.6f * soft, -7f, 7f)) - sway) * settle; dive += (Math.clamp((float) (gone - wasSpeed) * 70 * soft, -6f, 6f) - dive) * settle; wasSpeed = gone;
		boolean one = bike && onGround() && isLocalInstanceAuthoritative() && push.getAsBoolean() && getControllingPassenger() instanceof Player p && Math.abs(p.zza) > 0.1; rear += ((!one || Math.abs(gone) < 0.08 ? 0 : ((Player) getControllingPassenger()).zza > 0 ? 34 : -20) - rear) * 0.12f;
		if (level() instanceof ServerLevel l) serve(l); else if (level().isClientSide()) show();
	}
	private Vec3 nose() { double a = Math.toRadians(getYRot()); return new Vec3(-Math.sin(a), 0, Math.cos(a)); }

	private void serve(ServerLevel level) {
		if (sore > 0) sore--;
		if (kmh() > 15) runOver(level);
		if (pace > 0.12) ram(level);
		if (Rules.on("dev.field") && getControllingPassenger() instanceof Player) for (Car c : level.getEntitiesOfClass(Car.class, getBoundingBox().inflate(9), c -> c != this)) { Vec3 d = c.position().subtract(position()).multiply(1, 0, 1); if (d.lengthSqr() > 0.01) c.jolt(d.normalize().scale(0.35)); }
		if (burns() && ++burning > 110) blow(null);
		if (siren() && tickCount % 24 == 0) level.playSound(null, blockPosition(), tickCount % 48 == 0 ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.NEUTRAL, 1.6f, tickCount % 48 == 0 ? 1.2f : 0.9f);
		if (tickCount % 20 == 0 && getY() < level().getMinY()) discard();
	}

	/** Smoke, fire and the flame of the nitro. */
	private void show() {
		var r = random; Vec3 n = nose(), front = position().add(n.scale(spec("length") * 0.38)).add(0, spec("height") * 0.6, 0);
		if (health() < 0.4 && r.nextFloat() < 0.7 - health()) level().addParticle(health() < 0.2 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, front.x + r.nextGaussian() * 0.25, front.y, front.z + r.nextGaussian() * 0.25, 0, 0.06, 0);
		if (burns()) for (int i = 0; i < 4; i++) level().addParticle(ParticleTypes.FLAME, front.x + r.nextGaussian() * 0.4, front.y + r.nextDouble() * 0.3, front.z + r.nextGaussian() * 0.4, 0, 0.05, 0);
		if (blowing) { Vec3 back = position().subtract(n.scale(spec("length") * 0.52)).add(0, 0.35, 0); for (int i = 0; i < 3; i++) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, back.x, back.y, back.z, -n.x * 0.2 + r.nextGaussian() * 0.02, 0, -n.z * 0.2 + r.nextGaussian() * 0.02); }
		if (Math.abs(slide) > 0.09 && onGround()) { Vec3 back = position().subtract(n.scale(spec("length") * 0.35)); level().addParticle(ParticleTypes.CLOUD, back.x + r.nextGaussian() * 0.5, back.y + 0.1, back.z + r.nextGaussian() * 0.5, 0, 0.02, 0); }
	}

	private void drive() {
		double gas = 0, wheel = 0; boolean brake = false, boost = false, lift = false;
		if (getControllingPassenger() instanceof Player p) { gas = Math.clamp(p.zza, -1f, 1f); wheel = Math.clamp(p.xxa, -1f, 1f); brake = p.isJumping(); boost = push.getAsBoolean(); lift = brake; }
		else if (driven() && !level().isClientSide()) { double[] w = brain(); gas = w[0]; wheel = w[1]; brake = w[2] > 0; }
		else if (level().isClientSide()) return;
		boolean hover = Rules.on("dev.hover") && getControllingPassenger() instanceof Player; if (hover) brake = false;
		if (tilt() > 0 && !hover) { gas = wheel = 0; speed *= 0.9; }
		int wheels = Integer.bitCount(lost() >> 9); double weak = Rules.on("crash.engine") ? 0.25 + 0.75 * health() : 1; if (health() <= 0) gas = 0;
		blowing = boost && gas > 0 && (Rules.on("dev.nitro") || hasNitro() && nitro > 0); if (blowing && !Rules.on("dev.nitro")) nitro = Math.max(0, nitro - 0.008); else nitro = Math.min(1, nitro + 0.0015);
		double top = top() * (blowing ? 1.35 : 1) * weak * (wheels > 0 ? 0.35 : 1), weight = tune("weight"), pull = Math.min(0.07, spec("torque") * 24 / spec("mass") / 400 * tune("power") / weight) * (blowing ? 2.6 : 1) * weak, down = 1 + tune("down") * Math.min(1, Math.abs(speed)) * 0.08;
		double grip = spec("grip") * tune("grip") * Rules.num("dev.grip") * down * (fitted("drive", "").equals("all") ? 1.12 : 1) * (fitted("assist", "true").equals("false") ? 0.8 : 1), stop = 0.04 * grip * tune("brake"); String drive = fitted("drive", spec2("drive"));
		if (gas > 0) speed += speed < 0 ? 0.035 : pull * Math.max(0, 1 - Math.pow(speed / top, 2)) * gas;
		else if (gas < 0) speed -= speed > 0 ? Math.min(speed, stop) : speed > -0.35 ? pull * 0.6 : 0;
		else speed *= 0.985;
		if (speed > top) speed *= 0.97; if (brake) speed *= 0.95;
		if (Math.abs(speed) < 0.002) speed = 0;
		// Turns tighter when slow. Pulling the handbrake, or too much speed, lets the back slide; so does power on the rear wheels.
		double turn = wheel * Math.clamp(speed * 9, -1.0, 1.0) * (4.6 / (1 + Math.abs(speed) * 2.4)) * tune("steer") * (brake ? 1.5 : 1) / (1 + Math.abs(rear) * 0.03) + (wheels > 0 ? Math.sin(tickCount * 0.4) * Math.abs(speed) : 0);
		setYRot((float) (getYRot() - turn));
		slide += Math.toRadians(turn) * speed * (brake ? 0.9 * (1.5 - tune("balance")) : 0.35 + (drive.equals("rear") && gas > 0 ? 0.25 : 0)); slide *= brake ? 0.93 : Math.max(0.3, 1 - 0.35 * grip);
		double a = Math.toRadians(getYRot()), fall = onGround() && getDefaultGravity() >= 0 && getDeltaMovement().y <= 0 ? -0.08 : getDeltaMovement().y - getDefaultGravity();
		if (hover) fall = lift ? 0.32 : -0.04;
		setDeltaMovement(-Math.sin(a) * speed + Math.cos(a) * slide + shove.x, isInWater() ? -0.05 : fall + shove.y, Math.cos(a) * speed + Math.sin(a) * slide + shove.z);
		shove = new Vec3(shove.x * 0.86, 0, shove.z * 0.86); if (shove.horizontalDistanceSqr() < 1e-4) shove = Vec3.ZERO;
		if (isInWater()) speed *= 0.9;
	}
	private String spec2(String k) { return SPECS.get(kind()).get(k).getAsString(); }

	/** Thrown aside or into the air. The one who is driving has to be told; see the "jolt" message. */
	public void jolt(Vec3 by) { shove = shove.add(by); if (by.y != 0) setOnGround(false); if (getControllingPassenger() instanceof ServerPlayer p) { JsonObject o = new JsonObject(); o.addProperty("x", by.x); o.addProperty("y", by.y); o.addProperty("z", by.z); net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, dev.phyce.Msg.of("jolt", o)); } }

	// Breaking

	private boolean proof() { return Rules.on("dev.carProof") && getControllingPassenger() instanceof Player; }

	/** Something met this car there, that hard: 1 is running into a wall at town speed, 5 is the end of most cars. */
	public void crash(ServerLevel level, Vec3 from, double force, Entity by) {
		if (proof() || !Rules.on("crash.on") || isRemoved()) return;
		Vec3 d = from.subtract(position()), n = nose(); double along = d.x * n.x + d.z * n.z, across = d.x * -n.z + d.z * n.x; int side = d.y > spec("height") * 0.9 && Math.hypot(along, across) < 1 ? ROOF : Math.abs(along) / spec("length") > Math.abs(across) / spec("width") * 0.8 ? along > 0 ? FRONT : REAR : across > 0 ? RIGHT : LEFT;
		double bend = force * 0.16 * Rules.num("crash.soft") / Rules.num("crash.resist"); dent(side, bend * (side == ROOF ? Rules.num("crash.cabin") * 2 : 1)); if (side < ROOF) for (int next : side < LEFT ? new int[] {LEFT, RIGHT} : new int[] {FRONT, REAR}) dent(next, bend * 0.16 * Rules.num("crash.spread")); double broken = force * 0.055 * Rules.num("crash.fragile") / Rules.num("crash.resist"); entityData.set(HEALTH, (float) Math.max(0, health() - broken));
		double chance = (dent(side) - 0.3) * Rules.num("crash.fragile"); int lost = lost();
		if (Rules.on("crash.glass") && force > 1.4 / Rules.num("crash.fragile") && (lost & 1 << 8) == 0) { lost |= 1 << 8; level.playSound(null, blockPosition(), SoundEvents.GLASS.breakSound().get().value(), SoundSource.NEUTRAL, 1.2f, 0.8f); level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState()), getX(), getY() + spec("height") * 0.8, getZ(), 30, 0.6, 0.2, 0.6, 0.15); }
		if (Rules.on("crash.parts")) for (int i : new int[][] {{0, 2}, {1, 3}, {4, 6}, {5, 7}, {}}[side]) if ((lost & 1 << i) == 0 && random.nextDouble() < chance) { lost |= 1 << i; loose(level, i); }
		if (Rules.on("crash.wheels") && random.nextDouble() < chance * 0.5) { int w = side == FRONT ? random.nextInt(2) : side == REAR ? 2 + random.nextInt(2) : side == LEFT ? random.nextInt(2) * 2 : 1 + random.nextInt(2) * 2; if ((lost & 1 << 9 + w) == 0) { lost |= 1 << 9 + w; loose(level, 9 + w); } }
		entityData.set(LOST, lost);
		int sparks = (int) (8 * force * Rules.num("crash.sparks")); if (sparks > 0) level.sendParticles(ParticleTypes.CRIT, from.x, getY() + 0.5, from.z, Math.min(60, sparks), 0.3, 0.3, 0.3, 0.5);
		level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, (float) Math.min(1.5, force * 0.4), 0.7f + random.nextFloat() * 0.3f);
		if (force > 1.2 && Rules.num("crash.hurt") > 0) for (Entity e : getPassengers()) e.hurtServer(level, damageSources().flyIntoWall(), (float) ((force - 1) * 1.6 * Rules.num("crash.hurt")));
		if (force > 3.2 && !bike() && tilt() == 0 && random.nextInt(3) == 0) entityData.set(TILT, 1 + random.nextInt(2)); if (bike() && force > 1.1) for (Entity e : List.copyOf(getPassengers())) { e.stopRiding(); e.push(getDeltaMovement().add(0, 0.5, 0)); if (e instanceof Folk f) f.fall(4); }
		if (health() <= 0.05 && Rules.on("crash.fire") && !burns()) entityData.set(BURNS, true);
		if (driven() && force > 1.6) shaken = 60;
	}
	public void dent(int side, double by) { int now = entityData.get(DENTS), was = now >> side * 5 & 31, next = (int) Math.clamp(Math.round(was + by * 31), 0L, 31L); entityData.set(DENTS, now & ~(31 << side * 5) | next << side * 5); }
	/** What came off tumbles away. */
	private void loose(ServerLevel level, int part) { Debris d = new Debris(Kit.DEBRIS, level); d.set(kind(), PARTS.get(part), paint()); d.snapTo(getX(), getY() + spec("height") * 0.7, getZ(), getYRot(), 0); d.setDeltaMovement(getDeltaMovement().scale(0.5).add(random.nextGaussian() * 0.12, 0.25 + random.nextDouble() * 0.15, random.nextGaussian() * 0.12)); level.addFreshEntity(d); }

	public void repair() { entityData.set(DENTS, 0); entityData.set(LOST, 0); entityData.set(HEALTH, 1f); entityData.set(BURNS, false); burning = 0; upright(); nitro = 1; }
	public void upright() { entityData.set(TILT, 0); }
	public void tip(int how) { entityData.set(TILT, how); }

	public void blow(Entity by) {
		if (isRemoved() || !(level() instanceof ServerLevel level)) return;
		List<Entity> in = List.copyOf(getPassengers()); ejectPassengers(); for (Entity e : in) e.hurtServer(level, damageSources().explosion(this, by), Rules.on("dev.god") && e instanceof Player ? 0 : 14); for (int i : new int[] {0, 1, 4, 5, 9, 10, 11, 12}) if ((lost() & 1 << i) == 0) loose(level, i);
		discard(); Boom.at(level, by, position().add(0, 0.6, 0), 3.4);
	}

	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (isRemoved() || proof()) return false;
		if (source.getEntity() instanceof Player p && (p.isCreative() && p.getMainHandItem().isEmpty())) { discard(); return true; }
		Vec3 from = source.getSourcePosition(); if (source.getEntity() instanceof Player p && Rules.on("dev.superPunch") && !(p.getMainHandItem().getItem() instanceof Gun)) { Vec3 d = position().subtract(p.position()).multiply(1, 0, 1).normalize(); jolt(new Vec3(d.x * 1.9, 0.75, d.z * 1.9)); }
		if (!source.is(DamageTypeTags.IS_EXPLOSION)) crash(level, from == null ? position() : from, amount * 0.09, source.getEntity()); if (health() <= 0.05 && burns() && source.is(DamageTypeTags.IS_EXPLOSION)) burning = 100; return true;
	}

	private void runOver(ServerLevel level) {
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.4), x -> !hasPassenger(x) && x.isAlive() && !x.isPassenger())) {
			Player p = getControllingPassenger() instanceof Player q ? q : null; e.hurtServer(level, p == null ? damageSources().generic() : damageSources().playerAttack(p), (float) (pace * 22)); if (p != null && e instanceof Folk) Town.trouble(p, 1.2);
			e.push(nose().scale(pace * 0.9).add(0, 0.3, 0)); if (e instanceof Folk f) f.fall(4);
		}
	}
	/** Pushes whatever car is in the way, and both are the worse for it. */
	private void ram(ServerLevel level) {
		if (sore > 0) return; Vec3 way = driven() || getControllingPassenger() != null ? nose().scale(Math.signum(speed == 0 ? 1 : speed)) : nose();
		for (Car c : level.getEntitiesOfClass(Car.class, getBoundingBox().inflate(0.35).expandTowards(way.scale(0.8)), c -> c != this && !hasPassenger(c))) {
			double ratio = Math.clamp(spec("mass") * tune("weight") / (c.spec("mass") * c.tune("weight")), 0.2, 4.0), f = pace; c.jolt(way.scale(Math.min(1.2, f * ratio * 0.8 * Rules.num("crash.shove"))).add(0, f > 0.8 ? 0.15 : 0, 0)); Vec3 middle = position().add(c.position()).scale(0.5);
			c.crash(level, middle, f * 2.4 * Math.sqrt(ratio), this); crash(level, middle, f * 1.6 / Math.sqrt(ratio), c); sore = c.sore = 12; if (getControllingPassenger() instanceof ServerPlayer p && c.chasing()) Town.trouble(p, 0.4); return;
		}
	}

	// The city's drivers

	private LivingEntity target; private int shaken, stuck, waited;
	private int[] way; private Vec3 aim; private boolean turning;

	/** Puts somebody at the wheel. With a target they are police, and come for them. */
	public void driver(LivingEntity target) {
		ServerLevel level = (ServerLevel) level(); this.target = target; Folk f = new Folk(Kit.FOLK, level); if (target != null) f.as(kind().equals("swat") ? Folk.Job.SWAT : Folk.Job.COP, -1, kind().equals("swat") ? "swat" : "cop"); else f.as(Folk.Job.PASSER, -1, Town.passer(random));
		f.snapTo(getX(), getY(), getZ(), getYRot(), 0); level.addFreshEntity(f); f.startRiding(this, true, false); entityData.set(SIREN, target != null);
	}
	/** Somebody of the city is driving it. */
	public boolean driven() { return getFirstPassenger() instanceof Folk f && f.isAlive(); }
	public boolean chasing() { return target != null && driven(); }

	@Override public void remove(RemovalReason why) { if (!level().isClientSide() && why.shouldDestroy()) for (Entity e : List.copyOf(getPassengers())) if (e instanceof Folk) e.discard(); super.remove(why); }

	private static boolean road(int cx, int cz, int dx, int dz) { int x = cx + dx * 100, z = cz + dz * 100; return Math.abs(x) <= 750 && Math.abs(z) <= 750 && !(z == 50 && cz == 50 && Math.abs(x) == 50 && Math.abs(cx) == 50); }
	/** Green for one direction, then for the other. */
	public static boolean green(long time, boolean alongX) { return Math.floorMod(time, 360) < 160 == alongX && Math.floorMod(time, 180) < 160; }

	/** Gas, wheel (left is 1) and handbrake. */
	private double[] brain() {
		double cruise = Rules.on("dev.rush") ? 0.95 : target != null ? 1.05 : 0.42 + (getId() % 5) * 0.03;
		if (Rules.on("dev.freezeTraffic") && target == null) { speed *= 0.8; return new double[] {0, 0, 1}; }
		if (shaken > 0) { shaken--; return new double[] {0, 0, 1}; }
		if (target != null && (target.isRemoved() || Town.stars(target) == 0)) { target = null; entityData.set(SIREN, false); }
		if (target != null) {
			Vec3 d = target.position().subtract(position()); double far = Math.hypot(d.x, d.z);
			if (far < 11 && !(target.getVehicle() instanceof Car)) { if (Math.abs(speed) < 0.1 && getFirstPassenger() instanceof Folk f) { f.stopRiding(); f.fight(target); } return new double[] {speed > 0.05 ? -1 : 0, 0, 1}; }
			boolean clear = far < 45 && level().clip(new net.minecraft.world.level.ClipContext(position().add(0, 1, 0), target.position().add(0, 1, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
			if (clear) { way = null; return toward(target.position(), cruise); }
		}
		if (way == null || aim == null) join();
		if (Math.hypot(aim.x - getX(), aim.z - getZ()) < (turning ? 4 : 3 + pace * 4)) next();
		double left = Math.hypot(aim.x - getX(), aim.z - getZ()), want = turning ? 0.24 : cruise;
		if (!turning && left < 26 && target == null && !Rules.on("dev.rush")) { want = Math.min(want, 0.24 + left * 0.012); if (!green(level().getGameTime(), way[0] != 0)) want = Math.min(want, Math.max(0, (left - 5) * 0.03)); }
		if (!Rules.on("dev.rush")) want = Math.min(want, room(want));
		if (Math.abs(speed) < 0.02 && want > 0.1 && ++stuck > 160) { stuck = 0; way = null; if (level().getNearestPlayer(this, 45) == null) { discard(); return new double[3]; } speed = -0.3; return new double[] {-1, 0.6, 0}; } else if (Math.abs(speed) > 0.05) stuck = 0;
		// On a long street follow the lane, not the far end of it.
		Vec3 to = aim; if (!turning && left > 14) { double[] lane = {aim.x - way[0] * (left - 12), aim.z - way[1] * (left - 12)}; to = new Vec3(way[0] != 0 ? getX() + way[0] * 12 : lane[0], getY(), way[1] != 0 ? getZ() + way[1] * 12 : lane[1]); if (way[0] != 0) to = new Vec3(to.x, to.y, aim.z); else to = new Vec3(aim.x, to.y, to.z); }
		return toward(to, want);
	}

	private double[] toward(Vec3 to, double want) {
		double yaw = Math.toDegrees(Math.atan2(-(to.x - getX()), to.z - getZ())), off = Mth.wrapDegrees(yaw - getYRot()); if (Math.abs(off) > 60) want = Math.min(want, 0.25);
		return new double[] {speed < want - 0.02 ? 1 : speed > want + 0.03 ? -1 : 0.3, Math.clamp(-off / 14, -1, 1), 0};
	}

	/** Picks up the street it stands on. */
	private void join() {
		int cx = (int) Math.floor(getX() / 100) * 100 + 50, cz = (int) Math.floor(getZ() / 100) * 100 + 50; Vec3 n = nose(); boolean alongX = Math.abs(getZ() - cz) < 10 && (Math.abs(getX() - cx) >= 10 || Math.abs(n.x) > Math.abs(n.z));
		way = alongX ? new int[] {n.x >= 0 ? 1 : -1, 0} : new int[] {0, n.z >= 0 ? 1 : -1}; turning = false;
		int x = alongX ? (int) (way[0] > 0 ? Math.ceil((getX() - 50) / 100) : Math.floor((getX() - 50) / 100)) * 100 + 50 : cx, z = alongX ? cz : (int) (way[1] > 0 ? Math.ceil((getZ() - 50) / 100) : Math.floor((getZ() - 50) / 100)) * 100 + 50; at = new int[] {x, z}; aim = lane(x, z, way, -13);
	}
	private int[] at = new int[2];
	private Vec3 lane(int x, int z, int[] w, double along) { return new Vec3(x + w[0] * along - w[1] * 4.6, getY(), z + w[1] * along + w[0] * 4.6); }

	/** At a crossing it chooses where to go on; past it, it heads for the next one. */
	private void next() {
		if (turning) { turning = false; at = new int[] {at[0] + way[0] * 100, at[1] + way[1] * 100}; aim = lane(at[0], at[1], way, -13); return; }
		List<int[]> can = new ArrayList<>(); for (int[] w : new int[][] {way, {-way[1], way[0]}, {way[1], -way[0]}, way}) if (road(at[0], at[1], w[0], w[1])) can.add(w);
		if (can.isEmpty()) can.add(new int[] {-way[0], -way[1]});
		if (target != null) can.sort(Comparator.comparingDouble(w -> Math.hypot(at[0] + w[0] * 60 - target.getX(), at[1] + w[1] * 60 - target.getZ())));
		way = can.get(target != null ? 0 : random.nextInt(can.size())); turning = true; aim = lane(at[0], at[1], way, 13);
	}

	private double free = 9;
	/** How fast it may go with what is ahead. */
	private double room(double want) {
		if (tickCount % 3 != getId() % 3) return free;
		Vec3 n = nose(), from = position().add(0, 0.6, 0); double near = 99, half = spec("length") / 2;
		for (Entity e : level().getEntities(this, getBoundingBox().inflate(1).expandTowards(n.scale(half + 5 + speed * 22)), e -> !hasPassenger(e) && !e.isPassenger() && (e instanceof Car && !(e == target) || e instanceof LivingEntity))) {
			Vec3 d = e.position().subtract(from); double along = d.x * n.x + d.z * n.z, across = Math.abs(d.x * -n.z + d.z * n.x), body = e instanceof Car c ? c.spec("length") / 2 : 0.4; if (along > 0 && across < spec("width") / 2 + (e instanceof Car c ? c.spec("width") / 2 + 0.2 : 0.8)) near = Math.min(near, along - half - body);
		}
		free = near < 1.6 ? 0 : (near - 1.6) * 0.055 + 0.02; if (free < 0.05 && ++waited > 70) { waited = 0; level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.NEUTRAL, 1.2f, 1.1f); }
		return free;
	}
}
