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
	private final ModelPart jaw;
	private final ModelPart tonguePivot;
	private final ModelPart tongueShaft;
	private final ModelPart tongueTip;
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
		this.jaw = this.head.getChild("jaw");
		this.tonguePivot = this.head.getChild("tongue_pivot");
		this.tongueShaft = this.tonguePivot.getChild("tongue_shaft");
		this.tongueTip = this.tonguePivot.getChild("tongue_tip");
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

		// Hinged lower jaw + frog-like extending pink tongue with thickened tip
		this.jaw.xRot = state.mouthOpen * 0.62F;
		boolean showTongue = state.mouthOpen > 0.12F || state.tongueLengthPx > 0.2F;
		this.tonguePivot.visible = showTongue;
		if (showTongue) {
			// Aim tongue vertically toward target (model -Z is forward, negative xRot pitches forward tip UP)
			this.tonguePivot.xRot = -state.tonguePitchRad;
			float lenPx = Math.max(2.5F, state.tongueLengthPx);
			// tongue_shaft cube has base depth 4.0 px along -Z, so scale Z to exact target distance
			this.tongueShaft.zScale = lenPx / 4.0F;
			// Ride thickened pink tip cleanly at the end of the extending tongue shaft
			this.tongueTip.z = -lenPx;
		}

		// Independent chameleon turret eyes: default top-left 2x2 cluster inside pure-black eye square,
		// with independent subtle saccades when idle and forward lock when hunting
		boolean hunting = state.mouthOpen > 0.1F || state.tongueLengthPx > 0.1F;
		this.applyIndependentEye(this.eyeLeft, this.eyeLeftPupil, state.ageInTicks, state.entityId * 37 + 11, 23.0F, state.yRot, state.xRot, true, hunting);
		this.applyIndependentEye(this.eyeRight, this.eyeRightPupil, state.ageInTicks, state.entityId * 53 + 29, 31.0F, state.yRot, state.xRot, false, hunting);
	}

	private void applyIndependentEye(
		final ModelPart turret,
		final ModelPart pupil,
		final float ageInTicks,
		final int seed,
		final float periodTicks,
		final float lookYawDeg,
		final float lookPitchDeg,
		final boolean isLeft,
		final boolean hunting
	) {
		if (hunting) {
			// Lock both eyes forward onto prey (top-left/front corner of the black eye square)
			turret.yRot += isLeft ? 0.12F : -0.12F;
			return;
		}

		float phase = (ageInTicks + (seed & 0xFF) * 0.7F) / periodTicks;
		int step = Mth.floor(phase);
		float frac = phase - step;
		float blend = Mth.clamp(frac / 0.18F, 0.0F, 1.0F);
		blend = blend * blend * (3.0F - 2.0F * blend);

		float prevY = eyeHash(step - 1, seed, 1);
		float nextY = eyeHash(step, seed, 1);
		float prevZ = eyeHash(step - 1, seed, 2);
		float nextZ = eyeHash(step, seed, 2);

		// Rest offset stays biased to top-left corner [0..+0.90] so the 2x2 cluster never crosses the green rim
		float offsetY = Mth.lerp(blend, prevY, nextY);
		float offsetZ = Mth.lerp(blend, prevZ, nextZ);

		boolean facingThisSide = isLeft ? (lookYawDeg < -6.0F) : (lookYawDeg > 6.0F);
		if (facingThisSide) {
			float targetY = Mth.clamp((lookPitchDeg + 20.0F) / 45.0F, 0.0F, 1.0F);
			offsetY = Mth.lerp(0.55F, offsetY, targetY);
			offsetZ = Mth.lerp(0.55F, offsetZ, 0.0F);
		}

		pupil.y += offsetY * 0.90F;
		pupil.z += offsetZ * 0.90F;

		turret.xRot += (offsetY - 0.35F) * 0.18F;
		turret.yRot += (isLeft ? -(offsetZ - 0.35F) : (offsetZ - 0.35F)) * 0.15F;
	}

	/**
	 * Deterministic saccade coordinate in [0.0, 1.0], keeping the 2x2 cluster anchored at
	 * top-left (0, 0) and moving smoothly within the 3x3 pure-black eye square.
	 */
	private static float eyeHash(final int step, final int seed, final int channel) {
		int n = step * 1103515245 + seed * 12345 + channel * 265443576;
		n ^= (n >>> 13);
		n *= 1274126177;
		n ^= (n >>> 16);
		return (n & 0xFFFF) / 65535.0F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		// Short, stocky, wide body (6x5x8) + 100% opaque angled striped spine sail (2px thick!)
		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-3.00F, -3.10F, -4.00F, 6.00F, 5.00F, 8.00F, CubeDeformation.NONE);
		bodyCubes.texOffs(29, 0).addBox(-1.00F, -5.60F, -3.40F, 2.00F, 3.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.00F, -3.15F, 1.00F));

		// Wide head cube with flat snout, 2 nostrils, and dark-green mouth line along bottom
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(0, 14).addBox(-3.00F, -2.70F, -5.90F, 6.00F, 4.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offset(0.00F, -0.35F, -4.00F));

		// Hinged lower jaw (creamy-lime chin underneath, rosy mouth interior on top)
		CubeListBuilder jawCubes = CubeListBuilder.create();
		jawCubes.texOffs(24, 52).addBox(-3.00F, 0.00F, -5.90F, 6.00F, 1.00F, 6.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("jaw", jawCubes, PartPose.offset(0.00F, 1.30F, 0.00F));

		// Separate animated frog-like pink tongue (thin shaft + thickened pink bulb tip)
		PartDefinition tonguePivot = head.addOrReplaceChild("tongue_pivot", CubeListBuilder.create(), PartPose.offset(0.00F, 1.05F, -2.50F));
		tonguePivot.addOrReplaceChild(
			"tongue_shaft",
			CubeListBuilder.create().texOffs(34, 26).addBox(-0.50F, -0.50F, -4.00F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE),
			PartPose.ZERO
		);
		tonguePivot.addOrReplaceChild(
			"tongue_tip",
			CubeListBuilder.create().texOffs(46, 26).addBox(-1.00F, -1.00F, -1.00F, 2.00F, 2.00F, 2.00F, CubeDeformation.NONE),
			PartPose.offset(0.00F, 0.00F, -4.00F)
		);

		// 100% opaque angled head crest sail (2px thick, green with yellow transverse stripes)
		CubeListBuilder crestCubes = CubeListBuilder.create();
		crestCubes.texOffs(38, 14).addBox(-1.00F, -4.40F, -0.80F, 2.00F, 5.00F, 5.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("crest", crestCubes, PartPose.offsetAndRotation(0.00F, -2.10F, -2.50F, -0.34F, 0.00F, 0.00F));

		// Left cubic eye protruding from side of head: green border + solid pure-black 3x3 square,
		// with 2x2 white/dark-teal cluster anchored at the top-left (front-top) corner!
		CubeListBuilder eyeLeftCubes = CubeListBuilder.create();
		eyeLeftCubes.texOffs(0, 26).addBox(-1.40F, -2.00F, -2.00F, 2.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition eyeLeft = head.addOrReplaceChild("eye_left", eyeLeftCubes, PartPose.offset(-3.10F, -0.75F, -2.10F));
		eyeLeft.addOrReplaceChild(
			"eye_left_pupil",
			CubeListBuilder.create().texOffs(28, 26).addBox(0.00F, 0.00F, 0.00F, 0.00F, 2.00F, 2.00F, CubeDeformation.NONE),
			PartPose.offset(-1.46F, -2.00F, -1.00F)
		);

		// Right cubic eye protruding from side of head (symmetrical top-left/front-top 2x2 cluster)
		CubeListBuilder eyeRightCubes = CubeListBuilder.create();
		eyeRightCubes.texOffs(14, 26).addBox(-0.60F, -2.00F, -2.00F, 2.00F, 4.00F, 4.00F, CubeDeformation.NONE);
		PartDefinition eyeRight = head.addOrReplaceChild("eye_right", eyeRightCubes, PartPose.offset(3.10F, -0.75F, -2.10F));
		eyeRight.addOrReplaceChild(
			"eye_right_pupil",
			CubeListBuilder.create().texOffs(28, 26).addBox(0.00F, 0.00F, 0.00F, 0.00F, 2.00F, 2.00F, CubeDeformation.NONE),
			PartPose.offset(1.46F, -2.00F, -1.00F)
		);

		// Large thick upright curled spiral tail (never wraps around branches)
		CubeListBuilder tailCubes = CubeListBuilder.create();
		tailCubes.texOffs(0, 36).addBox(-1.50F, -5.40F, -0.30F, 3.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("tail", tailCubes, PartPose.offsetAndRotation(0.00F, 0.45F, 3.85F, -0.08F, 0.00F, 0.00F));

		// Small thin flat cross-shaped (+) green legs protruding beneath the body
		CubeListBuilder legFlCubes = CubeListBuilder.create();
		legFlCubes.texOffs(20, 42).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontLeft = body.addOrReplaceChild("leg_front_left", legFlCubes, PartPose.offset(-2.80F, 1.75F, -2.60F));
		legFrontLeft.addOrReplaceChild(
			"leg_fl_upper",
			CubeListBuilder.create().texOffs(20, 36).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.3142F)
		);

		CubeListBuilder legFrCubes = CubeListBuilder.create();
		legFrCubes.texOffs(20, 42).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legFrontRight = body.addOrReplaceChild("leg_front_right", legFrCubes, PartPose.offset(2.80F, 1.75F, -2.60F));
		legFrontRight.addOrReplaceChild(
			"leg_fr_upper",
			CubeListBuilder.create().texOffs(30, 36).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.3142F)
		);

		CubeListBuilder legBlCubes = CubeListBuilder.create();
		legBlCubes.texOffs(20, 42).addBox(-3.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left", legBlCubes, PartPose.offset(-2.80F, 1.75F, 2.50F));
		legBackLeft.addOrReplaceChild(
			"leg_bl_upper",
			CubeListBuilder.create().texOffs(40, 36).addBox(-2.30F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, -0.3142F)
		);

		CubeListBuilder legBrCubes = CubeListBuilder.create();
		legBrCubes.texOffs(20, 42).addBox(0.70F, 1.25F, -1.50F, 3.00F, 0.00F, 3.00F, CubeDeformation.NONE);
		PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right", legBrCubes, PartPose.offset(2.80F, 1.75F, 2.50F));
		legBackRight.addOrReplaceChild(
			"leg_br_upper",
			CubeListBuilder.create().texOffs(50, 36).addBox(-0.70F, -0.45F, -0.50F, 3.00F, 1.00F, 1.00F, CubeDeformation.NONE),
			PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.00F, 0.00F, 0.3142F)
		);

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
