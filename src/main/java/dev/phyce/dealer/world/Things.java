package dev.phyce.dealer.world;

import dev.phyce.dealer.DealerMod;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The mod's own blocks. */
public final class Things {
	private Things() {}

	public static final class PotBlock extends Block {
		/** 0 is an empty pot, 6 is ready to cut. */
		public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 6);
		public static final BooleanProperty DRY = BooleanProperty.create("dry");

		PotBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(STAGE, 0).setValue(DRY, false)); }

		@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(STAGE, DRY); }
		@Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return POT; }
	}

	private static final class Small extends Block {
		private final VoxelShape shape;
		Small(Properties p, VoxelShape shape) { super(p); this.shape = shape; }
		@Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return shape; }
	}

	private static final VoxelShape POT = Block.column(10, 0, 9);

	public static final Block FLOWERPOT = add("pot", p -> new PotBlock(p.lightLevel(s -> s.getValue(PotBlock.STAGE) == 6 ? 8 : 0)));
	public static final Block TELEPHONE = add("telephone", p -> new Small(p, Block.column(12, 0, 6)));
	public static final Block LAPTOP = add("laptop", p -> new Small(p, Block.column(14, 0, 10)));

	private static Block add(String name, Function<BlockBehaviour.Properties, Block> make) {
		return Blocks.register(ResourceKey.create(Registries.BLOCK, DealerMod.id(name)), make, BlockBehaviour.Properties.of().strength(-1, 3600000).noOcclusion().noLootTable());
	}

	/** Loading the class is what registers them. */
	public static void register() {}
}
