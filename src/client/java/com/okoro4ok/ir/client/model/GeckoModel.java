package com.okoro4ok.ir.client.model;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.client.renderer.state.CritterRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GeckoModel extends EntityModel<CritterRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(IndustrialReNew.id("gecko"), "main");

	private final ModelPart head;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation climbAnimation;

	public GeckoModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.idleAnimation = GeckoAnimations.IDLE.bake(root);
		this.walkAnimation = GeckoAnimations.WALK.bake(root);
		this.climbAnimation = GeckoAnimations.CLIMB.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		if (state.climbAmount > 0.25F) {
			this.climbAnimation.applyWalk(state.climbAnimPos, state.climbAnimSpeed, 5.8F, 4.5F);
			// Tilt head gently away from the wall so the gecko peers upward along the surface
			this.head.xRot -= 0.24F * state.climbAmount;
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 8.0F, 5.5F);
			this.head.yRot += Mth.clamp(state.yRot, -28.0F, 28.0F) * Mth.DEG_TO_RAD * 0.45F;
			this.head.xRot += Mth.clamp(state.xRot, -18.0F, 18.0F) * Mth.DEG_TO_RAD * 0.45F;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-3.00F, -2.35F, -3.50F, 6.00F, 4.00F, 8.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.00F, -2.70F, 0.70F));

		CubeListBuilder headCubes = CubeListBuilder.create();
		// Flat snout
		headCubes.texOffs(29, 0).addBox(-3.00F, -1.50F, -7.00F, 6.00F, 3.00F, 7.00F, CubeDeformation.NONE);
		// Tall yellow eye ridges
		headCubes.texOffs(0, 13).addBox(-3.20F, -4.35F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(15, 13).addBox(1.20F, -4.35F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		// Protruding 3D convex brown eyeballs (bulging outward from each ridge)
		headCubes.texOffs(0, 42).addBox(-3.95F, -3.90F, -4.55F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		headCubes.texOffs(12, 42).addBox(2.95F, -3.90F, -4.55F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("head", headCubes, PartPose.offset(0.00F, 0.20F, -3.55F));

		CubeListBuilder tailBaseCubes = CubeListBuilder.create();
		tailBaseCubes.texOffs(30, 13).addBox(-2.00F, -2.10F, 0.00F, 4.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition tailBase = body.addOrReplaceChild("tail_base", tailBaseCubes, PartPose.offsetAndRotation(0.00F, -0.20F, 4.35F, 0.0698F, 0.00F, 0.00F));

		CubeListBuilder tailTipCubes = CubeListBuilder.create();
		tailTipCubes.texOffs(0, 24).addBox(-2.50F, -2.05F, 0.00F, 5.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		tailTipCubes.texOffs(21, 24).addBox(-1.50F, -1.55F, 4.90F, 3.00F, 3.00F, 2.00F, CubeDeformation.NONE);
		tailBase.addOrReplaceChild("tail_tip", tailTipCubes, PartPose.offsetAndRotation(0.00F, -0.20F, 3.80F, 0.1571F, 0.00F, 0.00F));

		CubeListBuilder legFlCubes = CubeListBuilder.create();
		legFlCubes.texOffs(9, 34).addBox(-3.90F, 1.09F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontLeft = body.addOrReplaceChild("leg_front_left", legFlCubes, PartPose.offset(-2.80F, 1.45F, -2.20F));
		legFrontLeft.addOrReplaceChild(
			"arm_fl_upper",
			CubeListBuilder.create().texOffs(32, 24).addBox(-2.50F, -0.40F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.2094F)
		);

		CubeListBuilder legFrCubes = CubeListBuilder.create();
		legFrCubes.texOffs(9, 34).addBox(0.90F, 1.09F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontRight = body.addOrReplaceChild("leg_front_right", legFrCubes, PartPose.offset(2.80F, 1.45F, -2.20F));
		legFrontRight.addOrReplaceChild(
			"arm_fr_upper",
			CubeListBuilder.create().texOffs(41, 24).addBox(-0.50F, -0.40F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.2094F)
		);

		CubeListBuilder legBlCubes = CubeListBuilder.create();
		legBlCubes.texOffs(9, 34).addBox(-3.90F, 1.09F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left", legBlCubes, PartPose.offset(-2.80F, 1.45F, 2.90F));
		legBackLeft.addOrReplaceChild(
			"arm_bl_upper",
			CubeListBuilder.create().texOffs(50, 24).addBox(-2.50F, -0.40F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.2094F)
		);

		CubeListBuilder legBrCubes = CubeListBuilder.create();
		legBrCubes.texOffs(9, 34).addBox(0.90F, 1.09F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right", legBrCubes, PartPose.offset(2.80F, 1.45F, 2.90F));
		legBackRight.addOrReplaceChild(
			"arm_br_upper",
			CubeListBuilder.create().texOffs(0, 34).addBox(-0.50F, -0.40F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.2094F)
		);

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
