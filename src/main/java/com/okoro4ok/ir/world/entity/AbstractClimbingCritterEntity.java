package com.okoro4ok.ir.world.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Shared base for wall-climbing jungle lizards (Leopard Gecko and Chameleon).
 * Detects the exact vertical surface being climbed, syncs wall orientation to clients,
 * and drives smooth 90-degree wall-hugging pitch + vertical climbing limb animation.
 */
public abstract class AbstractClimbingCritterEntity extends AbstractCritterEntity {
	private static final EntityDataAccessor<Byte> DATA_CLIMB_FACE = SynchedEntityData.defineId(
		AbstractClimbingCritterEntity.class,
		EntityDataSerializers.BYTE
	);

	private static final Direction[] HORIZONTAL_DIRS = {
		Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
	};

	// Client-side smoothed wall climbing animation state
	private float prevClimbAmount;
	private float climbAmount;
	private float climbWallYaw;
	private float prevClimbAnimPos;
	private float climbAnimPos;
	private float prevClimbAnimSpeed;
	private float climbAnimSpeed;

	protected AbstractClimbingCritterEntity(final EntityType<? extends Animal> entityType, final Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_CLIMB_FACE, (byte) 0);
	}

	@Override
	protected PathNavigation createNavigation(final Level level) {
		return new WallClimberNavigation(this, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(5, new ClimbNearbyWallGoal(this));
	}

	public boolean isClimbing() {
		return this.entityData.get(DATA_CLIMB_FACE) != 0;
	}

	public @Nullable Direction getClimbFace() {
		byte raw = this.entityData.get(DATA_CLIMB_FACE);
		if (raw < 2 || raw > 5) {
			return null;
		}
		return Direction.from3DDataValue(raw);
	}

	private void setClimbFace(final @Nullable Direction face) {
		byte value = face != null && face.getAxis().isHorizontal() ? (byte) face.get3DDataValue() : (byte) 0;
		if (this.entityData.get(DATA_CLIMB_FACE) != value) {
			this.entityData.set(DATA_CLIMB_FACE, value);
		}
	}

	@Override
	public boolean onClimbable() {
		return this.isClimbing();
	}

	@Override
	public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource source) {
		return false;
	}

	@Override
	protected boolean shouldPlayIdleAnimation() {
		return !this.isClimbing() && super.shouldPlayIdleAnimation();
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			this.updateServerWallClimbing();
		} else {
			this.updateClientClimbInterpolation();
		}
	}

	private void updateServerWallClimbing() {
		Direction current = this.getClimbFace();
		if (this.isInWater() || this.isPassenger()) {
			this.setClimbFace(null);
			return;
		}

		// Keep clinging to the same wall face if still touching it while off-ground or pushing into it
		if (current != null && this.hasSolidWall(current) && (!this.onGround() || this.horizontalCollision)) {
			this.resetFallDistance();
			return;
		}

		if (this.horizontalCollision || (!this.onGround() && this.getDeltaMovement().y > -0.20D)) {
			Direction detected = this.detectBestWallFace();
			this.setClimbFace(detected);
			if (detected != null) {
				this.resetFallDistance();
			}
		} else if (this.onGround()) {
			this.setClimbFace(null);
		}
	}

	private @Nullable Direction detectBestWallFace() {
		Vec3 motion = this.getDeltaMovement();
		Vec3 look = this.getLookAngle();
		double prefX = Math.abs(motion.x) > 0.01D ? motion.x : look.x;
		double prefZ = Math.abs(motion.z) > 0.01D ? motion.z : look.z;

		Direction best = null;
		double bestDot = Double.NEGATIVE_INFINITY;
		for (Direction dir : HORIZONTAL_DIRS) {
			if (this.hasSolidWall(dir)) {
				double dot = dir.getStepX() * prefX + dir.getStepZ() * prefZ;
				if (dot > bestDot) {
					bestDot = dot;
					best = dir;
				}
			}
		}
		return best;
	}

	private boolean hasSolidWall(final Direction dir) {
		AABB box = this.getBoundingBox();
		double probe = 0.18D;
		double shrink = 0.10D;
		AABB wallProbe = switch (dir) {
			case NORTH -> new AABB(box.minX + shrink, box.minY + 0.08D, box.minZ - probe, box.maxX - shrink, box.maxY + 0.12D, box.minZ + 0.02D);
			case SOUTH -> new AABB(box.minX + shrink, box.minY + 0.08D, box.maxZ - 0.02D, box.maxX - shrink, box.maxY + 0.12D, box.maxZ + probe);
			case WEST -> new AABB(box.minX - probe, box.minY + 0.08D, box.minZ + shrink, box.minX + 0.02D, box.maxY + 0.12D, box.maxZ - shrink);
			case EAST -> new AABB(box.maxX - 0.02D, box.minY + 0.08D, box.minZ + shrink, box.maxX + probe, box.maxY + 0.12D, box.maxZ - shrink);
			default -> null;
		};
		return wallProbe != null && !this.level().noCollision(this, wallProbe);
	}

	private void updateClientClimbInterpolation() {
		this.prevClimbAmount = this.climbAmount;
		Direction face = this.getClimbFace();
		float target = face != null ? 1.0F : 0.0F;
		this.climbAmount = Mth.clamp(this.climbAmount + Mth.clamp(target - this.climbAmount, -0.22F, 0.22F), 0.0F, 1.0F);

		if (face != null) {
			float targetYaw = face.toYRot();
			if (this.prevClimbAmount <= 0.01F) {
				this.climbWallYaw = targetYaw;
			} else {
				this.climbWallYaw = Mth.rotLerp(0.35F, this.climbWallYaw, targetYaw);
			}
		}

		double dx = this.getX() - this.xo;
		double dy = this.getY() - this.yo;
		double dz = this.getZ() - this.zo;
		// Weight vertical travel strongly so legs actively crawl even when ascending straight up a wall
		float climbDist = (float) Math.sqrt(dx * dx + dz * dz + dy * dy * 3.5D);
		this.prevClimbAnimPos = this.climbAnimPos;
		this.climbAnimPos += climbDist * 4.2F;

		this.prevClimbAnimSpeed = this.climbAnimSpeed;
		float targetSpeed = face != null ? Mth.clamp(climbDist * 8.0F, 0.0F, 1.0F) : 0.0F;
		this.climbAnimSpeed += (targetSpeed - this.climbAnimSpeed) * 0.42F;
	}

	public float getClimbAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAmount, this.climbAmount);
	}

	public float getClimbWallYaw() {
		return this.climbWallYaw;
	}

	public float getClimbAnimPos(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAnimPos, this.climbAnimPos);
	}

	public float getClimbAnimSpeed(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAnimSpeed, this.climbAnimSpeed);
	}

	/**
	 * Encourages climbing critters to periodically scuttle up nearby tree trunks and walls
	 * rather than staying strictly on flat terrain.
	 */
	private static final class ClimbNearbyWallGoal extends Goal {
		private final AbstractClimbingCritterEntity mob;
		private @Nullable BlockPos targetPos;
		private int cooldown;
		private int climbTicks;

		private ClimbNearbyWallGoal(final AbstractClimbingCritterEntity mob) {
			this.mob = mob;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (this.cooldown > 0) {
				this.cooldown--;
				return false;
			}
			if (this.mob.isInWater() || this.mob.getRandom().nextInt(35) != 0) {
				return false;
			}
			this.targetPos = this.findClimbTarget();
			return this.targetPos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.targetPos != null
				&& this.climbTicks < 110
				&& !this.mob.isInWater()
				&& this.mob.blockPosition().distSqr(this.targetPos) > 1.2D;
		}

		@Override
		public void start() {
			this.climbTicks = 0;
			if (this.targetPos != null) {
				this.mob.getNavigation().moveTo(
					this.targetPos.getX() + 0.5D,
					this.targetPos.getY(),
					this.targetPos.getZ() + 0.5D,
					1.05D
				);
			}
		}

		@Override
		public void tick() {
			this.climbTicks++;
			if (this.targetPos != null && this.mob.getNavigation().isDone()) {
				this.mob.getMoveControl().setWantedPosition(
					this.targetPos.getX() + 0.5D,
					this.targetPos.getY(),
					this.targetPos.getZ() + 0.5D,
					1.05D
				);
			}
		}

		@Override
		public void stop() {
			this.targetPos = null;
			this.cooldown = 60 + this.mob.getRandom().nextInt(80);
		}

		private @Nullable BlockPos findClimbTarget() {
			Level level = this.mob.level();
			BlockPos origin = this.mob.blockPosition();
			for (int attempt = 0; attempt < 10; attempt++) {
				int dx = this.mob.getRandom().nextInt(9) - 4;
				int dz = this.mob.getRandom().nextInt(9) - 4;
				if (dx == 0 && dz == 0) {
					continue;
				}
				BlockPos wallBase = origin.offset(dx, 0, dz);
				if (level.getBlockState(wallBase).getCollisionShape(level, wallBase).isEmpty()) {
					continue;
				}
				// Find the top of this 2-5 block vertical column (e.g., tree trunk or wall ledge)
				for (int dy = 2; dy <= 5; dy++) {
					BlockPos top = wallBase.above(dy);
					BlockPos below = top.below();
					if (level.getBlockState(top).getCollisionShape(level, top).isEmpty()
						&& !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
						return top;
					}
				}
			}
			return null;
		}
	}
}
