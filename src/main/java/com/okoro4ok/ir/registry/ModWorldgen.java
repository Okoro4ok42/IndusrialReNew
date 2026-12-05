package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.level.levelgen.RubberFoliagePlacer;
import com.okoro4ok.ir.world.level.levelgen.RubberSapTreeDecorator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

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

	public static final TreeGrower RUBBER_TREE_GROWER = new TreeGrower(
		"ir_rubber",
		WeightedList.of(RUBBER_TREE_FEATURE),
		WeightedList.of(),
		WeightedList.of(),
		RUBBER_TREE_FEATURE
	);

	private ModWorldgen() {
	}

	public static void initialize() {
	}
}
