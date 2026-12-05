package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;

/**
 * Registers entities for Industrial ReNew.
 */
public final class ModEntities {
	private static final ResourceKey<EntityType<?>> RUBBER_BOAT_KEY = ResourceKey.create(
		Registries.ENTITY_TYPE,
		IndustrialReNew.id("rubber_boat")
	);

	public static final EntityType<Boat> RUBBER_BOAT = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		RUBBER_BOAT_KEY,
		EntityType.Builder.<Boat>of((type, level) -> new Boat(type, level, () -> ModItems.RUBBER_BOAT), MobCategory.MISC)
			.noLootTable()
			.sized(1.375F, 0.5625F)
			.eyeHeight(0.5625F)
			.clientTrackingRange(10)
			.build(RUBBER_BOAT_KEY)
	);

	private ModEntities() {
	}

	public static void initialize() {
	}
}
