package dev.phyce.world;

import dev.phyce.core.Shops;
import dev.phyce.play.Kit;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;

/** One room for each sort of shop, 11 by 8, under the city. All shops of a sort share theirs; the door remembers which street you came from. */
public final class ShopRoom {
	private ShopRoom() {}
	private static final int Y = 20, Z = 106;
	private static int x(int kind) { return 172 + kind * 22; }

	public static Vec3 enter(int kind) { return new Vec3(x(kind) + 0.5, Y, Z + 2.4); }
	public static Vec3 door(int kind) { return new Vec3(x(kind) + 0.5, Y + 1, Z + 4.2); }
	public static Vec3 till(int kind) { return new Vec3(x(kind) + 0.5, Y + 1.1, Z - 1.5); }
	public static Vec3 clerk(int kind) { return new Vec3(x(kind) + 0.5, Y, Z - 2.7); }
	/** Which room this is in, or -1. */
	public static int inside(Vec3 p) { for (int k = 0; k < 3; k++) if (new AABB(x(k) - 6, Y - 1, Z - 5, x(k) + 7, Y + 4, Z + 5).contains(p)) return k; return -1; }

	public static void build(ServerLevel level) {
		for (int k = 0; k < Shops.KINDS.size(); k++) {
			Rooms r = new Rooms(level, x(k), Y, Z); boolean wok = k == 2; String wall = new String[] {"siding", "brick_dark", "limestone_smooth"}[k];
			for (int x = -6; x <= 6; x++) for (int z = -5; z <= 4; z++) for (int y = -1; y <= 3; y++) {
				boolean edge = Math.abs(x) == 6 || z == -5 || z == 4; BlockState b = y == -1 ? Kit.CITY.get((x + z & 1) == 0 ? "limestone_smooth" : k == 1 ? "brick_brown" : "concrete").defaultBlockState() : y == 3 ? x % 4 == 0 && (z == -2 || z == 1) ? Blocks.SEA_LANTERN.defaultBlockState() : Kit.CITY.get("concrete").defaultBlockState()
					: !edge ? Blocks.AIR.defaultBlockState() : z == 4 && x == 0 && y < 2 ? Kit.CITY.get(y == 0 ? "shop_door" : "shop_door_top").defaultBlockState() : z == 4 && Math.abs(x) > 1 && Math.abs(x) < 6 && y < 2 ? Kit.CITY.get("window_dark_lit").defaultBlockState() : Kit.CITY.get(wall).defaultBlockState();
				r.set(x, y, z, b);
			}
			r.put(-1, 0, -2, "shop_counter", 8); r.put(2, 0, -2, "shop_counter", 8);
			for (int x : new int[] {-4, -2, 2, 4}) if (!wok) r.put(x, 0, -4, "shop_shelf", 8);
			if (wok) { r.put(-2, 0, -4, "shop_grill", 8); r.put(2, 0, -4, "shop_grill", 8); r.put(5, 0, -4, "shop_fridge", 8); }
			else { for (int z : new int[] {-1, 1}) r.put(-5, 0, z, "shop_shelf", 4); }
			for (int z = -2; z <= 2; z += 1) if (z != 0 || !wok) r.put(5, 0, z, "shop_fridge", 12);
			BlockState b = Kit.SIGN.defaultBlockState().setValue(ShopSign.FACING, Direction.SOUTH); r.set(0, 2, -4, b); if (level.getBlockEntity(r.pos(0, 2, -4)) instanceof ShopSign.Board s) s.says(new String[] {"CORNER STORE", "BOTTLE SHOP", "LUCKY CARTON"}[k]);
		}
	}
}
