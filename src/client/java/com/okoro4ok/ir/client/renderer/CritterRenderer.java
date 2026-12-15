package com.okoro4ok.ir.client.renderer;

import com.okoro4ok.ir.client.renderer.state.CritterRenderState;
import com.okoro4ok.ir.world.entity.AbstractCritterEntity;
import com.okoro4ok.ir.world.entity.ToucanEntity;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/**
 * Shared mob renderer for peaceful ambient critters (chameleon, leopard gecko, and toucan).
 */
public class CritterRenderer<T extends AbstractCritterEntity, M extends EntityModel<CritterRenderState>>
	extends MobRenderer<T, CritterRenderState, M> {
	private final Identifier texture;
	private final float renderScale;

	public CritterRenderer(
		final EntityRendererProvider.Context context,
		final ModelLayerLocation layerLocation,
		final Function<ModelPart, M> modelFactory,
		final float shadowRadius,
		final float renderScale,
		final Identifier texture
	) {
		super(context, modelFactory.apply(context.bakeLayer(layerLocation)), shadowRadius);
		this.renderScale = renderScale;
		this.texture = texture;
	}

	@Override
	public CritterRenderState createRenderState() {
		return new CritterRenderState();
	}

	@Override
	public void extractRenderState(final T entity, final CritterRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.scale *= this.renderScale;
		state.idleAnimationState.copyFrom(entity.idleAnimationState);
		if (entity instanceof ToucanEntity toucan) {
			state.flyAnimationState.copyFrom(toucan.flyAnimationState);
		} else {
			state.flyAnimationState.stop();
		}
	}

	@Override
	public Identifier getTextureLocation(final CritterRenderState state) {
		return this.texture;
	}
}
