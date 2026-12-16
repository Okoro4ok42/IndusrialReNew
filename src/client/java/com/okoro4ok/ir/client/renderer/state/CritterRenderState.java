package com.okoro4ok.ir.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state carrying idle, flight, eye-phase, wall-climbing, tongue-hunt, and pounce animation state for ambient critters.
 */
public class CritterRenderState extends LivingEntityRenderState {
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState flyAnimationState = new AnimationState();
	public int entityId;
	public float climbAmount;
	public float climbWallYaw;
	public float climbRollDeg;
	public float climbAnimPos;
	public float climbAnimSpeed;
	// Chameleon tongue-hunt & Gecko mouth/pounce animation fields
	public float mouthOpen;
	public float tongueLengthPx;
	public float tonguePitchRad;
	public float pounceCrouch;
	public float pounceWiggle;
	public boolean pouncing;
	public float chewPhase;
}
