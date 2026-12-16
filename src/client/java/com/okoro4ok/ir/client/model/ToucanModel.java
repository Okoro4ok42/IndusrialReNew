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

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		// Feathered black body with crisp white chest/throat "bib"
		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-2.50F, -3.25F, -2.90F, 5.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offsetAndRotation(0.00F, -4.35F, 0.40F, 0.1745F, 0.00F, 0.00F));

		// Feathered tail
		CubeListBuilder tailCubes = CubeListBuilder.create();
		tailCubes.texOffs(23, 0).addBox(-1.50F, -0.50F, 0.00F, 3.00F, 1.00F, 6.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("tail", tailCubes, PartPose.offsetAndRotation(0.00F, 1.95F, 3.10F, -0.2094F, 0.00F, 0.00F));

		// Left wing: solid dark shoulder + 5 separate feathered primary "fingers"
		CubeListBuilder wingLeftCubes = CubeListBuilder.create();
		wingLeftCubes.texOffs(42, 0).addBox(-1.00F, -0.50F, -0.90F, 1.00F, 4.00F, 6.00F, CubeDeformation.NONE);
		wingLeftCubes.texOffs(0, 13).addBox(-0.55F, -0.60F, -0.90F, 0.00F, 8.00F, 10.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_left", wingLeftCubes, PartPose.offsetAndRotation(-2.52F, -2.75F, -0.90F, -0.2094F, 0.00F, 0.00F));

		// Right wing: solid dark shoulder + 5 separate feathered primary "fingers"
		CubeListBuilder wingRightCubes = CubeListBuilder.create();
		wingRightCubes.texOffs(42, 0).addBox(0.00F, -0.50F, -0.90F, 1.00F, 4.00F, 6.00F, CubeDeformation.NONE);
		wingRightCubes.texOffs(43, 12).addBox(0.55F, -0.60F, -0.90F, 0.00F, 8.00F, 10.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_right", wingRightCubes, PartPose.offsetAndRotation(2.52F, -2.75F, -0.90F, -0.2094F, 0.00F, 0.00F));

		// Head with orange/blue/white eye patch + 3 solid opaque black crown feather-spikes
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(22, 14).addBox(-2.50F, -5.65F, -2.80F, 5.00F, 6.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(22, 26).addBox(-0.50F, -6.65F, -2.50F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		headCubes.texOffs(22, 26).addBox(-0.50F, -6.65F, -0.80F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		headCubes.texOffs(22, 26).addBox(-0.50F, -6.65F, 0.90F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offsetAndRotation(0.00F, -3.25F, -1.00F, -0.1745F, 0.00F, 0.00F));

		// Massive blocky toucan beak (black tip/top/base, bright yellow center to reddish-orange edge, dark-brown mouth line)
		CubeListBuilder beakUpperCubes = CubeListBuilder.create();
		beakUpperCubes.texOffs(0, 39).addBox(-2.00F, -3.15F, -9.00F, 4.00F, 5.00F, 9.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("beak_upper", beakUpperCubes, PartPose.offset(0.00F, -2.50F, -2.82F));

		// Shorter yellow-highlighted lower mandible
		CubeListBuilder beakLowerCubes = CubeListBuilder.create();
		beakLowerCubes.texOffs(27, 39).addBox(-2.00F, 0.00F, -8.00F, 4.00F, 1.00F, 8.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("beak_lower", beakLowerCubes, PartPose.offset(0.00F, -0.60F, -2.82F));

		// Rich blue legs with long horizontal blue feet & dark claws
		CubeListBuilder legLeftCubes = CubeListBuilder.create();
		legLeftCubes.texOffs(52, 34).addBox(-0.50F, -0.20F, -0.40F, 1.00F, 2.00F, 1.00F, CubeDeformation.NONE);
		legLeftCubes.texOffs(28, 52).addBox(-1.05F, 0.80F, -3.65F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		legLeftCubes.texOffs(28, 52).addBox(0.15F, 0.80F, -3.65F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		legLeftCubes.texOffs(42, 52).addBox(-0.45F, 0.80F, 0.25F, 1.00F, 1.00F, 2.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_left", legLeftCubes, PartPose.offset(-1.40F, -1.80F, 0.45F));

		CubeListBuilder legRightCubes = CubeListBuilder.create();
		legRightCubes.texOffs(52, 34).addBox(-0.50F, -0.20F, -0.40F, 1.00F, 2.00F, 1.00F, CubeDeformation.NONE);
		legRightCubes.texOffs(28, 52).addBox(-1.15F, 0.80F, -3.65F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		legRightCubes.texOffs(28, 52).addBox(0.05F, 0.80F, -3.65F, 1.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		legRightCubes.texOffs(42, 52).addBox(-0.55F, 0.80F, 0.25F, 1.00F, 1.00F, 2.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_right", legRightCubes, PartPose.offset(1.40F, -1.80F, 0.45F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
