package dev.phyce.world;

import dev.phyce.Phyce;
import dev.phyce.entity.Person;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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

	/** An eye on a wall. It blinks, and it gives a little light. */
	private static final class EyeBlock extends HorizontalDirectionalBlock {
		EyeBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH)); }
		@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
		@Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return net.minecraft.world.phys.shapes.Shapes.empty(); }
	}

	private static final VoxelShape POT = Block.column(10, 0, 9);

	public static final Block FLOWERPOT = add("pot", p -> new PotBlock(p.lightLevel(s -> s.getValue(PotBlock.STAGE) == 6 ? 8 : 0)));
	public static final Block TELEPHONE = add("telephone", p -> new Small(p, Block.column(12, 0, 6)));
	public static final Block LAPTOP = add("laptop", p -> new Small(p, Block.column(14, 0, 10)));

	public static final Block TELEVISION = add("television", p -> new Block(p.lightLevel(s -> 7)));
	public static final Block EYE = add("eye", p -> new EyeBlock(p.noCollision().lightLevel(s -> 4)));

	public static final EntityType<Person> PERSON = Registry.register(BuiltInRegistries.ENTITY_TYPE, Phyce.id("person"),
		EntityType.Builder.<Person>of(Person::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).noSave().noSummon().clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, Phyce.id("person"))));

	/** Something to swallow or smoke. What it does is the story's business. */
	public static final class Takeable extends Item {
		Takeable(Properties p) { super(p); }
		@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer p && dev.phyce.story.Game.now != null) dev.phyce.story.Game.now.take(p, BuiltInRegistries.ITEM.getKey(this).getPath());
			return InteractionResult.SUCCESS;
		}
	}

	public static final Item LSD = item("lsd"), JOINT = item("joint");

	private static Item item(String name) { ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Phyce.id(name)); return Registry.register(BuiltInRegistries.ITEM, key, new Takeable(new Item.Properties().setId(key).stacksTo(64))); }

	private static Block add(String name, Function<BlockBehaviour.Properties, Block> make) {
		return Blocks.register(ResourceKey.create(Registries.BLOCK, Phyce.id(name)), make, BlockBehaviour.Properties.of().strength(-1, 3600000).noOcclusion().noLootTable());
	}

	/** Loading the class is what registers them. */
	public static void register() {
		FabricDefaultAttributeRegistry.register(PERSON, Mob.createMobAttributes());
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Phyce.id("city"), CityGenerator.CODEC);
	}
}
