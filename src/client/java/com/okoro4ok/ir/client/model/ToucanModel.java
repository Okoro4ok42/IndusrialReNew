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
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 8.5F, 5.5F);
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
		body_cubes.texOffs(0, 0).addBox(-2.50F, -3.25F, -2.90F, 5.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", body_cubes, PartPose.offsetAndRotation(0.00F, -4.30F, 0.40F, 0.1745F, -0.0000F, -0.0000F));
		CubeListBuilder tail_cubes = CubeListBuilder.create();
		tail_cubes.texOffs(23, 0).addBox(-1.50F, -0.50F, 0.00F, 3.00F, 1.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition tail = body.addOrReplaceChild("tail", tail_cubes, PartPose.offsetAndRotation(0.00F, 1.95F, 3.15F, -0.2094F, -0.0000F, -0.0000F));
		CubeListBuilder wing_left_cubes = CubeListBuilder.create();
		wing_left_cubes.texOffs(40, 0).addBox(0.00F, -0.70F, -1.10F, 0.00F, 7.00F, 9.00F, CubeDeformation.NONE);
		PartDefinition wing_left = body.addOrReplaceChild("wing_left", wing_left_cubes, PartPose.offsetAndRotation(-2.58F, -2.75F, -0.90F, -0.2094F, -0.0000F, -0.0000F));
		CubeListBuilder wing_right_cubes = CubeListBuilder.create();
		wing_right_cubes.texOffs(0, 17).addBox(0.00F, -0.70F, -1.10F, 0.00F, 7.00F, 9.00F, CubeDeformation.NONE);
		PartDefinition wing_right = body.addOrReplaceChild("wing_right", wing_right_cubes, PartPose.offsetAndRotation(2.58F, -2.75F, -0.90F, -0.2094F, -0.0000F, -0.0000F));
		CubeListBuilder head_cubes = CubeListBuilder.create();
		head_cubes.texOffs(19, 17).addBox(-2.50F, -5.65F, -2.80F, 5.00F, 6.00F, 5.00F, CubeDeformation.NONE);
		head_cubes.texOffs(40, 17).addBox(0.00F, -6.65F, -2.80F, 0.00F, 1.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", head_cubes, PartPose.offsetAndRotation(0.00F, -3.25F, -1.00F, -0.1745F, -0.0000F, -0.0000F));
		CubeListBuilder beak_upper_cubes = CubeListBuilder.create();
		beak_upper_cubes.texOffs(0, 34).addBox(-2.00F, -3.15F, -9.00F, 4.00F, 5.00F, 9.00F, CubeDeformation.NONE);
		PartDefinition beak_upper = head.addOrReplaceChild("beak_upper", beak_upper_cubes, PartPose.offset(0.00F, -2.50F, -2.85F));
		CubeListBuilder beak_lower_cubes = CubeListBuilder.create();
		beak_lower_cubes.texOffs(27, 34).addBox(-2.00F, 0.00F, -8.00F, 4.00F, 1.00F, 8.00F, CubeDeformation.NONE);
		PartDefinition beak_lower = head.addOrReplaceChild("beak_lower", beak_lower_cubes, PartPose.offset(0.00F, -0.62F, -2.85F));
		CubeListBuilder leg_left_cubes = CubeListBuilder.create();
		leg_left_cubes.texOffs(52, 34).addBox(-1.00F, -0.22F, -1.85F, 1.00F, 2.00F, 2.00F, CubeDeformation.NONE);
		leg_left_cubes.texOffs(0, 49).addBox(0.20F, -0.22F, -1.85F, 1.00F, 2.00F, 2.00F, CubeDeformation.NONE);
		PartDefinition leg_left = root.addOrReplaceChild("leg_left", leg_left_cubes, PartPose.offset(-1.40F, -1.80F, 0.20F));
		CubeListBuilder leg_right_cubes = CubeListBuilder.create();
		leg_right_cubes.texOffs(7, 49).addBox(-1.20F, -0.22F, -1.85F, 1.00F, 2.00F, 2.00F, CubeDeformation.NONE);
		leg_right_cubes.texOffs(14, 49).addBox(0.00F, -0.22F, -1.85F, 1.00F, 2.00F, 2.00F, CubeDeformation.NONE);
		PartDefinition leg_right = root.addOrReplaceChild("leg_right", leg_right_cubes, PartPose.offset(1.40F, -1.80F, 0.20F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
