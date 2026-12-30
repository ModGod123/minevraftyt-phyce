package dev.phyce.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.phyce.core.Shops;
import dev.phyce.play.Kit;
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

	private static BlockState b(String city) { return Kit.CITY.get(city).defaultBlockState(); }
	private static BlockState b(String city, boolean alongX) { return alongX ? b(city).setValue(CityBlock.AXIS, Direction.Axis.X) : b(city); }

	private static void column(Column c) {
		c.set(FLOOR, Blocks.BEDROCK);
		if (Math.max(Math.abs(c.x), Math.abs(c.z)) > EDGE) { c.fill(FLOOR + 1, 44, Blocks.SAND); c.fill(45, SEA, Blocks.WATER); return; }
		c.fill(FLOOR + 1, STREET - 2, Blocks.STONE);
		if (park(c.x, c.z)) { grounds(c); return; }
		int i = Math.floorDiv(c.x + 50, 100), j = Math.floorDiv(c.z + 50, 100); District d = district(i, j);
		if (d == District.BEACH || d == District.FARM || d == District.AIRFIELD) { if (open(c, d)) return; }
		int dx = lane(c.x), dz = lane(c.z);
		if (Math.abs(dx) <= 9 || Math.abs(dz) <= 9) { street(c, dx, dz); return; }
		int lx = c.x - i * 100, lz = c.z - j * 100;
		if (Math.max(Math.abs(lx), Math.abs(lz)) > 34) pavement(c, i, j, lx, lz, d); else block(c, i, j, lx, lz, d);
	}

	private static void street(Column c, int dx, int dz) {
		boolean crossing = Math.abs(dx) <= 9 && Math.abs(dz) <= 9, alongX = Math.abs(dz) <= 9; int across = alongX ? dz : dx, along = alongX ? c.x : c.z, near = Math.abs(lane(along)); BlockState b = b(pick(23, c.x / 3, c.z / 2, 1) == 0 ? "asphalt_patched" : "asphalt");
		if (!crossing) {
			if (near >= 11 && near <= 13) { if (Math.floorMod(across, 2) != 0) b = b("asphalt_stripe"); }
			else if (near == 15 && (across > 0) == (lane(along) * (alongX ? 1 : -1) < 0) && across != 0) b = b("asphalt_edge", !alongX);
			else if (across == 0) b = b("asphalt_center", alongX);
			else if (Math.abs(across) == 9) b = b("asphalt_edge", alongX);
		}
		c.set(STREET - 1, b);
	}

	/** Which way out to the street from this side of the block: 0 west, 90 north, 180 east, 270 south, in sixteenths. */
	private static int out(int lx, int lz) { return Math.abs(lx) >= Math.abs(lz) ? lx > 0 ? 8 : 0 : lz > 0 ? 12 : 4; }

	private static void pavement(Column c, int i, int j, int lx, int lz, District d) {
		int ax = Math.abs(lx), az = Math.abs(lz), edge = Math.max(ax, az), run = ax >= az ? lz : lx, side = out(lx, lz), face = side + 12 & 15;
		c.set(STREET - 1, edge == 40 ? b("kerb") : b("paving"));
		boolean home = c.x >= 60 && c.x <= 66 && c.z >= 100 && c.z <= 112;
		if (home) { if (c.x == 65 && (c.z == 104 || c.z == 108)) c.set(STREET, Blocks.POTTED_RED_TULIP); return; }
		if (edge == 38 && ax != az) {
			int r = pick(100, c.x, c.z, 41); boolean leafy = d != District.YARDS && d != District.HARBOR;
			if (Math.abs(run) == 14) prop(c, "street_lamp", side, 1);
			else if (leafy && (Math.abs(run) == 5 || Math.abs(run) == 24)) { c.set(STREET - 1, Blocks.ROOTED_DIRT); prop(c, "street_tree", pick(16, c.x, c.z, 42), d == District.SUBURBS ? 1 : pick(4, c.x, c.z, 43) == 0 ? 0 : 1); }
			else if (Math.abs(run) == 32) { if (r < 30) prop(c, "street_hydrant", face, 1); else if (r < 55) prop(c, "street_mailbox", face, 1); else if (r < 80) prop(c, "street_bin", side, 1); }
			else if (Math.abs(run) == 10 && r < 40) prop(c, r < 20 ? "street_news" : "street_bin", face, 1);
			else if (Math.abs(run) == 19 && r < 45) prop(c, "street_bench", face, 1);
			else if (d.tall && Math.floorMod(run, 6) == 2 && r < 40) prop(c, "street_meter", face, 1);
		} else if (ax == 38 && az == 38) prop(c, "street_signal", new int[] {0, 4, 8, 12}[lx > 0 ? lz > 0 ? 0 : 3 : lz > 0 ? 1 : 2], 1);
		else if (edge == 35 && ax != az) front(c, i, j, lx, lz, run);
	}

	/** One of the kit's models. Turned in sixteenths; 1 is its own size. */
	private static void prop(Column c, String id, int turn, int size) {
		BlockState s = ((net.minecraft.world.item.BlockItem) Kit.ITEMS.get(id)).getBlock().defaultBlockState().setValue(ModelBlock.TURN, turn).setValue(ModelBlock.SIZE, size); c.set(STREET, s); c.chunk.setBlockEntity(new ModelBlock.Spot(new BlockPos(c.x, STREET, c.z), s));
	}

	// Districts

	private enum District { DOWNTOWN(true), MIDTOWN(true), ROWS(true), YARDS(false), STRIP(true), SUBURBS(false), HARBOR(false), FLATS(true), BEACH(false), FARM(false), AIRFIELD(false); final boolean tall; District(boolean t) { tall = t; } }
	private static District district(int i, int j) {
		double middle = Math.hypot(i, j - 0.5); int far = Math.max(Math.abs(i), Math.abs(j));
		if (far <= 4) return middle <= 2.2 ? District.DOWNTOWN : i <= -3 && j >= 1 ? District.YARDS : middle <= 3.6 ? District.MIDTOWN : District.ROWS;
		if (far <= 6) return j <= -5 ? District.STRIP : j >= 5 ? District.SUBURBS : i >= 5 ? District.HARBOR : District.FLATS;
		return j <= -7 ? District.BEACH : j >= 7 ? District.FARM : i >= 7 ? District.HARBOR : District.AIRFIELD;
	}

	/** Four lots to a side with an alley through the middle, north to south. */
	private static final int[] FROM_X = {-34, -17, 2, 17}, TO_X = {-18, -2, 16, 34}, FROM_Z = {-34, -17, 0, 17}, TO_Z = {-18, -1, 16, 34};
	private static int lot(int l, int[] from, int[] to) { for (int k = 0; k < 4; k++) if (l >= from[k] && l <= to[k]) return k; return -1; }

	private static int height(int i, int j, int a, int b, District d) {
		int r = pick(100, i * 4 + a, j * 4 + b, 7);
		return switch (d) { case DOWNTOWN -> 20 + r * 34 / 100 / 4 * 4; case MIDTOWN -> 16 + r * 16 / 100 / 4 * 4; case ROWS -> 12 + r % 2 * 4; case STRIP -> 12 + r % 4 * 4; case FLATS -> 20 + r % 3 * 4; default -> 9; };
	}

	private static void block(Column c, int i, int j, int lx, int lz, District d) {
		c.set(STREET - 1, b("concrete_dark"));
		if (tower(c) || carPark(c) || plaza(c)) return;
		int a = lot(lx, FROM_X, TO_X), b = lot(lz, FROM_Z, TO_Z);
		if (d == District.SUBURBS) { house(c, i, j, lx, lz); return; } if (d == District.YARDS || d == District.HARBOR) { yard(c, i, j, lx, lz, a, b); return; }
		if (a < 0 || a > 0 && a < 3 && b > 0 && b < 3) { court(c, i, j, lx, lz); return; }
		int u = lx - FROM_X[a], v = lz - FROM_Z[b], w = TO_X[a] - FROM_X[a], h = TO_Z[b] - FROM_Z[b], tall = height(i, j, a, b, d), top = STREET + tall;
		boolean side = u == 0 || u == w, end = v == 0 || v == h;
		if (!side && !end) { roof(c, i, j, a, b, u, v, w, h, top, d); return; }
		if (home(c, top)) return;
		// Only the outer faces look at a street; the others have a few windows on the court.
		boolean street = Math.max(Math.abs(lx), Math.abs(lz)) == 34; int run = side ? v : u, wide = side ? h : w; if (side && end) run = 0;
		face(c, i * 4 + a, j * 4 + b, d, run, wide, top, street, i, j, lx, lz);
	}

	private static final String[] GLASS = {"window", "window", "window_blind", "window", "window_curtain", "window", "window_blind", "window_curtain", "window", "window_lit"}, DARK = {"window_dark", "window_dark", "window_dark", "window_dark", "window_dark", "window_dark", "window_dark", "window_dark", "window_dark_lit"};
	private static final String[][] LOOKS = {
		// wall, window style, trim. Styles: 0 stone grid, 1 brick with single windows, 2 ribbons, 3 curtain wall
		{"limestone", "0", "limestone_trim"}, {"curtain_wall", "3", "steel"}, {"concrete", "2", "concrete_dark"}, {"steel", "3", "steel"}, {"limestone_smooth", "0", "limestone_trim"}, {"brick_dark", "1", "limestone_trim"},
		{"brick_red", "1", "limestone_trim"}, {"brick_cream", "1", "limestone_trim"}, {"brick_brown", "1", "limestone_smooth"}};
	private static final int[][] KINDS = {{0, 0, 1, 2, 3, 4}, {0, 2, 6, 7, 8, 4}, {6, 8, 7, 6, 5, 8}, {}, {5, 3, 5, 8, 1, 5}, {}, {}, {2, 2, 7, 6, 2, 2}};

	private static void face(Column c, int p, int q, District d, int run, int wide, int top, boolean street, int i, int j, int lx, int lz) {
		String[] look = LOOKS[KINDS[d.ordinal()][pick(6, p, q, 3)]]; int style = look[1].charAt(0) - '0'; BlockState wall = b(look[0]), trim = b(look[2]); boolean corner = run == 0 || run == wide; if (style == 3) wall = b("steel");
		int door = street ? doorAt(c.x, c.z) : -1; Shops.Door shop = door < 0 ? null : Shops.DOORS.get(door / 16); int off = door < 0 ? 0 : door % 16 - 8;
		for (int y = STREET; y <= top; y++) {
			int h = y - STREET, f = (h - 4) % 4; BlockState at = wall; long room = pick(1 << 16, p * 31 + run / 3, q * 17 + h / 4 * 7 + (street ? 0 : 5), 11);
			if (h < 4) {
				if (!street) at = corner || run % 5 != 2 || h != 1 ? wall : b(DARK[(int) (room % DARK.length)]);
				else if (shop != null) at = h == 3 ? wall : off == 0 ? b(h == 0 ? "shop_door" : h == 1 ? "shop_door_top" : "shop_base") : Math.abs(off) == 1 && h == 2 ? b("goods_" + goods(shop)) : h == 0 ? b("shop_base") : b("goods_" + goods(shop));
				else if (corner || run % 5 == 0) at = h == 3 ? trim : style == 1 ? b("limestone_smooth") : wall;
				else at = h == 3 ? trim : h == 0 ? b("shop_base") : run == 7 ? b(h == 1 ? "shop_door" : "shop_door_top") : b(pick(3, p, q, 9) == 0 ? "goods_corner" : pick(3, p, q, 9) == 1 ? "window_dark_lit" : "goods_flowers");
				if (street && shop == null && run == 7 && h == 0) at = b("shop_door"); if (street && shop == null && run == 7 && h == 1) at = b("shop_door_top");
			} else if (y >= top - 1) at = y == top ? trim : wall;
			else if (corner) at = wall;
			else switch (style) {
				case 0 -> at = run % 4 == 0 ? wall : f == 3 ? b("limestone_smooth") : b(GLASS[(int) (room % GLASS.length)]);
				case 1 -> at = run % 3 == 0 || f == 0 || f == 3 ? f == 0 && run % 3 != 0 ? b("limestone_smooth") : wall : b(GLASS[(int) (room % GLASS.length)]);
				case 2 -> at = f == 1 || f == 2 ? run % 8 == 0 ? wall : b(DARK[(int) (room % DARK.length)]) : wall;
				default -> at = f == 3 || run % 5 == 0 ? wall : room % 13 == 0 ? b("window_dark_lit") : b("curtain_wall");
			}
			if (d == District.STRIP && street && h > 3 && (h == 4 || h == 8) && !corner) at = b(pick(2, p, q, 19) == 0 ? "neon_pink" : "neon_cyan", side(lx, lz));
			c.set(y, at);
		}
		c.set(top + 1, style == 3 ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.SMOOTH_SANDSTONE_SLAB);
	}
	private static boolean side(int lx, int lz) { return Math.abs(lz) == 34; }
	private static String goods(Shops.Door d) { return d.kind() == 0 ? "corner" : d.kind() == 1 ? "bottles" : "boxes"; }

	/** The shop door this bit of wall belongs to, times 16, plus 8, plus how far to the side of the door it is; -1 for none. */
	private static int doorAt(int x, int z) { for (int n = 0; n < Shops.DOORS.size(); n++) { Shops.Door d = Shops.DOORS.get(n); int off = d.nx() != 0 ? z - d.z() : x - d.x(); if ((d.nx() != 0 ? x == d.x() : z == d.z()) && Math.abs(off) <= 3) return n * 16 + 8 + off; } return -1; }

	/** What hangs over the pavement: a shop's sign, or an awning. */
	private static void front(Column c, int i, int j, int lx, int lz, int run) {
		int wx = Math.abs(lx) == 35 ? c.x - Integer.signum(lx) : c.x, wz = Math.abs(lz) == 35 ? c.z - Integer.signum(lz) : c.z, door = doorAt(wx, wz); District d = district(i, j); if (!d.tall || tower(wx, wz) || plazaAt(wx, wz) || carParkAt(wx, wz)) return;
		if (door >= 0) {
			if (door % 16 != 8) return; Shops.Door s = Shops.DOORS.get(door / 16); Direction out = s.nx() > 0 ? Direction.EAST : s.nx() < 0 ? Direction.WEST : s.nz() > 0 ? Direction.SOUTH : Direction.NORTH; BlockState b = Kit.SIGN.defaultBlockState().setValue(ShopSign.FACING, out);
			c.set(STREET + 3, b); c.chunk.setBlockEntity(new ShopSign.Board(new BlockPos(c.x, STREET + 3, c.z), b).says(s.sign())); return;
		}
		int a = lot(Math.clamp(lx, -34, 34), FROM_X, TO_X), b = lot(Math.clamp(lz, -34, 34), FROM_Z, TO_Z), k = pick(6, i * 4 + a, j * 4 + b, 13); if (a < 0 || k > 3 || doorAt(wx + (Math.abs(lz) == 35 ? 1 : 0), wz + (Math.abs(lx) == 35 ? 1 : 0)) >= 0 || doorAt(wx - (Math.abs(lz) == 35 ? 1 : 0), wz - (Math.abs(lx) == 35 ? 1 : 0)) >= 0) return;
		c.set(STREET + 3, Math.floorMod(run, 2) == 0 ? Blocks.WOOL_SLAB.white() : List.of(Blocks.WOOL_SLAB.red(), Blocks.WOOL_SLAB.green(), Blocks.WOOL_SLAB.orange(), Blocks.WOOL_SLAB.blue()).get(k));
	}

	private static void roof(Column c, int i, int j, int a, int b, int u, int v, int w, int h, int top, District d) {
		c.set(top - 1, b("roof")); int k = pick(5, i * 4 + a, j * 4 + b, 15), cx = w / 2, cz = h / 2; double r = Math.hypot(u - cx, v - cz);
		if (k == 0 && d != District.DOWNTOWN) { // a water tower on four legs
			if (Math.abs(u - cx) == 1 && Math.abs(v - cz) == 1) c.fill(top, top + 2, Blocks.DARK_OAK_FENCE); if (r < 2.5) { c.fill(top + 3, top + 6, r > 1.5 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.WATER); c.set(top + 3, Blocks.STRIPPED_DARK_OAK_WOOD); c.set(top + 7, r < 1.5 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_OAK_SLAB); }
		} else if (k <= 2) { if (u > 3 && u < 8 && v > 4 && v < 9) { boolean e = u == 4 || u == 7 || v == 5 || v == 8; c.fill(top, top + 2, e ? Kit.CITY.get("concrete") : Blocks.STONE); c.set(top + 3, Blocks.SMOOTH_STONE_SLAB); } else if (u > w - 6 && u < w - 2 && v > h - 7 && v < h - 3) c.set(top, b("corrugated")); }
		else if (u % 6 == 3 && v % 7 == 3) c.set(top, b("corrugated"));
	}

	/** Behind the buildings: bins, bags, and in twelve of them somebody by a fire. */
	private static void court(Column c, int i, int j, int lx, int lz) {
		c.set(STREET - 1, b("asphalt_patched")); int r = pick(1000, c.x, c.z, 51);
		if (fire(i, j) && lx == 0 && lz == 5) { c.set(STREET, Blocks.CAMPFIRE); return; }
		if (Math.abs(lx) <= 1 && Math.abs(lz) < 34 && !(Math.abs(lz) > 16)) return; if (Math.abs(lz) > 16) return;
		if ((lx == -16 || lx == 15) && lz % 8 == 3) prop(c, "street_dumpster", lx < 0 ? 4 : 12, 1); else if (r < 12) prop(c, "street_bag", pick(16, c.x, c.z, 52), 1); else if (r < 15) prop(c, "street_cone", 0, 1);
	}
	private static final int[][] FIRES = {{-1, 1}, {1, -1}, {2, 0}, {-2, 1}, {-1, -2}, {1, 2}, {2, 2}, {-2, -2}, {3, 0}, {0, 3}, {0, -3}, {-3, -1}};
	private static boolean fire(int i, int j) { for (int[] f : FIRES) if (f[0] == i && f[1] == j) return true; return false; }
	/** Where each alley dealer stands. */
	public static net.minecraft.world.phys.Vec3 dealer(int n) { return new net.minecraft.world.phys.Vec3(FIRES[n][0] * 100 + 1.5, STREET, FIRES[n][1] * 100 + 3.5); }

	// Where nobody builds upwards

	private static void house(Column c, int i, int j, int lx, int lz) {
		int a = Math.clamp((lx + 34) / 23, 0, 2), row = lz < 0 ? 0 : 1, u = lx + 34 - a * 23, v = lz < 0 ? lz + 34 : 34 - lz, k = pick(4, i * 3 + a, j * 2 + row, 61); // v counts from the street
		c.set(STREET - 1, Blocks.GRASS_BLOCK); String wall = new String[] {"siding", "brick_red", "siding", "brick_cream"}[k];
		if (u >= 17 && u <= 19 && v < 14) { c.set(STREET - 1, b("concrete")); return; } if (u == 9 && v < 7) { c.set(STREET - 1, b("paving_small")); return; }
		if (u < 3 || u > 15 || v < 7 || v > 17) { if (u == 11 && v == 24) prop(c, "street_tree", k * 3, 1); else if (pick(9, c.x, c.z, 62) == 0) c.set(STREET, Blocks.SHORT_GRASS); else if ((u == 5 || u == 13) && v == 6) c.set(STREET, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)); return; }
		boolean edge = u == 3 || u == 15 || v == 7 || v == 17; int ridge = 6 - Math.abs(v - 12);
		if (edge) for (int h = 0; h < 4 + (u == 3 || u == 15 ? ridge : 0); h++) c.set(STREET + h, u == 9 && v == 7 && h < 2 ? b(h == 0 ? "shop_door" : "shop_door_top") : (h == 1 || h == 2) && (v == 7 || v == 17 ? u % 3 == 0 && u != 9 && u != 3 && u != 15 : v == 10 || v == 14) ? b(pick(4, u + i, v + j, 63) == 0 ? "window_lit" : "window_curtain") : b(wall));
		else c.set(STREET + 3, b("concrete"));
		c.set(STREET + 3 + ridge, v == 12 ? b("shingles") : Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, v < 12 == lz < 0 ? Direction.SOUTH : Direction.NORTH)); if (u == 12 && v == 14) c.fill(STREET + 4, STREET + 10, Kit.CITY.get("brick_red"));
	}

	private static void yard(Column c, int i, int j, int lx, int lz, int a, int b) {
		c.set(STREET - 1, b("asphalt_patched")); int half = lx < 0 ? 0 : 1, u = lx < 0 ? lx + 34 : lx - 2, v = lz + 34; if (lx >= -2 && lx <= 1) return;
		if (pick(5, i * 2 + half, j, 71) > 1) { // a warehouse
			int w = 32; if (u > w || v < 3 || v > 60) return; boolean edge = u == 0 || u == w || v == 3 || v == 60; int ridge = 11 - Math.abs(u - 16) / 4; String wall = pick(2, i * 2 + half, j, 72) == 0 ? "corrugated" : "brick_brown";
			if (edge) for (int h = 0; h <= ridge; h++) { boolean gate = (v == 3 || v == 60) && Math.abs(u - 16) <= 3 && h < 6 || (u == 0 || u == w) && v % 14 > 9 && h < 5; c.set(STREET + h, gate ? b("shutter") : h == 0 ? b("concrete_dark") : h == 7 && (v % 5 != 0 && (u == 0 || u == w)) ? b("window_dark") : b(wall)); }
			else c.set(STREET + ridge, b("corrugated", true)); return;
		}
		int cx = Math.floorDiv(u, 5), cz = Math.floorDiv(v, 9), pu = Math.floorMod(u, 5), pv = Math.floorMod(v, 9); int stack = pick(5, i * 40 + half * 8 + cx, j * 20 + cz, 73) - 1; // containers, piled up
		if (pu < 3 && pv < 7 && stack > 0) for (int n = 0; n < stack; n++) { String color = new String[] {"container_red", "container_blue", "container_green", "container_yellow"}[pick(4, i * 40 + half * 8 + cx, j * 20 + cz, 74 + n)]; for (int h = 0; h < 3; h++) c.set(STREET + n * 3 + h, b(pv == 0 && h < 3 && pu == 1 ? "shutter" : color, pv != 0 && pv != 6)); }
	}

	/** Beach, fields and the airfield. False where the streets go on as everywhere else. */
	private static boolean open(Column c, District d) {
		int x = c.x, z = c.z, dx = lane(x), dz = lane(z);
		if (d == District.BEACH) {
			if (Math.abs(dz) <= 9 && z > -690 || Math.abs(dx) <= 9 && z > -690) return false;
			if (z < -735) { boolean walk = Math.abs(x - 45) <= 4 && z > -800; c.set(STREET - 1, Blocks.SAND); if (walk) c.set(STREET - 1, Blocks.SPRUCE_PLANKS); wheel(c); return true; }
			c.set(STREET - 1, z < -690 ? Blocks.SPRUCE_PLANKS : Blocks.SAND); wheel(c); if (z == -692 && Math.floorMod(x, 14) == 3) prop(c, "street_parklamp", 0, 1); else if (z == -694 && Math.floorMod(x, 14) == 9) prop(c, "street_bench", 0, 1); return true;
		}
		if (d == District.AIRFIELD) {
			if (Math.abs(x + 800) <= 14 && z >= -400 && z <= 440) { c.set(STREET - 1, x == -800 && Math.floorMod(z, 12) < 7 ? b("asphalt_stripe") : Math.abs(x + 800) == 13 ? b("asphalt_edge") : (z < -385 || z > 425) && x % 2 == 0 ? b("asphalt_stripe") : b("asphalt")); return true; }
			if (x > -690 && (Math.abs(dx) <= 9 || Math.abs(dz) <= 9)) return false; c.set(STREET - 1, Blocks.GRASS_BLOCK); return true;
		}
		if (Math.abs(dx) <= 4 || Math.abs(dz) <= 4) { c.set(STREET - 1, pick(4, x, z, 81) == 0 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH); return true; }
		int i = Math.floorDiv(x + 50, 100), j = Math.floorDiv(z + 50, 100), lx = x - i * 100, lz = z - j * 100, crop = pick(4, i, j, 82);
		if (Math.max(Math.abs(lx), Math.abs(lz)) > 43) { c.set(STREET - 1, Blocks.GRASS_BLOCK); if (Math.max(Math.abs(lx), Math.abs(lz)) == 44) c.set(STREET, Blocks.OAK_FENCE); return true; }
		if (lx > 18 && lx < 36 && lz > -38 && lz < -14) { barn(c, lx - 19, lz + 37); return true; }
		boolean furrow = Math.floorMod(x, 3) == 0; c.set(STREET - 1, furrow ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7)); if (!furrow) c.set(STREET, switch (crop) { case 0 -> Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7); case 1 -> Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 6); case 2 -> Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 4); default -> Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 5); });
		return true;
	}
	private static void barn(Column c, int u, int v) {
		c.set(STREET - 1, Blocks.COARSE_DIRT); boolean edge = u == 0 || u == 16 || v == 0 || v == 22; int ridge = 5 + Math.min(u, 16 - u) * 3 / 4;
		if (edge) for (int h = 0; h < ridge; h++) c.set(STREET + h, (v == 0 || v == 22) && Math.abs(u - 8) <= 2 && h < 4 ? Blocks.AIR : u % 8 == 0 && (v == 0 || v == 22) ? Blocks.CONCRETE.white() : Blocks.CONCRETE.red()); c.set(STREET + ridge, b("shingles"));
	}

	/** The big wheel: hub at (0, 23, -705), radius 19. */
	private static void wheel(Column c) {
		if (Math.abs(c.x) > 21 || c.z < -707 || c.z > -703) return; boolean rim = c.z == -706 || c.z == -704;
		for (int y = 2; y <= 44; y++) {
			double dx = c.x, dy = y - 23, r = Math.hypot(dx, dy), a = Math.atan2(dy, dx), spoke = Math.abs(Math.sin(a * 6)) * r;
			if (rim && (Math.abs(r - 19) < 0.75 || r < 19 && spoke < 0.85 || Math.abs(r - 9) < 0.7)) c.set(STREET + y, r > 18 && Math.floorMod(Math.round(a * 19), 3) == 0 ? b("neon_pink") : b("steel")); else if (c.z == -705 && r < 1.5) c.set(STREET + y, b("steel"));
		}
		for (int n = 0; n < 12; n++) { double a = n * Math.PI / 6; int gx = (int) Math.round(Math.cos(a) * 19), gy = 23 + (int) Math.round(Math.sin(a) * 19) - 1; if (Math.abs(c.x - gx) <= 1 && c.z == -705) for (int h = -1; h <= 1; h++) c.set(STREET + gy + h, b(new String[] {"container_red", "container_blue", "container_yellow", "container_green"}[n % 4])); }
		double leg = Math.abs(Math.abs(c.x) - 10); if (rim) for (int y = 0; y <= 23; y++) if (Math.abs(Math.abs(c.x) - (23 - y) * 0.45) < 0.8) c.set(STREET + y, b("steel"));
	}

	// Landmarks of the middle

	private static boolean carParkAt(int x, int z) { return x >= 66 && x <= 100 && z >= -117 && z <= -83; }
	/** Four levels to drive on, with ramps along the north and the south wall. */
	private static boolean carPark(Column c) {
		if (!carParkAt(c.x, c.z)) return false; int u = c.x - 66, v = c.z + 117; boolean pillar = u % 11 == 0 && (v == 0 || v == 34 || v % 11 == 6), edge = u == 0 || u == 34 || v == 0 || v == 34; c.set(STREET - 1, b("concrete"));
		for (int l = 0; l < 4; l++) {
			int y = STREET + l * 4; boolean up = l < 4 && (l % 2 == 0 ? v >= 2 && v <= 8 : v >= 26 && v <= 32) && u >= 8 && u <= 27, below = l > 0 && ((l - 1) % 2 == 0 ? v >= 2 && v <= 8 : v >= 26 && v <= 32) && u >= 8 && u <= 27;
			if (l > 0 && !below) c.set(y - 1, b("concrete")); if (l < 3 && up) { int rise = (u - 8) / 5; c.set(y + rise, (u - 8) % 5 < 2 && rise < 4 ? Blocks.SMOOTH_STONE_SLAB : Blocks.SMOOTH_STONE_SLAB); if (rise > 0) c.set(y + rise - 1, b("concrete")); }
			if (edge && !(l == 0 && u == 0 && v > 12 && v < 22)) { c.set(y, b("concrete")); } if (pillar) c.fill(y, y + 2, Kit.CITY.get("concrete_dark")); else if (l > 0 && u % 8 == 4 && v % 12 == 10 && !up) c.set(y - 2, Blocks.SEA_LANTERN);
			if (!edge && !up && !below && v % 5 == 0 && (v > 11 && v < 24)) c.set(l == 0 ? STREET - 1 : y - 1, b("asphalt_stripe"));
		}
		return true;
	}

	private static boolean plazaAt(int x, int z) { return Math.abs(x) <= 17 && z >= -92 && z <= -60; }
	private static boolean plaza(Column c) {
		if (!plazaAt(c.x, c.z)) return false; double r = Math.hypot(c.x, c.z + 76); c.set(STREET - 1, b((c.x + c.z & 3) == 0 ? "paving_small" : "limestone_smooth"));
		if (r < 7.5) { c.set(STREET - 1, b("limestone")); if (r > 6.4) c.set(STREET, b("limestone_trim")); else if (r < 1.3) c.fill(STREET, STREET + 3, Kit.CITY.get("limestone")); else c.set(STREET, Blocks.WATER); if (r < 0.6) c.set(STREET + 4, Blocks.WATER); else if (r < 1.3) c.set(STREET + 4, Blocks.SMOOTH_SANDSTONE_SLAB); }
		else if (Math.abs(c.x) == 11 && Math.floorMod(c.z, 8) == 4) prop(c, "street_bench", c.x > 0 ? 12 : 4, 1); else if (Math.abs(c.x) == 14 && Math.floorMod(c.z, 11) == 1) prop(c, "street_tree", pick(16, c.x, c.z, 91), 0); else if (Math.abs(c.x) == 11 && Math.floorMod(c.z, 16) == 8) prop(c, "street_parklamp", 0, 1);
		return true;
	}

	private static boolean tower(int x, int z) { return x >= 66 && x <= 100 && Math.abs(z) <= 17; }
	/** The Sky tower: 188 blocks up, a flat roof of 34 by 34 with a wall round it, and gold lift doors at (66, 0). */
	private static boolean tower(Column c) {
		if (!tower(c.x, c.z)) return false; int u = c.x - 66, v = c.z + 17, top = STREET + 187; boolean side = u == 0 || u == 34, end = v == 0 || v == 34; int run = side ? v : u;
		if (!side && !end) { c.set(top, b("concrete_dark")); if (u > 24 && v > 8 && v < 26 && (u + v) % 7 == 0) c.set(top, Blocks.SEA_LANTERN); return true; }
		for (int y = STREET; y <= top + 1; y++) { int h = y - STREET, f = h % 5; c.set(y, b(y > top ? "steel" : side && end || run % 6 == 5 ? "limestone_smooth" : h < 4 ? h == 3 ? "limestone_trim" : "window_dark_lit" : f == 4 ? "steel" : pick(11, c.x * 5 + h / 5, c.z, 17) == 0 ? "window_dark_lit" : "curtain_wall")); }
		if (u == 0 && Math.abs(c.z) <= 2) { c.fill(STREET, STREET + 3, Kit.CITY.get("limestone_smooth")); if (Math.abs(c.z) <= 1) c.fill(STREET, STREET + 2, Kit.CITY.get("gold_door")); }
		return true;
	}

	/** Your house: a red door at (66, 106), facing the park. */
	private static boolean home(Column c, int top) {
		if (c.x != 66 || c.z < 100 || c.z > 112) return false;
		for (int y = STREET; y <= top; y++) { int f = (y - STREET) % 4; c.set(y, y > STREET + 3 && y < top - 1 && (f == 1 || f == 2) && c.z % 3 != 1 ? b(pick(4, c.z / 3, y / 4, 11) == 0 ? "window_lit" : "window_curtain") : b("brick_red")); } c.set(top, b("limestone_trim")); c.set(top + 1, Blocks.SMOOTH_SANDSTONE_SLAB);
		if (c.z == 106) {
			BlockState door = Blocks.MANGROVE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
			c.set(STREET, door); c.set(STREET + 1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)); c.set(STREET + 2, Blocks.OCHRE_FROGLIGHT);
		} else if ((c.z == 103 || c.z == 109) || c.z == 102 || c.z == 110) { c.set(STREET + 1, b("window_blind")); c.set(STREET + 2, b("window_curtain")); }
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
		if (lampSpot(x, z)) { prop(c, "street_parklamp", 0, 1); return; }
		if (benchSpot(x, z)) { prop(c, "street_bench", z == 52 ? 0 : 4, 1); return; }
		tree(c, x, z);
		if (c.chunk.getBlockState(c.at.set(x, STREET, z)).isAir()) { int g = pick(40, x, z, 24); if (g < 6) c.set(STREET, Blocks.SHORT_GRASS); else if (g == 6) c.set(STREET, Blocks.OXEYE_DAISY); else if (g == 7) c.set(STREET, Blocks.ALLIUM); }
	}

	private static boolean gate(int x, int z) { return Math.abs(x) <= 2 || Math.abs(z - 50) <= 2 || Math.abs(z - 106) <= 2 || Math.abs(z - 22) <= 2; }

	private static boolean path(int x, int z) {
		double bend = Math.sin(z / 14.0) * 5;
		return Math.abs(x - bend) <= 1.6 || Math.abs(z - 50) <= 1 || Math.abs(z - 106 - Math.sin(x / 9.0) * 2) <= 1.2 || Math.abs(z - 22 - Math.sin(x / 8.0) * 2) <= 1.2;
	}

	private static boolean lampSpot(int x, int z) { return Math.floorMod(z + 40, 18) == 9 && x == (int) Math.round(Math.sin(z / 14.0) * 5) + 3 || Math.floorMod(x, 18) == 9 && (z == 47 || z == 109 || z == 25); }

	private static boolean benchSpot(int x, int z) { return Math.floorMod(x, 18) == 4 && z == 52 && Math.abs(x) > 6 || Math.floorMod(z + 40, 18) == 0 && x == (int) Math.round(Math.sin(z / 14.0) * 5) - 3; }

	private static void bandstand(Column c, int x, int z, double r) {
		c.set(STREET - 1, Blocks.STONE_BRICKS); c.set(STREET, Blocks.SPRUCE_SLAB);
		if (Math.abs(x) == 3 && Math.abs(z) == 3 || r > 3.6 && (x == 0 || z == 0) && x + z != 4) c.fill(STREET + 1, STREET + 3, Blocks.BIRCH_FENCE);
		c.set(STREET + 4 + (r < 2 ? 1 : 0), r < 2 ? Blocks.WARPED_PLANKS : Blocks.DARK_PRISMARINE);
	}

	/** At most one tree to each 8 by 8 square. */
	private static void tree(Column c, int x, int z) {
		int i = Math.floorDiv(x, 8), j = Math.floorDiv(z, 8); if (pick(100, i, j, 31) > 62 || x != i * 8 + 1 + pick(6, i, j, 32) || z != j * 8 + 1 + pick(6, i, j, 33) || !clear(x, z)) return;
		int k = pick(9, i, j, 35); prop(c, k < 6 ? "street_tree" : k < 8 ? "wood_birch" : "wood_oak", pick(16, i, j, 34), k == 5 ? 0 : 1);
	}

	/** Where trees may stand: off the paths, out of the water, and away from people. */
	private static boolean clear(int x, int z) {
		if (Math.abs(x) > 36 || z < -36 || z > 136) return false;
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (path(x + a, z + b) || lampSpot(x + a, z + b) || benchSpot(x + a, z + b)) return false;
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
