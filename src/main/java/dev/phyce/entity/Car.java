package dev.phyce.entity;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.play.*;
import java.util.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

/** Any of the 42. Whoever sits at the wheel drives it on their own computer, the way boats work. */
public class Car extends VehicleEntity {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Car.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT);
	private static final Map<String, JsonObject> SPECS = new HashMap<>();
	static { for (JsonElement v : Data.read("vehicles").getAsJsonObject().getAsJsonArray("vehicles")) SPECS.put(v.getAsJsonObject().get("id").getAsString(), v.getAsJsonObject()); }

	/** Blocks a tick along where it points, and sideways while it slides. */
	private double speed, slide;
	/** For the picture only: how far the wheels have rolled, and how far they are turned. */
	public float roll, rollO, steer, steerO;

	public Car(EntityType<? extends Car> type, Level level) { super(type, level); }

	public Car set(String kind, int paint) { entityData.set(KIND, kind); entityData.set(PAINT, paint); refreshDimensions(); return this; }
	public String kind() { return entityData.get(KIND); }
	public int paint() { return entityData.get(PAINT); }
	private double spec(String k) { return SPECS.get(kind()).get(k).getAsDouble(); }
	public JsonObject info() { return Kit.MODELS.getAsJsonObject("vehicle/" + kind()).getAsJsonObject("info"); }
	public double kmh() { return Math.abs(speed) * 72; }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(KIND, "sedan"); b.define(PAINT, 0xffffff); }
	@Override public void onSyncedDataUpdated(EntityDataAccessor<?> what) { super.onSyncedDataUpdated(what); if (KIND.equals(what)) refreshDimensions(); }
	@Override protected void addAdditionalSaveData(ValueOutput out) { out.putString("kind", kind()); out.putInt("paint", paint()); }
	@Override protected void readAdditionalSaveData(ValueInput in) { String k = in.getStringOr("kind", "sedan"); set(SPECS.containsKey(k) ? k : "sedan", in.getIntOr("paint", 0xffffff)); }
	// shortcut: Minecraft's boxes are square and don't turn, so a long car's ends pass through things until milestone 10 gives it its own collision
	@Override public EntityDimensions getDimensions(Pose pose) { return SPECS.containsKey(kind()) ? EntityDimensions.scalable((float) Math.max(0.8, spec("width") * 1.05), (float) spec("height")) : super.getDimensions(pose); }

	@Override public boolean isPickable() { return !isRemoved(); }
	@Override public boolean canBeCollidedWith(Entity other) { return true; }
	@Override public boolean isPushable() { return true; }
	@Override public float maxUpStep() { return 1.05f; }
	@Override protected double getDefaultGravity() { return 0.06; }
	@Override protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this, 3); }
	@Override protected Item getDropItem() { return Kit.ITEMS.get("vehicle_" + kind()); }
	@Override public ItemStack getPickResult() { ItemStack s = new ItemStack(getDropItem()); s.set(Kit.PAINT, paint()); return s; }

	@Override public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
		if (p.isSecondaryUseActive()) return InteractionResult.PASS;
		return level().isClientSide() ? InteractionResult.SUCCESS : p.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}
	@Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < 2; }
	@Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger(); }

	/** Where the kit says the driver and the passenger sit. The model faces -z, Minecraft's 0 degrees faces +z. */
	@Override protected Vec3 getPassengerAttachmentPoint(Entity who, EntityDimensions d, float scale) {
		JsonArray s = info().getAsJsonObject("seats").getAsJsonArray(getPassengers().indexOf(who) > 0 ? "passenger" : "driver");
		return new Vec3(-s.get(0).getAsDouble(), s.get(1).getAsDouble() - 0.12, -s.get(2).getAsDouble()).yRot((float) Math.toRadians(-getYRot()));
	}
	@Override protected void positionRider(Entity who, Entity.MoveFunction move) { super.positionRider(who, move); }

	@Override public void tick() {
		if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
		if (getDamage() > 0) setDamage(getDamage() - 1);
		rollO = roll; steerO = steer; double fromX = getX(), fromZ = getZ(); float yaw = getYRot();
		super.tick();
		if (isLocalInstanceAuthoritative()) { drive(); move(MoverType.SELF, getDeltaMovement()); if (horizontalCollision) { speed *= 0.35; slide = 0; } }
		else setDeltaMovement(Vec3.ZERO);
		double a = Math.toRadians(getYRot()), gone = (getX() - fromX) * -Math.sin(a) + (getZ() - fromZ) * Math.cos(a);
		roll += (float) (gone / info().get("wheelRadius").getAsFloat());
		float turned = Mth.wrapDegrees(getYRot() - yaw), want = Math.abs(gone) > 0.02 ? Math.clamp((float) (turned / gone) * 2.2f, -34f, 34f) : getControllingPassenger() instanceof Player p ? -p.xxa * 30 : 0;
		steer += (want - steer) * 0.35f;
		if (!level().isClientSide() && kmh() > 15) runOver();
	}

	private void drive() {
		double gas = 0, wheel = 0; boolean brake = false, boost = false;
		if (getControllingPassenger() instanceof Player p) { gas = Math.clamp(p.zza, -1f, 1f); wheel = Math.clamp(p.xxa, -1f, 1f); brake = p.isJumping(); boost = p.isSprinting(); }
		double top = spec("top") / 72, pull = Math.min(0.055, spec("torque") * 24 / spec("mass") / 400) * (boost ? 1.4 : 1), grip = spec("grip");
		if (gas > 0) speed += speed < 0 ? 0.035 : pull * Math.max(0, 1 - Math.pow(speed / top, 2)) * gas;
		else if (gas < 0) speed -= speed > 0 ? 0.04 * grip : speed > -0.35 ? pull * 0.6 : 0;
		else speed *= 0.985;
		if (brake) speed *= 0.95;
		if (Math.abs(speed) < 0.002) speed = 0;
		// Turns tighter when slow. Pulling the handbrake, or too much speed, lets the back slide.
		double turn = wheel * Math.clamp(speed * 9, -1.0, 1.0) * (4.6 / (1 + Math.abs(speed) * 2.4)) * (brake ? 1.5 : 1);
		setYRot((float) (getYRot() - turn));
		slide += Math.toRadians(turn) * speed * (brake ? 0.9 : 0.35); slide *= brake ? 0.93 : 1 - 0.35 * grip;
		double a = Math.toRadians(getYRot()), fall = onGround() ? -0.08 : getDeltaMovement().y - getDefaultGravity();
		setDeltaMovement(-Math.sin(a) * speed + Math.cos(a) * slide, isInWater() ? -0.05 : fall, Math.cos(a) * speed + Math.sin(a) * slide);
		if (isInWater()) speed *= 0.9;
	}

	private void runOver() {
		for (Entity e : level().getEntities(this, getBoundingBox().inflate(0.4), x -> x instanceof LivingEntity && !hasPassenger(x) && x.isAlive())) {
			e.hurtServer((ServerLevel) level(), damageSources().playerAttack(getControllingPassenger() instanceof Player p ? p : null), (float) (kmh() / 9)); e.push(getDeltaMovement().add(0, 0.3, 0));
		}
	}
}
