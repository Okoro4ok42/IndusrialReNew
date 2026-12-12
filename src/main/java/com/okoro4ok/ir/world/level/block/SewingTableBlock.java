package com.okoro4ok.ir.world.level.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tailoring / sewing table workstation block with directional orientation and matching tabletop + spool-stand hitbox.
 * Functional GUI and sewing recipes remain unimplemented until designed.
 */
public class SewingTableBlock extends HorizontalDirectionalBlock {
	private static final VoxelShape TABLE_BASE = Shapes.or(
		Block.box(0.0, 7.25, 0.0, 16.0, 12.0, 16.0),
		Block.box(1.0, 0.0, 1.0, 3.0, 10.5, 3.0),
		Block.box(13.0, 0.0, 1.0, 15.0, 10.5, 3.0),
		Block.box(1.0, 0.0, 13.0, 3.0, 10.5, 15.0),
		Block.box(13.0, 0.0, 13.0, 15.0, 10.5, 15.0)
	);

	// Spool stand occupies (10.2..14.2, 12..22.1, 10.2..14.2) in the default NORTH model orientation.
	private static final Map<Direction, VoxelShape> SHAPES = Map.of(
		Direction.NORTH, Shapes.or(TABLE_BASE, Block.box(10.0, 12.0, 10.0, 14.4, 22.0, 14.4)),
		Direction.EAST, Shapes.or(TABLE_BASE, Block.box(1.6, 12.0, 10.0, 6.0, 22.0, 14.4)),
		Direction.SOUTH, Shapes.or(TABLE_BASE, Block.box(1.6, 12.0, 1.6, 6.0, 22.0, 6.0)),
		Direction.WEST, Shapes.or(TABLE_BASE, Block.box(10.0, 12.0, 1.6, 14.4, 22.0, 6.0))
	);

	public SewingTableBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(
		final BlockState state,
		final BlockGetter level,
		final BlockPos pos,
		final CollisionContext context
	) {
		return SHAPES.getOrDefault(state.getValue(FACING), TABLE_BASE);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
}
