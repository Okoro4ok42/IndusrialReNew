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

	public GeckoModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.idleAnimation = GeckoAnimations.IDLE.bake(root);
		this.walkAnimation = GeckoAnimations.WALK.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 2.5F);
		this.head.yRot += Mth.clamp(state.yRot, -28.0F, 28.0F) * Mth.DEG_TO_RAD * 0.45F;
		this.head.xRot += Mth.clamp(state.xRot, -18.0F, 18.0F) * Mth.DEG_TO_RAD * 0.45F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		CubeListBuilder root_cubes = CubeListBuilder.create();
		PartDefinition root = partdefinition.addOrReplaceChild("root", root_cubes, PartPose.offset(0.00F, 24.00F, 0.00F));
		CubeListBuilder body_cubes = CubeListBuilder.create();
		body_cubes.texOffs(0, 0).addBox(-3.00F, -2.35F, -4.00F, 6.00F, 4.00F, 8.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", body_cubes, PartPose.offset(0.00F, -2.70F, 0.70F));
		CubeListBuilder head_cubes = CubeListBuilder.create();
		head_cubes.texOffs(29, 0).addBox(-4.00F, -1.45F, -7.00F, 8.00F, 3.00F, 7.00F, CubeDeformation.NONE);
		head_cubes.texOffs(0, 13).addBox(-4.60F, -3.48F, -5.05F, 3.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		head_cubes.texOffs(17, 13).addBox(1.60F, -3.48F, -5.05F, 3.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("head", head_cubes, PartPose.offset(0.00F, 0.20F, -4.25F));
		CubeListBuilder tail_base_cubes = CubeListBuilder.create();
		tail_base_cubes.texOffs(34, 13).addBox(-2.00F, -2.10F, 0.00F, 4.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition tail_base = body.addOrReplaceChild("tail_base", tail_base_cubes, PartPose.offsetAndRotation(0.00F, -0.20F, 3.85F, 0.1047F, 0.0F, 0.0F));
		CubeListBuilder tail_tip_cubes = CubeListBuilder.create();
		tail_tip_cubes.texOffs(0, 23).addBox(-2.50F, -2.05F, 0.00F, 5.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		tail_tip_cubes.texOffs(21, 23).addBox(-1.50F, -1.55F, 4.90F, 3.00F, 3.00F, 2.00F, CubeDeformation.NONE);
		tail_base.addOrReplaceChild("tail_tip", tail_tip_cubes, PartPose.offsetAndRotation(0.00F, -0.20F, 3.80F, 0.2443F, 0.0F, 0.0F));
		CubeListBuilder leg_front_left_cubes = CubeListBuilder.create();
		leg_front_left_cubes.texOffs(9, 33).addBox(-3.70F, 1.22F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_front_left = body.addOrReplaceChild("leg_front_left", leg_front_left_cubes, PartPose.offset(-2.80F, 1.30F, -2.50F));
		CubeListBuilder arm_fl_upper_cubes = CubeListBuilder.create();
		arm_fl_upper_cubes.texOffs(32, 23).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		leg_front_left.addOrReplaceChild("arm_fl_upper", arm_fl_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0F, 0.0F, -0.3142F));
		CubeListBuilder leg_front_right_cubes = CubeListBuilder.create();
		leg_front_right_cubes.texOffs(9, 33).addBox(0.70F, 1.22F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_front_right = body.addOrReplaceChild("leg_front_right", leg_front_right_cubes, PartPose.offset(2.80F, 1.30F, -2.50F));
		CubeListBuilder arm_fr_upper_cubes = CubeListBuilder.create();
		arm_fr_upper_cubes.texOffs(41, 23).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		leg_front_right.addOrReplaceChild("arm_fr_upper", arm_fr_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0F, 0.0F, 0.3142F));
		CubeListBuilder leg_back_left_cubes = CubeListBuilder.create();
		leg_back_left_cubes.texOffs(9, 33).addBox(-3.70F, 1.22F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_back_left = body.addOrReplaceChild("leg_back_left", leg_back_left_cubes, PartPose.offset(-2.80F, 1.30F, 2.50F));
		CubeListBuilder arm_bl_upper_cubes = CubeListBuilder.create();
		arm_bl_upper_cubes.texOffs(50, 23).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		leg_back_left.addOrReplaceChild("arm_bl_upper", arm_bl_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0F, 0.0F, -0.3142F));
		CubeListBuilder leg_back_right_cubes = CubeListBuilder.create();
		leg_back_right_cubes.texOffs(9, 33).addBox(0.70F, 1.22F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_back_right = body.addOrReplaceChild("leg_back_right", leg_back_right_cubes, PartPose.offset(2.80F, 1.30F, 2.50F));
		CubeListBuilder arm_br_upper_cubes = CubeListBuilder.create();
		arm_br_upper_cubes.texOffs(0, 33).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		leg_back_right.addOrReplaceChild("arm_br_upper", arm_br_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0F, 0.0F, 0.3142F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
