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

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart tongue;
	private final ModelPart tailBase;
	private final ModelPart tailTip;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation climbAnimation;

	public GeckoModel(final ModelPart root) {
		super(root);
		this.body = root.getChild("root").getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.tongue = this.jaw.getChild("tongue");
		this.tailBase = this.body.getChild("tail_base");
		this.tailTip = this.tailBase.getChild("tail_tip");
		this.idleAnimation = GeckoAnimations.IDLE.bake(root);
		this.walkAnimation = GeckoAnimations.WALK.bake(root);
		this.climbAnimation = GeckoAnimations.CLIMB.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		if (state.climbAmount > 0.25F) {
			this.climbAnimation.applyWalk(state.climbAnimPos, state.climbAnimSpeed, 5.8F, 4.5F);
			this.head.xRot -= 0.24F * state.climbAmount;
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 8.0F, 5.5F);
			this.head.yRot += Mth.clamp(state.yRot, -28.0F, 28.0F) * Mth.DEG_TO_RAD * 0.45F;
			this.head.xRot += Mth.clamp(state.xRot, -18.0F, 18.0F) * Mth.DEG_TO_RAD * 0.45F;
		}

		// Fox-like pounce sneak/crouch + rear wiggle before lunging
		if (state.pounceCrouch > 0.01F) {
			this.body.y += state.pounceCrouch * 0.85F;
			this.body.xRot += state.pounceCrouch * 0.14F;
			this.head.xRot -= state.pounceCrouch * 0.14F;
			if (state.pounceWiggle > 0.01F) {
				float wiggle = Mth.sin(state.pounceWiggle);
				this.body.zRot += wiggle * 0.12F * state.pounceCrouch;
				this.tailBase.yRot += wiggle * 0.42F * state.pounceCrouch;
				this.tailTip.yRot += wiggle * 0.55F * state.pounceCrouch;
			}
		}

		// Mid-air pounce arc stretch
		if (state.pouncing) {
			this.body.xRot -= 0.22F;
			this.tailBase.xRot -= 0.15F;
		}

		// Hinged lower jaw + visible pink tongue inside mouth during hunting/lunging/chewing
		this.jaw.xRot = state.mouthOpen * 0.58F;
		boolean showTongue = state.mouthOpen > 0.08F;
		this.tongue.visible = showTongue;
		if (showTongue) {
			// Tongue sits cleanly inside the open mouth and subtly wiggles while lunging/chewing
			this.tongue.xRot = -state.mouthOpen * 0.12F;
			this.tongue.z = -1.20F - state.mouthOpen * 0.65F;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-3.00F, -2.35F, -3.50F, 6.00F, 4.00F, 8.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.00F, -2.70F, 0.70F));

		// Upper snout + eye ridges + protruding convex eye cubes
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(29, 0).addBox(-3.00F, -1.50F, -7.00F, 6.00F, 2.00F, 7.00F, CubeDeformation.NONE);
		headCubes.texOffs(0, 13).addBox(-3.20F, -4.35F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(15, 13).addBox(1.20F, -4.35F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(0, 42).addBox(-3.95F, -3.90F, -4.55F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		headCubes.texOffs(12, 42).addBox(2.95F, -3.90F, -4.55F, 1.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offset(0.00F, 0.20F, -3.55F));

		// Hinged creamy-white lower jaw + visible pink inner tongue (shown when mouth opens!)
		CubeListBuilder jawCubes = CubeListBuilder.create();
		jawCubes.texOffs(29, 52).addBox(-3.00F, 0.00F, -7.00F, 6.00F, 1.00F, 7.00F, CubeDeformation.NONE);
		PartDefinition jaw = head.addOrReplaceChild("jaw", jawCubes, PartPose.offset(0.00F, 0.50F, 0.00F));
		jaw.addOrReplaceChild(
			"tongue",
			CubeListBuilder.create().texOffs(0, 52).addBox(-1.00F, -0.55F, -4.00F, 2.00F, 1.00F, 4.00F, CubeDeformation.NONE),
			PartPose.offset(0.00F, 0.05F, -1.20F)
		);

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
