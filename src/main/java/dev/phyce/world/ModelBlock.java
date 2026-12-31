package dev.phyce.world;

import dev.phyce.core.Catalog;
import dev.phyce.entity.Seat;
import dev.phyce.play.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** One of the kit's models, standing in the world: furniture, a street lamp, a tree from the walks. */
public class ModelBlock extends BaseEntityBlock {
	public static final IntegerProperty TURN = BlockStateProperties.ROTATION_16;
	/** 0 small, 1 as it is, 2 giant. Only plants use it. */
	public static final IntegerProperty SIZE = IntegerProperty.create("size", 0, 2);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final float[] SCALE = {0.5f, 1, 2.2f};
	private static final Map<String, Integer> LAMPS = Map.ofEntries(Map.entry("home_lava_lamp", 9), Map.entry("home_floor_lamp", 14), Map.entry("home_television", 8), Map.entry("den_grow_lamp", 13), Map.entry("den_table_lamp", 12), Map.entry("den_laptop", 5), Map.entry("den_stove", 7),
		Map.entry("street_lamp", 15), Map.entry("street_parklamp", 14), Map.entry("street_signal", 6), Map.entry("grow_caps", 6), Map.entry("grow_plant_5", 6), Map.entry("grow_plant_old_5", 7),
		Map.entry("wood_lamp", 14), Map.entry("wood_candle", 13), Map.entry("wood_shroomc", 9), Map.entry("wood_crystal", 8), Map.entry("wood_moon", 13), Map.entry("wood_jelly", 9), Map.entry("wood_curl", 5));
	/** How high you sit, on what can be sat on. */
	private static final Map<String, Double> SEATS = Map.of("home_couch", 0.42, "den_stool", 0.62, "den_cot", 0.5, "street_bench", 0.45, "wood_eyeball", 1.7);

	/** What the kit built looking another way than +z, in sixteenths of a turn. */
	private static final Map<String, Integer> FRONT = Map.of("home_television", 8, "home_speaker", 8, "den_stove", 8, "den_laptop", 8, "den_photographs", 8, "home_bookshelf", 12, "den_jar_shelf", 12);
	/** The TURN at which its front looks the way a couch's does at t. */
	public static int facing(String item, int t) { return t + FRONT.getOrDefault(item, 0) & 15; }

	public final Catalog.Entry entry;
	private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

	public ModelBlock(Properties p, Catalog.Entry e) { super(p); entry = e; registerDefaultState(defaultBlockState().setValue(TURN, 0).setValue(SIZE, 1).setValue(LIT, true)); }

	public static int light(Catalog.Entry e, BlockState s) { return s.getValue(LIT) ? LAMPS.getOrDefault(e.item(), 0) : 0; }
	public static float scale(BlockState s) { return SCALE[s.getValue(SIZE)]; }
	/** Yaw in degrees. */
	public static float turn(BlockState s) { return s.getValue(TURN) * 22.5f; }

	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(TURN, SIZE, LIT); }
	@Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Spot(pos, state); }
	@Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }

	/** A box round the model, turned with it. A tree is only its trunk, and nothing reaches further than one block out: Minecraft doesn't look there. */
	private VoxelShape shape(BlockState s) {
		return shapes.computeIfAbsent(s, k -> {
			float w = Kit.size(entry.mesh(), 0) * scale(s), h = Kit.size(entry.mesh(), 1) * scale(s), d = Kit.size(entry.mesh(), 2) * scale(s);
			if (entry.kind().equals("plant") || List.of("street_tree", "street_lamp", "street_signal", "den_drying_line").contains(entry.item())) w = d = Math.min(1, Math.min(w, d) * 0.16f + 0.2f);
			double a = Math.toRadians(turn(s)), c = Math.abs(Math.cos(a)), n = Math.abs(Math.sin(a)), x = Math.min(1.5, (w * c + d * n) / 2), z = Math.min(1.5, (w * n + d * c) / 2);
			return Shapes.box(0.5 - x, 0, 0.5 - z, 0.5 + x, Math.clamp(h, 0.02, 2), 0.5 + z);
		});
	}
	@Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return shape(s); }
	@Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return Set.of("wood_jelly", "wood_whale", "den_photographs", "den_drying_line", "den_grow_lamp").contains(entry.item()) || entry.item().startsWith("grow_") ? Shapes.empty() : shape(s); }

	@Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (SEATS.containsKey(entry.item())) {
			if (level instanceof ServerLevel world && !player.isPassenger()) { Seat seat = new Seat(Kit.SEAT, world); seat.snapTo(pos.getX() + 0.5, pos.getY() + SEATS.get(entry.item()) * scale(s) - 0.1, pos.getZ() + 0.5, turn(s), 0); world.addFreshEntity(seat); player.startRiding(seat); }
			return InteractionResult.SUCCESS;
		}
		if (LAMPS.containsKey(entry.item())) { if (!level.isClientSide()) { level.setBlockAndUpdate(pos, s.cycle(LIT)); level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4f, s.getValue(LIT) ? 0.8f : 1.1f); } return InteractionResult.SUCCESS; }
		return InteractionResult.PASS;
	}

	@Override protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState s, boolean data) { return Kit.stack(Catalog.of(entry.item(), s.getValue(SIZE) == 0 ? "small" : s.getValue(SIZE) == 2 ? "giant" : "")); }

	/** Only there so that the model is drawn. */
	public static final class Spot extends BlockEntity { public Spot(BlockPos pos, BlockState state) { super(Kit.SPOT, pos, state); } }

	/** The item. It stands the thing up facing you, in the size it has. */
	public static final class Placer extends BlockItem {
		private final Catalog.Entry entry;
		public Placer(Block b, Properties p, Catalog.Entry e) { super(b, p); entry = e; }
		@Override protected BlockState getPlacementState(BlockPlaceContext c) {
			String v = Kit.variant(c.getItemInHand()); BlockState s = getBlock().defaultBlockState().setValue(TURN, facing(entry.item(), RotationSegment.convertToSegment(c.getRotation()))).setValue(SIZE, v.equals("small") ? 0 : v.equals("giant") ? 2 : 1);
			return canPlace(c, s) ? s : null;
		}
		@Override public Component getName(ItemStack s) { return Kit.name(s, entry); }
		@Override @SuppressWarnings("deprecation") public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag flag) { Kit.tooltip(s, entry, out); }
	}
}
