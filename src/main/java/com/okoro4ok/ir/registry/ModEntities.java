package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.entity.ChameleonEntity;
import com.okoro4ok.ir.world.entity.GeckoEntity;
import com.okoro4ok.ir.world.entity.ToucanEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Registers entities, default attributes, and spawn placements for Industrial ReNew.
 */
public final class ModEntities {
	private static final ResourceKey<EntityType<?>> RUBBER_BOAT_KEY = key("rubber_boat");
	private static final ResourceKey<EntityType<?>> RUBBER_CHEST_BOAT_KEY = key("rubber_chest_boat");
	private static final ResourceKey<EntityType<?>> CHAMELEON_KEY = key("chameleon");
	private static final ResourceKey<EntityType<?>> GECKO_KEY = key("gecko");
	private static final ResourceKey<EntityType<?>> TOUCAN_KEY = key("toucan");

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

	public static final EntityType<ChestBoat> RUBBER_CHEST_BOAT = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		RUBBER_CHEST_BOAT_KEY,
		EntityType.Builder.<ChestBoat>of((type, level) -> new ChestBoat(type, level, () -> ModItems.RUBBER_CHEST_BOAT), MobCategory.MISC)
			.noLootTable()
			.sized(1.375F, 0.5625F)
			.eyeHeight(0.5625F)
			.clientTrackingRange(10)
			.build(RUBBER_CHEST_BOAT_KEY)
	);

	public static final EntityType<ChameleonEntity> CHAMELEON = registerCreature(
		CHAMELEON_KEY,
		ChameleonEntity::new,
		0.65F,
		0.50F,
		0.32F
	);

	public static final EntityType<GeckoEntity> GECKO = registerCreature(
		GECKO_KEY,
		GeckoEntity::new,
		0.65F,
		0.40F,
		0.25F
	);

	public static final EntityType<ToucanEntity> TOUCAN = registerCreature(
		TOUCAN_KEY,
		ToucanEntity::new,
		0.60F,
		0.78F,
		0.62F
	);

	private ModEntities() {
	}

	private static ResourceKey<EntityType<?>> key(final String path) {
		return ResourceKey.create(Registries.ENTITY_TYPE, IndustrialReNew.id(path));
	}

	private static <T extends Entity> EntityType<T> registerCreature(
		final ResourceKey<EntityType<?>> key,
		final EntityType.EntityFactory<T> factory,
		final float width,
		final float height,
		final float eyeHeight
	) {
		return Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			key,
			EntityType.Builder.of(factory, MobCategory.CREATURE)
				.sized(width, height)
				.eyeHeight(eyeHeight)
				.clientTrackingRange(8)
				.build(key)
		);
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(CHAMELEON, ChameleonEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GECKO, GeckoEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(TOUCAN, ToucanEntity.createAttributes());

		SpawnPlacements.register(
			CHAMELEON,
			SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			Animal::checkAnimalSpawnRules
		);
		SpawnPlacements.register(
			GECKO,
			SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			Animal::checkAnimalSpawnRules
		);
		SpawnPlacements.register(
			TOUCAN,
			SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING,
			ToucanEntity::checkToucanSpawnRules
		);
	}
}
