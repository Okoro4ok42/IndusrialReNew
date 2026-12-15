package com.okoro4ok.ir.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GeckoAnimations {
    private GeckoAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2.40F)
        .looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.00F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20F, KeyframeAnimations.posVec(0.00F, -0.12F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.60F, KeyframeAnimations.degreeVec(-2.00F, 6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.40F, KeyframeAnimations.degreeVec(2.00F, -6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail_base", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20F, KeyframeAnimations.degreeVec(2.00F, -6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.degreeVec(0.00F, 6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -8.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.60F, KeyframeAnimations.degreeVec(3.00F, 6.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.80F, KeyframeAnimations.degreeVec(3.00F, -10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.degreeVec(0.00F, -8.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(0.40F)
        .looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.00F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.10F, KeyframeAnimations.posVec(0.00F, -0.25F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30F, KeyframeAnimations.posVec(0.00F, -0.25F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 9.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, -9.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, 9.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(-2.00F, -7.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(2.00F, 7.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-2.00F, -7.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail_base", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -18.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, 18.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, -18.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(4.00F, 22.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(4.00F, -22.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(4.00F, 22.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 28.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -28.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -28.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 28.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .build();

}
