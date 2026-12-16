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
	private final ModelPart eyeLeft;
	private final ModelPart eyeLeftPupil;
	private final ModelPart eyeRight;
	private final ModelPart eyeRightPupil;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation climbAnimation;

	public ChameleonModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.eyeLeft = this.head.getChild("eye_left");
		this.eyeLeftPupil = this.eyeLeft.getChild("eye_left_pupil");
		this.eyeRight = this.head.getChild("eye_right");
		this.eyeRightPupil = this.eyeRight.getChild("eye_right_pupil");
		this.idleAnimation = ChameleonAnimations.IDLE.bake(root);
		this.walkAnimation = ChameleonAnimations.WALK.bake(root);
		this.climbAnimation = ChameleonAnimations.CLIMB.bake(root);
	}

	@Override
	public void setupAnim(final CritterRenderState state) {
		super.setupAnim(state);
		if (state.climbAmount > 0.25F) {
			this.climbAnimation.applyWalk(state.climbAnimPos, state.climbAnimSpeed, 4.8F, 3.8F);
			this.head.xRot -= 0.22F * state.climbAmount;
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
			this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 6.0F, 4.5F);
			this.head.yRot += Mth.clamp(state.yRot, -32.0F, 32.0F) * Mth.DEG_TO_RAD * 0.45F;
			this.head.xRot += Mth.clamp(state.xRot, -20.0F, 20.0F) * Mth.DEG_TO_RAD * 0.45F;
		}

		// Independent realistic chameleon turret eye saccades (quick dart + focus hold)
		this.applyIndependentEye(this.eyeLeft, this.eyeLeftPupil, state.ageInTicks, state.entityId * 37 + 11, 23.0F, state.yRot, state.xRot, true);
		this.applyIndependentEye(this.eyeRight, this.eyeRightPupil, state.ageInTicks, state.entityId * 53 + 29, 31.0F, state.yRot, state.xRot, false);
	}

	private void applyIndependentEye(
		final ModelPart turret,
		final ModelPart pupil,
		final float ageInTicks,
		final int seed,
		final float periodTicks,
		final float lookYawDeg,
		final float lookPitchDeg,
		final boolean isLeft
	) {
		float phase = (ageInTicks + (seed & 0xFF) * 0.7F) / periodTicks;
		int step = Mth.floor(phase);
		float frac = phase - step;
		// Fast snappy saccade over the first 18% of each cycle, then hold still like a real chameleon
		float blend = Mth.clamp(frac / 0.18F, 0.0F, 1.0F);
		blend = blend * blend * (3.0F - 2.0F * blend);

		float prevY = eyeHash(step - 1, seed, 1);
		float nextY = eyeHash(step, seed, 1);
		float prevZ = eyeHash(step - 1, seed, 2);
		float nextZ = eyeHash(step, seed, 2);

		float offsetY = Mth.lerp(blend, prevY, nextY);
		float offsetZ = Mth.lerp(blend, prevZ, nextZ);

		// Subtle bias toward the entity's look target on the side facing the target
		boolean facingThisSide = isLeft ? (lookYawDeg < -6.0F) : (lookYawDeg > 6.0F);
		if (facingThisSide) {
			float targetY = Mth.clamp(lookPitchDeg / 45.0F, -1.0F, 1.0F);
			float targetZ = Mth.clamp(-Math.abs(lookYawDeg) / 60.0F, -1.0F, 0.4F);
			offsetY = Mth.lerp(0.55F, offsetY, targetY);
			offsetZ = Mth.lerp(0.55F, offsetZ, targetZ);
		}

		// Shift the 2x2 teal-and-cream eyeball cleanly inside the 3x3 dark eye socket
		pupil.y += offsetY * 0.46F;
		pupil.z += offsetZ * 0.46F;

		// Subtly swivel the outer green turret housing in sync with the eyeball
		turret.xRot += offsetY * 0.20F;
		turret.yRot += (isLeft ? -offsetZ : offsetZ) * 0.16F;
	}

	private static float eyeHash(final int step, final int seed, final int channel) {
		int n = step * 1103515245 + seed * 12345 + channel * 265443576;
		n ^= (n >>> 13);
		n *= 1274126177;
		n ^= (n >>> 16);
		// Quantize nicely to [-1, +1] so saccades produce distinct up/down/forward/back glances
		return ((n & 0xFFFF) / 32767.5F) - 1.0F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		// Compact striped chameleon torso + serrated yellow-green dorsal fin ridge
		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-2.50F, -3.10F, -4.00F, 5.00F, 5.00F, 8.00F, CubeDeformation.NONE);
		bodyCubes.texOffs(28, 0).addBox(-0.50F, -4.90F, -3.20F, 1.00F, 2.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.00F, -3.15F, 1.00F));

		// Head: rear skull + narrower stepped snout with nostrils & pale chin
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(0, 14).addBox(-2.50F, -2.70F, -3.80F, 5.00F, 5.00F, 4.00F, CubeDeformation.NONE);
		headCubes.texOffs(20, 14).addBox(-2.50F, -1.70F, -6.70F, 5.00F, 4.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offset(0.00F, -0.35F, -4.00F));

		// Tall backward-slanted striped casque/crest rising behind the brow (matching vote.mp4)
		CubeListBuilder crestCubes = CubeListBuilder.create();
		crestCubes.texOffs(40, 14).addBox(-1.00F, -4.20F, -1.10F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("crest", crestCubes, PartPose.offsetAndRotation(0.00F, -2.10F, -2.40F, -0.36F, 0.00F, 0.00F));

		// Prominent left turret eye housing + independently movable 2x2 teal-and-cream eyeball
		CubeListBuilder eyeLeftCubes = CubeListBuilder.create();
		eyeLeftCubes.texOffs(0, 26).addBox(-1.40F, -2.00F, -2.00F, 2.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition eyeLeft = head.addOrReplaceChild("eye_left", eyeLeftCubes, PartPose.offset(-2.70F, -0.80F, -1.90F));
		eyeLeft.addOrReplaceChild(
			"eye_left_pupil",
			CubeListBuilder.create().texOffs(28, 26).addBox(0.00F, -1.00F, -1.00F, 0.00F, 2.00F, 2.00F, CubeDeformation.NONE),
			PartPose.offset(-1.46F, -0.50F, 0.50F)
		);

		// Prominent right turret eye housing + independently movable 2x2 teal-and-cream eyeball
		CubeListBuilder eyeRightCubes = CubeListBuilder.create();
		eyeRightCubes.texOffs(14, 26).addBox(-0.60F, -2.00F, -2.00F, 2.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition eyeRight = head.addOrReplaceChild("eye_right", eyeRightCubes, PartPose.offset(2.70F, -0.80F, -1.90F));
		eyeRight.addOrReplaceChild(
			"eye_right_pupil",
			CubeListBuilder.create().texOffs(28, 26).addBox(0.00F, -1.00F, -1.00F, 0.00F, 2.00F, 2.00F, CubeDeformation.NONE),
			PartPose.offset(1.46F, -0.50F, 0.50F)
		);

		// Tall upright curled spiral tail rising proudly behind the back (matching vote.mp4)
		CubeListBuilder tailCubes = CubeListBuilder.create();
		tailCubes.texOffs(0, 36).addBox(-1.50F, -5.40F, -0.30F, 3.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("tail", tailCubes, PartPose.offsetAndRotation(0.00F, 0.45F, 3.85F, -0.08F, 0.00F, 0.00F));

		// Splayed legs with flat star-shaped green toes
		CubeListBuilder legFlCubes = CubeListBuilder.create();
		legFlCubes.texOffs(20, 42).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontLeft = body.addOrReplaceChild("leg_front_left", legFlCubes, PartPose.offset(-2.40F, 1.75F, -2.60F));
		legFrontLeft.addOrReplaceChild(
			"leg_fl_upper",
			CubeListBuilder.create().texOffs(20, 36).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.3142F)
		);

		CubeListBuilder legFrCubes = CubeListBuilder.create();
		legFrCubes.texOffs(20, 42).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontRight = body.addOrReplaceChild("leg_front_right", legFrCubes, PartPose.offset(2.40F, 1.75F, -2.60F));
		legFrontRight.addOrReplaceChild(
			"leg_fr_upper",
			CubeListBuilder.create().texOffs(30, 36).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.3142F)
		);

		CubeListBuilder legBlCubes = CubeListBuilder.create();
		legBlCubes.texOffs(20, 42).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left", legBlCubes, PartPose.offset(-2.40F, 1.75F, 2.50F));
		legBackLeft.addOrReplaceChild(
			"leg_bl_upper",
			CubeListBuilder.create().texOffs(40, 36).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.3142F)
		);

		CubeListBuilder legBrCubes = CubeListBuilder.create();
		legBrCubes.texOffs(20, 42).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right", legBrCubes, PartPose.offset(2.40F, 1.75F, 2.50F));
		legBackRight.addOrReplaceChild(
			"leg_br_upper",
			CubeListBuilder.create().texOffs(50, 36).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.3142F)
		);

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
