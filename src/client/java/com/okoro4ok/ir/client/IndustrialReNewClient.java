package com.okoro4ok.ir.client;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.registry.ModEntities;
import com.okoro4ok.ir.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.particle.FallingLeavesParticle;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class IndustrialReNewClient implements ClientModInitializer {
	public static final ModelLayerLocation RUBBER_BOAT_LAYER = new ModelLayerLocation(
		IndustrialReNew.id("boat/rubber"),
		"main"
	);

	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(RUBBER_BOAT_LAYER, BoatModel::createBoatModel);
		EntityRenderers.register(ModEntities.RUBBER_BOAT, context -> new BoatRenderer(context, RUBBER_BOAT_LAYER));
		ParticleProviderRegistry.getInstance().register(ModParticles.RUBBER_LEAVES, FallingLeavesParticle.PaleOakProvider::new);
	}
}
