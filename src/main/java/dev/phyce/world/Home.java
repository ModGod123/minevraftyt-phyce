package dev.phyce.world;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;

/** Your room behind the red door, 8 by 6 by 3. It is under the house, so it is always loaded with it. */
public final class Home {
	private Home() {}

	private static final int X = 72, Y = 20, Z = 106;

	/** A place measured from the middle of the room, as in section 13 of the document. */
	public static Vec3 at(double x, double y, double z) { return new Vec3(X + x, Y + y, Z + z); }

	public static final Vec3 ENTER = at(-2.7, 0, 0.9), DOOR = at(-3.6, 1, 0.9), COUCH = at(0.25, 0.5, -1.62), OUTSIDE = new Vec3(63.5, CityGenerator.STREET, 106.5), RED_DOOR = new Vec3(65.5, CityGenerator.STREET + 1, 106.5);
	private static final AABB ROOM = new AABB(X - 4, Y - 1, Z - 3, X + 4, Y + 3, Z + 3);

	public static boolean inside(Vec3 p) { return ROOM.contains(p); }

	public static void build(ServerLevel level) {
		Rooms r = new Rooms(level, X, Y, Z);
		for (int x = -5; x <= 4; x++) for (int z = -4; z <= 3; z++) for (int y = -1; y <= 3; y++) r.set(x, y, z, shell(x, y, z));
		BlockState door = Blocks.MANGROVE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST);
		r.set(-5, 0, 0, door); r.set(-5, 1, 0, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		BlockState seat = Blocks.WOOL_STAIRS.purple().defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		for (int x = -1; x <= 1; x++) { r.set(x, 0, -2, seat); r.set(x, 0, -3, Blocks.BOOKSHELF); }
		for (int x = -2; x <= 1; x++) for (int z = -1; z <= 1; z++) r.set(x, 0, z, (x == -2 || x == 1 || z != 0) ? Blocks.CARPET.magenta() : Blocks.CARPET.orange());
		r.set(0, 0, 0, Blocks.DARK_OAK_SLAB); r.set(-1, 0, 0, Blocks.DARK_OAK_SLAB);
		r.set(0, 0, 2, Blocks.BARREL); r.set(0, 1, 2, Things.TELEVISION);
		r.set(3, 0, 2, Blocks.JUKEBOX); r.set(-3, 0, 2, Blocks.NOTE_BLOCK); r.set(2, 0, 2, Blocks.NOTE_BLOCK);
		r.set(3, 0, -3, Blocks.BOOKSHELF); r.set(3, 1, -3, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST)); r.set(3, 0, -2, Blocks.BARREL); r.set(3, 1, -2, Blocks.OCHRE_FROGLIGHT);
		r.set(-4, 0, -3, Blocks.BARREL); r.set(-4, 1, -3, Blocks.POTTED_FERN); r.set(-4, 0, 2, Blocks.FLOWER_POT);
		r.set(-3, 2, -1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	private static Block shell(int x, int y, int z) {
		boolean wall = x == -5 || x == 4 || z == -4 || z == 3;
		if (y == -1) return Blocks.SPRUCE_PLANKS;
		if (y == 3) return Blocks.CALCITE;
		if (!wall) return Blocks.AIR;
		if (x == 4 && y == 1 && (z == 0 || z == -1)) return Blocks.STAINED_GLASS.yellow();
		return y == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DYED_TERRACOTTA.purple();
	}

	/** Opens this many eyes on the walls, beside any that are open already. */
	public static void eyes(ServerLevel level, int n, Random random) {
		Rooms r = new Rooms(level, X, Y, Z); List<Runnable> free = new ArrayList<>();
		for (int y = 1; y <= 2; y++) {
			int h = y;
			for (int x = -4; x <= 3; x++) for (int z : new int[] {-3, 2}) spot(r, free, x, h, z, z < 0 ? Direction.SOUTH : Direction.NORTH);
			for (int z = -2; z <= 1; z++) for (int x : new int[] {-4, 3}) spot(r, free, x, h, z, x < 0 ? Direction.EAST : Direction.WEST);
		}
		Collections.shuffle(free, random);
		free.stream().limit(n).forEach(Runnable::run);
	}

	private static void spot(Rooms r, List<Runnable> free, int x, int y, int z, Direction out) {
		if (r.level().getBlockState(r.pos(x, y, z)).isAir()) free.add(() -> r.set(x, y, z, Things.EYE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, out)));
	}

	public static void shut(ServerLevel level) {
		Rooms r = new Rooms(level, X, Y, Z);
		for (int x = -4; x <= 3; x++) for (int z = -3; z <= 2; z++) for (int y = 1; y <= 2; y++) if (level.getBlockState(r.pos(x, y, z)).is(Things.EYE)) r.set(x, y, z, Blocks.AIR);
	}
}
