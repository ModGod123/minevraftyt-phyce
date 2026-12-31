package dev.phyce.play;

import com.google.gson.*;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;

/** Fires, runs dry, reloads. The client says only "I pressed the trigger"; the server decides what that does. */
public final class Gun extends Stuff {
	/** What is on Appendix D1's line for this gun, after its parts are counted in. */
	public record Stats(double damage, int pellets, double rpm, int mag, double reload, double spread, double climb, double zoom, Set<String> flags, int through) { public boolean auto() { return flags.contains("auto"); } public boolean quiet() { return flags.contains("quiet"); } }

	private static final Map<UUID, Long> NEXT = new HashMap<>();
	private static final double REACH = 160;
	private final JsonObject data;

	Gun(Properties p, Catalog.Entry e) { super(p, e); JsonObject d = null; for (JsonElement g : Data.read("guns").getAsJsonArray()) if (g.getAsJsonObject().get("id").getAsString().equals(e.item())) d = g.getAsJsonObject(); data = d; }

	private double d(String k) { return data.get(k).getAsDouble(); }

	public Stats stats(ItemStack s) {
		List<String> on = s.getOrDefault(Kit.PARTS, List.of()); Set<String> flags = new HashSet<>(); data.getAsJsonArray("flags").forEach(f -> flags.add(f.getAsString()));
		if (on.contains("switch")) flags.add("auto"); if (on.contains("quiet")) flags.add("quiet");
		// The parts' numbers for every gun are written out in parts.json; these are the same steps as fractions.
		double spread = d("spread") * (on.contains("box") ? 0.85 : 1) * (on.contains("holo") ? 0.92 : 1) * (on.contains("laser") ? 0.7 : 1), climb = d("climb") * (on.contains("comp") ? 0.7 : 1) * (on.contains("brake") ? 0.75 : 1) * (on.contains("grip") ? 0.75 : 1);
		return new Stats(d("damage"), (int) d("pellets"), d("rpm") * (Rules.on("dev.rapid") ? 3 : 1) * (on.contains("switch") ? 2.2 : on.contains("gold") ? 1.2 : 1), (int) (on.contains("drum") ? 50 : on.contains("long") ? d("mag") * 1.5 : d("mag")), d("reload"), spread, climb, on.contains("x3") ? 3 : d("zoom") * (on.contains("box") ? 1.1 : on.contains("holo") ? 1.08 : 1), flags, (int) d("through"));
	}

	public int rounds(ItemStack s) { return s.getOrDefault(Kit.LEFT, stats(s).mag()); }

	/** Rounds that aren't in it. A new gun comes with six more magazines. */
	public int spare(ItemStack s) { return s.getOrDefault(Kit.SPARE, stats(s).mag() * 6); }
	private static boolean endless(ServerPlayer p) { return Rules.on("dev.ammo") || p.hasInfiniteMaterials(); }

	/** Right click aims; the client does that by itself while the key is down. A use that succeeds would make Minecraft lower the gun again and again. */
	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) { return InteractionResult.PASS; }
	@Override public boolean canDestroyBlock(ItemStack s, net.minecraft.world.level.block.state.BlockState b, Level l, net.minecraft.core.BlockPos p, LivingEntity who) { return false; }

	public static void clear() { NEXT.clear(); }

	public void reload(ServerPlayer p, ItemStack s) {
		Stats a = stats(s);
		if (rounds(s) >= a.mag() || p.getCooldowns().isOnCooldown(s)) return;
		// Loaded at once, but it can't be fired until the reload is over.
		int need = a.mag() - rounds(s), have = endless(p) ? need : Math.min(need, spare(s)); if (have <= 0) return;
		if (!endless(p)) s.set(Kit.SPARE, spare(s) - have); if (have == need) s.remove(Kit.LEFT); else s.set(Kit.LEFT, rounds(s) + have); p.getCooldowns().addCooldown(s, (int) Math.ceil(a.reload() * 20 / Math.max(0.5, Highs.of(p).body.feel("reload"))));
		p.level().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_START.value(), SoundSource.PLAYERS, 1, 1.2f);
	}

	/** One trigger pull. Early ones are ignored, so a client can't fire faster than the gun does. */
	public boolean fire(ServerPlayer p, ItemStack s, boolean aiming) {
		Stats a = stats(s); long now = System.nanoTime(); long gap = (long) (60e9 / a.rpm());
		if (p.isSpectator() || p.isDeadOrDying() || p.getCooldowns().isOnCooldown(s)) return false;
		long next = NEXT.getOrDefault(p.getUUID(), 0L);
		if (now < next - 60_000_000L) return false;
		NEXT.put(p.getUUID(), Math.max(now, next) + gap);
		int left = rounds(s);
		if (left <= 0) { reload(p, s); return false; }
		if (!Rules.on("dev.noReload")) s.set(Kit.LEFT, left - 1);
		Town.shot(p); shoot(p.level(), p, s, p.getLookAngle(), aiming ? -0.65 : 0); return true;
	}

	/** What leaves the muzzle, whoever holds the gun. Steadiness adds to the spread for people, and takes a share of it away when aiming. */
	public void shoot(ServerLevel level, Entity p, ItemStack s, Vec3 look, double shaky) {
		Stats a = stats(s); Vec3 eye = p.getEyePosition(); RandomSource r = p.getRandom(); LivingEntity by = p instanceof LivingEntity l ? l : null;
		if (by != null && (a.flags().contains("rocket") || a.flags().contains("lob"))) {
			Thrown t = new Thrown(level, by, new ItemStack(Kit.ITEMS.get("grenade")), a.flags().contains("rocket") ? "rocket" : "lob"); t.shoot(look.x, look.y, look.z, a.flags().contains("rocket") ? 3 : 1.7f, 0); level.addFreshEntity(t);
		} else for (int i = 0; i < a.pellets(); i++) {
			double wide = a.spread() * Rules.num("gunFeel.spread") * (shaky < 0 ? 1 + shaky : 1) + Math.max(0, shaky); ray(level, p, eye, look.add(r.nextGaussian() * wide, r.nextGaussian() * wide, r.nextGaussian() * wide).normalize(), a);
		}
		level.playSound(null, p.getX(), p.getY(), p.getZ(), a.flags().contains("flame") ? SoundEvents.FIRECHARGE_USE : a.quiet() ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, a.quiet() ? 0.4f : 3, (float) (1.5 - a.damage() / 140) + r.nextFloat() * 0.08f);
	}

	private void ray(ServerLevel level, Entity p, Vec3 from, Vec3 way, Stats a) {
		double reach = a.flags().contains("flame") ? 9 : a.flags().contains("stun") ? 7 : REACH; Vec3 end = from.add(way.scale(reach));
		BlockHitResult wall = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); Vec3 stop = wall.getLocation();
		Set<Entity> hit = new HashSet<>();
		for (int n = 0; n <= (a.flags().contains("beam") ? 8 : a.through()); n++) {
			EntityHitResult e = ProjectileUtil.getEntityHitResult(level, p, from, stop, new AABB(from, stop).inflate(1), x -> x.isPickable() && !x.isSpectator() && x != p.getVehicle() && !hit.contains(x), a.flags().contains("flame") ? 0.6f : 0.05f);
			if (e == null) break;
			Entity who = e.getEntity(); hit.add(who); boolean head = who instanceof LivingEntity l && e.getLocation().y > l.getEyeY() - 0.22;
			who.setInvulnerableTime(0); who.hurtServer(level, p instanceof ServerPlayer q ? level.damageSources().playerAttack(q) : p instanceof LivingEntity l ? level.damageSources().mobAttack(l) : level.damageSources().generic(), hearts(a.damage() * (head ? 2 : 1) * (p instanceof ServerPlayer ? 1 : 0.4))); who.setInvulnerableTime(0);
			if (a.flags().contains("flame")) who.igniteForSeconds(6);
			if (a.flags().contains("stun") && who instanceof LivingEntity l) l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 6));
		}
		if (Rules.on("dev.explosive") && p instanceof ServerPlayer) Boom.at(level, p, hit.isEmpty() ? stop : hit.iterator().next().position().add(0, 0.8, 0), 2);
		if (a.flags().contains("flame")) { for (int i = 0; i < 5; i++) { Vec3 at = from.add(way.scale(1 + i * 1.4)); level.sendParticles(ParticleTypes.FLAME, at.x, at.y - 0.2, at.z, 3, 0.1 * i, 0.1 * i, 0.1 * i, 0.02); } }
		else if (wall.getType() != HitResult.Type.MISS && hit.isEmpty()) {
			var state = level.getBlockState(wall.getBlockPos()); level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), stop.x, stop.y, stop.z, 5, 0.03, 0.03, 0.03, 0.05); level.sendParticles(ParticleTypes.SMOKE, stop.x, stop.y, stop.z, 2, 0.02, 0.02, 0.02, 0.01);
		}
	}
}
