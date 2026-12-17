package com.okoro4ok.ir.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.okoro4ok.ir.client.renderer.state.CritterRenderState;
import com.okoro4ok.ir.world.entity.AbstractClimbingCritterEntity;
import com.okoro4ok.ir.world.entity.AbstractCritterEntity;
import com.okoro4ok.ir.world.entity.GeckoEntity;
import com.okoro4ok.ir.world.entity.ToucanEntity;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Shared mob renderer for peaceful ambient critters (leopard gecko and toucan),
 * including surface-aligned vertical tree/foliage climbing rotation and hunting state extraction.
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
		state.entityId = entity.getId();
		state.idleAnimationState.copyFrom(entity.idleAnimationState);

		if (entity instanceof ToucanEntity toucan) {
			state.flyAnimationState.copyFrom(toucan.flyAnimationState);
		} else {
			state.flyAnimationState.stop();
		}

		if (entity instanceof AbstractClimbingCritterEntity climber) {
			state.climbAmount = climber.getClimbAmount(partialTicks);
			state.ceilingAmount = climber.getCeilingAmount(partialTicks);
			state.descendAmount = climber.getDescendAmount(partialTicks);
			state.climbWallYaw = climber.getClimbWallYaw();
			state.climbRollDeg = climber.getClimbRollDeg(partialTicks);
			state.climbAnimPos = climber.getClimbAnimPos(partialTicks);
			state.climbAnimSpeed = climber.getClimbAnimSpeed(partialTicks);
		} else {
			state.climbAmount = 0.0F;
			state.ceilingAmount = 0.0F;
			state.descendAmount = 0.0F;
			state.climbWallYaw = 0.0F;
			state.climbRollDeg = 0.0F;
			state.climbAnimPos = 0.0F;
			state.climbAnimSpeed = 0.0F;
		}

		if (entity instanceof GeckoEntity gecko) {
			state.mouthOpen = gecko.getMouthOpen(partialTicks);
			state.pounceCrouch = gecko.getPounceCrouch(partialTicks);
			state.pounceWiggle = gecko.getPounceWiggle(partialTicks);
			state.pouncing = gecko.isPouncing();
			state.chewPhase = gecko.getChewPhase(partialTicks);
		} else {
			state.mouthOpen = 0.0F;
			state.pounceCrouch = 0.0F;
			state.pounceWiggle = 0.0F;
			state.pouncing = false;
			state.chewPhase = 0.0F;
		}
	}

	@Override
	protected void setupRotations(
		final CritterRenderState state,
		final PoseStack poseStack,
		final float bodyRot,
		final float entityScale
	) {
		float climb = state.climbAmount;
		float ceiling = state.ceilingAmount;
		if (ceiling > 0.001F && ceiling >= climb && state.deathTime <= 0.0F) {
			super.setupRotations(state, poseStack, bodyRot, entityScale);
			float safeScale = Math.max(0.1F, entityScale);
			float ceilingLift = (state.boundingBoxHeight * 0.92F) / safeScale;
			poseStack.translate(0.0F, ceilingLift * ceiling, 0.0F);
			// Flip smoothly upside-down (180 degrees) so feet cling cleanly to the ceiling above!
			poseStack.rotateDegrees(Axis.ZP, 180.0F * ceiling);
		} else if (climb > 0.001F && state.deathTime <= 0.0F) {
			float effectiveBodyRot = Mth.rotLerp(climb, bodyRot, state.climbWallYaw);
			super.setupRotations(state, poseStack, effectiveBodyRot, entityScale);
			float safeScale = Math.max(0.1F, entityScale);
			float wallOffset = (state.boundingBoxWidth * 0.50F) / safeScale;
			float centerLift = (state.boundingBoxHeight * 0.60F) / safeScale;
			poseStack.translate(0.0F, centerLift * climb, -wallOffset * climb);
			poseStack.rotateDegrees(Axis.XP, 90.0F * climb);
			// Turn head-first downward (180 degrees in wall plane) when descending, plus diagonal bark roll
			float wallSpin = state.descendAmount * 180.0F + state.climbRollDeg;
			if (Math.abs(wallSpin) > 0.1F) {
				poseStack.rotateDegrees(Axis.YP, wallSpin * climb);
			}
		} else {
			super.setupRotations(state, poseStack, bodyRot, entityScale);
		}
	}

	@Override
	public Identifier getTextureLocation(final CritterRenderState state) {
		return this.texture;
	}
}
