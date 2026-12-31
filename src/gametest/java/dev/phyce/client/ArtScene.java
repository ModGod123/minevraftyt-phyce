package dev.phyce.client;

import dev.phyce.client.mesh.Held;
import dev.phyce.core.Catalog;
import dev.phyce.entity.*;
import dev.phyce.play.*;
import dev.phyce.world.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;

/** Section 27's art test: every item in the hand, every gun aimed, every vehicle outside and in, everybody, all furniture and all plants, each on a sheet; and it fails where a model can't be seen, fills the view, or doesn't point where you aim. */
public class ArtScene implements FabricClientGameTest {
	private ClientGameTestContext c; private TestServerContext server; private final List<String> wrong = new ArrayList<>();

	private void make(BiConsumer<ServerPlayer, ServerLevel> f) { server.runOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().getFirst(); f.accept(p, p.level()); }); }
	private BufferedImage shot() { try { Path p = c.takeScreenshot(TestScreenshotOptions.of("one").withSize(854, 480)); BufferedImage i = ImageIO.read(p.toFile()); Files.delete(p); return i; } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); } }
	private void stand(Vec3 eye, Vec3 at) { Vec3 d = at.subtract(eye); float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))); make((p, l) -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(l, eye.x, eye.y - 1.62, eye.z, Set.of(), yaw, pitch, true); }); c.waitTicks(3); }

	/** Pictures side by side with their names, saved beside the other screenshots. */
	private void sheet(String name, List<BufferedImage> all, List<String> names, int cols) {
		int w = 240, h = 160; BufferedImage out = new BufferedImage(cols * w, (all.size() + cols - 1) / cols * h, BufferedImage.TYPE_INT_RGB); Graphics2D g = out.createGraphics(); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC); g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		for (int i = 0; i < all.size(); i++) { int x = i % cols * w, y = i / cols * h; BufferedImage p = all.get(i); g.drawImage(p, x, y, x + w - 2, y + h - 2, 67, 0, 787, 480, null); g.setColor(Color.BLACK); g.drawString(names.get(i), x + 6, y + 15); g.setColor(Color.WHITE); g.drawString(names.get(i), x + 5, y + 14); }
		g.dispose(); try { File f = new File("screenshots/sheet-" + name + ".png"); f.getParentFile().mkdirs(); ImageIO.write(out, "png", f); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
		all.clear(); names.clear();
	}
	private static double changed(BufferedImage a, BufferedImage b) { int n = 0, of = 0; for (int y = 0; y < 430; y += 2) for (int x = 0; x < 854; x += 2) { if (x > 420 && x < 434 && y > 233 && y < 247) continue; of++; int p = a.getRGB(x, y), q = b.getRGB(x, y); if (Math.abs((p >> 16 & 255) - (q >> 16 & 255)) + Math.abs((p >> 8 & 255) - (q >> 8 & 255)) + Math.abs((p & 255) - (q & 255)) > 24) n++; } return (double) n / of; }

	@Override public void runTest(ClientGameTestContext context) {
		if (Hands.skipped("art")) return;
		c = context; String part = System.getProperty("phyce.part", "");
		try (TestSingleplayerContext world = c.worldBuilder().create()) {
			world.getConnection().waitForChunksRender(); server = world.getServer(); for (String s : new String[] {"gamemode creative @a", "time set 4000", "gamerule advance_time false", "gamerule spawn_mobs false", "weather clear", "kill @e[type=!player]"}) server.runCommand(s);
			c.runOnClient(m -> { m.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF); m.options.bobView().set(false); });
			List<BufferedImage> all = new ArrayList<>(); List<String> names = new ArrayList<>(); int[] ground = new int[3]; make((p, l) -> { ground[0] = p.getBlockX(); ground[1] = p.getBlockY(); ground[2] = p.getBlockZ(); }); Vec3 at = new Vec3(ground[0] + 0.5, ground[1], ground[2] + 0.5); BlockPos spot = BlockPos.containing(at);
			if (part.isEmpty() || part.equals("1")) {
				stand(at.add(0, 12, 0), at.add(0, 20, 30)); make((p, l) -> { p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, -1, 0, false, false)); p.getInventory().clearContent(); }); c.waitTicks(230); BufferedImage empty = shot();
				Set<String> seen = new HashSet<>();
				for (Catalog.Entry e : Catalog.ALL) {
					if (!seen.add(e.item()) || Set.of("block", "sign", "person").contains(e.kind())) continue; make((p, l) -> p.setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(e))); c.waitTicks(11); BufferedImage i = shot(); double part1 = changed(i, empty);
					if (part1 < 0.01 || part1 > 0.6) wrong.add(String.format("%s in the hand covers %.1f%% of the picture", e.name(), part1 * 100)); all.add(i); names.add(e.name());
				}
				sheet("held", all, names, 10);
				c.getInput().holdMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
				for (Catalog.Entry e : Catalog.ALL) if (e.kind().equals("gun")) {
					make((p, l) -> p.setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(e))); c.waitTicks(24); BufferedImage i = shot(); double px = c.computeOnClient(m -> (double) Held.off) * 240 / Math.tan(Math.toRadians(35)); float aim = c.computeOnClient(m -> Trigger.aim);
					if (aim < 0.98) wrong.add(e.name() + " doesn't aim"); if (px > 2) wrong.add(String.format("%s aims %.1f pixels off", e.name(), px)); all.add(i); names.add(e.name());
				}
				c.getInput().releaseMouse(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT); sheet("aimed", all, names, 6);
			}
			if (part.isEmpty() || part.equals("2")) {
				make((p, l) -> { p.removeAllEffects(); p.getInventory().clearContent(); });
				for (boolean in : new boolean[] {false, true}) {
					for (String kind : Car.SPECS.keySet()) {
						double long_ = Car.SPECS.get(kind).get("length").getAsDouble(); Car[] car = new Car[1]; make((p, l) -> { p.stopRiding(); l.getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(40)).forEach(Entity::discard); car[0] = new Car(Kit.CAR, l).set(kind, CarItem.anyPaint(kind, net.minecraft.util.RandomSource.create(kind.hashCode()))); car[0].wanted = true; car[0].snapTo(at.x, at.y, at.z, in ? 0 : 215, 0); l.addFreshEntity(car[0]); });
						if (in) { make((p, l) -> p.startRiding(car[0], true, true)); c.waitTicks(8); c.runOnClient(m -> { m.player.setYRot(0); m.player.setXRot(6); }); c.waitTicks(2); } else { stand(at.add(0, 1.4 + long_ * 0.16, long_ * 0.95 + 1.4), at.add(0, 0.6, 0)); c.waitTicks(5); }
						all.add(shot()); names.add(Car.SPECS.get(kind).get("name").getAsString());
					}
					sheet(in ? "seats" : "vehicles", all, names, 7);
				}
				make((p, l) -> { p.stopRiding(); l.getEntitiesOfClass(Car.class, p.getBoundingBox().inflate(40)).forEach(Entity::discard); });
			}
			if (part.isEmpty() || part.equals("3")) {
				stand(at.add(0, 1.3, 2.7), at.add(0, 0.95, 0));
				for (Catalog.Entry e : Catalog.ALL) if (e.tab() == Catalog.Tab.PEOPLE) {
					double big = e.kind().equals("creature") || e.variant().equals("giant") ? e.variant().equals("whale") ? 9 : 2.6 : 1; if (big > 1) stand(at.add(0, 1 + big, 2.7 * big), at.add(0, 0.95 * big, 0)); else if (e.variant().equals("wizard")) stand(at.add(0, 1.3, 2.9), at.add(0, 1.1, 0)); else stand(at.add(0, 1.3, 2.7), at.add(0, 0.95, 0));
					make((p, l) -> { p.setItemInHand(InteractionHand.MAIN_HAND, Kit.stack(e)); p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(at, net.minecraft.core.Direction.UP, spot.below(), false))); p.getInventory().clearContent(); for (Entity x : l.getEntities(p, p.getBoundingBox().inflate(60))) { if (x instanceof Folk f) { f.mood("stand"); f.setYRot(0); f.setYBodyRot(0); f.setYHeadRot(0); f.setNoAi(true); } if (x instanceof Beast b && !b.kind().equals("stag")) b.setPos(at.add(0, b.kind().equals("whale") ? 6 : 1.4, 0)); } });
					c.waitTicks(6); all.add(shot()); names.add(e.name()); make((p, l) -> { for (Entity x : l.getEntities(p, p.getBoundingBox().inflate(60))) x.discard(); });
				}
				sheet("people", all, names, 10);
			}
			if (part.isEmpty() || part.equals("4")) for (boolean plants : new boolean[] {false, true}) {
				for (Catalog.Entry e : Catalog.ALL) {
					if (!e.placed() || !e.variant().isEmpty() || plants != e.kind().equals("plant")) continue; double s = Math.max(0.35, Math.max(Kit.size(e.mesh(), 1), Math.max(Kit.size(e.mesh(), 0), Kit.size(e.mesh(), 2)) * 0.8)), h = Kit.size(e.mesh(), 1);
					make((p, l) -> put(l, spot, e.item(), ModelBlock.facing(e.item(), 7))); stand(at.add(-s * 0.45, h / 2 + s * 0.45, s * 1.15 + 0.35), at.add(0, h / 2, 0)); c.waitTicks(4); all.add(shot()); names.add(e.name());
				}
				make((p, l) -> l.removeBlock(spot, false)); sheet(plants ? "plants" : "furniture", all, names, 8);
			}
			if (part.isEmpty() || part.equals("5")) speed(at);
		}
		if (!wrong.isEmpty()) throw new AssertionError(wrong.size() + " things look wrong: " + wrong);
	}

	/** Twenty cars and four hundred plants in view. There is no graphics card here, so the number only says how much work the processor has, and what it was before. */
	private void speed(Vec3 at) {
		stand(at.add(0, 6, 34), at.add(0, 1, 0)); c.waitTicks(20); double without = frames(); make((p, l) -> {
			int n = 0; List<String> kinds = List.copyOf(Car.SPECS.keySet()); for (int i = 0; i < 20; i++) { Car k = new Car(Kit.CAR, l).set(kinds.get(i * 2), 0xb01818); k.wanted = true; k.snapTo(at.x + (i % 5 - 2) * 6, at.y, at.z + 8 - i / 5 * 7, 200, 0); l.addFreshEntity(k); }
			List<String> plants = Catalog.ALL.stream().filter(e -> e.kind().equals("plant") && e.variant().isEmpty()).map(Catalog.Entry::item).toList(); for (int i = 0; i < 400; i++) put(l, BlockPos.containing(at).offset(i % 25 * 2 - 25, 0, -8 - i / 25 * 2), plants.get(i % plants.size()), i % 16);
		}); c.waitTicks(40); double with = frames(); c.takeScreenshot("speed"); dev.phyce.Phyce.LOG.info("Art: frames take {} ms empty and {} ms with 20 vehicles and 400 plants, without a graphics card", Math.round(without * 10) / 10.0, Math.round(with * 10) / 10.0);
	}
	private double frames() { long[] t = new long[1]; int n = 30; c.runOnClient(m -> t[0] = System.nanoTime()); c.waitTicks(n); return (System.nanoTime() - t[0]) / 1e6 / n; }

	static void big(ClientGameTestContext c, String name) { c.takeScreenshot(TestScreenshotOptions.of(name).withSize(1366, 768)); }
	static void put(ServerLevel level, BlockPos at, String item, int turn) { level.setBlockAndUpdate(at, net.minecraft.world.level.block.Block.byItem(Kit.ITEMS.get(item)).defaultBlockState().setValue(ModelBlock.TURN, turn)); }
}
