package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.level.levelgen.RubberFoliagePlacer;
import com.okoro4ok.ir.world.level.levelgen.RubberSapTreeDecorator;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Registers tree worldgen types and the rubber tree grower.
 */
public final class ModWorldgen {
	public static final FoliagePlacerType<RubberFoliagePlacer> RUBBER_FOLIAGE_PLACER = Registry.register(
		BuiltInRegistries.FOLIAGE_PLACER_TYPE,
		IndustrialReNew.id("rubber_foliage_placer"),
		new FoliagePlacerType<>(RubberFoliagePlacer.CODEC)
	);

	public static final TreeDecoratorType<RubberSapTreeDecorator> RUBBER_SAP_DECORATOR = Registry.register(
		BuiltInRegistries.TREE_DECORATOR_TYPE,
		IndustrialReNew.id("rubber_sap_decorator"),
		new TreeDecoratorType<>(RubberSapTreeDecorator.CODEC)
	);

	public static final ResourceKey<Feature> RUBBER_TREE_FEATURE = ResourceKey.create(
		Registries.FEATURE,
		IndustrialReNew.id("rubber_tree")
	);

	public static final ResourceKey<Feature> MEGA_RUBBER_SPRUCE_FEATURE = ResourceKey.create(
		Registries.FEATURE,
		IndustrialReNew.id("mega_rubber_spruce")
	);

	public static final ResourceKey<Feature> MEGA_RUBBER_PINE_FEATURE = ResourceKey.create(
		Registries.FEATURE,
		IndustrialReNew.id("mega_rubber_pine")
	);

	public static final TreeGrower RUBBER_TREE_GROWER = new TreeGrower(
		"ir_rubber",
		WeightedList.of(RUBBER_TREE_FEATURE),
		WeightedList.of(
			new Weighted<>(MEGA_RUBBER_SPRUCE_FEATURE, 1),
			new Weighted<>(MEGA_RUBBER_PINE_FEATURE, 1)
		),
		WeightedList.of(),
		RUBBER_TREE_FEATURE
	);

	public static final ResourceKey<PlacedFeature> RUBBER_TREES_FREQUENT = ResourceKey.create(
		Registries.PLACED_FEATURE,
		IndustrialReNew.id("rubber_trees_frequent")
	);

	public static final ResourceKey<PlacedFeature> RUBBER_TREES_RARE = ResourceKey.create(
		Registries.PLACED_FEATURE,
		IndustrialReNew.id("rubber_trees_rare")
	);

	public static final ResourceKey<PlacedFeature> RUBBER_TREES_TAIGA_RARE = ResourceKey.create(
		Registries.PLACED_FEATURE,
		IndustrialReNew.id("rubber_trees_taiga_rare")
	);

	private ModWorldgen() {
	}

	public static void initialize() {
		BiomeModifications.addFeature(
			BiomeSelectors.includeByKey(
				Biomes.SWAMP,
				Biomes.MANGROVE_SWAMP,
				Biomes.JUNGLE,
				Biomes.SPARSE_JUNGLE
			),
			GenerationStep.Decoration.VEGETAL_DECORATION,
			RUBBER_TREES_FREQUENT
		);

		BiomeModifications.addFeature(
			BiomeSelectors.includeByKey(
				Biomes.FOREST,
				Biomes.FLOWER_FOREST,
				Biomes.DAPPLED_FOREST
			),
			GenerationStep.Decoration.VEGETAL_DECORATION,
			RUBBER_TREES_RARE
		);

		BiomeModifications.addFeature(
			BiomeSelectors.includeByKey(
				Biomes.TAIGA,
				Biomes.OLD_GROWTH_SPRUCE_TAIGA,
				Biomes.OLD_GROWTH_PINE_TAIGA
			),
			GenerationStep.Decoration.VEGETAL_DECORATION,
			RUBBER_TREES_TAIGA_RARE
		);
	}
}
