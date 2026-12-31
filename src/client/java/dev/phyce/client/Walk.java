package dev.phyce.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.phyce.Phyce;
import dev.phyce.client.mesh.*;
import dev.phyce.core.*;
import dev.phyce.entity.Person;
import dev.phyce.world.*;
import java.util.*;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Trippy Walk while it runs: feet, trees, creatures, voices. All of it lives here on the client; the server only holds your pockets and the clock. */
public final class Walk {
	private Walk() {}

	private static final double BASE = CityGenerator.STREET;
	private static final int REACH = 6;
	private static final KeyMapping WEAKER = key("weaker", InputConstants.KEY_LBRACKET), STRONGER = key("stronger", InputConstants.KEY_RBRACKET), RANDOM = key("random", InputConstants.KEY_X);
	private static KeyMapping key(String name, int code) { return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.phyce." + name, InputConstants.Type.KEYBOARD, code, PhyceClient.USE.getCategory())); }

	/** The wood chosen on the title page, or -1. */
	static int first = -1;
	/** The title page's dev menu: 0.2 to 2. */
	static double strong = 1;
	private static boolean on, legs, grounded;
	private static int start, seen;
	private static double x, y, z, vx, vy, vz, hour, next, say; public static double walked;
	private static String line, last = "";
	private static final Random LUCK = new Random();
	private static Voices voices;
	/** For the test: nothing happens by itself. */
	static boolean quiet;
	private static List<Woods.Plant> plants = List.of(); private static long cell = Long.MIN_VALUE;
	private static final float[] ground = new float[3], glow = new float[3], tint = new float[3]; private static float sky, fog;
	private static int t;

	// What is happening now
	private static final class Figure { Person who; double x, z, speed, born, life, phase; List<Vec3> way = new ArrayList<>(); }
	private static final List<Figure> figures = new ArrayList<>(); private static Figure twin;
	private static double stagX, stagZ, stagYaw, stagPhase, stagSpeed, stagO[] = new double[3]; private static int stag = -1, stagSide = 1;
	private static double whaleX, whaleZ, whaleWay; private static int whale = -1, jelly = -1, eyes = -1;
	private static final List<double[]> jellies = new ArrayList<>(), open = new ArrayList<>();
	private static final double[][] flies = new double[150][4];
	static { for (double[] f : flies) for (int i = 0; i < 4; i++) f[i] = LUCK.nextDouble(); }

	static boolean on() { return on; }
	static Woods.Wood now() { return Woods.at(z, start); }
	static String wood() { return on ? now().name() : ""; }
	static List<String> playing() { return voices.playing(); }
	/** How many plants stand within sight. */
	static int standing() { return plants.size(); }

	static void register() { LevelRenderEvents.COLLECT_SUBMITS.register(c -> { if (on && Minecraft.getInstance().player != null) draw(c.submitNodeCollector(), c.poseStack(), c.gameRenderer().mainCamera()); }); }

	static void end() { on = false; figures.clear(); twin = null; stag = whale = jelly = eyes = -1; }

	static void begin(Minecraft m) {
		if (on || m.player == null) return;
		on = true; legs = false; start = first < 0 ? LUCK.nextInt(Woods.ALL.size()) : first; seen = -1; z = 0; x = Woods.path(0); y = Woods.hill(x, 0); vx = vy = vz = walked = 0; grounded = true; next = 6; say = 25; cell = Long.MIN_VALUE; voices = new Voices(LUCK); voices.power = strong; t = 0; last = "";
		Woods.Wood w = now(); hour = w.hour(); mix(ground, w.ground(), 1); mix(glow, w.glow(), 1); mix(tint, w.tint(), 1); sky = (float) w.sky(); fog = (float) w.fog(); clock();
		m.player.setYRot((float) Woods.heading(0)); m.player.setXRot(0); prompt();
	}

	private static void mix(float[] c, int to, float k) { for (int i = 0; i < 3; i++) c[i] += ((to >> (16 - i * 8) & 255) / 255f - c[i]) * k; }
	private static int pack(float[] c) { return Math.round(c[0] * 255) << 16 | Math.round(c[1] * 255) << 8 | Math.round(c[2] * 255); }
	private static void clock() { PhyceClient.say("hour", "h", hour); }

	static void legs() { legs = !legs; prompt(); }
	private static void prompt() { JsonObject o = new JsonObject(); o.addProperty("mode", "WALK"); o.addProperty("prompt", legs ? "Take over walking" : "Let your legs do it"); Hud.hear("hud", o); }
	private static void caption(String s, double seconds) { JsonObject o = new JsonObject(); o.addProperty("text", s); o.addProperty("s", seconds); Hud.hear("caption", o); }
	private static void toast(String s) { Hud.toast(s); }

	static void tick(Minecraft m) {
		if (!on || m.isPaused()) return;
		double dt = 0.05; t++; step(m, dt); grow();
		Woods.Wood w = now(); int i = Woods.index(z); float k = 1 - (float) Math.exp(-dt * 0.22);
		if (i != seen) { seen = i; caption(w.name(), 4.2); say = Math.min(say, 9); line = w.line(); }
		double to = (w.hour() - hour + 36) % 24 - 12; if (Math.abs(to) > 0.001) { hour = (hour + Goods.clamp(to, -dt * 0.45, dt * 0.45) + 24) % 24; clock(); }
		mix(ground, w.ground(), k); mix(glow, w.glow(), k); mix(tint, w.tint(), k); sky += ((float) w.sky() - sky) * k; fog += ((float) w.fog() - fog) * k;
		while (WEAKER.consumeClick()) power(-0.1); while (STRONGER.consumeClick()) power(0.1); while (RANDOM.consumeClick()) { Trip.MIX.randomize(LUCK); toast("Random mix"); }
		voices.tick(dt); Trip.MIX.mode(voices.mix()); creatures(m, dt);
		if (Trip.MIX.normal() || quiet) return;
		if ((next -= dt) < 0) { next = Woods.pause(LUCK); happen(Woods.event(last, LUCK)); }
		if ((say -= dt) < 0) { say = 38 + LUCK.nextDouble() * 30; caption(line != null ? line : Woods.LINES.get(LUCK.nextInt(Woods.LINES.size())), 5.6); line = null; }
	}
	private static void power(double by) { voices.power = Goods.clamp(Math.round((voices.power + by) * 10) / 10.0, 0, 1.5); toast("Hallucination " + Math.round(voices.power * 100) + "%"); }

	// Feet: follow the hill, slide round the trunks

	private static void step(Minecraft m, double dt) {
		var p = m.player; var o = m.options; boolean free = m.gui.screen() == null || m.gui.screen() instanceof EditorScreen; double ix = 0, iy = 0;
		if (free) { ix = (o.keyRight.isDown() ? 1 : 0) - (o.keyLeft.isDown() ? 1 : 0); iy = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0); }
		if (legs && (ix != 0 || iy != 0)) legs();
		if (legs) { iy = 1; double want = 180 + Math.toDegrees(Math.atan2(Woods.path(z - 4) - x, 4)); p.setYRot((float) (p.getYRot() + Mth.wrapDegrees(want - p.getYRot()) * dt * 0.9)); }
		double top = (free && o.keySprint.isDown() ? 6.4 : free && o.keyShift.isDown() ? 1.3 : legs ? 2.1 : 2.9) * p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) / 0.1, l = Math.max(1, Math.hypot(ix, iy)), a = Math.toRadians(p.getYRot()), e = 1 - Math.exp(-dt * (grounded ? 7 : 2));
		if (p.isSprinting()) top /= 1.3;
		vx += ((-Math.sin(a) * iy - Math.cos(a) * ix) / l * top - vx) * e; vz += ((Math.cos(a) * iy - Math.sin(a) * ix) / l * top - vz) * e;
		if (free && o.keyJump.isDown() && grounded) { vy = 4.4; grounded = false; }
		double fromX = x, fromZ = z; x += vx * dt; z += vz * dt;
		for (Woods.Plant q : plants) { double r = q.r() + 0.32, dx = x - q.x(), dz = z - q.z(), d = Math.hypot(dx, dz); if (q.r() > 0 && d < r && d > 1e-3) { x = q.x() + dx / d * r; z = q.z() + dz / d * r; } }
		double land = Woods.hill(x, z);
		if (grounded) y = land; else { vy -= 9 * dt; y += vy * dt; if (y <= land && vy < 0) { y = land; vy = 0; grounded = true; } }
		walked += Math.hypot(x - fromX, z - fromZ); p.setPos(x, BASE + y, z); p.setDeltaMovement(Vec3.ZERO); p.setOnGround(true); p.fallDistance = 0;
	}

	private static void grow() {
		int cx = (int) Math.floor(x / Woods.CELL), cz = (int) Math.floor(z / Woods.CELL); long key = (long) cx << 32 | cz & 0xffffffffL; if (key == cell) return;
		cell = key; List<Woods.Plant> all = new ArrayList<>();
		for (int i = -REACH; i <= REACH; i++) for (int j = -REACH; j <= REACH; j++) if (i * i + j * j <= REACH * REACH + 4) all.addAll(Woods.cell(cx + i, cz + j, start));
		all.addAll(Woods.ribs(z - 130, z + 130, start)); plants = all;
	}

	// Company

	private static double luck(double a, double b) { return a + LUCK.nextDouble() * (b - a); }
	private static final String[] PEOPLE = {"w1", "m1", "f1", "m5", "f2", "f4", "m6", "f5", "m3", "m2"};
	private static String anyone() { return PEOPLE[LUCK.nextInt(PEOPLE.length)]; }
	private static int nextId = -40000;

	private static Figure figure(String kind, double fx, double fz, double tall, double solid, double life) {
		Minecraft m = Minecraft.getInstance(); Figure f = new Figure(); f.x = fx; f.z = fz; f.life = life; f.born = t;
		f.who = new Person(Things.PERSON, m.level).look(kind, (float) tall, (float) Math.min(solid, 0.95), java.awt.Color.HSBtoRGB(LUCK.nextFloat(), 0.45f, 1) & 0xffffff); f.who.setId(nextId--); f.who.snapTo(fx, BASE + Woods.hill(fx, fz), fz, 0, 0); m.level.addEntity(f.who); figures.add(f); return f;
	}

	/** Starts one of the nine. Public for the test, which looks at each. */
	static void happen(String what) {
		last = what; double far = z - 24 - LUCK.nextDouble() * 14;
		switch (what) {
			case "stag" -> { if (stag < 0) { stag = 0; stagSide = LUCK.nextBoolean() ? 1 : -1; stagX = Woods.path(far) + 9; stagZ = far; stagO = new double[] {stagX, stagZ, 0}; } }
			case "whale" -> { if (whale < 0) { whale = 0; whaleWay = luck(0, Math.PI * 2); whaleX = x; whaleZ = z; Minecraft.getInstance().level.playLocalSound(x, BASE + 19, z, net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_AMBIENT, net.minecraft.sounds.SoundSource.AMBIENT, 3, 0.5f, false); } }
			case "jelly" -> { jelly = 0; jellies.clear(); for (int i = 0; i < 18; i++) jellies.add(new double[] {x + luck(-22, 22), z - 6 - luck(0, 40), luck(0, 5), luck(0.5, 1.8), luck(0, 6)}); }
			case "walkers" -> { for (int i = 0; i < 6; i++) { double zz = far - 10 - i * 1.7, side = i % 2 == 0 ? -1.5 : 1.5; Figure f = figure("w1", Woods.path(zz) + side * 0.6, zz, luck(0.9, 1.25), 0.9, 48); f.speed = 1.35; for (int j = 0; j < 14; j++) f.way.add(new Vec3(Woods.path(zz + j * 7) + side, 0, zz + j * 7)); } }
			case "giant" -> { int s = LUCK.nextBoolean() ? 1 : -1; double gx = Woods.path(far - 30) + s * 26; Figure f = figure(anyone(), gx, far - 34, luck(7, 12), 0.75, 34); f.speed = 2.1; f.way.add(new Vec3(gx - s * 52, 0, far - 22)); f.way.add(new Vec3(gx - s * 90, 0, far - 10)); }
			case "dance" -> { double cx = Woods.path(far) + (LUCK.nextBoolean() ? 7 : -7); for (int i = 0; i < 7; i++) { double a = i * Math.PI * 2 / 7; Figure f = figure(anyone(), cx + Math.cos(a) * 2.6, far + Math.sin(a) * 2.6, 1, 0.95, 26); f.who.act("dance"); f.who.face(new Vec3(cx, 0, far)); } }
			case "twin" -> { twin = figure("you", Woods.path(z - 13), z - 13, 1, 0.8, 30); twin.who.look("you", 1, 0.8f, 0xffffff); }
			case "peek" -> { for (Woods.Plant q : trunks(5, 30, 14, 7, 0.15)) { double d = Math.hypot(x - q.x(), z - q.z()), dx = (x - q.x()) / d, dz = (z - q.z()) / d, s = LUCK.nextBoolean() ? 1 : -1; figure(anyone(), q.x() - dx * 0.3 + dz * s * (q.r() + 0.25), q.z() - dz * 0.3 - dx * s * (q.r() + 0.25), luck(0.8, 1.3), 0.7, luck(14, 22)).who.face(new Vec3(x, 0, z)); } }
			default -> {
				eyes = 0; open.clear();
				for (Woods.Plant q : trunks(3, 34, 15, 14, 0.05)) { double d = Math.hypot(x - q.x(), z - q.z()); for (int i = 0; i <= LUCK.nextInt(2); i++) open.add(new double[] {q.x() + (x - q.x()) / d * (q.r() * 0.8 + 0.02), Woods.hill(q.x(), q.z()) + 1.1 + i * 0.8 + luck(0, 0.5), q.z() + (z - q.z()) / d * (q.r() * 0.8 + 0.02), luck(0.1, 0.24), luck(16, 24), luck(0, 9)}); }
			}
		}
	}
	private static List<Woods.Plant> trunks(double near, double far, double side, int most, double thick) { return plants.stream().filter(q -> q.z() < z - near && q.z() > z - far && Math.abs(q.x() - x) < side && q.r() > thick).limit(most).toList(); }
	/** What is going on, for the test. */
	static boolean busy(String what) { return switch (what) { case "stag" -> stag >= 0; case "whale" -> whale >= 0; case "jelly" -> jelly >= 0; case "eyes" -> eyes >= 0; case "twin" -> twin != null; default -> !figures.isEmpty(); }; }

	private static double smooth(double v) { v = Goods.clamp(v, 0, 1); return v * v * (3 - 2 * v); }

	private static void creatures(Minecraft m, double dt) {
		if (stag >= 0) {
			double s = stag++ * dt, lead = z - (s > 30 ? 9 + (s - 30) * 7 : 9), tx = Woods.path(lead) + stagSide * (s > 30 ? 3 + s - 30 : 3.4), dx = tx - stagX, dz = lead - stagZ, d = Math.hypot(dx, dz); stagO = new double[] {stagX, stagZ, stagYaw}; stagSpeed = Math.min(7, d * 0.9);
			if (d > 0.4) { stagX += dx / d * stagSpeed * dt; stagZ += dz / d * stagSpeed * dt; double want = Math.atan2(-dx, -dz); stagYaw += Math.atan2(Math.sin(want - stagYaw), Math.cos(want - stagYaw)) * Math.min(1, dt * 3); }
			stagPhase += stagSpeed * dt * 2.3; if (LUCK.nextInt(2) == 0) m.level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, stagX + luck(-0.5, 0.5), BASE + Woods.hill(stagX, stagZ) + luck(0.6, 2), stagZ + luck(-0.5, 0.5), 0, 0.01, 0);
			if (s > 38) stag = -1;
		}
		if (whale >= 0 && whale++ * dt * 4.2 - 95 > 100) whale = -1;
		if (jelly >= 0 && jelly++ * dt > 46) jelly = -1;
		if (eyes >= 0) { double s = eyes++ * dt; open.removeIf(e -> s > e[4]); if (open.isEmpty()) eyes = -1; }
		for (Iterator<Figure> i = figures.iterator(); i.hasNext();) {
			Figure f = i.next(); double age = (t - f.born) * dt, px = f.x, pz = f.z;
			if (f == twin) { f.z = z - 13 + smooth((age - 22) / 6) * 11; f.x = Woods.path(f.z); }
			else if (!f.way.isEmpty()) { Vec3 to = f.way.getFirst(); double dx = to.x - f.x, dz = to.z - f.z, d = Math.hypot(dx, dz); if (d < 0.5) f.way.removeFirst(); else { f.x += dx / d * f.speed * dt; f.z += dz / d * f.speed * dt; } }
			double gone = Math.hypot(f.x - px, f.z - pz); f.who.setPos(f.x, BASE + Woods.hill(f.x, f.z) - (f.who.tall() > 3 ? 0.4 : 0), f.z); if (gone > 1e-4 || !f.way.isEmpty()) f.who.walkAnimation.update((float) Math.min(1, gone / dt / 2.2), 0.4f, 1 / f.who.tall());
			if (f == twin) { f.who.face(age > 25 ? new Vec3(x, 0, z) : new Vec3(Woods.path(f.z - 5), 0, f.z - 5)); } else if (gone > 1e-3) f.who.face(new Vec3(f.x + (f.x - px) * 100, 0, f.z + (f.z - pz) * 100));
			if (age > f.life - 1 && !f.who.act().equals("gone")) f.who.act("gone");
			if (age > f.life || Trip.MIX.normal() || f.who.isRemoved()) { f.who.discard(); i.remove(); if (f == twin) twin = null; }
		}
	}

	// Drawing. The pose stack starts at the camera.

	private static void draw(SubmitNodeCollector to, PoseStack at, Camera camera) {
		Vec3 eye = camera.position(); var ahead = camera.forwardVector(); float part = camera.getCameraEntityPartialTicks(Minecraft.getInstance().getDeltaTracker()); double time = (t + part) * 0.05; int light = 15 << 20;
		at.pushPose(); at.translate(Math.round(x / 8) * 8 - eye.x, -eye.y, Math.round(z / 8) * 8 - eye.z); Forest.land(to, at, pack(ground), pack(glow), light); at.popPose();
		at.pushPose(); at.translate(-eye.x, -eye.y, -eye.z); Forest.floor(to, at, pack(ground), pack(glow), light); at.popPose();
		for (Woods.Plant q : plants) {
			double dx = q.x() - eye.x, dz = q.z() - eye.z, d = Math.hypot(dx, dz), wide = 7 * q.size(); if (dx * ahead.x() + dz * ahead.z() < -wide && d > wide) continue;
			put(to, at, d > 40 * Math.max(1, q.size() * 0.8) ? dev.phyce.core.Mesh.far("wood/" + q.kind()) : "wood/" + q.kind(), q.x(), Woods.hill(q.x(), q.z()) + BASE, q.z(), q.turn(), q.size(), eye, light, null);
			if (q.kind().equals("eye")) put(to, at, "wood/eyeball", q.x() + 0.0187 * q.size(), Woods.hill(q.x(), q.z()) + BASE + 3.75 * q.size(), q.z(), q.turn() + Math.PI, 0.55 * q.size() * 0.5, eye, light, null);
		}
		if (Trip.MIX.normal()) { flies(to, at, eye, time); return; }
		if (stag >= 0) {
			double sx = Mth.lerp(part, stagO[0], stagX), sz = Mth.lerp(part, stagO[1], stagZ), swing = stagPhase + stagSpeed * 0.05 * part * 2.3; float gait = (float) (0.55 * Math.min(1, stagSpeed / 2));
			put(to, at, "wood/stag", sx, BASE + Woods.hill(sx, sz) + Math.abs(Math.sin(swing)) * 0.05, sz, stagYaw, 1, eye, light, (p, m) -> { if (p.name().startsWith("leg")) m.rotateX((float) Math.sin(swing + new double[] {0, Math.PI, Math.PI * 1.1, 0.1}[p.name().charAt(3) - '0']) * gait); return true; });
		}
		if (whale >= 0) {
			double w = (whale + part) * 0.05, u = w * 4.2 - 95, wx = whaleX + Math.cos(whaleWay) * u - eye.x, wz = z - 16 + Math.sin(whaleWay) * u * 0.4 - eye.z;
			at.pushPose(); at.translate(wx, BASE + 19 + Math.sin(w * 0.35) * 2.4 - eye.y, wz); at.rotate(Axis.YP.rotation((float) Math.atan2(-Math.cos(whaleWay), -Math.sin(whaleWay) * 0.4))); at.rotate(Axis.XP.rotation((float) Math.sin(w * 0.7) * 0.07f)); at.rotate(Axis.ZP.rotation((float) Math.sin(w * 0.5) * 0.09f)); Meshes.draw(to, Shape.of("wood/whale"), at, 0xffffff, light, null); at.popPose();
		}
		if (jelly >= 0) {
			double j = (jelly + part) * 0.05, k = smooth(j / 4) * smooth((46 - j) / 6);
			for (double[] q : jellies) {
				double b = Math.sin(time * 1.7 + q[4]), s = q[3] * k, jx = q[0] + Math.sin(time * 0.3 + q[4]) * 1.4, jz = q[1] + Math.cos(time * 0.24 + q[4]) * 1.2; if (s < 0.01) continue;
				at.pushPose(); at.translate(jx - eye.x, BASE + Woods.hill(q[0], q[1]) + 1.6 + q[2] + j * 0.09 + b * 0.25 - eye.y, jz - eye.z); at.rotate(Axis.YP.rotation((float) q[4])); at.scale((float) (s * (1 + b * 0.14)), (float) (s * (1 - b * 0.16)), (float) (s * (1 + b * 0.14))); Meshes.draw(to, Shape.of("wood/jelly"), at, 0xffffff, light, null); at.popPose();
			}
		}
		if (eyes >= 0) for (double[] q : open) {
			double s = (eyes + part) * 0.05, lid = smooth(s / 1.2) * smooth((q[4] - s) / 1.2) * ((time + q[5]) % 4.2 < 0.16 ? 0.08 : 1); if (lid < 0.02) continue;
			at.pushPose(); at.translate(q[0] - eye.x, BASE + q[1] - eye.y, q[2] - eye.z); at.rotate(Axis.YP.rotation((float) Math.atan2(q[0] - eye.x, q[2] - eye.z))); at.scale((float) q[3], (float) (q[3] * lid), (float) q[3] * 0.6f); Meshes.draw(to, Shape.of("wood/eyeball"), at, 0xffffff, light, null); at.popPose();
		}
		flies(to, at, eye, time);
	}

	private static void flies(SubmitNodeCollector to, PoseStack at, Vec3 eye, double time) {
		for (double[] f : flies) {
			double fx = f[0] * 40, fz = f[1] * 40; fx += Math.floor((x - fx) / 40 + 0.5) * 40 + Math.sin(time * (0.4 + f[3] * 0.5) + f[0] * 40) * 1.3; fz += Math.floor((z - fz) / 40 + 0.5) * 40 + Math.cos(time * (0.3 + f[0] * 0.5) + f[1] * 40) * 1.3;
			float s = (float) (Math.max(0.02, Math.sin(time * (0.8 + f[2]) + f[3] * 50)) * (0.7 + f[3])); at.pushPose(); at.translate(fx - eye.x, BASE + Woods.hill(fx, fz) + 0.4 + f[2] * 2.6 + Math.sin(time + f[3] * 30) * 0.3 - eye.y, fz - eye.z); at.scale(s, s, s); Meshes.draw(to, Forest.fly(), at, pack(glow), 15 << 20 | 15 << 4, null); at.popPose();
		}
	}

	private static void put(SubmitNodeCollector to, PoseStack at, String mesh, double px, double py, double pz, double turn, double size, Vec3 eye, int light, Meshes.Mover mover) {
		at.pushPose(); at.translate(px - eye.x, py - eye.y, pz - eye.z); at.rotate(Axis.YP.rotation((float) turn)); at.scale((float) size, (float) size, (float) size); Meshes.draw(to, Shape.of(mesh), at, 0xffffff, light, mover); at.popPose();
	}

	// The air

	/** The wood's own color over the sky's or the fog's. */
	public static org.joml.Vector3fc air(org.joml.Vector3fc c, boolean isFog) {
		if (!on) return c;
		float l = Math.max(0.05f, c.x() * 0.3f + c.y() * 0.59f + c.z() * 0.11f) * 1.15f, k = Math.min(1, sky * (isFog ? 1.15f : 1)); return new org.joml.Vector3f(c.x() + (tint[0] * l - c.x()) * k, c.y() + (tint[1] * l - c.y()) * k, c.z() + (tint[2] * l - c.z()) * k);
	}
	public static float fogStart(float was) { return on ? 6 : was; }
	public static float fogEnd(float was) { return on ? 215 - 250 * fog : was; }
}
