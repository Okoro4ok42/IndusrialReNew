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

public class ChameleonModel extends EntityModel<CritterRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(IndustrialReNew.id("chameleon"), "main");

	private final ModelPart head;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;

	public ChameleonModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.idleAnimation = ChameleonAnimations.IDLE.bake(root);
		this.walkAnimation = ChameleonAnimations.WALK.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 6.0F, 4.5F);
		this.head.yRot += Mth.clamp(state.yRot, -32.0F, 32.0F) * Mth.DEG_TO_RAD * 0.45F;
		this.head.xRot += Mth.clamp(state.xRot, -20.0F, 20.0F) * Mth.DEG_TO_RAD * 0.45F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		CubeListBuilder root_cubes = CubeListBuilder.create();
		PartDefinition root = partdefinition.addOrReplaceChild("root", root_cubes, PartPose.offset(0.00F, 24.00F, 0.00F));
		CubeListBuilder body_cubes = CubeListBuilder.create();
		body_cubes.texOffs(0, 0).addBox(-3.00F, -3.15F, -4.50F, 6.00F, 5.00F, 9.00F, CubeDeformation.NONE);
		body_cubes.texOffs(31, 0).addBox(-0.50F, -4.10F, -3.70F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		body_cubes.texOffs(36, 0).addBox(-0.50F, -4.10F, -1.70F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		body_cubes.texOffs(31, 0).addBox(-0.50F, -4.10F, 0.30F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		body_cubes.texOffs(36, 0).addBox(-0.50F, -4.10F, 2.30F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", body_cubes, PartPose.offset(0.00F, -3.00F, 1.70F));
		CubeListBuilder head_cubes = CubeListBuilder.create();
		head_cubes.texOffs(0, 15).addBox(-3.00F, -2.70F, -5.90F, 6.00F, 5.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", head_cubes, PartPose.offset(0.00F, -0.20F, -4.70F));
		CubeListBuilder crest_cubes = CubeListBuilder.create();
		crest_cubes.texOffs(25, 15).addBox(-1.00F, -2.60F, 0.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition crest = head.addOrReplaceChild("crest", crest_cubes, PartPose.offsetAndRotation(0.00F, -2.50F, -3.40F, 0.4538F, -0.0000F, -0.0000F));
		CubeListBuilder eye_left_cubes = CubeListBuilder.create();
		eye_left_cubes.texOffs(40, 15).addBox(-1.00F, -2.00F, -2.50F, 2.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition eye_left = head.addOrReplaceChild("eye_left", eye_left_cubes, PartPose.offset(-3.10F, -0.65F, -2.35F));
		CubeListBuilder eye_right_cubes = CubeListBuilder.create();
		eye_right_cubes.texOffs(0, 27).addBox(-1.00F, -2.00F, -2.50F, 2.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition eye_right = head.addOrReplaceChild("eye_right", eye_right_cubes, PartPose.offset(3.10F, -0.65F, -2.35F));
		CubeListBuilder tail_cubes = CubeListBuilder.create();
		tail_cubes.texOffs(15, 27).addBox(-1.50F, -3.50F, 0.00F, 3.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition tail = body.addOrReplaceChild("tail", tail_cubes, PartPose.offsetAndRotation(0.00F, -0.50F, 4.15F, 0.1047F, -0.0000F, -0.0000F));
		CubeListBuilder leg_front_left_cubes = CubeListBuilder.create();
		leg_front_left_cubes.texOffs(9, 40).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_front_left = body.addOrReplaceChild("leg_front_left", leg_front_left_cubes, PartPose.offset(-2.80F, 1.60F, -3.10F));
		CubeListBuilder leg_fl_upper_cubes = CubeListBuilder.create();
		leg_fl_upper_cubes.texOffs(34, 27).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition leg_fl_upper = leg_front_left.addOrReplaceChild("leg_fl_upper", leg_fl_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, -0.0000F, -0.0000F, -0.3142F));
		CubeListBuilder leg_front_right_cubes = CubeListBuilder.create();
		leg_front_right_cubes.texOffs(9, 40).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_front_right = body.addOrReplaceChild("leg_front_right", leg_front_right_cubes, PartPose.offset(2.80F, 1.60F, -3.10F));
		CubeListBuilder leg_fr_upper_cubes = CubeListBuilder.create();
		leg_fr_upper_cubes.texOffs(43, 27).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition leg_fr_upper = leg_front_right.addOrReplaceChild("leg_fr_upper", leg_fr_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, -0.0000F, -0.0000F, 0.3142F));
		CubeListBuilder leg_back_left_cubes = CubeListBuilder.create();
		leg_back_left_cubes.texOffs(9, 40).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_back_left = body.addOrReplaceChild("leg_back_left", leg_back_left_cubes, PartPose.offset(-2.80F, 1.60F, 2.90F));
		CubeListBuilder leg_bl_upper_cubes = CubeListBuilder.create();
		leg_bl_upper_cubes.texOffs(52, 27).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition leg_bl_upper = leg_back_left.addOrReplaceChild("leg_bl_upper", leg_bl_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, -0.0000F, -0.0000F, -0.3142F));
		CubeListBuilder leg_back_right_cubes = CubeListBuilder.create();
		leg_back_right_cubes.texOffs(9, 40).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition leg_back_right = body.addOrReplaceChild("leg_back_right", leg_back_right_cubes, PartPose.offset(2.80F, 1.60F, 2.90F));
		CubeListBuilder leg_br_upper_cubes = CubeListBuilder.create();
		leg_br_upper_cubes.texOffs(0, 40).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition leg_br_upper = leg_back_right.addOrReplaceChild("leg_br_upper", leg_br_upper_cubes, PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, -0.0000F, -0.0000F, 0.3142F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
