package dev.phyce.dealer.world;

import dev.phyce.dealer.core.Deal;
import dev.phyce.dealer.core.Pot;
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
		set(level, -4, 1, 3, Things.LAPTOP); set(level, -3, 1, 3, Things.TELEPHONE);
		for (int i = 0; i < 2; i++) set(level, 4, i, -4, Blocks.WOOL.white()); // the old plant, under its sheet
		BlockState cot = Blocks.BED.lime().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
		set(level, 0, 0, 3, cot.setValue(BedBlock.PART, BedPart.FOOT)); set(level, 1, 0, 3, cot.setValue(BedBlock.PART, BedPart.HEAD));
		BlockState door = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
		set(level, -6, 0, 1, door); set(level, -6, 1, 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		set(level, -5, 0, -2, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.EAST).setValue(FurnaceBlock.LIT, true));
		for (int z = -2; z <= 2; z += 2) set(level, 4, 2, z, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
		for (int x : new int[] {-4, -1, 2}) set(level, x, 2, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
		for (int x : new int[] {-5, -2, 1, 3}) set(level, x, 2, x % 2 == 0 ? 2 : -2, Blocks.HANGING_ROOTS);
		for (int x = -2; x <= 1; x++) for (int z = -2; z <= 1; z++) {
			boolean corner = (x == -2 || x == 1) && (z == -2 || z == 1), edge = x == -2 || x == 1 || z == -2 || z == 1;
			if (!corner) set(level, x, 0, z, edge ? Blocks.CARPET.red() : (x + z) % 2 == 0 ? Blocks.CARPET.green() : Blocks.CARPET.white());
		}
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
				s = Things.FLOWERPOT.defaultBlockState().setValue(Things.PotBlock.STAGE, stage).setValue(Things.PotBlock.DRY, p.crop != null && p.w < 0.3);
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
