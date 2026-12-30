package dev.phyce.client;

import dev.phyce.core.Catalog;
import dev.phyce.play.*;
import java.util.*;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

/** Section 26: every item is in a tab, has a name, a text and a picture, and does something in an ordinary creative world. */
public class CreativeTest implements FabricClientGameTest {
	@Override public void runTest(ClientGameTestContext c) {
		if (Hands.skipped("tabs")) return;
		try (TestSingleplayerContext world = c.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode creative @a"); c.waitTicks(5);
			c.runOnClient(m -> m.gui.setScreen(new CreativeModeInventoryScreen(m.player, m.player.connection.enabledFeatures(), false))); c.waitTicks(3);
			Set<Item> seen = new HashSet<>(); int entries = 0;
			for (Catalog.Tab t : Catalog.Tab.values()) {
				CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(dev.phyce.Phyce.id(t.id()));
				entries += c.computeOnClient(m -> {
					var s = (FabricCreativeModeInventoryScreen) m.gui.screen(); s.switchToPage(s.getPage(tab)); s.setSelectedTab(tab);
					for (ItemStack i : tab.getDisplayItems()) { seen.add(i.getItem()); check(!i.getHoverName().getString().contains("phyce."), i + " has no name"); check(Item.getId(i.getItem()) > 0 && Kit.entry(i) != null && !Kit.entry(i).text().isBlank(), i + " has no text"); }
					return tab.getDisplayItems().size();
				});
				c.waitTicks(4); c.takeScreenshot(t.id());
			}
			check(entries == Catalog.ALL.size(), "the tabs show " + entries + " things, the list has " + Catalog.ALL.size());
			for (var item : BuiltInRegistries.ITEM.entrySet()) if (item.getKey().identifier().getNamespace().equals("phyce")) check(seen.contains(item.getValue()), item.getKey() + " is in no tab");
			c.setScreen(() -> null);
			List<String> idle = world.getServer().computeOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().getFirst(); List<String> out = new ArrayList<>(); for (Catalog.Entry e : Catalog.ALL) if (!works(p, e)) out.add(e.item() + "/" + e.variant()); return out; });
			check(idle.isEmpty(), "using these changes nothing: " + idle);
		}
	}

	/** Uses it once, the way its kind is used, and says whether anything is different. */
	private static boolean works(ServerPlayer p, Catalog.Entry e) {
		ServerLevel level = p.level(); BlockPos ground = p.blockPosition().offset(0, -1, 4); BlockPos air = ground.above();
		level.getEntities(p, new AABB(ground).inflate(24)).forEach(Entity::discard); level.removeBlock(air, false); Highs.of(p).body.clear(); p.getInventory().clearContent(); p.setHealth(5); p.getCooldowns().tick(); p.stopUsingItem(); Gun.clear();
		ItemStack s = Kit.stack(e); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.connection.teleport(p.getX(), p.getY(), p.getZ(), 0, 30);
		switch (e.kind()) {
			case "melee" -> { return s.has(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS) && !s.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS).modifiers().isEmpty(); }
			case "gun" -> { int was = ((Gun) s.getItem()).rounds(s); return ((Gun) s.getItem()).fire(p, s, false) && ((Gun) s.getItem()).rounds(s) == was - 1; }
			case "gun part" -> { ItemStack gun = Kit.stack(Catalog.of("pistol")), rifle = Kit.stack(Catalog.of("rifle")); p.getInventory().add(gun); p.getInventory().add(rifle); s.use(level, p, InteractionHand.MAIN_HAND); return p.getInventory().getNonEquipmentItems().stream().anyMatch(i -> i.has(Kit.PARTS)); }
			case "cart" -> { p.setItemInHand(InteractionHand.OFF_HAND, Kit.stack(Catalog.of("yart"))); s.use(level, p, InteractionHand.MAIN_HAND); boolean ok = Kit.variant(p.getOffhandItem()).equals(e.variant()); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); return ok; }
			case "throw" -> { s.use(level, p, InteractionHand.MAIN_HAND); return !level.getEntities(p, p.getBoundingBox().inflate(4), x -> x.getType() == Kit.THROWN).isEmpty(); }
			case "air" -> { int was = Air.opened; s.use(level, p, InteractionHand.MAIN_HAND); return Air.opened == was + 1; }
			case "supply" -> {
				boolean plant = List.of("deal_feed", "deal_drip").contains(e.item()), ripe = e.item().equals("deal_blades"); if (plant || ripe) level.setBlockAndUpdate(air, ((BlockItem) Kit.ITEMS.get(ripe ? "grow_plant_5" : "grow_plant_1")).getBlock().defaultBlockState());
				String before = level.getBlockState(air) + " " + p.getInventory().countItem(Kit.ITEMS.get("nightroll")) + p.getInventory().countItem(Kit.ITEMS.get("hush")); BlockPos on = plant || ripe ? air : ground;
				s.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), Direction.UP, on, false))); return !before.equals(level.getBlockState(air) + " " + p.getInventory().countItem(Kit.ITEMS.get("nightroll")) + p.getInventory().countItem(Kit.ITEMS.get("hush")));
			}
			case "furniture", "street", "plant", "car", "motorbike", "block", "sign", "person", "creature" -> {
				s.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false)));
				return !level.isEmptyBlock(air) || !level.getEntities(p, new AABB(ground).inflate(4), x -> x.getType() == Kit.CAR || x.getType() == Kit.FOLK).isEmpty() || !level.getEntities(p, new AABB(ground).inflate(24), x -> x.getType() == Kit.BEAST).isEmpty();
			}
			default -> {
				if (e.item().equals("naloxone")) Highs.of(p).body.take("down", 1);
				if (e.item().startsWith("yart") && e.variant().isEmpty()) return true; // An empty battery only takes a cart, which the carts above show.
				String before = Highs.of(p).body.save() + " " + p.getHealth() + " " + p.getInventory().countItem(Kit.ITEMS.get("joint")); s.finishUsingItem(level, p);
				return !before.equals(Highs.of(p).body.save() + " " + p.getHealth() + " " + p.getInventory().countItem(Kit.ITEMS.get("joint")));
			}
		}
	}

	private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
