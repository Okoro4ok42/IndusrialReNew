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
	private final ModelPart beakLower;
	private final ModelPart tongue;
	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation flyAnimation;

	public ToucanModel(final ModelPart root) {
		super(root);
		this.head = root.getChild("root").getChild("body").getChild("head");
		this.beakLower = this.head.getChild("beak_lower");
		this.tongue = this.beakLower.getChild("tongue");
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
		this.tongue.visible = this.beakLower.xRot > 0.03F;
		this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD * 0.65F;
		this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.65F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.00F, 24.00F, 0.00F));

		// Neutral charcoal-black feathered body with crisp V-shaped white chest bib
		CubeListBuilder bodyCubes = CubeListBuilder.create();
		bodyCubes.texOffs(0, 0).addBox(-2.50F, -3.15F, -2.90F, 5.00F, 6.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition body = root.addOrReplaceChild("body", bodyCubes, PartPose.offsetAndRotation(0.00F, -5.85F, 0.45F, 0.1745F, 0.00F, 0.00F));

		// Compact feathered tail
		CubeListBuilder tailCubes = CubeListBuilder.create();
		tailCubes.texOffs(24, 0).addBox(-1.50F, -0.50F, 0.00F, 3.00F, 1.00F, 4.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("tail", tailCubes, PartPose.offsetAndRotation(0.00F, 1.90F, 3.10F, -0.2094F, 0.00F, 0.00F));

		CubeDeformation wingShoulderDeform = new CubeDeformation(-0.15F, 0.00F, 0.00F);

		// Left wing: layered covert shoulder + 0-thick flight blade with individually drawn feathers
		CubeListBuilder wingLeftCubes = CubeListBuilder.create();
		wingLeftCubes.texOffs(40, 0).addBox(-0.85F, -0.25F, -0.60F, 1.00F, 3.00F, 4.00F, wingShoulderDeform);
		wingLeftCubes.texOffs(21, 12).addBox(-0.45F, -0.35F, -0.60F, 0.00F, 8.00F, 10.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_left", wingLeftCubes, PartPose.offsetAndRotation(-2.52F, -2.75F, -0.80F, -0.2094F, 0.00F, 0.00F));

		// Right wing: layered covert shoulder + 0-thick flight blade with individually drawn feathers
		CubeListBuilder wingRightCubes = CubeListBuilder.create();
		wingRightCubes.texOffs(40, 0).addBox(-0.15F, -0.25F, -0.60F, 1.00F, 3.00F, 4.00F, wingShoulderDeform);
		wingRightCubes.texOffs(42, 12).addBox(0.45F, -0.35F, -0.60F, 0.00F, 8.00F, 10.00F, CubeDeformation.NONE);
		body.addOrReplaceChild("wing_right", wingRightCubes, PartPose.offsetAndRotation(2.52F, -2.75F, -0.80F, -0.2094F, 0.00F, 0.00F));

		// Head with angular 3D orbital eye rims (transparent center -> zero Z-fighting) and flat 3-feather crest
		CubeDeformation eyeRimDeform = new CubeDeformation(-0.36F, 0.00F, 0.00F);
		CubeListBuilder headCubes = CubeListBuilder.create();
		headCubes.texOffs(0, 14).addBox(-2.50F, -5.65F, -2.80F, 5.00F, 6.00F, 5.00F, CubeDeformation.NONE);
		headCubes.texOffs(53, 32).addBox(-3.16F, -4.65F, -2.80F, 1.00F, 4.00F, 4.00F, eyeRimDeform);
		headCubes.texOffs(53, 41).addBox(2.16F, -4.65F, -2.80F, 1.00F, 4.00F, 4.00F, eyeRimDeform);
		headCubes.texOffs(50, 0).addBox(0.00F, -7.65F, -2.90F, 0.00F, 2.00F, 6.00F, CubeDeformation.NONE);
		PartDefinition head = body.addOrReplaceChild("head", headCubes, PartPose.offsetAndRotation(0.00F, -3.15F, -0.95F, -0.1745F, 0.00F, 0.00F));

		// Massive blocky toucan upper beak with pink-crimson palate cavity underneath
		CubeListBuilder beakUpperCubes = CubeListBuilder.create();
		beakUpperCubes.texOffs(0, 32).addBox(-2.00F, -3.15F, -9.00F, 4.00F, 5.00F, 9.00F, CubeDeformation.NONE);
		head.addOrReplaceChild("beak_upper", beakUpperCubes, PartPose.offset(0.00F, -2.50F, -2.82F));

		// Luminous lower mandible with pink-crimson cavity + 3D coral-pink bird tongue visible when chirping
		CubeListBuilder beakLowerCubes = CubeListBuilder.create();
		beakLowerCubes.texOffs(28, 32).addBox(-2.00F, 0.00F, -8.00F, 4.00F, 1.00F, 8.00F, CubeDeformation.NONE);
		PartDefinition beakLower = head.addOrReplaceChild("beak_lower", beakLowerCubes, PartPose.offset(0.00F, -0.65F, -2.82F));
		beakLower.addOrReplaceChild(
			"tongue",
			CubeListBuilder.create().texOffs(0, 48).addBox(-1.00F, -0.45F, -5.00F, 2.00F, 1.00F, 5.00F, new CubeDeformation(-0.30F, -0.20F, 0.00F)),
			PartPose.offset(0.00F, -0.10F, -1.35F)
		);

		// Sturdy prominent cobalt-blue toucan feet (strong ankle + 2 chunky clawed toes + rear claw)
		CubeDeformation ankleDeform = new CubeDeformation(-0.18F, 0.05F, -0.18F);
		CubeDeformation toesDeform = new CubeDeformation(0.05F, 0.00F, 0.00F);

		CubeListBuilder legLeftCubes = CubeListBuilder.create();
		legLeftCubes.texOffs(16, 48).addBox(-1.00F, 0.00F, -1.00F, 2.00F, 2.00F, 2.00F, ankleDeform);
		legLeftCubes.texOffs(26, 48).addBox(-1.05F, 2.05F, -2.45F, 2.00F, 1.00F, 3.00F, toesDeform);
		legLeftCubes.texOffs(38, 48).addBox(-0.50F, 2.05F, 0.45F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_left", legLeftCubes, PartPose.offset(-1.35F, -3.10F, 0.05F));

		CubeListBuilder legRightCubes = CubeListBuilder.create();
		legRightCubes.texOffs(16, 48).addBox(-1.00F, 0.00F, -1.00F, 2.00F, 2.00F, 2.00F, ankleDeform);
		legRightCubes.texOffs(26, 48).addBox(-0.95F, 2.05F, -2.45F, 2.00F, 1.00F, 3.00F, toesDeform);
		legRightCubes.texOffs(38, 48).addBox(-0.50F, 2.05F, 0.45F, 1.00F, 1.00F, 1.00F, CubeDeformation.NONE);
		root.addOrReplaceChild("leg_right", legRightCubes, PartPose.offset(1.35F, -3.10F, 0.05F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
