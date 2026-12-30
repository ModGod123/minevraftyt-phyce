package dev.phyce.world;

import dev.phyce.core.Catalog;
import dev.phyce.play.Kit;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;

/** What the city is built of. Road markings run along z, or along x when turned. */
public final class CityBlock extends Block {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	public CityBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Z)); }
	@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AXIS); }
	@Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(AXIS, c.getHorizontalDirection().getAxis()); }

	public static final class Piece extends BlockItem {
		private final Catalog.Entry entry;
		public Piece(Block b, Properties p, Catalog.Entry e) { super(b, p); entry = e; }
		@Override public Component getName(ItemStack s) { return Kit.name(s, entry); }
		@Override @SuppressWarnings("deprecation") public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag flag) { Kit.tooltip(s, entry, out); }
	}
}
