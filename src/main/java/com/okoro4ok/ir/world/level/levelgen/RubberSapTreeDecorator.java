package com.okoro4ok.ir.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.okoro4ok.ir.registry.ModBlocks;
import com.okoro4ok.ir.registry.ModWorldgen;
import com.okoro4ok.ir.world.level.block.RubberSapLogBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/**
 * Replaces a portion of rubber tree trunk logs with directional resinous sap logs.
 */
public class RubberSapTreeDecorator extends TreeDecorator {
	public static final RubberSapTreeDecorator INSTANCE = new RubberSapTreeDecorator();
	public static final MapCodec<RubberSapTreeDecorator> CODEC = MapCodec.unit(INSTANCE);

	@Override
	protected TreeDecoratorType<?> type() {
		return ModWorldgen.RUBBER_SAP_DECORATOR;
	}

	@Override
	public void place(final Context context) {
		var logs = context.logs();
		if (logs.size() < 2) {
			return;
		}

		RandomSource random = context.random();
		int maxIndex = logs.size() - 1;
		boolean placedAny = false;

		for (int i = 0; i < maxIndex; i++) {
			if (random.nextFloat() < 0.25F) {
				placeSapLog(context, logs.get(i), random);
				placedAny = true;
			}
		}

		if (!placedAny) {
			int fallbackIndex = maxIndex > 1 ? 1 + random.nextInt(maxIndex - 1) : 0;
			placeSapLog(context, logs.get(fallbackIndex), random);
		}
	}

	private static void placeSapLog(final Context context, final BlockPos pos, final RandomSource random) {
		Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		int variant = 1 + random.nextInt(4);
		BlockState sapState = ModBlocks.RUBBER_LOG_SAP.defaultBlockState()
			.setValue(RubberSapLogBlock.FACING, facing)
			.setValue(RubberSapLogBlock.VARIANT, variant);
		context.setBlock(pos, sapState);
	}
}
