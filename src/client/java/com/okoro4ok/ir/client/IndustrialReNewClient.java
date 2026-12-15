package com.okoro4ok.ir.client;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.client.cosmetic.CosmeticHeadLayer;
import com.okoro4ok.ir.client.gui.CrucibleScreen;
import com.okoro4ok.ir.client.gui.SewingTableScreen;
import com.okoro4ok.ir.client.hat.SomieItemModel;
import com.okoro4ok.ir.client.inventory.ExpandableInventoryController;
import com.okoro4ok.ir.client.model.ChameleonModel;
import com.okoro4ok.ir.client.model.GeckoModel;
import com.okoro4ok.ir.client.model.ToucanModel;
import com.okoro4ok.ir.client.particle.RubberLeavesParticle;
import com.okoro4ok.ir.client.renderer.CritterRenderer;
import com.okoro4ok.ir.client.renderer.SewingTableRenderer;
import com.okoro4ok.ir.client.sound.SewingTableSoundController;
import com.okoro4ok.ir.cosmetic.CosmeticSlot;
import com.okoro4ok.ir.registry.ModBlockEntities;
import com.okoro4ok.ir.registry.ModBlocks;
import com.okoro4ok.ir.registry.ModEntities;
import com.okoro4ok.ir.registry.ModMenus;
import com.okoro4ok.ir.registry.ModParticles;
import com.okoro4ok.ir.world.level.block.CrucibleBlock;
import com.okoro4ok.ir.world.level.block.entity.SewingTableBlockEntity;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class IndustrialReNewClient implements ClientModInitializer {
	public static final ModelLayerLocation RUBBER_BOAT_LAYER = new ModelLayerLocation(
		IndustrialReNew.id("boat/rubber"),
		"main"
	);
	public static final ModelLayerLocation RUBBER_CHEST_BOAT_LAYER = new ModelLayerLocation(
		IndustrialReNew.id("chest_boat/rubber"),
		"main"
	);

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(RUBBER_BOAT_LAYER, BoatModel::createBoatModel);
		ModelLayerRegistry.registerModelLayer(RUBBER_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
		ModelLayerRegistry.registerModelLayer(ChameleonModel.LAYER_LOCATION, ChameleonModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(GeckoModel.LAYER_LOCATION, GeckoModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(ToucanModel.LAYER_LOCATION, ToucanModel::createBodyLayer);
		EntityRenderers.register(ModEntities.RUBBER_BOAT, context -> new BoatRenderer(context, RUBBER_BOAT_LAYER));
		EntityRenderers.register(ModEntities.RUBBER_CHEST_BOAT, context -> new BoatRenderer(context, RUBBER_CHEST_BOAT_LAYER));
		EntityRenderers.register(
			ModEntities.CHAMELEON,
			context -> new CritterRenderer<>(
				context,
				ChameleonModel.LAYER_LOCATION,
				ChameleonModel::new,
				0.42F,
				0.62F,
				IndustrialReNew.id("textures/entity/chameleon/chameleon.png")
			)
		);
		EntityRenderers.register(
			ModEntities.GECKO,
			context -> new CritterRenderer<>(
				context,
				GeckoModel.LAYER_LOCATION,
				GeckoModel::new,
				0.40F,
				0.56F,
				IndustrialReNew.id("textures/entity/gecko/gecko.png")
			)
		);
		EntityRenderers.register(
			ModEntities.TOUCAN,
			context -> new CritterRenderer<>(
				context,
				ToucanModel.LAYER_LOCATION,
				ToucanModel::new,
				0.42F,
				0.64F,
				IndustrialReNew.id("textures/entity/toucan/toucan.png")
			)
		);
		BlockEntityRenderers.register(ModBlockEntities.SEWING_TABLE, SewingTableRenderer::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.RUBBER_LEAVES, RubberLeavesParticle.Provider::new);
		MenuScreens.register(ModMenus.CRUCIBLE, CrucibleScreen::new);
		MenuScreens.register(ModMenus.SEWING_TABLE, SewingTableScreen::new);
		BlockColorRegistry.register(
			List.of(new BlockTintSource() {
				@Override
				public int color(final BlockState state) {
					return state.getValue(CrucibleBlock.CONTENT).tintColor();
				}

				@Override
				public Set<Property<?>> relevantProperties() {
					return Set.of(CrucibleBlock.CONTENT);
				}
			}),
			ModBlocks.CRUCIBLE
		);
		ItemModels.ID_MAPPER.put(IndustrialReNew.id("somie"), SomieItemModel.Unbaked.MAP_CODEC);
		CosmeticSlot.setClientActivePredicate(ExpandableInventoryController::isCosmeticSlotActiveOnClient);
		SewingTableBlockEntity.setClientSoundHook(SewingTableSoundController::onClientTick);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
				registrationHelper.register(new CosmeticHeadLayer(avatarRenderer));
			}
		});
	}
}
