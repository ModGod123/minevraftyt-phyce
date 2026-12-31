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
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What the stories put into the world that nobody can hold: eyes on the walls, and figures. */
public final class Things {
	private Things() {}

	/** An eye on a wall. It blinks, and it gives a little light. */
	private static final class EyeBlock extends HorizontalDirectionalBlock {
		EyeBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH)); }
		@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
		@Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return net.minecraft.world.phys.shapes.Shapes.empty(); }
	}

	public static final Block EYE = add("eye", p -> new EyeBlock(p.noCollision().lightLevel(s -> 4)));

	public static final EntityType<Person> PERSON = Registry.register(BuiltInRegistries.ENTITY_TYPE, Phyce.id("person"),
		EntityType.Builder.<Person>of(Person::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).noSave().noSummon().clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, Phyce.id("person"))));

	private static Block add(String name, Function<BlockBehaviour.Properties, Block> make) {
		return Blocks.register(ResourceKey.create(Registries.BLOCK, Phyce.id(name)), make, BlockBehaviour.Properties.of().strength(-1, 3600000).noOcclusion().noLootTable());
	}

	/** Loading the class is what registers them. */
	public static void register() {
		FabricDefaultAttributeRegistry.register(PERSON, Mob.createMobAttributes());
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Phyce.id("city"), CityGenerator.CODEC);
	}
}
