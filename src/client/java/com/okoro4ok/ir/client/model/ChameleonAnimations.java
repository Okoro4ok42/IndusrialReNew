package com.okoro4ok.ir.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class ChameleonAnimations {
    private ChameleonAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2.40F)
        .looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.00F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20F, KeyframeAnimations.posVec(0.00F, -0.12F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.80F, KeyframeAnimations.degreeVec(2.00F, -4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.60F, KeyframeAnimations.degreeVec(-2.00F, 4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.20F, KeyframeAnimations.degreeVec(4.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.40F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(0.72F)
        .looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.00F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.posVec(0.00F, -0.25F, -0.25F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.12F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.posVec(0.00F, -0.25F, -0.25F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.posVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(-2.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, -4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(2.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, 4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(-2.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, 4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(2.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, -4.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(3.00F, 5.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(-3.00F, -5.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(3.00F, 5.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 20.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -20.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -20.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 20.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.00F, 24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.54F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.72F, KeyframeAnimations.degreeVec(0.00F, -24.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .build();

    public static final AnimationDefinition CLIMB = AnimationDefinition.Builder.withLength(0.76F)
        .looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.00F, KeyframeAnimations.posVec(0.00F, 0.30F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.19F, KeyframeAnimations.posVec(0.22F, 0.22F, -0.15F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.posVec(0.00F, 0.30F, 0.08F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.57F, KeyframeAnimations.posVec(-0.22F, 0.22F, -0.15F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.posVec(0.00F, 0.30F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, -10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, 10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -8.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, 8.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, -8.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(-12.00F, -10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(-12.00F, 10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(-12.00F, -10.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.19F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -4.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.57F, KeyframeAnimations.degreeVec(0.00F, 5.00F, 26.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, 42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.19F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 4.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, 42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.57F, KeyframeAnimations.degreeVec(0.00F, -5.00F, -26.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, -38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_front_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.19F, KeyframeAnimations.degreeVec(0.00F, -5.00F, -26.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, -42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.57F, KeyframeAnimations.degreeVec(0.00F, 0.00F, 4.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .addAnimation("leg_back_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.00F, KeyframeAnimations.degreeVec(0.00F, -42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.19F, KeyframeAnimations.degreeVec(0.00F, 5.00F, 26.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.00F, 38.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.57F, KeyframeAnimations.degreeVec(0.00F, 0.00F, -4.00F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.76F, KeyframeAnimations.degreeVec(0.00F, -42.00F, 0.00F), AnimationChannel.Interpolations.CATMULLROM)
        ))
        .build();

}
