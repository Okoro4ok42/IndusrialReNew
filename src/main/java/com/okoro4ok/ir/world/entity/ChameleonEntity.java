package com.okoro4ok.ir.world.entity;

import com.okoro4ok.ir.registry.ModEntities;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Jungle chameleon with tree/foliage climbing, independent turret eyes,
 * and frog-like long pink tongue hunting against small slimes.
 */
public class ChameleonEntity extends AbstractClimbingCritterEntity {
	private static final byte PHASE_IDLE = 0;
	private static final byte PHASE_AIM_OPEN = 1;
	private static final byte PHASE_SHOOT_OUT = 2;
	private static final byte PHASE_RETRACT = 3;
	private static final byte PHASE_SWALLOW = 4;

	private static final EntityDataAccessor<Byte> DATA_HUNT_PHASE = SynchedEntityData.defineId(
		ChameleonEntity.class,
		EntityDataSerializers.BYTE
	);
	private static final EntityDataAccessor<Integer> DATA_TONGUE_TARGET_ID = SynchedEntityData.defineId(
		ChameleonEntity.class,
		EntityDataSerializers.INT
	);
	private static final EntityDataAccessor<Float> DATA_TONGUE_PROGRESS = SynchedEntityData.defineId(
		ChameleonEntity.class,
		EntityDataSerializers.FLOAT
	);
	private static final EntityDataAccessor<Float> DATA_TONGUE_DISTANCE = SynchedEntityData.defineId(
		ChameleonEntity.class,
		EntityDataSerializers.FLOAT
	);

	// Client-side smoothed animation fields
	private float prevMouthOpen;
	private float mouthOpen;
	private float prevTongueLength;
	private float tongueLength;
	private float prevTonguePitch;
	private float tonguePitch;

	public ChameleonEntity(final EntityType<? extends Animal> entityType, final Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_HUNT_PHASE, PHASE_IDLE);
		builder.define(DATA_TONGUE_TARGET_ID, -1);
		builder.define(DATA_TONGUE_PROGRESS, 0.0F);
		builder.define(DATA_TONGUE_DISTANCE, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, 8.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.20D);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new ChameleonTongueHuntGoal(this));
	}

	@Override
	protected Goal createMoveGoal() {
		return new WaterAvoidingRandomStrollGoal(this, 1.0D);
	}

	@Override
	protected double getTrunkClimbSpeed() {
		return 0.09D;
	}

	public byte getHuntPhase() {
		return this.entityData.get(DATA_HUNT_PHASE);
	}

	@Override
	protected boolean isActivelyHunting() {
		return this.getHuntPhase() != PHASE_IDLE;
	}

	@Override
	protected boolean shouldPlayIdleAnimation() {
		return !this.isActivelyHunting() && super.shouldPlayIdleAnimation();
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.updateClientHuntAnimation();
		}
	}

	private void updateClientHuntAnimation() {
		byte phase = this.getHuntPhase();
		this.prevMouthOpen = this.mouthOpen;
		float targetMouth = (phase == PHASE_AIM_OPEN || phase == PHASE_SHOOT_OUT || phase == PHASE_RETRACT) ? 1.0F : 0.0F;
		this.mouthOpen = Mth.clamp(this.mouthOpen + Mth.clamp(targetMouth - this.mouthOpen, -0.35F, 0.35F), 0.0F, 1.0F);

		this.prevTongueLength = this.tongueLength;
		this.prevTonguePitch = this.tonguePitch;

		float progress = this.entityData.get(DATA_TONGUE_PROGRESS);
		float syncedDist = this.entityData.get(DATA_TONGUE_DISTANCE);
		int targetId = this.entityData.get(DATA_TONGUE_TARGET_ID);
		Entity target = targetId >= 0 ? this.level().getEntity(targetId) : null;

		Vec3 mouthPos = this.getMouthPosition();
		float desiredDist = syncedDist;
		float desiredPitch = 0.0F;
		if (target != null && target.isAlive()) {
			Vec3 targetCenter = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
			Vec3 delta = targetCenter.subtract(mouthPos);
			double horiz = Math.hypot(delta.x, delta.z);
			if (phase == PHASE_SHOOT_OUT) {
				desiredDist = (float) delta.length();
			}
			desiredPitch = (float) Math.atan2(delta.y, Math.max(0.1D, horiz));
		}

		if (phase == PHASE_SHOOT_OUT || phase == PHASE_RETRACT) {
			this.tongueLength = Math.max(0.0F, desiredDist * progress);
			this.tonguePitch = Mth.clamp(desiredPitch, -0.8F, 0.8F);
		} else {
			this.tongueLength = 0.0F;
			this.tonguePitch = 0.0F;
		}
	}

	public Vec3 getMouthPosition() {
		float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
		double forwardX = -Mth.sin(yawRad) * 0.36D;
		double forwardZ = Mth.cos(yawRad) * 0.36D;
		return new Vec3(this.getX() + forwardX, this.getY() + 0.24D, this.getZ() + forwardZ);
	}

	public float getMouthOpen(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevMouthOpen, this.mouthOpen);
	}

	public float getTongueLengthBlocks(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevTongueLength, this.tongueLength);
	}

	public float getTonguePitchRad(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevTonguePitch, this.tonguePitch);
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

	/**
	 * Frog-like tongue hunting goal: spots a small slime within range, stops, turns to face it,
	 * opens mouth, shoots a long pink tongue with a thickened tip, sticks to the slime, pulls it
	 * straight into the mouth, eats it, closes mouth, and enters a short cooldown.
	 */
	private static final class ChameleonTongueHuntGoal extends Goal {
		private static final double HUNT_RANGE = 6.5D;
		private static final int AIM_TICKS = 8;
		private static final int SHOOT_TICKS = 5;
		private static final int RETRACT_TICKS = 7;
		private static final int SWALLOW_TICKS = 6;
		private static final int HUNT_COOLDOWN_TICKS = 100;

		private final ChameleonEntity chameleon;
		private @Nullable Slime targetSlime;
		private Vec3 catchPos = Vec3.ZERO;
		private int phaseTick;
		private int cooldown;

		private ChameleonTongueHuntGoal(final ChameleonEntity chameleon) {
			this.chameleon = chameleon;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.cooldown > 0) {
				this.cooldown--;
				return false;
			}
			if (this.chameleon.isBaby() || this.chameleon.isClimbing() || this.chameleon.isInWater()) {
				return false;
			}
			this.targetSlime = this.findNearbySmallSlime();
			return this.targetSlime != null;
		}

		@Override
		public boolean canContinueToUse() {
			byte phase = this.chameleon.getHuntPhase();
			if (phase == PHASE_IDLE) {
				return false;
			}
			if (phase == PHASE_SWALLOW) {
				return this.phaseTick < SWALLOW_TICKS;
			}
			return this.targetSlime != null
				&& this.targetSlime.isAlive()
				&& this.targetSlime.isTiny()
				&& this.chameleon.distanceToSqr(this.targetSlime) <= (HUNT_RANGE + 2.0D) * (HUNT_RANGE + 2.0D);
		}

		@Override
		public void start() {
			this.chameleon.getNavigation().stop();
			this.phaseTick = 0;
			this.chameleon.entityData.set(DATA_HUNT_PHASE, PHASE_AIM_OPEN);
			this.chameleon.entityData.set(DATA_TONGUE_TARGET_ID, this.targetSlime != null ? this.targetSlime.getId() : -1);
			this.chameleon.entityData.set(DATA_TONGUE_PROGRESS, 0.0F);
			this.chameleon.entityData.set(DATA_TONGUE_DISTANCE, 0.0F);
		}

		@Override
		public void tick() {
			this.chameleon.getNavigation().stop();
			byte phase = this.chameleon.getHuntPhase();
			this.phaseTick++;

			if (this.targetSlime != null && this.targetSlime.isAlive()) {
				this.faceTarget(this.targetSlime);
			}

			switch (phase) {
				case PHASE_AIM_OPEN -> {
					if (this.targetSlime != null) {
						double dist = this.chameleon.getMouthPosition().distanceTo(
							this.targetSlime.position().add(0.0D, this.targetSlime.getBbHeight() * 0.5D, 0.0D)
						);
						this.chameleon.entityData.set(DATA_TONGUE_DISTANCE, (float) dist);
					}
					if (this.phaseTick >= AIM_TICKS) {
						this.phaseTick = 0;
						this.chameleon.entityData.set(DATA_HUNT_PHASE, PHASE_SHOOT_OUT);
						this.chameleon.playSound(SoundEvents.FROG_TONGUE, 0.85F, 1.35F);
					}
				}
				case PHASE_SHOOT_OUT -> {
					float progress = Mth.clamp((float) this.phaseTick / (float) SHOOT_TICKS, 0.0F, 1.0F);
					this.chameleon.entityData.set(DATA_TONGUE_PROGRESS, progress);
					if (this.targetSlime != null && this.targetSlime.isAlive()) {
						Vec3 targetCenter = this.targetSlime.position().add(0.0D, this.targetSlime.getBbHeight() * 0.5D, 0.0D);
						this.chameleon.entityData.set(DATA_TONGUE_DISTANCE, (float) this.chameleon.getMouthPosition().distanceTo(targetCenter));
					}
					if (this.phaseTick >= SHOOT_TICKS) {
						this.phaseTick = 0;
						if (this.targetSlime != null && this.targetSlime.isAlive()) {
							this.catchPos = this.targetSlime.position();
							Vec3 targetCenter = this.catchPos.add(0.0D, this.targetSlime.getBbHeight() * 0.5D, 0.0D);
							this.chameleon.entityData.set(DATA_TONGUE_DISTANCE, (float) this.chameleon.getMouthPosition().distanceTo(targetCenter));
							this.chameleon.entityData.set(DATA_HUNT_PHASE, PHASE_RETRACT);
						} else {
							this.finishHunt();
						}
					}
				}
				case PHASE_RETRACT -> {
					float progress = Mth.clamp(1.0F - (float) this.phaseTick / (float) RETRACT_TICKS, 0.0F, 1.0F);
					this.chameleon.entityData.set(DATA_TONGUE_PROGRESS, progress);
					if (this.targetSlime != null && this.targetSlime.isAlive()) {
						Vec3 mouthPos = this.chameleon.getMouthPosition();
						Vec3 pulledPos = mouthPos.lerp(this.catchPos, progress);
						this.targetSlime.setDeltaMovement(Vec3.ZERO);
						this.targetSlime.setPos(pulledPos.x, pulledPos.y, pulledPos.z);
						this.targetSlime.resetFallDistance();
					}
					if (this.phaseTick >= RETRACT_TICKS) {
						this.consumeSlime();
						this.phaseTick = 0;
						this.chameleon.entityData.set(DATA_TONGUE_PROGRESS, 0.0F);
						this.chameleon.entityData.set(DATA_TONGUE_TARGET_ID, -1);
						this.chameleon.entityData.set(DATA_HUNT_PHASE, PHASE_SWALLOW);
					}
				}
				case PHASE_SWALLOW -> {
					if (this.phaseTick >= SWALLOW_TICKS) {
						this.finishHunt();
					}
				}
				default -> this.finishHunt();
			}
		}

		private void consumeSlime() {
			if (this.targetSlime != null && this.targetSlime.isAlive()) {
				Vec3 mouthPos = this.chameleon.getMouthPosition();
				if (this.chameleon.level() instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, mouthPos.x, mouthPos.y, mouthPos.z, 8, 0.14D, 0.10D, 0.14D, 0.05D);
				}
				this.chameleon.playSound(SoundEvents.FROG_EAT, 0.85F, 1.25F);
				this.targetSlime.discard();
			}
			this.targetSlime = null;
		}

		private void faceTarget(final Entity target) {
			this.chameleon.getLookControl().setLookAt(target, 45.0F, 45.0F);
			double dx = target.getX() - this.chameleon.getX();
			double dz = target.getZ() - this.chameleon.getZ();
			float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
			float nextYaw = Mth.approachDegrees(this.chameleon.getYRot(), desiredYaw, 24.0F);
			this.chameleon.setYRot(nextYaw);
			this.chameleon.yBodyRot = nextYaw;
			this.chameleon.yHeadRot = nextYaw;
		}

		private void finishHunt() {
			this.chameleon.entityData.set(DATA_HUNT_PHASE, PHASE_IDLE);
			this.chameleon.entityData.set(DATA_TONGUE_TARGET_ID, -1);
			this.chameleon.entityData.set(DATA_TONGUE_PROGRESS, 0.0F);
			this.chameleon.entityData.set(DATA_TONGUE_DISTANCE, 0.0F);
			this.targetSlime = null;
			this.cooldown = HUNT_COOLDOWN_TICKS;
		}

		@Override
		public void stop() {
			this.finishHunt();
		}

		private @Nullable Slime findNearbySmallSlime() {
			List<Slime> slimes = this.chameleon.level().getEntitiesOfClass(
				Slime.class,
				this.chameleon.getBoundingBox().inflate(HUNT_RANGE, 3.0D, HUNT_RANGE),
				slime -> slime.isAlive() && slime.isTiny() && this.chameleon.hasLineOfSight(slime)
			);
			return slimes.stream()
				.min(Comparator.comparingDouble(this.chameleon::distanceToSqr))
				.orElse(null);
		}
	}
}
