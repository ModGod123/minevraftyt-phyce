package dev.phyce.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Building by hand, measured from the middle of a room's floor. */
record Rooms(ServerLevel level, int x, int y, int z) {
	Vec3 at(double dx, double dy, double dz) { return new Vec3(x + dx, y + dy, z + dz); }
	BlockPos pos(int dx, int dy, int dz) { return new BlockPos(x + dx, y + dy, z + dz); }
	void set(int dx, int dy, int dz, Block b) { set(dx, dy, dz, b.defaultBlockState()); }

	/** No neighbor updates: doors, beds and roots stay where they are put. */
	void set(int dx, int dy, int dz, BlockState s) { level.setBlock(pos(dx, dy, dz), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS); }
}
