package dev.phyce.play;

import com.google.gson.*;
import com.mojang.serialization.Codec;
import dev.phyce.Phyce;
import dev.phyce.core.*;
import dev.phyce.entity.*;
import dev.phyce.world.*;
import io.netty.buffer.ByteBuf;
import java.util.*;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers everything in {@link Catalog}: the items, the blocks behind some of them, and the creative tabs. */
public final class Kit {
	private Kit() {}

	/** Which kind of a thing this is: a strain, or a plant's size. */
	public static final DataComponentType<String> VARIANT = part("variant", Codec.STRING, ByteBufCodecs.STRING_UTF8);
	/** Rounds, puffs or bites that are left. */
	public static final DataComponentType<Integer> LEFT = part("left", Codec.INT, ByteBufCodecs.VAR_INT);
	/** Rounds for this gun that are not in it. */
	public static final DataComponentType<Integer> SPARE = part("spare", Codec.INT, ByteBufCodecs.VAR_INT);
	/** Oil in a cart, 0 to 1. */
	public static final DataComponentType<Float> OIL = part("oil", Codec.FLOAT, ByteBufCodecs.FLOAT);
	/** A vehicle's color, 0xrrggbb. */
	public static final DataComponentType<Integer> PAINT = part("paint", Codec.INT, ByteBufCodecs.INT);
	/** Parts on a gun, by their item's name without "part_". */
	public static final DataComponentType<List<String>> PARTS = part("parts", Codec.STRING.listOf(), ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()));

	private static <T> DataComponentType<T> part(String name, Codec<T> codec, StreamCodec<ByteBuf, T> stream) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Phyce.id(name), DataComponentType.<T>builder().persistent(codec).networkSynchronized(stream).build());
	}

	public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	public static final List<ModelBlock> BLOCKS = new ArrayList<>();
	/** The kit's list of models: sizes, and where wheels and seats go. */
	public static final JsonObject MODELS;
	static {
		try (var in = new java.io.InputStreamReader(Kit.class.getResourceAsStream("/assets/phyce/meshes/index.json"), java.nio.charset.StandardCharsets.UTF_8)) { MODELS = JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
	}
	/** The city's own blocks by name, without "city_". */
	public static final Map<String, Block> CITY = new HashMap<>();
	public static final ShopSign SIGN = (ShopSign) Blocks.register(ResourceKey.create(Registries.BLOCK, Phyce.id("shop_sign")), ShopSign::new, BlockBehaviour.Properties.of().strength(0.6f).noOcclusion().noCollision().noLootTable().lightLevel(s -> 9));
	private static Block city(Catalog.Entry e) { int light = Integer.parseInt(e.details()); Block b = Blocks.register(ResourceKey.create(Registries.BLOCK, Phyce.id(e.item())), CityBlock::new, BlockBehaviour.Properties.of().strength(1.5f, 6).lightLevel(s -> light)); CITY.put(e.item().substring(5), b); return b; }
	public static float size(String mesh, int axis) { return MODELS.getAsJsonObject(mesh).getAsJsonArray("size").get(axis).getAsFloat(); }

	static {
		for (Catalog.Entry e : Catalog.items()) {
			ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Phyce.id(e.item())); Item.Properties p = new Item.Properties().setId(key);
			Item item = switch (e.kind()) {
				case "furniture", "street", "plant" -> new ModelBlock.Placer(block(e), p.stacksTo(64), e);
				case "block" -> new CityBlock.Piece(city(e), p, e);
				case "sign" -> new ShopSign.Hanger(SIGN, p, e);
				case "person", "creature" -> new Egg(p, e);
				case "air" -> new Air(p.stacksTo(16), e);
				case "supply" -> new Supply(p.stacksTo(List.of("deal_drip", "deal_blades", "deal_press").contains(e.item()) ? 1 : 16), e);
				case "gun" -> new Gun(p.stacksTo(1), e);
				case "gun part" -> new GunPart(p.stacksTo(16), e);
				case "car", "motorbike" -> new CarItem(p.stacksTo(1), e);
				case "melee" -> new Stuff(p.stacksTo(1).attributes(Stuff.blow(e)), e);
				case "throw" -> new ThrownItem(p.stacksTo(16), e);
				case "cart" -> new Cart(p.stacksTo(1), e);
				default -> e.details().contains("yart") ? new Yart(p.stacksTo(1), e) : new Stuff(p.stacksTo(e.kind().equals("meal") || e.details().contains("puffs") || e.kind().equals("bong") ? 1 : 16), e);
			};
			ITEMS.put(e.item(), Registry.register(BuiltInRegistries.ITEM, key, item));
		}
	}

	public static final BlockEntityType<ModelBlock.Spot> SPOT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Phyce.id("spot"), FabricBlockEntityTypeBuilder.create(ModelBlock.Spot::new, BLOCKS.toArray(Block[]::new)).build());
	public static final BlockEntityType<ShopSign.Board> BOARD = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Phyce.id("board"), FabricBlockEntityTypeBuilder.create(ShopSign.Board::new, SIGN).build());
	public static final EntityType<Beast> BEAST = entity("beast", EntityType.Builder.<Beast>of(Beast::new, MobCategory.MISC).sized(1, 1.6f).noLootTable().clientTrackingRange(12));
	public static final EntityType<Car> CAR = entity("car", EntityType.Builder.<Car>of(Car::new, MobCategory.MISC).sized(1.9f, 1.4f).noLootTable().clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Thrown> THROWN = entity("thrown", EntityType.Builder.<Thrown>of(Thrown::new, MobCategory.MISC).sized(0.2f, 0.2f).noLootTable().clientTrackingRange(6).updateInterval(2));
	public static final EntityType<Seat> SEAT = entity("seat", EntityType.Builder.<Seat>of(Seat::new, MobCategory.MISC).sized(0.01f, 0.01f).noLootTable().noSave().noSummon().clientTrackingRange(6));

	public static final EntityType<Folk> FOLK = entity("folk", EntityType.Builder.<Folk>of(Folk::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).noLootTable().clientTrackingRange(8));
	public static final EntityType<Chopper> CHOPPER = entity("chopper", EntityType.Builder.<Chopper>of(Chopper::new, MobCategory.MISC).sized(3, 2.4f).noLootTable().noSave().clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Debris> DEBRIS = entity("debris", EntityType.Builder.<Debris>of(Debris::new, MobCategory.MISC).sized(0.7f, 0.4f).noLootTable().noSave().clientTrackingRange(5));

	private static <T extends Entity> EntityType<T> entity(String name, EntityType.Builder<T> b) { ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Phyce.id(name)); return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, b.build(key)); }

	private static ModelBlock block(Catalog.Entry e) {
		ModelBlock b = (ModelBlock) Blocks.register(ResourceKey.create(Registries.BLOCK, Phyce.id(e.item())), p -> new ModelBlock(p, e), BlockBehaviour.Properties.of().strength(0.6f).noOcclusion().noLootTable().lightLevel(s -> ModelBlock.light(e, s)));
		BLOCKS.add(b); return b;
	}

	// What a stack is

	public static String variant(ItemStack s) { return s.getOrDefault(VARIANT, ""); }
	/** Null for anything that isn't in the catalog. */
	public static Catalog.Entry entry(ItemStack s) { var id = BuiltInRegistries.ITEM.getKey(s.getItem()); return id.getNamespace().equals(Phyce.ID) ? Catalog.of(id.getPath(), variant(s)) : null; }

	/** A fresh one, as the tabs show it: loaded, full, painted. */
	public static ItemStack stack(Catalog.Entry e) {
		ItemStack s = new ItemStack(ITEMS.get(e.item()));
		if (!e.variant().isEmpty()) s.set(VARIANT, e.variant());
		if (e.kind().equals("cart") || e.item().startsWith("yart") && !e.variant().isEmpty()) s.set(OIL, 1f);
		return s;
	}

	public static Component name(ItemStack s, Catalog.Entry first) { Catalog.Entry e = entry(s); return Component.literal((e == null ? first : e).name()); }

	/** The line from Appendix D, then a word for the search to find. */
	public static void tooltip(ItemStack s, Catalog.Entry first, Consumer<Component> out) {
		Catalog.Entry e = entry(s); if (e == null) e = first;
		for (String line : wrap(e.text())) out.accept(Component.literal(line).withStyle(net.minecraft.ChatFormatting.GRAY));
		Integer left = s.get(LEFT); Float oil = s.get(OIL); List<String> parts = s.get(PARTS);
		if (left != null) out.accept(Component.literal(left + (e.kind().equals("gun") ? " in the magazine" : " left")).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
		if (oil != null) out.accept(Component.literal(Math.round(oil * 100) + "% oil").withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
		if (parts != null) for (String p : parts) out.accept(Component.literal("+ " + Catalog.of("part_" + p).name()).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
		String kind = Character.toUpperCase(e.kind().charAt(0)) + e.kind().substring(1) + (e.text().isEmpty() || !Body.STRAINS.containsKey(e.variant()) ? "" : ", strain");
		out.accept(Component.literal(kind).withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
	}

	private static List<String> wrap(String text) {
		List<String> lines = new ArrayList<>(); StringBuilder line = new StringBuilder();
		for (String w : text.split(" ")) { if (line.length() + w.length() > 44) { lines.add(line.toString().strip()); line.setLength(0); } line.append(w).append(' '); }
		if (!line.isEmpty()) lines.add(line.toString().strip());
		return lines;
	}

	/** Loading the class registers the rest. */
	public static void register() {
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(FOLK, Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 20).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.21).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 1).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 64));
		for (Catalog.Tab t : Catalog.Tab.values()) {
			List<Catalog.Entry> all = Catalog.ALL.stream().filter(e -> e.tab() == t).toList();
			Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Phyce.id(t.id()), FabricCreativeModeTab.builder().title(Component.literal(t.title)).icon(() -> { String[] i = t.icon.split("/"); return stack(Catalog.of(i[0], i.length > 1 ? i[1] : "")); }).displayItems((where, out) -> all.forEach(e -> out.accept(stack(e)))).build());
		}
	}
}
