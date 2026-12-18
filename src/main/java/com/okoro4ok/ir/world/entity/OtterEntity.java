package com.okoro4ok.ir.world.entity;

import com.okoro4ok.ir.registry.ModEntities;
import com.okoro4ok.ir.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Amphibious river otter ported from Critters and Companions:
 * swims smoothly underwater, occasionally floats playfully on its back at the surface,
 * waddles on riverbanks/beaches, eats fish, and breeds with cod/salmon/tropical fish.
 */
public class OtterEntity extends AbstractCritterEntity {
	private static final EntityDataAccessor<Boolean> DATA_FLOATING = SynchedEntityData.defineId(
		OtterEntity.class,
		EntityDataSerializers.BOOLEAN
	);
	private static final EntityDataAccessor<Boolean> DATA_EATING = SynchedEntityData.defineId(
		OtterEntity.class,
		EntityDataSerializers.BOOLEAN
	);

	private int floatTicks;
	private int floatCooldown = 120;
	private int eatTicks;

	// Client-side smoothed swim & eat blend
	private float prevSwimAmount;
	private float swimAmount;
	private float prevEatAmount;
	private float eatAmount;

	public OtterEntity(final EntityType<? extends Animal> entityType, final Level level) {
		super(entityType, level);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.35F, 0.65F, true);
		this.lookControl = new SmoothSwimmingLookControl(this, 10);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_FLOATING, false);
		builder.define(DATA_EATING, false);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, 10.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.28D)
			.add(Attributes.ATTACK_DAMAGE, 2.0D);
	}

	@Override
	protected PathNavigation createNavigation(final Level level) {
		return new AmphibiousPathNavigation(this, level);
	}

	@Override
	protected void registerGoals() {
		// Amphibious otter does NOT use FloatGoal so it can dive and swim freely underwater!
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.05D));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15D, this::isFood, false));
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0D, 30));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D, 45));
		this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1D));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	protected Goal createMoveGoal() {
		return new RandomStrollGoal(this, 1.0D, 40);
	}

	public boolean isFloating() {
		return this.entityData.get(DATA_FLOATING);
	}

	public void setFloating(final boolean floating) {
		this.entityData.set(DATA_FLOATING, floating);
	}

	public boolean isEating() {
		return this.entityData.get(DATA_EATING);
	}

	public void setEating(final boolean eating) {
		this.entityData.set(DATA_EATING, eating);
	}

	@Override
	public int getMaxAirSupply() {
		return 4800;
	}

	@Override
	public void travel(final Vec3 travelVector) {
		if (this.isEffectiveAi() && this.isInWater()) {
			this.moveRelative(this.getSpeed(), travelVector);
			this.move(MoverType.SELF, this.getDeltaMovement());
			Vec3 motion = this.getDeltaMovement().scale(0.9D);
			if (this.isFloating()) {
				// Buoyant back-floating right at the surface
				motion = new Vec3(motion.x * 0.7D, 0.02D, motion.z * 0.7D);
			}
			this.setDeltaMovement(motion);
		} else {
			super.travel(travelVector);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			// Handle brief cute eating animation after being fed fish
			if (this.eatTicks > 0) {
				this.eatTicks--;
				if (this.eatTicks == 0) {
					this.setEating(false);
				} else if (this.eatTicks % 8 == 0) {
					this.playSound(ModSounds.OTTER_EAT, 0.75F, 0.9F + this.random.nextFloat() * 0.2F);
				}
			}

			// Playful back-floating on water surface
			boolean atWaterSurface = this.isInWater()
				&& !this.isEyeInFluid(FluidTags.WATER)
				&& !this.onGround();
			if (this.isFloating()) {
				this.floatTicks--;
				if (!this.isInWater() || this.hurtTime > 0 || this.floatTicks <= 0) {
					this.setFloating(false);
					this.floatCooldown = 140 + this.random.nextInt(220);
				}
			} else if (atWaterSurface) {
				if (this.floatCooldown > 0) {
					this.floatCooldown--;
				} else if (this.random.nextInt(40) == 0) {
					this.setFloating(true);
					this.floatTicks = 80 + this.random.nextInt(100);
					this.getNavigation().stop();
				}
			}
		} else {
			this.prevSwimAmount = this.swimAmount;
			float targetSwim = this.isInWater() ? 1.0F : 0.0F;
			this.swimAmount = Mth.clamp(this.swimAmount + Mth.clamp(targetSwim - this.swimAmount, -0.16F, 0.16F), 0.0F, 1.0F);

			this.prevEatAmount = this.eatAmount;
			float targetEat = this.isEating() ? 1.0F : 0.0F;
			this.eatAmount = Mth.clamp(this.eatAmount + Mth.clamp(targetEat - this.eatAmount, -0.22F, 0.22F), 0.0F, 1.0F);
		}
	}

	public float getSwimAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevSwimAmount, this.swimAmount);
	}

	public float getEatAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevEatAmount, this.eatAmount);
	}

	@Override
	public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean wasFood = this.isFood(stack);
		InteractionResult result = super.mobInteract(player, hand);
		if (wasFood && result.consumesAction() && !this.level().isClientSide()) {
			this.eatTicks = 28;
			this.setEating(true);
			this.playSound(ModSounds.OTTER_EAT, 0.9F, 1.0F);
		}
		return result;
	}

	@Override
	public boolean isFood(final ItemStack stack) {
		return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob otherParent) {
		return ModEntities.OTTER.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.OTTER_AMBIENT;
	}

	@Override
	protected SoundEvent getSwimSound() {
		return ModSounds.OTTER_SWIM;
	}

	@Override
	protected SoundEvent getHurtSound(final DamageSource source) {
		return ModSounds.OTTER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.OTTER_DEATH;
	}

	public static boolean checkOtterSpawnRules(
		final EntityType<OtterEntity> type,
		final LevelAccessor level,
		final EntitySpawnReason reason,
		final BlockPos pos,
		final RandomSource random
	) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
			|| below.is(Blocks.SAND)
			|| below.is(Blocks.GRAVEL)
			|| below.is(Blocks.CLAY)
			|| below.is(Blocks.MUD)
			|| level.getFluidState(pos).is(FluidTags.WATER);
	}
}
