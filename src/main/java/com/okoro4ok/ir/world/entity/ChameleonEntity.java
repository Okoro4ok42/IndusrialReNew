package com.okoro4ok.ir.world.entity;

import com.okoro4ok.ir.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Jungle chameleon with deliberate swaying movement, vertical wall/trunk climbing,
 * and independent turret eye saccades.
 */
public class ChameleonEntity extends AbstractClimbingCritterEntity {
	public ChameleonEntity(final EntityType<? extends Animal> entityType, final Level level) {
		super(entityType, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, 8.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.20D);
	}

	@Override
	protected Goal createMoveGoal() {
		return new WaterAvoidingRandomStrollGoal(this, 1.0D);
	}

	@Override
	public boolean isFood(final ItemStack stack) {
		return stack.is(Items.SLIME_BALL) || stack.is(Items.SPIDER_EYE);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob otherParent) {
		return ModEntities.CHAMELEON.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(final DamageSource source) {
		return SoundEvents.TURTLE_HURT_BABY;
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return SoundEvents.TURTLE_DEATH_BABY;
	}

	@Override
	protected void playStepSound(final BlockPos pos, final BlockState state) {
		this.playSound(SoundEvents.FROG_STEP, 0.12F, 1.35F);
	}

	@Override
	public float getVoicePitch() {
		return 1.4F + (this.random.nextFloat() - 0.5F) * 0.2F;
	}
}
