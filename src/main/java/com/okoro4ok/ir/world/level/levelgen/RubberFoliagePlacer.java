package com.okoro4ok.ir.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.okoro4ok.ir.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/**
 * Industrial Craft-style rubber tree canopy with a rounded body and a 2-3 block top leaf spire.
 */
public class RubberFoliagePlacer extends FoliagePlacer {
	public static final MapCodec<RubberFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
		instance -> foliagePlacerParts(instance).apply(instance, RubberFoliagePlacer::new)
	);

	public RubberFoliagePlacer(final IntProvider radius, final IntProvider offset) {
		super(radius, offset);
	}

	@Override
	protected FoliagePlacerType<?> type() {
		return ModWorldgen.RUBBER_FOLIAGE_PLACER;
	}

	@Override
	protected void createFoliage(
		final WorldGenLevel level,
		final FoliageSetter foliageSetter,
		final RandomSource random,
		final TreeFeature tree,
		final int treeHeight,
		final FoliageAttachment foliageAttachment,
		final int foliageHeight,
		final int leafRadius,
		final int offset
	) {
		BlockPos origin = foliageAttachment.pos().above(offset);
		boolean doubleTrunk = foliageAttachment.doubleTrunk();
		int spireHeight = random.nextInt(4) == 0 ? 3 : 2;

		for (int y = 2; y <= spireHeight; y++) {
			tryPlaceLeaf(level, foliageSetter, random, tree, origin.above(y));
		}

		this.placeLeavesRow(level, foliageSetter, random, tree, origin, 1, 1, doubleTrunk);
		this.placeLeavesRow(level, foliageSetter, random, tree, origin, 1, 0, doubleTrunk);
		this.placeLeavesRow(level, foliageSetter, random, tree, origin, leafRadius, -1, doubleTrunk);
		this.placeLeavesRow(level, foliageSetter, random, tree, origin, leafRadius, -2, doubleTrunk);
		this.placeLeavesRow(level, foliageSetter, random, tree, origin, 1, -3, doubleTrunk);
	}

	@Override
	public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
		return 4;
	}

	@Override
	protected boolean shouldSkipLocation(
		final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk
	) {
		if (y == 1) {
			return dx + dz > 1;
		}
		if (y == 0) {
			return dx == 1 && dz == 1 && random.nextBoolean();
		}
		if (y == -3) {
			return dx == 1 && dz == 1 && random.nextInt(3) == 0;
		}
		return dx == currentRadius && dz == currentRadius && (random.nextInt(3) != 0 || y == -1);
	}
}
