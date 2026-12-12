package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.item.CosmeticAccessoryItem;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Registers all rubber tree items, creative tab entries, and dispenser behaviors.
 */
public final class ModItems {
	public static final Item RUBBER_LOG = registerBlock("rubber_log", ModBlocks.RUBBER_LOG, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_LOG_SAP = registerBlock("rubber_log_sap", ModBlocks.RUBBER_LOG_SAP, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item STRIPPED_RUBBER_LOG = registerBlock("stripped_rubber_log", ModBlocks.STRIPPED_RUBBER_LOG, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_WOOD = registerBlock("rubber_wood", ModBlocks.RUBBER_WOOD, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item STRIPPED_RUBBER_WOOD = registerBlock("stripped_rubber_wood", ModBlocks.STRIPPED_RUBBER_WOOD, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_PLANKS = registerBlock("rubber_planks", ModBlocks.RUBBER_PLANKS, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_STAIRS = registerBlock("rubber_stairs", ModBlocks.RUBBER_STAIRS, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_SLAB = registerBlock("rubber_slab", ModBlocks.RUBBER_SLAB, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
	public static final Item RUBBER_FENCE = registerBlock("rubber_fence", ModBlocks.RUBBER_FENCE, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_FENCE_GATE = registerBlock("rubber_fence_gate", ModBlocks.RUBBER_FENCE_GATE, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_DOOR = registerBlock("rubber_door", ModBlocks.RUBBER_DOOR, DoubleHighBlockItem::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
	public static final Item RUBBER_TRAPDOOR = registerBlock("rubber_trapdoor", ModBlocks.RUBBER_TRAPDOOR, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_PRESSURE_PLATE = registerBlock("rubber_pressure_plate", ModBlocks.RUBBER_PRESSURE_PLATE, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
	public static final Item RUBBER_BUTTON = registerBlock("rubber_button", ModBlocks.RUBBER_BUTTON, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
	public static final Item RUBBER_LEAVES = registerBlock("rubber_leaves", ModBlocks.RUBBER_LEAVES, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
	public static final Item RUBBER_SAPLING = registerBlock("rubber_sapling", ModBlocks.RUBBER_SAPLING, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
	public static final Item RUBBER_LEAF_CARPET = registerBlock("rubber_leaf_carpet", ModBlocks.RUBBER_LEAF_CARPET, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Item WILTED_RUBBER_LEAF_CARPET = registerBlock("wilted_rubber_leaf_carpet", ModBlocks.WILTED_RUBBER_LEAF_CARPET, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Item YELLOWED_RUBBER_LEAF_CARPET = registerBlock("yellowed_rubber_leaf_carpet", ModBlocks.YELLOWED_RUBBER_LEAF_CARPET, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Item DRIED_RUBBER_LEAF_CARPET = registerBlock("dried_rubber_leaf_carpet", ModBlocks.DRIED_RUBBER_LEAF_CARPET, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Item SILVER_RUBBER_LEAF_CARPET = registerBlock("silver_rubber_leaf_carpet", ModBlocks.SILVER_RUBBER_LEAF_CARPET, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));

	public static final Item RUBBER_SIGN = registerBlock(
		"rubber_sign",
		ModBlocks.RUBBER_SIGN,
		(block, properties) -> new StandingAndWallBlockItem(block, ModBlocks.RUBBER_WALL_SIGN, Direction.DOWN, properties),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE).stacksTo(16).signText()
	);
	public static final Item RUBBER_HANGING_SIGN = registerBlock(
		"rubber_hanging_sign",
		ModBlocks.RUBBER_HANGING_SIGN,
		(block, properties) -> new HangingSignItem(block, ModBlocks.RUBBER_WALL_HANGING_SIGN, properties),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS).stacksTo(16).signText()
	);

	public static final Item RUBBER_BOAT = registerItem(
		"rubber_boat",
		properties -> new BoatItem(ModEntities.RUBBER_BOAT, properties),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1)
	);
	public static final Item RUBBER_CHEST_BOAT = registerItem(
		"rubber_chest_boat",
		properties -> new BoatItem(ModEntities.RUBBER_CHEST_BOAT, properties),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1)
	);

	public static final Item SIMPLE_MANIPULATOR = registerItem("simple_manipulator", Item::new, new Item.Properties());
	public static final Item SILICONE = registerItem("silicone", Item::new, new Item.Properties());
	public static final Item PLACER = registerBlock("placer", ModBlocks.PLACER, new Item.Properties());
	public static final Item BREAKER = registerBlock("breaker", ModBlocks.BREAKER, new Item.Properties());
	public static final Item SILICONE_BLOCK = registerBlock("silicone_block", ModBlocks.SILICONE_BLOCK, new Item.Properties());

	public static final Item BRASS_BLOCK = registerBlock("brass_block", ModBlocks.BRASS_BLOCK, new Item.Properties());
	public static final Item BRASS_INGOT = registerItem("brass_ingot", Item::new, new Item.Properties());
	public static final Item BRASS_NUGGET = registerItem("brass_nugget", Item::new, new Item.Properties());
	public static final Item BRASS_SHEET = registerItem("brass_sheet", Item::new, new Item.Properties());

	public static final Item BRONZE_BLOCK = registerBlock("bronze_block", ModBlocks.BRONZE_BLOCK, new Item.Properties());
	public static final Item BRONZE_DUST_BLOCK = registerBlock("bronze_dust_block", ModBlocks.BRONZE_DUST_BLOCK, new Item.Properties());
	public static final Item BRONZE_INGOT = registerItem("bronze_ingot", Item::new, new Item.Properties());
	public static final Item BRONZE_DUST = registerItem("bronze_dust", Item::new, new Item.Properties());
	public static final Item TINY_BRONZE_DUST = registerItem("tiny_bronze_dust", Item::new, new Item.Properties());

	public static final Item SILVER_ORE = registerBlock("silver_ore", ModBlocks.SILVER_ORE, new Item.Properties());
	public static final Item DEEPSLATE_SILVER_ORE = registerBlock("deepslate_silver_ore", ModBlocks.DEEPSLATE_SILVER_ORE, new Item.Properties());
	public static final Item NETHER_SILVER_ORE = registerBlock("nether_silver_ore", ModBlocks.NETHER_SILVER_ORE, new Item.Properties());
	public static final Item RAW_SILVER_BLOCK = registerBlock("raw_silver_block", ModBlocks.RAW_SILVER_BLOCK, new Item.Properties());
	public static final Item SILVER_BLOCK = registerBlock("silver_block", ModBlocks.SILVER_BLOCK, new Item.Properties());
	public static final Item SILVER_DUST_BLOCK = registerBlock("silver_dust_block", ModBlocks.SILVER_DUST_BLOCK, new Item.Properties());
	public static final Item RAW_SILVER = registerItem("raw_silver", Item::new, new Item.Properties());
	public static final Item SILVER_INGOT = registerItem("silver_ingot", Item::new, new Item.Properties());
	public static final Item SILVER_NUGGET = registerItem("silver_nugget", Item::new, new Item.Properties());
	public static final Item SILVER_DUST = registerItem("silver_dust", Item::new, new Item.Properties());

	public static final Item TIN_ORE = registerBlock("tin_ore", ModBlocks.TIN_ORE, new Item.Properties());
	public static final Item DEEPSLATE_TIN_ORE = registerBlock("deepslate_tin_ore", ModBlocks.DEEPSLATE_TIN_ORE, new Item.Properties());
	public static final Item TIN_BLOCK = registerBlock("tin_block", ModBlocks.TIN_BLOCK, new Item.Properties());
	public static final Item TIN_DUST_BLOCK = registerBlock("tin_dust_block", ModBlocks.TIN_DUST_BLOCK, new Item.Properties());
	public static final Item RAW_TIN = registerItem("raw_tin", Item::new, new Item.Properties());
	public static final Item TIN_INGOT = registerItem("tin_ingot", Item::new, new Item.Properties());
	public static final Item TIN_NUGGET = registerItem("tin_nugget", Item::new, new Item.Properties());
	public static final Item TINY_TIN_DUST = registerItem("tiny_tin_dust", Item::new, new Item.Properties());

	public static final Item COPPER_PIPE = registerBlock("copper_pipe", ModBlocks.COPPER_PIPE, new Item.Properties());
	public static final Item BRASS_PIPE = registerBlock("brass_pipe", ModBlocks.BRASS_PIPE, new Item.Properties());
	public static final Item COPPER_SPIGOT = registerBlock("copper_spigot", ModBlocks.COPPER_SPIGOT, new Item.Properties());
	public static final Item BRASS_SPIGOT = registerBlock("brass_spigot", ModBlocks.BRASS_SPIGOT, new Item.Properties());
	public static final Item CRUCIBLE = registerBlock("crucible", ModBlocks.CRUCIBLE, new Item.Properties());
	public static final Item SEWING_TABLE = registerBlock("sewing_table", ModBlocks.SEWING_TABLE, new Item.Properties());

	public static final Item APPLE_HAT = registerHat("apple_hat");
	public static final Item APPLE_WITH_ARROW_HAT = registerHat("apple_with_arrow_hat");
	public static final Item ARROW_HAT = registerHat("arrow_hat");
	public static final Item BEEKEEPER_MASK = registerHat("beekeeper_mask");
	public static final Item CHEF_TOQUE = registerHat("chef_toque");
	public static final Item CIGARETTE_HAT = registerHat("cigarette_hat");
	public static final Item COWBOY_HAT = registerHat("cowboy_hat");
	public static final Item CROWN = registerHat("crown");
	public static final Item BLUE_CROWN = registerHat("blue_crown");
	public static final Item CYAN_CROWN = registerHat("cyan_crown");
	public static final Item GREEN_CROWN = registerHat("green_crown");
	public static final Item ORANGE_CROWN = registerHat("orange_crown");
	public static final Item PURPLE_CROWN = registerHat("purple_crown");
	public static final Item SILVER_CROWN = registerHat("silver_crown");
	public static final Item DISGUISE_HAT = registerHat("disguise_hat");
	public static final Item FIRE_HAT = registerHat("fire_hat");
	public static final Item FROG_HAT = registerHat("frog_hat");
	public static final Item HEADPHONES = registerHat("headphones");
	public static final Item KABUTO_HELMET = registerHat("kabuto_helmet");
	public static final Item MLG_GLASSES = registerHat("mlg_glasses");
	public static final Item NECOARC_EYES = registerHat("necoarc_eyes");
	public static final Item PROPELLER_HAT = registerHat("propeller_hat");
	public static final Item REINDEER_ANTLERS = registerHat("reindeer_antlers");
	public static final Item RESPIRATOR = registerHat("respirator");
	public static final Item SAFETY_HELMET = registerHat("safety_helmet");
	public static final Item SOMIE = registerHat("somie");
	public static final Item SOUL_FIRE_HAT = registerHat("soul_fire_hat");
	public static final Item TALL_TOP_HAT = registerHat("tall_top_hat");
	public static final Item TOP_HAT = registerHat("top_hat");
	public static final Item USHANKA = registerHat("ushanka");

	public static final List<Item> ALL_HATS = List.of(
		APPLE_HAT,
		APPLE_WITH_ARROW_HAT,
		ARROW_HAT,
		BEEKEEPER_MASK,
		CHEF_TOQUE,
		CIGARETTE_HAT,
		COWBOY_HAT,
		CROWN,
		BLUE_CROWN,
		CYAN_CROWN,
		GREEN_CROWN,
		ORANGE_CROWN,
		PURPLE_CROWN,
		SILVER_CROWN,
		DISGUISE_HAT,
		FIRE_HAT,
		FROG_HAT,
		HEADPHONES,
		KABUTO_HELMET,
		MLG_GLASSES,
		NECOARC_EYES,
		PROPELLER_HAT,
		REINDEER_ANTLERS,
		RESPIRATOR,
		SAFETY_HELMET,
		SOMIE,
		SOUL_FIRE_HAT,
		TALL_TOP_HAT,
		TOP_HAT,
		USHANKA
	);

	public static final CreativeModeTab INDUSTRIAL_RENEW_TAB = Registry.register(
		BuiltInRegistries.CREATIVE_MODE_TAB,
		IndustrialReNew.id("main"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.ir.main"))
			.icon(() -> new ItemStack(RUBBER_SAPLING))
			.displayItems((parameters, output) -> {
				output.accept(RUBBER_SAPLING);
				output.accept(RUBBER_LOG);
				output.accept(RUBBER_LOG_SAP);
				output.accept(STRIPPED_RUBBER_LOG);
				output.accept(RUBBER_WOOD);
				output.accept(STRIPPED_RUBBER_WOOD);
				output.accept(RUBBER_LEAVES);
				output.accept(RUBBER_LEAF_CARPET);
				output.accept(WILTED_RUBBER_LEAF_CARPET);
				output.accept(YELLOWED_RUBBER_LEAF_CARPET);
				output.accept(DRIED_RUBBER_LEAF_CARPET);
				output.accept(SILVER_RUBBER_LEAF_CARPET);
				output.accept(RUBBER_PLANKS);
				output.accept(RUBBER_STAIRS);
				output.accept(RUBBER_SLAB);
				output.accept(RUBBER_FENCE);
				output.accept(RUBBER_FENCE_GATE);
				output.accept(RUBBER_DOOR);
				output.accept(RUBBER_TRAPDOOR);
				output.accept(RUBBER_PRESSURE_PLATE);
				output.accept(RUBBER_BUTTON);
				output.accept(RUBBER_SIGN);
				output.accept(RUBBER_HANGING_SIGN);
				output.accept(RUBBER_BOAT);
				output.accept(RUBBER_CHEST_BOAT);
				output.accept(SIMPLE_MANIPULATOR);
				output.accept(SILICONE);
				output.accept(SILICONE_BLOCK);
				output.accept(PLACER);
				output.accept(BREAKER);
				output.accept(TIN_ORE);
				output.accept(DEEPSLATE_TIN_ORE);
				output.accept(RAW_TIN);
				output.accept(TIN_INGOT);
				output.accept(TIN_NUGGET);
				output.accept(TINY_TIN_DUST);
				output.accept(TIN_BLOCK);
				output.accept(TIN_DUST_BLOCK);
				output.accept(SILVER_ORE);
				output.accept(DEEPSLATE_SILVER_ORE);
				output.accept(NETHER_SILVER_ORE);
				output.accept(RAW_SILVER);
				output.accept(RAW_SILVER_BLOCK);
				output.accept(SILVER_INGOT);
				output.accept(SILVER_NUGGET);
				output.accept(SILVER_DUST);
				output.accept(SILVER_BLOCK);
				output.accept(SILVER_DUST_BLOCK);
				output.accept(BRONZE_INGOT);
				output.accept(BRONZE_DUST);
				output.accept(TINY_BRONZE_DUST);
				output.accept(BRONZE_BLOCK);
				output.accept(BRONZE_DUST_BLOCK);
				output.accept(BRASS_INGOT);
				output.accept(BRASS_NUGGET);
				output.accept(BRASS_SHEET);
				output.accept(BRASS_BLOCK);
				output.accept(COPPER_PIPE);
				output.accept(BRASS_PIPE);
				output.accept(COPPER_SPIGOT);
				output.accept(BRASS_SPIGOT);
				output.accept(CRUCIBLE);
				output.accept(SEWING_TABLE);
				ALL_HATS.forEach(output::accept);
			})
			.build()
	);

	private ModItems() {
	}

	private static Item registerHat(final String name) {
		return registerItem(name, CosmeticAccessoryItem::new, new Item.Properties().stacksTo(1));
	}

	private static Item registerBlock(final String name, final Block block, final Item.Properties properties) {
		return registerBlock(name, block, BlockItem::new, properties);
	}

	private static Item registerBlock(
		final String name,
		final Block block,
		final BiFunction<Block, Item.Properties, Item> factory,
		final Item.Properties properties
	) {
		return registerItem(name, props -> factory.apply(block, props), properties.useBlockDescriptionPrefix());
	}

	private static Item registerItem(
		final String name,
		final Function<Item.Properties, Item> factory,
		final Item.Properties properties
	) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, IndustrialReNew.id(name));
		Item item = factory.apply(properties.setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		DispenserBlock.registerBehavior(RUBBER_BOAT, new BoatDispenseItemBehavior(ModEntities.RUBBER_BOAT));
		DispenserBlock.registerBehavior(RUBBER_CHEST_BOAT, new BoatDispenseItemBehavior(ModEntities.RUBBER_CHEST_BOAT));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(output -> {
			output.insertAfter(
				Items.PALE_OAK_BUTTON,
				RUBBER_LOG,
				RUBBER_LOG_SAP,
				RUBBER_WOOD,
				STRIPPED_RUBBER_LOG,
				STRIPPED_RUBBER_WOOD,
				RUBBER_PLANKS,
				RUBBER_STAIRS,
				RUBBER_SLAB,
				RUBBER_FENCE,
				RUBBER_FENCE_GATE,
				RUBBER_DOOR,
				RUBBER_TRAPDOOR,
				RUBBER_PRESSURE_PLATE,
				RUBBER_BUTTON
			);
			output.accept(SILICONE_BLOCK);
			output.accept(TIN_BLOCK);
			output.accept(SILVER_BLOCK);
			output.accept(BRONZE_BLOCK);
			output.accept(BRASS_BLOCK);
			output.accept(TIN_DUST_BLOCK);
			output.accept(SILVER_DUST_BLOCK);
			output.accept(BRONZE_DUST_BLOCK);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
			output.insertAfter(Items.PALE_OAK_HANGING_SIGN, RUBBER_SIGN, RUBBER_HANGING_SIGN);
			output.accept(COPPER_PIPE);
			output.accept(BRASS_PIPE);
			output.accept(COPPER_SPIGOT);
			output.accept(BRASS_SPIGOT);
			output.accept(CRUCIBLE);
			output.accept(SEWING_TABLE);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> {
			output.insertAfter(Items.PALE_OAK_LOG, RUBBER_LOG, RUBBER_LOG_SAP);
			output.insertAfter(Items.PALE_OAK_LEAVES, RUBBER_LEAVES);
			output.insertAfter(Items.PALE_OAK_SAPLING, RUBBER_SAPLING);
			output.insertAfter(
				Items.LEAF_LITTER,
				RUBBER_LEAF_CARPET,
				WILTED_RUBBER_LEAF_CARPET,
				YELLOWED_RUBBER_LEAF_CARPET,
				DRIED_RUBBER_LEAF_CARPET,
				SILVER_RUBBER_LEAF_CARPET
			);
			output.accept(TIN_ORE);
			output.accept(DEEPSLATE_TIN_ORE);
			output.accept(SILVER_ORE);
			output.accept(DEEPSLATE_SILVER_ORE);
			output.accept(NETHER_SILVER_ORE);
			output.accept(RAW_SILVER_BLOCK);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
			output.accept(RUBBER_BUTTON);
			output.accept(RUBBER_PRESSURE_PLATE);
			output.accept(RUBBER_DOOR);
			output.accept(RUBBER_FENCE_GATE);
			output.accept(RUBBER_TRAPDOOR);
			output.accept(PLACER);
			output.accept(BREAKER);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
			output.accept(SIMPLE_MANIPULATOR);
			output.accept(SILICONE);
			output.accept(RAW_TIN);
			output.accept(TIN_INGOT);
			output.accept(TIN_NUGGET);
			output.accept(TINY_TIN_DUST);
			output.accept(RAW_SILVER);
			output.accept(SILVER_INGOT);
			output.accept(SILVER_NUGGET);
			output.accept(SILVER_DUST);
			output.accept(BRONZE_INGOT);
			output.accept(BRONZE_DUST);
			output.accept(TINY_BRONZE_DUST);
			output.accept(BRASS_INGOT);
			output.accept(BRASS_NUGGET);
			output.accept(BRASS_SHEET);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
			output.insertAfter(Items.PALE_OAK_CHEST_BOAT, RUBBER_BOAT, RUBBER_CHEST_BOAT)
		);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output ->
			ALL_HATS.forEach(output::accept)
		);
	}
}
