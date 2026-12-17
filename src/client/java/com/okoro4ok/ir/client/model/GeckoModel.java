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
		if (state.climbAmount > 0.25F || state.ceilingAmount > 0.25F) {
			this.climbAnimation.applyWalk(state.climbAnimPos, state.climbAnimSpeed, 5.8F, 4.5F);
			this.head.xRot -= 0.20F * Math.max(state.climbAmount, state.ceilingAmount);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 8.0F, 5.5F);
			this.head.yRot += Mth.clamp(state.yRot, -28.0F, 28.0F) * Mth.DEG_TO_RAD * 0.45F;
			this.head.xRot += Mth.clamp(state.xRot, -18.0F, 18.0F) * Mth.DEG_TO_RAD * 0.45F;
		}

		// Fox-like pounce sneak/crouch + expressive S-wave tail wiggle before lunging at slimes
		if (state.pounceCrouch > 0.01F) {
			this.body.y += state.pounceCrouch * 0.60F;
			this.body.xRot += state.pounceCrouch * 0.10F;
			this.head.xRot -= state.pounceCrouch * 0.14F;
			if (state.pounceWiggle > 0.01F) {
				float wiggle = Mth.sin(state.pounceWiggle);
				float tipWiggle = Mth.sin(state.pounceWiggle - 0.85F);
				this.body.zRot += wiggle * 0.12F * state.pounceCrouch;
				this.tailBase.yRot += wiggle * 0.55F * state.pounceCrouch;
				this.tailTip.yRot += tipWiggle * 0.72F * state.pounceCrouch;
				this.tailBase.xRot += 0.12F * state.pounceCrouch;
			}
		}

		// Mid-air pounce arc stretch
		if (state.pouncing) {
			this.body.xRot -= 0.22F;
			this.tailBase.xRot -= 0.15F;
		}

		// Lift head slightly while opening jaw moderately so the chin NEVER clips into or eats the ground!
		if (state.mouthOpen > 0.01F) {
			this.head.xRot -= state.mouthOpen * 0.24F;
			this.head.y -= state.mouthOpen * 0.45F;
		}
		this.jaw.xRot = state.mouthOpen * 0.26F;
		boolean showTongue = state.mouthOpen > 0.08F;
		this.tongue.visible = showTongue;
		if (showTongue) {
			this.tongue.xRot = -state.mouthOpen * 0.10F;
			this.tongue.z = -1.60F - state.mouthOpen * 0.40F;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		// Compact 5x4x5 torso matching video proportions (slightly narrower than head and plump fat tail)
		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-2.50F, -2.20F, -2.50F, 5.00F, 4.00F, 5.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.00F, -2.65F, 0.00F));

		// Plump butter-gold snout + clean golden eye ridges + separate convex 0.40px eye lenses (ZERO Z-fighting!)
		CubeDeformation snoutDeform = new CubeDeformation(0.00F, -0.20F, 0.00F);
		CubeDeformation eyeLensDeform = new CubeDeformation(-0.30F, -0.18F, -0.15F);
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(22, 0).addBox(-3.00F, -2.25F, -7.00F, 6.00F, 3.00F, 7.00F, snoutDeform);
		headCubes.texOffs(0, 11).addBox(-3.00F, -4.15F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(16, 11).addBox(1.00F, -4.15F, -5.00F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(0, 43).addBox(-3.72F, -4.05F, -4.95F, 1.00F, 5.00F, 5.00F, eyeLensDeform);
		headCubes.texOffs(14, 43).addBox(2.72F, -4.05F, -4.95F, 1.00F, 5.00F, 5.00F, eyeLensDeform);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offset(0.00F, 0.25F, -2.55F));

		// Hinged ivory-cream lower jaw + compact pink inner tongue (lifts cleanly above ground when eating!)
		CubeListBuilder jawCubes = CubeListBuilder.create();
		jawCubes.texOffs(12, 34).addBox(-3.00F, 0.00F, -6.05F, 6.00F, 1.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition jaw = head.addOrReplaceChild("jaw", jawCubes, PartPose.offset(0.00F, 0.55F, -0.95F));
		jaw.addOrReplaceChild(
			"tongue",
			CubeListBuilder.create().texOffs(0, 34).addBox(-1.00F, -0.45F, -3.00F, 2.00F, 1.00F, 3.00F, new CubeDeformation(-0.15F, -0.15F, 0.00F)),
			PartPose.offset(0.00F, 0.05F, -1.60F)
		);

		// Plump 6-wide leopard gecko fat tail (bold side saddles at base -> creamy spotted bulb)
		CubeListBuilder tailBaseCubes = CubeListBuilder.create();
		tailBaseCubes.texOffs(32, 11).addBox(-3.00F, -2.10F, 0.00F, 6.00F, 4.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition tailBase = body.addOrReplaceChild("tail_base", tailBaseCubes, PartPose.offsetAndRotation(0.00F, -0.25F, 2.45F, 0.0873F, 0.00F, 0.00F));

		CubeListBuilder tailTipCubes = CubeListBuilder.create();
		tailTipCubes.texOffs(0, 23).addBox(-3.00F, -2.05F, 0.00F, 6.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		tailTipCubes.texOffs(22, 23).addBox(-2.00F, -1.55F, 3.95F, 4.00F, 3.00F, 1.00F, CubeDeformation.NONE);
		tailBase.addOrReplaceChild("tail_tip", tailTipCubes, PartPose.offsetAndRotation(0.00F, -0.05F, 2.95F, 0.1222F, 0.00F, 0.00F));

		CubeDeformation slimLegDeform = new CubeDeformation(0.00F, -0.12F, -0.12F);

		CubeListBuilder legFlCubes = CubeListBuilder.create();
		legFlCubes.texOffs(44, 28).addBox(-3.60F, 1.04F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontLeft = body.addOrReplaceChild("leg_front_left", legFlCubes, PartPose.offset(-2.40F, 1.45F, -1.50F));
		legFrontLeft.addOrReplaceChild(
			"arm_fl_upper",
			CubeListBuilder.create().texOffs(34, 23).addBox(-2.40F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, slimLegDeform),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.1920F)
		);

		CubeListBuilder legFrCubes = CubeListBuilder.create();
		legFrCubes.texOffs(44, 28).addBox(0.60F, 1.04F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontRight = body.addOrReplaceChild("leg_front_right", legFrCubes, PartPose.offset(2.40F, 1.45F, -1.50F));
		legFrontRight.addOrReplaceChild(
			"arm_fr_upper",
			CubeListBuilder.create().texOffs(44, 23).addBox(-0.60F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, slimLegDeform),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.1920F)
		);

		CubeListBuilder legBlCubes = CubeListBuilder.create();
		legBlCubes.texOffs(44, 28).addBox(-3.60F, 1.04F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left", legBlCubes, PartPose.offset(-2.40F, 1.45F, 1.55F));
		legBackLeft.addOrReplaceChild(
			"arm_bl_upper",
			CubeListBuilder.create().texOffs(54, 23).addBox(-2.40F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, slimLegDeform),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.1920F)
		);

		CubeListBuilder legBrCubes = CubeListBuilder.create();
		legBrCubes.texOffs(44, 28).addBox(0.60F, 1.04F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right", legBrCubes, PartPose.offset(2.40F, 1.45F, 1.55F));
		legBackRight.addOrReplaceChild(
			"arm_br_upper",
			CubeListBuilder.create().texOffs(34, 28).addBox(-0.60F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, slimLegDeform),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.1920F)
		);

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
