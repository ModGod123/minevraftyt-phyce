package dev.phyce.world;

import dev.phyce.core.Deal;
import dev.phyce.core.Pot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.Vec3;

/** The back room. It is under the street, below the shop, so it is always loaded with it and never seen from outside. */
public final class Den {
	private Den() {}

	private static final int X = -168, Y = 20, Z = -74;

	/** A place measured from the middle of the room, as in section 6 of the document. */
	public static Vec3 at(double x, double y, double z) { return new Vec3(X + x, Y + y, Z + z); }

	public static final Vec3 DOOR = at(-4.5, 0, 1.3), ENTER = at(-3.9, 0, 1.3), DESK = at(-3.5, 1, 3), TRIM = at(3.35, 1, -0.9), COT = at(0.6, 0.5, 3);

	/** One pot to a block: 1 apart, where the original has 1.12. */
	private static BlockPos potBlock(int i) { return new BlockPos(X - 4 + i, Y + 1, Z - 4); }

	public static Vec3 pot(int i) { return Vec3.atCenterOf(potBlock(i)); }

	public static void build(ServerLevel level) {
		for (int x = -6; x <= 5; x++) for (int z = -5; z <= 4; z++) for (int y = -1; y <= 3; y++) set(level, x, y, z, shell(x, y, z));
		for (int x = -4; x <= 1; x++) set(level, x, 0, -4, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
		for (int z = -2; z <= 2; z++) for (int x = 3; x <= 4; x++) set(level, x, 0, z, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
		for (int x = -4; x <= -3; x++) set(level, x, 0, 3, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
		Rooms on = new Rooms(level, X, Y, Z); on.put(-4, 1, 3, "den_laptop", 8); on.put(-3, 1, 3, "den_telephone", 0);
		for (int i = 0; i < 2; i++) set(level, 4, i, -4, Blocks.WOOL.white()); // the old plant, under its sheet
		Rooms r = new Rooms(level, X, Y, Z); r.put(1, 0, 3, "den_cot", 8);
		BlockState door = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
		set(level, -6, 0, 1, door); set(level, -6, 1, 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		r.put(-5, 0, -2, "den_stove", 12); r.put(4, 1, 0, "den_jar_shelf", 8); r.put(-2, 0, 3, "den_stool", 8); r.put(2, 0, 0, "den_stool", 12); r.put(3, 2, -2, "den_table_lamp", 0); r.put(3, 0, -4, "den_soil_sack", 2); r.put(0, 2, -2, "den_drying_line", 0); r.put(-1, 1, 3, "den_photographs", 8); r.put(-1, 0, 0, "den_rag_rug", 0);
		for (int x : new int[] {-4, -1, 2}) set(level, x, 2, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	private static Block shell(int x, int y, int z) {
		if (y == -1) return Blocks.STONE_BRICKS;
		if (y == 3) return z == -1 && x == 3 || z == 1 && x == 3 ? Blocks.VERDANT_FROGLIGHT : x % 3 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS;
		if (z == -5 || x == 5) return Blocks.BRICKS;
		return x == -6 || z == 4 ? Blocks.CALCITE : Blocks.AIR;
	}

	/** Shows the pots and lamps as the save has them. Only touches blocks that changed. */
	public static void show(ServerLevel level, Deal d) {
		for (int i = 0; i < 6; i++) {
			BlockState s = Blocks.AIR.defaultBlockState();
			if (i < d.pots.size()) {
				Pot p = d.pots.get(i);
				int stage = p.crop == null ? 0 : p.g >= 1 ? 6 : 1 + (int) (p.g * 5);
				// The earth is lighter than the leaves only in the original: a thirsty plant here turns its head away.
				s = ((net.minecraft.world.item.BlockItem) dev.phyce.play.Kit.ITEMS.get(stage == 0 ? "grow_pot" : ("old".equals(p.crop) ? "grow_plant_old_" : "grow_plant_") + (stage - 1))).getBlock().defaultBlockState().setValue(ModelBlock.TURN, p.crop != null && p.w < 0.3 ? 8 : 0);
			}
			if (level.getBlockState(potBlock(i)) != s) level.setBlock(potBlock(i), s, Block.UPDATE_CLIENTS);
		}
		Block lamp = d.up.contains("lamp") ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.SPRUCE_PLANKS;
		for (int x : new int[] {-4, -1, 1}) if (!level.getBlockState(new BlockPos(X + x, Y + 3, Z - 4)).is(lamp)) set(level, x, 3, -4, lamp);
	}

	private static void set(ServerLevel level, int x, int y, int z, Block b) { set(level, x, y, z, b.defaultBlockState()); }

	/** No neighbor updates: doors, beds and roots stay where they are put. */
	private static void set(ServerLevel level, int x, int y, int z, BlockState s) {
		level.setBlock(new BlockPos(X + x, Y + y, Z + z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
	}
}
