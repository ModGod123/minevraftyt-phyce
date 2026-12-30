package dev.phyce.world;

import dev.phyce.core.Catalog;
import dev.phyce.play.Kit;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.shapes.*;

/** A board with big letters over a shop's door. It hangs on the wall behind it and is five blocks wide. */
public final class ShopSign extends BaseEntityBlock {
	public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Block.box(0, 3, 13, 16, 14, 16), Direction.SOUTH, Block.box(0, 3, 0, 16, 14, 3), Direction.WEST, Block.box(13, 3, 0, 16, 14, 16), Direction.EAST, Block.box(0, 3, 0, 3, 14, 16));
	public ShopSign(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)); }
	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
	@Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new Board(pos, s); }
	@Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }
	@Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return SHAPES.get(s.getValue(FACING)); }
	@Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity who, ItemStack s) { if (level.getBlockEntity(pos) instanceof Board b && !Kit.variant(s).isEmpty()) { b.says(Kit.variant(s)); if (!level.isClientSide()) level.sendBlockUpdated(pos, state, state, 3); } }
	@Override protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState s, boolean data) { ItemStack i = Kit.stack(Catalog.of("shop_sign")); if (level.getBlockEntity(pos) instanceof Board b) i.set(Kit.VARIANT, b.text); return i; }

	public static int color(String text) { for (String s : Catalog.SIGNS) if (s.startsWith(text + "|")) return Integer.parseInt(s.substring(text.length() + 2), 16); return 0x2a2a30; }

	public static final class Board extends BlockEntity {
		public String text = "CORNER STORE";
		public Board(BlockPos pos, BlockState s) { super(Kit.BOARD, pos, s); }
		public Board says(String t) { text = t; setChanged(); return this; }
		@Override protected void saveAdditional(ValueOutput out) { super.saveAdditional(out); out.putString("text", text); }
		@Override protected void loadAdditional(ValueInput in) { super.loadAdditional(in); text = in.getStringOr("text", text); }
		@Override public CompoundTag getUpdateTag(HolderGetter.Provider r) { return saveCustomOnly(r); }
		@Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
	}

	public static final class Hanger extends BlockItem {
		private final Catalog.Entry entry;
		public Hanger(Block b, Properties p, Catalog.Entry e) { super(b, p); entry = e; }
		@Override protected BlockState getPlacementState(BlockPlaceContext c) { Direction d = c.getClickedFace().getAxis().isHorizontal() ? c.getClickedFace() : c.getHorizontalDirection().getOpposite(); return getBlock().defaultBlockState().setValue(FACING, d); }
		@Override public Component getName(ItemStack s) { return Kit.name(s, entry); }
		@Override @SuppressWarnings("deprecation") public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag flag) { Kit.tooltip(s, entry, out); }
	}
}
