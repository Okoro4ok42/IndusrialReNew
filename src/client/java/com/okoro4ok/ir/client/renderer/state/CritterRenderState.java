package com.okoro4ok.ir.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state carrying idle, flight, wall-climbing, and pounce animation state for ambient critters.
 */
public class CritterRenderState extends LivingEntityRenderState {
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState flyAnimationState = new AnimationState();
	public int entityId;
	public float flyAmount;
	public float climbAmount;
	public float ceilingAmount;
	public float descendAmount;
	public float climbWallYaw;
	public float climbRollDeg;
	public float climbAnimPos;
	public float climbAnimSpeed;
	// Gecko mouth/pounce & mudskipper blink animation fields
	public float mouthOpen;
	public float pounceCrouch;
	public float pounceWiggle;
	public boolean pouncing;
	public float chewPhase;
	public float leftEyeBlink;
	public float rightEyeBlink;
}
