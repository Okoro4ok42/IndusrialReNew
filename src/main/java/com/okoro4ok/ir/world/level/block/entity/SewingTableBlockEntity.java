package com.okoro4ok.ir.world.level.block.entity;

import com.okoro4ok.ir.registry.ModBlockEntities;
import com.okoro4ok.ir.registry.ModSounds;
import com.okoro4ok.ir.world.inventory.SewingTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 10-slot inventory block entity (3x3 input grid + 1 output) for the Sewing Table.
 * Progress data and working/stop-working sound hooks are ready for sewing recipes once defined.
 */
public class SewingTableBlockEntity extends RandomizableContainerBlockEntity {
	public static final int CONTAINER_SIZE = SewingTableMenu.CONTAINER_SLOT_COUNT;
	private static final Component DEFAULT_NAME = Component.translatable("container.ir.sewing_table");
	// sewing_table_working.ogg is ~6.53s (~130 ticks)
	private static final int WORKING_SOUND_INTERVAL_TICKS = 126;

	private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
	private int progress = 0;
	private int maxProgress = 100;
	private int workingSoundCooldown = 0;
	private boolean wasWorking = false;

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(final int index) {
			return switch (index) {
				case 0 -> SewingTableBlockEntity.this.progress;
				case 1 -> SewingTableBlockEntity.this.maxProgress;
				default -> 0;
			};
		}

		@Override
		public void set(final int index, final int value) {
			switch (index) {
				case 0 -> SewingTableBlockEntity.this.progress = value;
				case 1 -> SewingTableBlockEntity.this.maxProgress = Math.max(1, value);
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return SewingTableMenu.DATA_COUNT;
		}
	};

	public SewingTableBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ModBlockEntities.SEWING_TABLE, worldPosition, blockState);
	}

	public static void serverTick(
		final Level level,
		final BlockPos pos,
		final BlockState state,
		final SewingTableBlockEntity table
	) {
		if (table.workingSoundCooldown > 0) {
			table.workingSoundCooldown--;
		}

		// Stub until sewing recipes are defined: keep progress and sound hooks wired cleanly without inventing recipes.
		boolean workingNow = false;
		if (workingNow) {
			if (table.workingSoundCooldown <= 0) {
				level.playSound(null, pos, ModSounds.SEWING_TABLE_WORKING, SoundSource.BLOCKS, 0.75F, 1.0F);
				table.workingSoundCooldown = WORKING_SOUND_INTERVAL_TICKS;
			}
			table.wasWorking = true;
		} else {
			if (table.wasWorking) {
				level.playSound(null, pos, ModSounds.SEWING_TABLE_STOP_WORKING, SoundSource.BLOCKS, 0.75F, 1.0F);
				table.wasWorking = false;
				table.workingSoundCooldown = 0;
			}
			if (table.progress != 0) {
				table.progress = 0;
				table.setChanged();
			}
		}
	}

	@Override
	public int getContainerSize() {
		return CONTAINER_SIZE;
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		if (!this.tryLoadLootTable(input)) {
			ContainerHelper.loadAllItems(input, this.items);
		}
		this.progress = input.getIntOr("Progress", 0);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.trySaveLootTable(output)) {
			ContainerHelper.saveAllItems(output, this.items);
		}
		output.putInt("Progress", this.progress);
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(final NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new SewingTableMenu(containerId, inventory, this, this.dataAccess);
	}
}
