package com.okoro4ok.ir.cosmetic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * Immutable persisted and synced cosmetic head equipment worn by a player.
 */
public record CosmeticEquipmentData(ItemStack glasses, ItemStack hat, ItemStack mask) {
	public static final CosmeticEquipmentData EMPTY = new CosmeticEquipmentData(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);

	public static final Codec<CosmeticEquipmentData> CODEC = RecordCodecBuilder.create(
		instance -> instance.group(
				ItemStack.OPTIONAL_CODEC.optionalFieldOf("glasses", ItemStack.EMPTY).forGetter(CosmeticEquipmentData::glasses),
				ItemStack.OPTIONAL_CODEC.optionalFieldOf("hat", ItemStack.EMPTY).forGetter(CosmeticEquipmentData::hat),
				ItemStack.OPTIONAL_CODEC.optionalFieldOf("mask", ItemStack.EMPTY).forGetter(CosmeticEquipmentData::mask)
			)
			.apply(instance, CosmeticEquipmentData::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, CosmeticEquipmentData> STREAM_CODEC = StreamCodec.composite(
		ItemStack.OPTIONAL_STREAM_CODEC,
		CosmeticEquipmentData::glasses,
		ItemStack.OPTIONAL_STREAM_CODEC,
		CosmeticEquipmentData::hat,
		ItemStack.OPTIONAL_STREAM_CODEC,
		CosmeticEquipmentData::mask,
		CosmeticEquipmentData::new
	);

	public CosmeticEquipmentData {
		glasses = glasses == null || glasses.isEmpty() ? ItemStack.EMPTY : glasses.copy();
		hat = hat == null || hat.isEmpty() ? ItemStack.EMPTY : hat.copy();
		mask = mask == null || mask.isEmpty() ? ItemStack.EMPTY : mask.copy();
	}

	public ItemStack get(final CosmeticSlotType type) {
		return switch (type) {
			case GLASSES -> this.glasses;
			case HAT -> this.hat;
			case MASK -> this.mask;
		};
	}

	public CosmeticEquipmentData with(final CosmeticSlotType type, final ItemStack stack) {
		ItemStack sanitized = stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
		return switch (type) {
			case GLASSES -> new CosmeticEquipmentData(sanitized, this.hat, this.mask);
			case HAT -> new CosmeticEquipmentData(this.glasses, sanitized, this.mask);
			case MASK -> new CosmeticEquipmentData(this.glasses, this.hat, sanitized);
		};
	}

	public boolean isEmpty() {
		return this.glasses.isEmpty() && this.hat.isEmpty() && this.mask.isEmpty();
	}

	public boolean hasHat() {
		return !this.hat.isEmpty();
	}
}
