package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.level.block.BreakerBlock;
import com.okoro4ok.ir.world.level.block.PlacerBlock;
import com.okoro4ok.ir.world.level.block.RubberLeafCarpetBlock;
import com.okoro4ok.ir.world.level.block.RubberSapLogBlock;
import java.util.function.Function;
import net.fabricmc.fabric.api.item.v1.BlockTransformerEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Registers all rubber tree blocks, wood types, flammability, and axe-stripping rules.
 */
public final class ModBlocks {
	public static final BlockSetType RUBBER_BLOCK_SET_TYPE = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
		.register(IndustrialReNew.id("rubber"));
	public static final WoodType RUBBER_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK)
		.register(IndustrialReNew.id("rubber"), RUBBER_BLOCK_SET_TYPE);

	public static final Block RUBBER_PLANKS = register(
		"rubber_planks",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F, 3.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava()
	);

	public static final Block RUBBER_LOG = register(
		"rubber_log",
		RotatedPillarBlock::new,
		Blocks.logProperties(MapColor.COLOR_BROWN, MapColor.COLOR_BROWN, SoundType.WOOD)
	);

	public static final Block RUBBER_LOG_SAP = register(
		"rubber_log_sap",
		RubberSapLogBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BROWN)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava()
	);

	public static final Block STRIPPED_RUBBER_LOG = register(
		"stripped_rubber_log",
		RotatedPillarBlock::new,
		Blocks.logProperties(MapColor.WOOD, MapColor.WOOD, SoundType.WOOD)
	);

	public static final Block RUBBER_WOOD = register(
		"rubber_wood",
		RotatedPillarBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BROWN)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava()
	);

	public static final Block STRIPPED_RUBBER_WOOD = register(
		"stripped_rubber_wood",
		RotatedPillarBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava()
	);

	public static final Block RUBBER_STAIRS = register(
		"rubber_stairs",
		properties -> new StairBlock(RUBBER_PLANKS.defaultBlockState(), properties),
		BlockBehaviour.Properties.ofFullCopy(RUBBER_PLANKS)
	);

	public static final Block RUBBER_SLAB = register(
		"rubber_slab",
		SlabBlock::new,
		BlockBehaviour.Properties.ofFullCopy(RUBBER_PLANKS)
	);

	public static final Block RUBBER_FENCE = register(
		"rubber_fence",
		FenceBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(RUBBER_PLANKS.defaultMapColor())
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F, 3.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava()
	);

	public static final Block RUBBER_FENCE_GATE = register(
		"rubber_fence_gate",
		properties -> new FenceGateBlock(RUBBER_WOOD_TYPE, properties),
		BlockBehaviour.Properties.of()
			.mapColor(RUBBER_PLANKS.defaultMapColor())
			.forceSolidOn()
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F, 3.0F)
			.ignitedByLava()
	);

	public static final Block RUBBER_DOOR = register(
		"rubber_door",
		properties -> new DoorBlock(RUBBER_BLOCK_SET_TYPE, properties),
		BlockBehaviour.Properties.of()
			.mapColor(RUBBER_PLANKS.defaultMapColor())
			.instrument(NoteBlockInstrument.BASS)
			.strength(3.0F)
			.noOcclusion()
			.ignitedByLava()
			.pushReaction(PushReaction.POPPED)
	);

	public static final Block RUBBER_TRAPDOOR = register(
		"rubber_trapdoor",
		properties -> new TrapDoorBlock(RUBBER_BLOCK_SET_TYPE, properties),
		BlockBehaviour.Properties.of()
			.mapColor(RUBBER_PLANKS.defaultMapColor())
			.instrument(NoteBlockInstrument.BASS)
			.strength(3.0F)
			.noOcclusion()
			.isValidSpawn(Blocks::never)
			.ignitedByLava()
	);

	public static final Block RUBBER_PRESSURE_PLATE = register(
		"rubber_pressure_plate",
		properties -> new PressurePlateBlock(RUBBER_BLOCK_SET_TYPE, properties),
		BlockBehaviour.Properties.of()
			.mapColor(RUBBER_PLANKS.defaultMapColor())
			.forceSolidOn()
			.instrument(NoteBlockInstrument.BASS)
			.noCollision()
			.strength(0.5F)
			.ignitedByLava()
			.pushReaction(PushReaction.POPPED)
	);

	public static final Block RUBBER_BUTTON = register(
		"rubber_button",
		properties -> new ButtonBlock(RUBBER_BLOCK_SET_TYPE, 30, properties),
		Blocks.buttonProperties()
	);

	public static final Block RUBBER_LEAVES = register(
		"rubber_leaves",
		properties -> new UntintedParticleLeavesBlock(0.02F, ModParticles.RUBBER_LEAVES, AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties),
		Blocks.leavesProperties(SoundType.GRASS)
	);

	public static final Block RUBBER_SAPLING = register(
		"rubber_sapling",
		properties -> new SaplingBlock(ModWorldgen.RUBBER_TREE_GROWER, properties),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.PLANT)
			.noCollision()
			.randomTicks()
			.instabreak()
			.sound(SoundType.GRASS)
			.pushReaction(PushReaction.POPPED)
	);

	public static final Block POTTED_RUBBER_SAPLING = register(
		"potted_rubber_sapling",
		properties -> new FlowerPotBlock(RUBBER_SAPLING, properties),
		Blocks.flowerPotProperties()
	);

	public static final Block RUBBER_LEAF_CARPET = register(
		"rubber_leaf_carpet",
		RubberLeafCarpetBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.PLANT)
			.replaceable()
			.noCollision()
			.sound(SoundType.LEAF_LITTER)
			.pushReaction(PushReaction.POPPED)
	);

	public static final Block PLACER = register(
		"placer",
		PlacerBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
	);

	public static final Block BREAKER = register(
		"breaker",
		BreakerBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(3.5F)
	);

	private ModBlocks() {
	}

	private static Block register(
		final String name,
		final Function<BlockBehaviour.Properties, Block> factory,
		final BlockBehaviour.Properties properties
	) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, IndustrialReNew.id(name));
		Block block = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	public static void initialize() {
		registerFlammables();
		registerStripping();
	}

	private static void registerFlammables() {
		FlammableBlockRegistry registry = FlammableBlockRegistry.getDefaultInstance();
		registry.add(RUBBER_LOG, 5, 5);
		registry.add(RUBBER_LOG_SAP, 5, 5);
		registry.add(STRIPPED_RUBBER_LOG, 5, 5);
		registry.add(RUBBER_WOOD, 5, 5);
		registry.add(STRIPPED_RUBBER_WOOD, 5, 5);
		registry.add(RUBBER_PLANKS, 5, 20);
		registry.add(RUBBER_STAIRS, 5, 20);
		registry.add(RUBBER_SLAB, 5, 20);
		registry.add(RUBBER_FENCE, 5, 20);
		registry.add(RUBBER_FENCE_GATE, 5, 20);
		registry.add(RUBBER_LEAVES, 30, 60);
		registry.add(RUBBER_LEAF_CARPET, 30, 60);
	}

	private static void registerStripping() {
		BlockTransformerEvents.MODIFY.register((key, transforms, source, registries) -> {
			if (key.equals(BlockTransformers.AXE)) {
				transforms.add(
					BlockTransformer.BlockTransformData.builder(
							RuleBasedStateProvider.builder()
								.ifTrueThenProvide(BlockPredicate.matchesBlocks(RUBBER_LOG), new CopyPropertiesProvider(STRIPPED_RUBBER_LOG))
								.ifTrueThenProvide(BlockPredicate.matchesBlocks(RUBBER_WOOD), new CopyPropertiesProvider(STRIPPED_RUBBER_WOOD))
								.ifTrueThenProvide(BlockPredicate.matchesBlocks(RUBBER_LOG_SAP), STRIPPED_RUBBER_LOG)
								.build()
						)
						.sound(SoundEvents.AXE_STRIP)
						.build()
				);
			}
		});
	}
}
