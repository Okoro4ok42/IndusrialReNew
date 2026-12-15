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

public class ToucanModel extends EntityModel<CritterRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(IndustrialReNew.id("toucan"), "main");

	private final ModelPart head;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation flyAnimation;

	public ToucanModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.idleAnimation = ToucanAnimations.IDLE.bake(root);
		this.walkAnimation = ToucanAnimations.WALK.bake(root);
		this.flyAnimation = ToucanAnimations.FLY.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		if (state.flyAnimationState.isStarted()) {
			this.flyAnimation.apply(state.flyAnimationState, state.ageInTicks);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 8.0F, 5.0F);
		}
		this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD * 0.65F;
		this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.65F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		CubeListBuilder root_cubes = CubeListBuilder.create();
		PartDefinition root = partdefinition.addOrReplaceChild("root", root_cubes, PartPose.offset(0.00F, 24.00F, 0.00F));
		CubeListBuilder body_cubes = CubeListBuilder.create();
		body_cubes.texOffs(0, 0).addBox(-3.00F, -3.80F, -3.50F, 6.00F, 7.00F, 7.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", body_cubes, PartPose.offsetAndRotation(0.00F, -4.00F, 0.50F, 0.1396F, 0.0F, 0.0F));
		CubeListBuilder tail_cubes = CubeListBuilder.create();
		tail_cubes.texOffs(27, 0).addBox(-2.00F, -0.50F, 0.00F, 4.00F, 1.00F, 5.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("tail", tail_cubes, PartPose.offsetAndRotation(0.00F, 2.40F, 3.55F, -0.2094F, 0.0F, 0.0F));
		CubeListBuilder wing_left_cubes = CubeListBuilder.create();
		wing_left_cubes.texOffs(46, 0).addBox(-1.00F, 0.00F, -1.50F, 1.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		wing_left_cubes.texOffs(0, 15).addBox(-1.00F, 0.00F, 3.50F, 1.00F, 2.00F, 5.00F, CubeDeformation.NONE);
		wing_left_cubes.texOffs(13, 15).addBox(-1.00F, 2.00F, 3.50F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		wing_left_cubes.texOffs(24, 15).addBox(-1.00F, 3.00F, 3.50F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		wing_left_cubes.texOffs(33, 15).addBox(-1.00F, 4.00F, 0.50F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_left", wing_left_cubes, PartPose.offsetAndRotation(-3.05F, -3.00F, -0.50F, -0.2094F, 0.0F, 0.0F));
		CubeListBuilder wing_right_cubes = CubeListBuilder.create();
		wing_right_cubes.texOffs(46, 0).addBox(0.00F, 0.00F, -1.50F, 1.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		wing_right_cubes.texOffs(0, 15).addBox(0.00F, 0.00F, 3.50F, 1.00F, 2.00F, 5.00F, CubeDeformation.NONE);
		wing_right_cubes.texOffs(13, 15).addBox(0.00F, 2.00F, 3.50F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		wing_right_cubes.texOffs(24, 15).addBox(0.00F, 3.00F, 3.50F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		wing_right_cubes.texOffs(33, 15).addBox(0.00F, 4.00F, 0.50F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_right", wing_right_cubes, PartPose.offsetAndRotation(3.05F, -3.00F, -0.50F, -0.2094F, 0.0F, 0.0F));
		CubeListBuilder head_cubes = CubeListBuilder.create();
		head_cubes.texOffs(0, 23).addBox(-2.50F, -5.60F, -3.20F, 5.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		head_cubes.texOffs(23, 23).addBox(-3.05F, -4.60F, -2.40F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		head_cubes.texOffs(34, 23).addBox(2.05F, -4.60F, -2.40F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		head_cubes.texOffs(45, 23).addBox(0.00F, -6.60F, -3.20F, 0.00F, 1.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", head_cubes, PartPose.offsetAndRotation(0.00F, -3.60F, -1.50F, -0.1396F, 0.0F, 0.0F));
		CubeListBuilder beak_upper_cubes = CubeListBuilder.create();
		beak_upper_cubes.texOffs(0, 36).addBox(-1.50F, -3.25F, -10.00F, 3.00F, 5.00F, 10.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("beak_upper", beak_upper_cubes, PartPose.offset(0.00F, -2.40F, -3.25F));
		CubeListBuilder beak_lower_cubes = CubeListBuilder.create();
		beak_lower_cubes.texOffs(27, 36).addBox(-1.00F, 0.00F, -9.00F, 2.00F, 1.00F, 9.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("beak_lower", beak_lower_cubes, PartPose.offset(0.00F, -0.62F, -3.25F));
		CubeListBuilder leg_left_cubes = CubeListBuilder.create();
		leg_left_cubes.texOffs(50, 36).addBox(-1.25F, -0.02F, -2.90F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		leg_left_cubes.texOffs(0, 52).addBox(0.25F, -0.02F, -2.90F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_left", leg_left_cubes, PartPose.offset(-1.60F, -1.00F, 0.20F));
		CubeListBuilder leg_right_cubes = CubeListBuilder.create();
		leg_right_cubes.texOffs(9, 52).addBox(-1.25F, -0.02F, -2.90F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		leg_right_cubes.texOffs(18, 52).addBox(0.25F, -0.02F, -2.90F, 1.00F, 1.00F, 3.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_right", leg_right_cubes, PartPose.offset(1.60F, -1.00F, 0.20F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
