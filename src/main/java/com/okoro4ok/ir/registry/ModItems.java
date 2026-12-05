package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

	public static final Item RUBBER_BOAT = registerItem(
		"rubber_boat",
		properties -> new BoatItem(ModEntities.RUBBER_BOAT, properties),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1)
	);

	public static final Item SIMPLE_MANIPULATOR = registerItem("simple_manipulator", Item::new, new Item.Properties());
	public static final Item PLACER = registerBlock("placer", ModBlocks.PLACER, new Item.Properties());
	public static final Item BREAKER = registerBlock("breaker", ModBlocks.BREAKER, new Item.Properties());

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
				output.accept(RUBBER_PLANKS);
				output.accept(RUBBER_STAIRS);
				output.accept(RUBBER_SLAB);
				output.accept(RUBBER_FENCE);
				output.accept(RUBBER_FENCE_GATE);
				output.accept(RUBBER_DOOR);
				output.accept(RUBBER_TRAPDOOR);
				output.accept(RUBBER_PRESSURE_PLATE);
				output.accept(RUBBER_BUTTON);
				output.accept(RUBBER_BOAT);
				output.accept(SIMPLE_MANIPULATOR);
				output.accept(PLACER);
				output.accept(BREAKER);
			})
			.build()
	);

	private ModItems() {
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

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(output -> output.insertAfter(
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
		));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> {
			output.insertAfter(Items.PALE_OAK_LOG, RUBBER_LOG, RUBBER_LOG_SAP);
			output.insertAfter(Items.PALE_OAK_LEAVES, RUBBER_LEAVES);
			output.insertAfter(Items.PALE_OAK_SAPLING, RUBBER_SAPLING);
			output.insertAfter(Items.LEAF_LITTER, RUBBER_LEAF_CARPET);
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

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
			output.accept(SIMPLE_MANIPULATOR)
		);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
			output.insertAfter(Items.PALE_OAK_CHEST_BOAT, RUBBER_BOAT)
		);
	}
}
