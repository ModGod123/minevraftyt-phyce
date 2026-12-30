package dev.phyce.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.core.*;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/** The city, the same every time. Streets, blocks and the park come from sums on x and z, so any chunk can be made on its own. */
public final class CityGenerator extends ChunkGenerator {
	public static final MapCodec<CityGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Biome.CODEC.fieldOf("biome").forGetter(g -> g.biome)).apply(i, i.stable(CityGenerator::new)));

	/** The block people walk on is one below this. */
	public static final int STREET = 64;
	private static final int FLOOR = 9, EDGE = 850, SEA = 62;

	private final Holder<Biome> biome;

	public CityGenerator(Holder<Biome> biome) { super(new FixedBiomeSource(biome)); this.biome = biome; }

	@Override protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }

	@Override
	public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures, WorldGenRegion region, Set<Holder<Biome>> biomes) {
		Column c = new Column(chunk); ChunkPos p = chunk.getPos();
		for (int x = p.getMinBlockX(); x <= p.getMaxBlockX(); x++) for (int z = p.getMinBlockZ(); z <= p.getMaxBlockZ(); z++) { c.x = x; c.z = z; column(c); }
		return CompletableFuture.completedFuture(chunk);
	}

	private static final class Column {
		private final ChunkAccess chunk; private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		int x, z;
		Column(ChunkAccess chunk) { this.chunk = chunk; }
		void set(int y, BlockState s) { chunk.setBlockState(at.set(x, y, z), s); }
		void set(int y, Block b) { set(y, b.defaultBlockState()); }
		void fill(int from, int to, Block b) { for (int y = from; y <= to; y++) set(y, b); }
	}

	/** A number from 0 to n - 1 that depends only on where it is. */
	static int pick(int n, int a, int b, int salt) {
		int h = a * 0x1f1f1f1f ^ b * 0x5bd1e995 ^ salt * 0x27d4eb2d;
		h ^= h >>> 15; h *= 0x2c1b3c6d; h ^= h >>> 12; h *= 0x297a2d39; h ^= h >>> 15;
		return Math.floorMod(h, n);
	}

	/** From the middle of the nearest street running the other way: 0 is the center line. */
	private static int lane(int v) { return Math.floorMod(v, 100) - 50; }

	public static boolean inPark(int x, int z) { return park(x, z); }
	static boolean park(int x, int z) { return Math.abs(x) <= 40 && z >= -40 && z <= 140; }

	private static void column(Column c) {
		c.set(FLOOR, Blocks.BEDROCK);
		if (Math.max(Math.abs(c.x), Math.abs(c.z)) > EDGE) { c.fill(FLOOR + 1, 44, Blocks.SAND); c.fill(45, SEA, Blocks.WATER); return; }
		c.fill(FLOOR + 1, STREET - 2, Blocks.STONE);
		if (park(c.x, c.z)) { grounds(c); return; }
		int dx = lane(c.x), dz = lane(c.z);
		if (Math.abs(dx) <= 9 || Math.abs(dz) <= 9) { street(c, dx, dz); return; }
		int i = Math.floorDiv(c.x + 50, 100), j = Math.floorDiv(c.z + 50, 100), lx = c.x - i * 100, lz = c.z - j * 100;
		if (Math.max(Math.abs(lx), Math.abs(lz)) > 34) pavement(c, i, j, lx, lz); else buildings(c, i, j, lx, lz);
	}

	private static void street(Column c, int dx, int dz) {
		boolean crossing = Math.abs(dx) <= 9 && Math.abs(dz) <= 9;
		int across = Math.abs(dx) <= 9 ? dx : dz, along = Math.abs(dx) <= 9 ? c.z : c.x, near = Math.abs(lane(along));
		Block b = Blocks.CONCRETE.gray();
		if (!crossing) {
			if (near >= 11 && near <= 13) { if (Math.floorMod(across, 3) != 0) b = Blocks.CONCRETE.white(); }
			else if (Math.abs(across) == 1) b = Blocks.CONCRETE.yellow();
			else if (pick(9, c.x, c.z, 1) == 0) b = Blocks.CONCRETE.black();
		}
		c.set(STREET - 1, b);
	}

	private static void pavement(Column c, int i, int j, int lx, int lz) {
		boolean kerb = Math.max(Math.abs(lx), Math.abs(lz)) == 40;
		c.set(STREET - 1, kerb ? Blocks.POLISHED_ANDESITE : (c.x + c.z) % 2 == 0 ? Blocks.SMOOTH_STONE : Blocks.STONE);
		int ax = Math.abs(lx), az = Math.abs(lz);
		if (ax == 38 && (az == 12 || az == 38) || az == 38 && ax == 12) lamp(c);
		else if (Math.max(ax, az) == 35) awning(c, i, j, lx, lz);
	}

	private static void lamp(Column c) { c.fill(STREET, STREET + 3, Blocks.DARK_OAK_FENCE); c.set(STREET + 4, Blocks.OCHRE_FROGLIGHT); }

	private static final Block[] WALLS = {Blocks.BRICKS, Blocks.TERRACOTTA, Blocks.MUD_BRICKS, Blocks.STONE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.SANDSTONE, Blocks.CALCITE, Blocks.POLISHED_DIORITE};

	/** Four lots to a side, 17 blocks each. */
	private static int lot(int l) { return Math.min(3, Math.floorDiv(l + 34, 17)); }

	private static int height(int i, int j, int a, int b) {
		double middle = Math.hypot(i, j - 0.5); int far = Math.max(Math.abs(i), Math.abs(j)), r = pick(100, i * 4 + a, j * 4 + b, 7);
		if (far <= 4) {
			if (middle <= 2.2) return 16 + r * 26 / 100 / 4 * 4;
			if (i <= -3 && j >= 1) return 7 + r % 4;
			return middle <= 3.6 ? 12 + r * 16 / 100 / 4 * 4 : 8 + r % 2 * 4;
		}
		if (far > 6) return j >= 7 || j <= -7 || i <= -7 ? 0 : 7 + r % 4;
		return j <= -5 ? 12 + r % 4 * 4 : j >= 5 ? 5 + r % 2 : i >= 5 ? 7 + r % 5 : 16 + r % 3 * 4;
	}

	private static void buildings(Column c, int i, int j, int lx, int lz) {
		int a = lot(lx), b = lot(lz), tall = height(i, j, a, b);
		c.set(STREET - 1, Blocks.SMOOTH_STONE);
		if (tall == 0) { c.set(STREET - 1, j >= 7 ? Blocks.GRASS_BLOCK : j <= -7 ? Blocks.SAND : Blocks.CONCRETE.gray()); return; }
		if (tower(c)) return;
		if (a > 0 && a < 3 && b > 0 && b < 3) { c.set(STREET - 1, (lx + lz) % 5 == 0 ? Blocks.GRAVEL : Blocks.ANDESITE); return; }
		int u = lx + 34 - a * 17, v = lz + 34 - b * 17, w = a == 3 ? 17 : 16, d = b == 3 ? 17 : 16;
		int top = STREET + tall; Block wall = WALLS[pick(WALLS.length, i * 4 + a, j * 4 + b, 3)];
		boolean side = u == 0 || u == w, end = v == 0 || v == d;
		if (!side && !end) { c.set(top, Blocks.STONE_BRICKS); if (pick(40, c.x, c.z, 5) == 0 && u > 3 && v > 3) c.set(top + 1, Blocks.IRON_BLOCK); return; }
		if (home(c, wall, top)) return;
		boolean corner = side && end; int run = side ? v : u, open = run % 4;
		for (int y = STREET; y <= top; y++) {
			int floor = (y - STREET) % 4; Block at = wall;
			boolean glass = !corner && open != 0 && y < top - 1;
			if (glass && y < STREET + 3) at = pick(3, i * 4 + a, j * 4 + b, 9) == 0 ? Blocks.STAINED_GLASS.yellow() : Blocks.GLASS;
			else if (glass && y > STREET + 3 && (floor == 1 || floor == 2) && open != 2) at = pick(5, c.x * 7 + (y - STREET) / 4, c.z, 11) == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.TINTED_GLASS;
			c.set(y, at);
		}
		if (!corner) for (int y = STREET; y < STREET + 1; y++) if (open != 0) c.set(y, Blocks.POLISHED_DEEPSLATE);
		c.set(top + 1, Blocks.STONE_BRICK_SLAB);
	}

	/** The Sky tower: 188 blocks up, a flat roof of 34 by 34 with a wall round it, and gold lift doors at (66, 0). */
	private static boolean tower(Column c) {
		int u = c.x - 66, v = c.z + 17, top = STREET + 187; if (u < 0 || u > 34 || v < 0 || v > 34) return false;
		boolean side = u == 0 || u == 34, end = v == 0 || v == 34; int run = side ? v : u;
		if (!side && !end) { c.set(top, Blocks.POLISHED_DEEPSLATE); if (u > 24 && v > 8 && v < 26 && (u + v) % 7 == 0) c.set(top, Blocks.SEA_LANTERN); return true; }
		for (int y = STREET; y <= top + 1; y++) { int f = (y - STREET) % 5; c.set(y, y > top ? Blocks.POLISHED_DEEPSLATE : side && end || run % 6 == 0 ? Blocks.QUARTZ_PILLAR : f == 4 ? Blocks.POLISHED_DEEPSLATE : pick(11, c.x * 5 + (y - STREET) / 5, c.z, 17) == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.STAINED_GLASS.blue()); }
		if (u == 0 && Math.abs(c.z) <= 2) { c.fill(STREET, STREET + 3, Blocks.POLISHED_DEEPSLATE); if (Math.abs(c.z) <= 1) c.fill(STREET, STREET + 2, Blocks.GOLD_BLOCK); }
		return true;
	}

	private static void awning(Column c, int i, int j, int lx, int lz) {
		int a = lot(Math.clamp(lx, -34, 34)), b = lot(Math.clamp(lz, -34, 34));
		if (Math.abs(lx) == 35 && Math.abs(lz) == 35 || height(i, j, a, b) == 0 || c.x == 65 && c.z >= 100 && c.z <= 112) { if (c.x == 65 && (c.z == 105 || c.z == 107)) c.set(STREET, Blocks.POTTED_RED_TULIP); return; }
		int run = Math.abs(lx) == 35 ? lz : lx;
		c.set(STREET + 3, run % 2 == 0 ? Blocks.WOOL_SLAB.white() : List.of(Blocks.WOOL_SLAB.red(), Blocks.WOOL_SLAB.green(), Blocks.WOOL_SLAB.orange(), Blocks.WOOL_SLAB.blue()).get(pick(4, i * 4 + a, j * 4 + b, 13)));
	}

	/** Your house: a red door at (66, 106), facing the park. */
	private static boolean home(Column c, Block wall, int top) {
		if (c.x != 66 || c.z < 100 || c.z > 112) return false;
		c.fill(STREET, top, Blocks.BRICKS); c.set(top + 1, Blocks.STONE_BRICK_SLAB);
		if (c.z == 106) {
			BlockState door = Blocks.MANGROVE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
			c.set(STREET, door); c.set(STREET + 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)); c.set(STREET + 2, Blocks.OCHRE_FROGLIGHT);
		} else if ((c.z == 103 || c.z == 109) || c.z == 102 || c.z == 110) { c.set(STREET + 1, Blocks.STAINED_GLASS.yellow()); c.set(STREET + 2, Blocks.STAINED_GLASS.yellow()); }
		return true;
	}

	// Central park

	private static void grounds(Column c) {
		int x = c.x, z = c.z; double pond = Math.hypot(x + 16, (z - 56) * 1.2), ring = Math.hypot(x - 2.5, z - 60), stand = Math.hypot(x + 18, z - 75);
		c.set(STREET - 1, Blocks.GRASS_BLOCK);
		if (Math.max(Math.abs(x), Math.abs(z - 50) - 50) == 40) { c.set(STREET - 1, Blocks.POLISHED_ANDESITE); if (!gate(x, z)) c.set(STREET, Blocks.IRON_BARS); return; }
		if (pond < 8) { c.set(STREET - 2, Blocks.SAND); c.set(STREET - 1, Blocks.WATER); return; }
		if (pond < 9.2) { c.set(STREET - 1, Blocks.SAND); return; }
		if (stand < 4.5) { bandstand(c, x + 18, z - 75, stand); return; }
		if (ring < 3.6 && ring > 2.6) { c.set(STREET - 1, Blocks.MYCELIUM); if (pick(2, x, z, 21) == 0) c.set(STREET, pick(3, x, z, 22) == 0 ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM); return; }
		if (path(x, z)) { c.set(STREET - 1, pick(4, x, z, 23) == 0 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH); return; }
		if (lampSpot(x, z)) { lamp(c); return; }
		tree(c, x, z);
		if (c.chunk.getBlockState(c.at.set(x, STREET, z)).isAir()) { int g = pick(40, x, z, 24); if (g < 6) c.set(STREET, Blocks.SHORT_GRASS); else if (g == 6) c.set(STREET, Blocks.OXEYE_DAISY); else if (g == 7) c.set(STREET, Blocks.ALLIUM); }
	}

	private static boolean gate(int x, int z) { return Math.abs(x) <= 2 || Math.abs(z - 50) <= 2 || Math.abs(z - 106) <= 2 || Math.abs(z - 22) <= 2; }

	private static boolean path(int x, int z) {
		double bend = Math.sin(z / 14.0) * 5;
		return Math.abs(x - bend) <= 1.6 || Math.abs(z - 50) <= 1 || Math.abs(z - 106 - Math.sin(x / 9.0) * 2) <= 1.2 || Math.abs(z - 22 - Math.sin(x / 8.0) * 2) <= 1.2;
	}

	private static boolean lampSpot(int x, int z) { return Math.floorMod(z + 40, 18) == 9 && x == (int) Math.round(Math.sin(z / 14.0) * 5) + 3 || Math.floorMod(x, 18) == 9 && (z == 47 || z == 109 || z == 25); }

	private static void bandstand(Column c, int x, int z, double r) {
		c.set(STREET - 1, Blocks.STONE_BRICKS); c.set(STREET, Blocks.SPRUCE_SLAB);
		if (Math.abs(x) == 3 && Math.abs(z) == 3 || r > 3.6 && (x == 0 || z == 0) && x + z != 4) c.fill(STREET + 1, STREET + 3, Blocks.BIRCH_FENCE);
		c.set(STREET + 4 + (r < 2 ? 1 : 0), r < 2 ? Blocks.WARPED_PLANKS : Blocks.DARK_PRISMARINE);
	}

	/** At most one tree to each 8 by 8 square. A column looks at the squares around it, so leaves may cross chunk borders. */
	private static void tree(Column c, int x, int z) {
		for (int i = Math.floorDiv(x, 8) - 1; i <= Math.floorDiv(x, 8) + 1; i++) for (int j = Math.floorDiv(z, 8) - 1; j <= Math.floorDiv(z, 8) + 1; j++) {
			if (pick(100, i, j, 31) > 62) continue;
			int tx = i * 8 + 1 + pick(6, i, j, 32), tz = j * 8 + 1 + pick(6, i, j, 33), tall = 5 + pick(4, i, j, 34); boolean birch = pick(4, i, j, 35) == 0;
			if (!clear(tx, tz)) continue;
			if (x == tx && z == tz) c.fill(STREET, STREET + tall, birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG);
			BlockState leaves = (birch ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
			for (int y = tall - 2; y <= tall + 2; y++) {
				double r = Math.sqrt((x - tx) * (x - tx) + (z - tz) * (z - tz) + (y - tall) * (y - tall) * 1.5);
				if (r < 3.3 - pick(3, x * 3 + y, z, 36) * 0.35 && c.chunk.getBlockState(c.at.set(x, STREET + y, z)).isAir()) c.set(STREET + y, leaves);
			}
		}
	}

	/** Where trees may stand: off the paths, out of the water, and away from people. */
	private static boolean clear(int x, int z) {
		if (Math.abs(x) > 36 || z < -36 || z > 136) return false;
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (path(x + a, z + b) || lampSpot(x + a, z + b)) return false;
		return Math.hypot(x + 16, (z - 56) * 1.2) > 11 && Math.hypot(x - 2.5, z - 60) > 7 && Math.hypot(x + 18, z - 75) > 8;
	}

	@Override public void spawnOriginalMobs(WorldGenRegion region) {}
	@Override public int getGenDepth() { return 384; }
	@Override public int getMinY() { return -64; }
	@Override public int getSeaLevel() { return SEA; }
	@Override public int getSpawnHeight(LevelHeightAccessor level) { return STREET; }
	@Override public void addDebugScreenInfo(BiConsumer<String, String> add, RandomState random, BlockPos feet, SamplerContext context) {}

	@Override public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
		NoiseColumn n = new NoiseColumn(level.getMinY(), STREET - level.getMinY());
		for (int y = FLOOR; y < STREET; y++) n.setSolid(y);
		return n;
	}
}
