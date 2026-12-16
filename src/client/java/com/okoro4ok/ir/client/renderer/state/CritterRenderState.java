package com.okoro4ok.ir.client.renderer.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Render state carrying idle, flight, eye-phase, and vertical wall-climbing animation state for ambient critters.
 */
public class CritterRenderState extends LivingEntityRenderState {
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState flyAnimationState = new AnimationState();
	public int entityId;
	public float climbAmount;
	public float climbWallYaw;
	public float climbAnimPos;
	public float climbAnimSpeed;
}
