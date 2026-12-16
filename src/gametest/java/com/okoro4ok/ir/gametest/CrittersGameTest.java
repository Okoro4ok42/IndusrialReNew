package com.okoro4ok.ir.gametest;

import com.okoro4ok.ir.registry.ModEntities;
import com.okoro4ok.ir.registry.ModItems;
import com.okoro4ok.ir.world.entity.AbstractClimbingCritterEntity;
import com.okoro4ok.ir.world.entity.ChameleonEntity;
import com.okoro4ok.ir.world.entity.GeckoEntity;
import com.okoro4ok.ir.world.entity.ToucanEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;

/**
 * Automated Fabric GameTests verifying Chameleon, Leopard Gecko, and Toucan entities and spawn eggs.
 */
public final class CrittersGameTest {
	@GameTest(maxTicks = 20)
	public void crittersSpawnBreedAndEggsResolveEntities(final GameTestHelper helper) {
		ItemStack chameleonEgg = new ItemStack(ModItems.CHAMELEON_SPAWN_EGG);
		ItemStack geckoEgg = new ItemStack(ModItems.GECKO_SPAWN_EGG);
		ItemStack toucanEgg = new ItemStack(ModItems.TOUCAN_SPAWN_EGG);

		if (SpawnEggItem.getType(chameleonEgg) != ModEntities.CHAMELEON) {
			helper.fail("chameleon_spawn_egg did not resolve to ModEntities.CHAMELEON");
		}
		if (SpawnEggItem.getType(geckoEgg) != ModEntities.GECKO) {
			helper.fail("gecko_spawn_egg did not resolve to ModEntities.GECKO");
		}
		if (SpawnEggItem.getType(toucanEgg) != ModEntities.TOUCAN) {
			helper.fail("toucan_spawn_egg did not resolve to ModEntities.TOUCAN");
		}

		BlockPos pos = new BlockPos(2, 2, 2);
		ChameleonEntity chameleon = helper.spawn(ModEntities.CHAMELEON, pos);
		GeckoEntity gecko = helper.spawn(ModEntities.GECKO, pos.east());
		ToucanEntity toucan = helper.spawn(ModEntities.TOUCAN, pos.south());

		if (!chameleon.isFood(new ItemStack(Items.SLIME_BALL))) {
			helper.fail("Expected chameleon to accept slime_ball as food");
		}
		if (!gecko.isFood(new ItemStack(Items.SPIDER_EYE))) {
			helper.fail("Expected gecko to accept spider_eye as food");
		}
		if (!toucan.isFood(new ItemStack(Items.MELON_SLICE))) {
			helper.fail("Expected toucan to accept melon_slice as food");
		}

		ServerLevel level = helper.getLevel();
		AgeableMob babyChameleon = chameleon.getBreedOffspring(level, chameleon);
		AgeableMob babyGecko = gecko.getBreedOffspring(level, gecko);
		AgeableMob babyToucan = toucan.getBreedOffspring(level, toucan);
		if (babyChameleon == null || babyGecko == null || babyToucan == null) {
			helper.fail("Expected all three critters to produce valid breed offspring");
		}

		if (!(chameleon.getNavigation() instanceof WallClimberNavigation) || !(gecko.getNavigation() instanceof WallClimberNavigation)) {
			helper.fail("Expected chameleon and gecko to use WallClimberNavigation");
		}

		helper.assertEntityPresent(ModEntities.CHAMELEON, pos);
		helper.assertEntityPresent(ModEntities.GECKO, pos.east());
		helper.assertEntityPresent(ModEntities.TOUCAN, pos.south());
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void climbingCrittersDetectAndAscendVerticalWall(final GameTestHelper helper) {
		// Build a 3-block-tall stone wall on the north side of the spawn column
		for (int x = 1; x <= 3; x++) {
			for (int y = 2; y <= 4; y++) {
				helper.setBlock(new BlockPos(x, y, 1), Blocks.STONE);
			}
		}

		GeckoEntity gecko = helper.spawn(ModEntities.GECKO, new BlockPos(2, 2, 2));
		gecko.setYRot(180.0F);
		gecko.setDeltaMovement(0.0D, 0.0D, -0.35D);
		gecko.getMoveControl().setWantedPosition(
			helper.absolutePos(new BlockPos(2, 4, 1)).getX() + 0.5D,
			helper.absolutePos(new BlockPos(2, 4, 1)).getY(),
			helper.absolutePos(new BlockPos(2, 4, 1)).getZ() + 0.5D,
			1.2D
		);

		helper.succeedWhen(() -> {
			if (!gecko.isClimbing() || gecko.getClimbFace() != Direction.NORTH || !gecko.onClimbable()) {
				helper.fail("Expected gecko to cling to NORTH vertical wall (climbing=" + gecko.isClimbing() + ", face=" + gecko.getClimbFace() + ")");
			}
		});
	}
}
