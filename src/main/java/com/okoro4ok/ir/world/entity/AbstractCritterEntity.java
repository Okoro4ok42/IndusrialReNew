package com.okoro4ok.ir.world.entity;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Shared base for peaceful ambient critters with client idle animation tracking and standard animal AI.
 */
public abstract class AbstractCritterEntity extends Animal {
	public final AnimationState idleAnimationState = new AnimationState();

	protected AbstractCritterEntity(final EntityType<? extends Animal> entityType, final Level level) {
		super(entityType, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15D, this::isFood, false));
		this.goalSelector.addGoal(4, this.createMoveGoal());
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	protected abstract Goal createMoveGoal();

	protected boolean shouldPlayIdleAnimation() {
		return !this.walkAnimation.isMoving();
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.updateAnimationStates();
		}
	}

	protected void updateAnimationStates() {
		this.idleAnimationState.animateWhen(this.shouldPlayIdleAnimation(), this.tickCount);
	}
}
