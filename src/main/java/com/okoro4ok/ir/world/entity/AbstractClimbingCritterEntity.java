package com.okoro4ok.ir.world.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Shared base for tree-loving climbing lizards (Leopard Gecko).
 * Strictly climbs only wooden tree trunks/logs (#minecraft:logs of any wood type, including rubber logs),
 * actively seeks out nearby trees to climb and bask on the vertical bark, and avoids vanilla
 * WallClimberNavigation's stale-target spin-in-place bug.
 */
public abstract class AbstractClimbingCritterEntity extends AbstractCritterEntity {
	private static final EntityDataAccessor<Byte> DATA_CLIMB_FACE = SynchedEntityData.defineId(
		AbstractClimbingCritterEntity.class,
		EntityDataSerializers.BYTE
	);
	private static final EntityDataAccessor<Boolean> DATA_CLIMB_DESCENDING = SynchedEntityData.defineId(
		AbstractClimbingCritterEntity.class,
		EntityDataSerializers.BOOLEAN
	);

	private static final Direction[] HORIZONTAL_DIRS = {
		Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
	};

	// Server-side flag when gravity is suspended (perched on vertical trunk or crawling upside-down on ceiling)
	private boolean perchedOnTrunk;
	private boolean goalClimbingActive;
	private int passiveClimbTicks;

	// Client-side smoothed trunk & ceiling climbing animation state
	private float prevClimbAmount;
	private float climbAmount;
	private float prevCeilingAmount;
	private float ceilingAmount;
	private float prevDescendAmount;
	private float descendAmount;
	private float climbWallYaw;
	private float prevClimbRollDeg;
	private float climbRollDeg;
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
		builder.define(DATA_CLIMB_DESCENDING, false);
	}

	@Override
	protected PathNavigation createNavigation(final Level level) {
		// Use GroundPathNavigation instead of WallClimberNavigation to avoid stale pathToPosition spinning
		GroundPathNavigation nav = new GroundPathNavigation(this, level);
		nav.setCanFloat(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// Priority 3 (above WaterAvoidingRandomStrollGoal at priority 4) so lizards strongly prefer climbing nearby trees!
		this.goalSelector.addGoal(3, new ClimbTreeTrunksGoal(this));
	}

	public boolean isClimbing() {
		return this.entityData.get(DATA_CLIMB_FACE) != 0;
	}

	public boolean isClimbingCeiling() {
		return this.entityData.get(DATA_CLIMB_FACE) == (byte) Direction.UP.get3DDataValue();
	}

	public boolean isClimbDescending() {
		return this.entityData.get(DATA_CLIMB_DESCENDING);
	}

	protected void setClimbDescending(final boolean descending) {
		if (this.entityData.get(DATA_CLIMB_DESCENDING) != descending) {
			this.entityData.set(DATA_CLIMB_DESCENDING, descending);
		}
	}

	public @Nullable Direction getClimbFace() {
		byte raw = this.entityData.get(DATA_CLIMB_FACE);
		if (raw < 1 || raw > 5) {
			return null;
		}
		return Direction.from3DDataValue(raw);
	}

	protected void setClimbFace(final @Nullable Direction face) {
		byte value = (face != null && (face == Direction.UP || face.getAxis().isHorizontal()))
			? (byte) face.get3DDataValue()
			: (byte) 0;
		if (this.entityData.get(DATA_CLIMB_FACE) != value) {
			this.entityData.set(DATA_CLIMB_FACE, value);
		}
		if (value == 0 || value == (byte) Direction.UP.get3DDataValue()) {
			this.setClimbDescending(false);
		}
	}

	private void setPerchedOnTrunk(final boolean perched) {
		if (this.perchedOnTrunk != perched) {
			this.perchedOnTrunk = perched;
			this.setNoGravity(perched);
		}
	}

	public boolean isPerchedOnTrunk() {
		return this.perchedOnTrunk;
	}

	private void setGoalClimbingActive(final boolean active) {
		this.goalClimbingActive = active;
		if (active) {
			this.passiveClimbTicks = 0;
		}
	}

	@Override
	public void travel(final Vec3 travelVector) {
		Vec3 intended = this.getDeltaMovement();
		boolean suppressVanillaLadderBoost = this.goalClimbingActive
			&& (this.isClimbingCeiling() || this.isClimbDescending() || this.perchedOnTrunk);
		super.travel(travelVector);
		if (!this.level().isClientSide() && suppressVanillaLadderBoost) {
			// Prevent vanilla LivingEntity.onClimbable() + horizontalCollision from injecting +0.2D upward velocity
			// during head-first descent or upside-down ceiling-to-wall corner transitions.
			Vec3 after = this.getDeltaMovement();
			if (after.y > intended.y + 0.01D) {
				this.setDeltaMovement(after.x, intended.y, after.z);
			}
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

	/**
	 * Subclasses override this to pause tree-climbing wander while actively hunting a slime.
	 */
	protected boolean isActivelyHunting() {
		return false;
	}

	protected double getTrunkClimbSpeed() {
		return 0.12D;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			this.updateServerTreeClimbing();
		} else {
			this.updateClientClimbInterpolation();
		}
	}

	private void updateServerTreeClimbing() {
		Direction current = this.getClimbFace();
		if (this.isInWater() || this.isPassenger() || this.isActivelyHunting() || this.hurtTime > 0) {
			this.passiveClimbTicks = 0;
			this.setPerchedOnTrunk(false);
			this.setClimbFace(null);
			return;
		}

		if (this.goalClimbingActive) {
			if (current == Direction.UP) {
				if (this.hasCeilingAbove()) {
					this.setPerchedOnTrunk(true);
					this.resetFallDistance();
					return;
				}
				this.setPerchedOnTrunk(false);
				this.setClimbFace(null);
				return;
			}
			if (this.perchedOnTrunk) {
				if (current != null && this.hasAdjacentLog(current)) {
					this.resetFallDistance();
					return;
				}
				this.setPerchedOnTrunk(false);
			}
			if (current != null && this.hasAdjacentLog(current)) {
				this.resetFallDistance();
			}
			return;
		}

		// No active climb goal: never remain upside-down, perched, or descending mid-air
		this.setPerchedOnTrunk(false);
		this.setClimbDescending(false);

		boolean activelyPushing = this.getNavigation().isInProgress()
			|| this.moveControl.hasWanted()
			|| this.getDeltaMovement().horizontalDistanceSqr() > 0.0015D;
		if (this.horizontalCollision
			&& activelyPushing
			&& (this.onGround() || this.passiveClimbTicks > 0)
			&& this.passiveClimbTicks < 40) {
			Direction detected = this.detectBestLogFace();
			if (detected != null) {
				this.passiveClimbTicks++;
				this.setClimbFace(detected);
				this.resetFallDistance();
				return;
			}
		}
		this.passiveClimbTicks = 0;
		this.setClimbFace(null);
	}

	/**
	 * Finds the exact world Y of the lowest solid underside directly above the gecko's bounding box,
	 * or {@link Double#NaN} if no ceiling block is overhead.
	 */
	protected double findCeilingBottomY() {
		AABB box = this.getBoundingBox();
		double shrink = 0.08D;
		double minY = box.maxY - 0.03D;
		double maxY = box.maxY + 0.30D;
		Level level = this.level();
		int x0 = Mth.floor(box.minX + shrink);
		int x1 = Mth.floor(box.maxX - shrink);
		int y0 = Mth.floor(minY);
		int y1 = Mth.floor(maxY);
		int z0 = Mth.floor(box.minZ + shrink);
		int z1 = Mth.floor(box.maxZ - shrink);
		double bestBottom = Double.POSITIVE_INFINITY;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					cursor.set(x, y, z);
					BlockState state = level.getBlockState(cursor);
					var shape = state.getCollisionShape(level, cursor);
					if (!shape.isEmpty()) {
						double bottom = cursor.getY() + shape.min(Direction.Axis.Y);
						if (bottom >= box.maxY - 0.06D && bottom <= box.maxY + 0.32D && bottom < bestBottom) {
							bestBottom = bottom;
						}
					}
				}
			}
		}
		return bestBottom == Double.POSITIVE_INFINITY ? Double.NaN : bestBottom;
	}

	/**
	 * Verifies that a solid ceiling block covers a centered probe footprint at {@code (centerX, probeY, centerZ)}
	 * before stepping outward, so the gecko never walks its hitbox off a block edge and wedges on the side face.
	 */
	protected boolean hasCeilingAt(final double centerX, final double probeY, final double centerZ) {
		double r = 0.14D;
		Level level = this.level();
		int x0 = Mth.floor(centerX - r);
		int x1 = Mth.floor(centerX + r);
		int y0 = Mth.floor(probeY);
		int y1 = Mth.floor(probeY + 0.22D);
		int z0 = Mth.floor(centerZ - r);
		int z1 = Mth.floor(centerZ + r);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					cursor.set(x, y, z);
					BlockState state = level.getBlockState(cursor);
					if (!state.getCollisionShape(level, cursor).isEmpty()) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Checks whether any solid collidable block (tree branch, leaves canopy, planks, stone, glass, etc.)
	 * sits directly above the gecko so it can cling and walk upside-down on ceilings.
	 */
	protected boolean hasCeilingAbove() {
		AABB box = this.getBoundingBox();
		double shrink = 0.08D;
		double minY = box.maxY + 0.005D;
		double maxY = box.maxY + 0.28D;
		Level level = this.level();
		int x0 = Mth.floor(box.minX + shrink);
		int x1 = Mth.floor(box.maxX - shrink);
		int y0 = Mth.floor(minY);
		int y1 = Mth.floor(maxY);
		int z0 = Mth.floor(box.minZ + shrink);
		int z1 = Mth.floor(box.maxZ - shrink);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					cursor.set(x, y, z);
					BlockState state = level.getBlockState(cursor);
					if (!state.getCollisionShape(level, cursor).isEmpty()) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private @Nullable Direction detectBestLogFace() {
		Vec3 motion = this.getDeltaMovement();
		Vec3 look = this.getLookAngle();
		double prefX = Math.abs(motion.x) > 0.01D ? motion.x : look.x;
		double prefZ = Math.abs(motion.z) > 0.01D ? motion.z : look.z;

		Direction best = null;
		double bestDot = Double.NEGATIVE_INFINITY;
		for (Direction dir : HORIZONTAL_DIRS) {
			if (this.hasAdjacentLog(dir)) {
				double dot = dir.getStepX() * prefX + dir.getStepZ() * prefZ;
				if (dot > bestDot) {
					bestDot = dot;
					best = dir;
				}
			}
		}
		return best;
	}

	/**
	 * Strictly checks that a wooden log block (#minecraft:logs) is directly flush against
	 * the lizard's side within its actual body height — never leaves, stone, or overhanging blocks.
	 */
	protected boolean hasAdjacentLog(final Direction dir) {
		return this.findAdjacentLogPos(dir) != null;
	}

	protected @Nullable BlockPos findAdjacentLogPos(final Direction dir) {
		AABB box = this.getBoundingBox();
		double probe = 0.15D;
		double shrink = 0.11D;
		double minY = box.minY + 0.04D;
		double maxY = Math.max(minY + 0.05D, box.maxY - 0.04D);

		AABB logProbe = switch (dir) {
			case NORTH -> new AABB(box.minX + shrink, minY, box.minZ - probe, box.maxX - shrink, maxY, box.minZ - 0.005D);
			case SOUTH -> new AABB(box.minX + shrink, minY, box.maxZ + 0.005D, box.maxX - shrink, maxY, box.maxZ + probe);
			case WEST -> new AABB(box.minX - probe, minY, box.minZ + shrink, box.minX - 0.005D, maxY, box.maxZ - shrink);
			case EAST -> new AABB(box.maxX + 0.005D, minY, box.minZ + shrink, box.maxX + probe, maxY, box.maxZ - shrink);
			default -> null;
		};
		if (logProbe == null) {
			return null;
		}

		Level level = this.level();
		int x0 = Mth.floor(logProbe.minX);
		int y0 = Mth.floor(logProbe.minY);
		int z0 = Mth.floor(logProbe.minZ);
		int x1 = Mth.floor(logProbe.maxX);
		int y1 = Mth.floor(logProbe.maxY);
		int z1 = Mth.floor(logProbe.maxZ);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = y1; y >= y0; y--) {
			for (int x = x0; x <= x1; x++) {
				for (int z = z0; z <= z1; z++) {
					cursor.set(x, y, z);
					BlockState state = level.getBlockState(cursor);
					if (state.is(BlockTags.LOGS) && !state.getCollisionShape(level, cursor).isEmpty()) {
						return cursor.immutable();
					}
				}
			}
		}
		return null;
	}

	private void updateClientClimbInterpolation() {
		this.prevClimbAmount = this.climbAmount;
		this.prevCeilingAmount = this.ceilingAmount;
		this.prevDescendAmount = this.descendAmount;
		Direction face = this.getClimbFace();
		boolean onWall = face != null && face.getAxis().isHorizontal();
		boolean onCeiling = face == Direction.UP;

		float targetWall = onWall ? 1.0F : 0.0F;
		float targetCeil = onCeiling ? 1.0F : 0.0F;
		float targetDesc = (onWall && this.isClimbDescending()) ? 1.0F : 0.0F;
		this.climbAmount = Mth.clamp(this.climbAmount + Mth.clamp(targetWall - this.climbAmount, -0.22F, 0.22F), 0.0F, 1.0F);
		this.ceilingAmount = Mth.clamp(this.ceilingAmount + Mth.clamp(targetCeil - this.ceilingAmount, -0.20F, 0.20F), 0.0F, 1.0F);
		this.descendAmount = Mth.clamp(this.descendAmount + Mth.clamp(targetDesc - this.descendAmount, -0.18F, 0.18F), 0.0F, 1.0F);

		double dx = this.getX() - this.xo;
		double dy = this.getY() - this.yo;
		double dz = this.getZ() - this.zo;

		this.prevClimbRollDeg = this.climbRollDeg;
		float targetRoll = 0.0F;
		if (onWall) {
			float targetYaw = face.toYRot();
			if (this.prevClimbAmount <= 0.01F) {
				this.climbWallYaw = targetYaw;
			} else {
				this.climbWallYaw = Mth.rotLerp(0.35F, this.climbWallYaw, targetYaw);
			}

			double tangent = switch (face) {
				case NORTH -> dx;
				case SOUTH -> -dx;
				case EAST -> dz;
				case WEST -> -dz;
				default -> 0.0D;
			};
			if (Math.abs(tangent) > 0.004D) {
				double upComponent = Math.max(0.06D, Math.abs(dy));
				targetRoll = Mth.clamp((float) (Math.atan2(tangent, upComponent) * Mth.RAD_TO_DEG * 0.55F), -28.0F, 28.0F);
			}
		}
		this.climbRollDeg += (targetRoll - this.climbRollDeg) * 0.25F;

		float climbDist = (float) Math.sqrt(dx * dx + dz * dz + dy * dy * 3.5D);
		this.prevClimbAnimPos = this.climbAnimPos;
		this.climbAnimPos += climbDist * 4.2F;

		this.prevClimbAnimSpeed = this.climbAnimSpeed;
		float targetSpeed = (onWall || onCeiling) ? Mth.clamp(climbDist * 8.0F, 0.0F, 1.0F) : 0.0F;
		this.climbAnimSpeed += (targetSpeed - this.climbAnimSpeed) * 0.42F;
	}

	public float getClimbAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAmount, this.climbAmount);
	}

	public float getCeilingAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevCeilingAmount, this.ceilingAmount);
	}

	public float getDescendAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevDescendAmount, this.descendAmount);
	}

	public float getClimbWallYaw() {
		return this.climbWallYaw;
	}

	public float getClimbRollDeg(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbRollDeg, this.climbRollDeg);
	}

	public float getClimbAnimPos(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAnimPos, this.climbAnimPos);
	}

	public float getClimbAnimSpeed(final float partialTicks) {
		return Mth.lerp(partialTicks, this.prevClimbAnimSpeed, this.climbAnimSpeed);
	}

	/**
	 * Tree-loving climbing goal: scans for nearby wooden tree trunks (#minecraft:logs of any wood type),
	 * walks cleanly to the trunk base, climbs straight up the bark, perches/basks on the trunk for a
	 * few seconds, then smoothly climbs back down (with a strict anti-stuck watchdog so it never spins).
	 */
	private static final class ClimbTreeTrunksGoal extends Goal {
		private enum Phase {
			APPROACH,
			CLIMB_UP,
			CEILING_CRAWL,
			PERCH,
			CLIMB_DOWN
		}

		private final AbstractClimbingCritterEntity mob;
		private @Nullable BlockPos trunkBase;
		private @Nullable BlockPos activeLogPos;
		private @Nullable BlockPos standBase;
		private @Nullable Direction climbDir;
		private double targetClimbY;
		private double ceilingDirX;
		private double ceilingDirZ;
		private double ceilingLaneCoord;
		private double ceilingBottomY = Double.NaN;
		private Vec3 ceilingEntryPos = Vec3.ZERO;
		private boolean ceilingReturning;
		private int ceilingDuration;
		private Phase phase = Phase.APPROACH;
		private int phaseTicks;
		private int perchDuration;
		private int cooldown;
		private Vec3 lastProgressPos = Vec3.ZERO;
		private int stuckTicks;

		private ClimbTreeTrunksGoal(final AbstractClimbingCritterEntity mob) {
			this.mob = mob;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.mob.isActivelyHunting() || this.mob.isInWater() || this.mob.hurtTime > 0 || !this.mob.onGround()) {
				return false;
			}
			if (this.cooldown > 0) {
				this.cooldown--;
				return false;
			}
			// High affinity: checks frequently so geckos eagerly seek out nearby trees
			if (this.mob.getRandom().nextInt(6) != 0) {
				return false;
			}
			return this.findNearbyTreeTrunk();
		}

		@Override
		public boolean canContinueToUse() {
			if (this.trunkBase == null || this.standBase == null || this.climbDir == null) {
				return false;
			}
			if (this.mob.isActivelyHunting() || this.mob.isInWater() || this.mob.hurtTime > 0) {
				return false;
			}
			return switch (this.phase) {
				case APPROACH -> this.phaseTicks < 140 && this.stuckTicks < 24;
				case CLIMB_UP -> this.phaseTicks < 360 && this.stuckTicks < 24;
				case CEILING_CRAWL -> this.phaseTicks < this.ceilingDuration + 45 && this.stuckTicks < 20 && this.mob.hasCeilingAbove();
				case PERCH -> this.phaseTicks < this.perchDuration && this.mob.hasAdjacentLog(this.climbDir);
				case CLIMB_DOWN -> this.phaseTicks < 360 && this.stuckTicks < 20 && !this.mob.onGround() && this.mob.hasAdjacentLog(this.climbDir);
			};
		}

		@Override
		public void start() {
			this.phase = Phase.APPROACH;
			this.phaseTicks = 0;
			this.stuckTicks = 0;
			this.activeLogPos = this.trunkBase;
			this.ceilingReturning = false;
			this.ceilingBottomY = Double.NaN;
			this.lastProgressPos = this.mob.position();
			this.mob.setGoalClimbingActive(false);
			this.mob.setClimbDescending(false);
			this.navigateToTrunkEdge();
		}

		private void navigateToTrunkEdge() {
			if (this.trunkBase != null && this.standBase != null && this.climbDir != null) {
				// Aim right against the trunk bark face so GroundPathNavigation brings the gecko flush to the log
				double tx = this.trunkBase.getX() + 0.5D - this.climbDir.getStepX() * 0.72D;
				double tz = this.trunkBase.getZ() + 0.5D - this.climbDir.getStepZ() * 0.72D;
				this.mob.getNavigation().moveTo(tx, this.standBase.getY(), tz, 1.15D);
			}
		}

		@Override
		public void tick() {
			if (this.trunkBase == null || this.standBase == null || this.climbDir == null) {
				return;
			}
			this.phaseTicks++;

			switch (this.phase) {
				case APPROACH -> this.tickApproach();
				case CLIMB_UP -> this.tickClimbUp();
				case CEILING_CRAWL -> this.tickCeilingCrawl();
				case PERCH -> this.tickPerch();
				case CLIMB_DOWN -> this.tickClimbDown();
			}
		}

		private void tickApproach() {
			double edgeX = this.trunkBase.getX() + 0.5D - this.climbDir.getStepX() * 0.72D;
			double edgeZ = this.trunkBase.getZ() + 0.5D - this.climbDir.getStepZ() * 0.72D;
			double dx = edgeX - this.mob.getX();
			double dz = edgeZ - this.mob.getZ();
			double horizDistSq = dx * dx + dz * dz;

			// Anti-stuck watchdog: abort immediately if path stalls instead of spinning in place
			if (this.phaseTicks % 12 == 0) {
				if (this.mob.position().distanceToSqr(this.lastProgressPos) < 0.06D) {
					this.stuckTicks += 12;
				} else {
					this.stuckTicks = 0;
					this.lastProgressPos = this.mob.position();
				}
			}

			// Reached the trunk base cell (or navigation arrived at standBase) — switch cleanly to vertical climbing!
			if (horizDistSq <= 0.85D
				|| this.mob.hasAdjacentLog(this.climbDir)
				|| (this.mob.getNavigation().isDone() && horizDistSq <= 1.85D)) {
				this.mob.getNavigation().stop();
				this.mob.setGoalClimbingActive(true);
				this.phase = Phase.CLIMB_UP;
				this.phaseTicks = 0;
				this.stuckTicks = 0;
				this.lastProgressPos = this.mob.position();
				return;
			}

			if (this.mob.getNavigation().isDone()) {
				this.stuckTicks = 99;
			}
		}

		private void tickClimbUp() {
			this.mob.getNavigation().stop();
			this.mob.setGoalClimbingActive(true);
			this.mob.setClimbDescending(false);
			this.faceIntoTrunk(this.climbDir);

			BlockPos detectedLog = this.mob.findAdjacentLogPos(this.climbDir);
			boolean onLog = detectedLog != null;
			if (detectedLog != null) {
				this.activeLogPos = detectedLog;
			}

			// Check if ceiling / overhanging canopy leaves / branch directly above allows upside-down ceiling crawl!
			boolean ceilingOverhead = this.mob.hasCeilingAbove();
			boolean reachedHeight = this.mob.getY() >= this.targetClimbY;

			if (ceilingOverhead && !this.mob.onGround()) {
				if (onLog && this.tryEnterCeilingCrawl()) {
					return;
				}
				if (onLog) {
					this.enterPerch();
					return;
				}
			}

			if (reachedHeight && onLog && !this.mob.onGround()) {
				this.enterPerch();
				return;
			}

			// If we climbed past the top of a free-standing log pole with no canopy above, step slightly back onto the top log and descend!
			if (!onLog && !this.mob.onGround() && this.phaseTicks > 8 && this.mob.getY() > this.standBase.getY() + 0.8D) {
				double stepBackY = this.mob.getY() - 0.14D;
				AABB shifted = this.mob.getBoundingBox().move(0.0D, stepBackY - this.mob.getY(), 0.0D);
				if (this.mob.level().noCollision(this.mob, shifted)) {
					this.mob.setPos(this.mob.getX(), stepBackY, this.mob.getZ());
					if (this.mob.hasAdjacentLog(this.climbDir)) {
						this.enterClimbDown();
						return;
					}
				}
			}

			if (!onLog && this.phaseTicks > 24) {
				this.stuckTicks = 99;
				return;
			}

			if (onLog) {
				this.mob.setClimbFace(this.climbDir);
				this.mob.resetFallDistance();
			}

			// Press into the wooden log face AND gently center laterally on the trunk centerline so the 0.65-wide hitbox never snags side blocks!
			double pushX;
			double pushZ;
			if (onLog) {
				Vec3 barkPush = this.computeCenteredTrunkPush(0.08D);
				pushX = barkPush.x;
				pushZ = barkPush.z;
			} else {
				BlockPos refLog = this.activeLogPos != null ? this.activeLogPos : this.trunkBase;
				double toLogX = (refLog.getX() + 0.5D) - this.mob.getX();
				double toLogZ = (refLog.getZ() + 0.5D) - this.mob.getZ();
				double len = Math.max(0.001D, Math.hypot(toLogX, toLogZ));
				pushX = (toLogX / len) * 0.16D;
				pushZ = (toLogZ / len) * 0.16D;
			}
			double climbY = onLog ? this.mob.getTrunkClimbSpeed() : this.mob.getDeltaMovement().y;
			this.mob.setDeltaMovement(pushX, climbY, pushZ);

			if (this.phaseTicks % 12 == 0) {
				if (onLog && Math.abs(this.mob.getY() - this.lastProgressPos.y) < 0.10D) {
					this.stuckTicks += 12;
				} else {
					this.stuckTicks = 0;
					this.lastProgressPos = this.mob.position();
				}
			}
		}

		private Vec3 computeCenteredTrunkPush(final double inwardSpeed) {
			BlockPos refLog = this.activeLogPos != null ? this.activeLogPos : this.trunkBase;
			double px = this.climbDir.getStepX() * inwardSpeed;
			double pz = this.climbDir.getStepZ() * inwardSpeed;
			if (refLog != null) {
				if (this.climbDir.getAxis() == Direction.Axis.Z) {
					double targetX = refLog.getX() + 0.5D;
					px += Mth.clamp((targetX - this.mob.getX()) * 0.24D, -0.07D, 0.07D);
				} else {
					double targetZ = refLog.getZ() + 0.5D;
					pz += Mth.clamp((targetZ - this.mob.getZ()) * 0.24D, -0.07D, 0.07D);
				}
			}
			return new Vec3(px, 0.0D, pz);
		}

		private boolean tryEnterCeilingCrawl() {
			if (this.climbDir == null) {
				return false;
			}
			double ceilY = this.mob.findCeilingBottomY();
			if (Double.isNaN(ceilY)) {
				return false;
			}
			Level level = this.mob.level();
			AABB curBox = this.mob.getBoundingBox().deflate(0.02D);
			// Prefer crawling directly outward away from the trunk under canopy/branch ceilings
			Direction outward = this.climbDir.getOpposite();
			Direction[] candidates = { outward, outward.getClockWise(), outward.getCounterClockWise() };
			for (Direction d : candidates) {
				double stepX = d.getStepX() * 0.45D;
				double stepZ = d.getStepZ() * 0.45D;
				if (level.noCollision(this.mob, curBox.move(stepX, -0.02D, stepZ))
					&& this.mob.hasCeilingAt(this.mob.getX() + d.getStepX() * 0.52D, ceilY + 0.05D, this.mob.getZ() + d.getStepZ() * 0.52D)) {
					this.phase = Phase.CEILING_CRAWL;
					this.phaseTicks = 0;
					this.stuckTicks = 0;
					this.ceilingReturning = false;
					this.ceilingDuration = 55 + this.mob.getRandom().nextInt(60);
					this.ceilingDirX = d.getStepX();
					this.ceilingDirZ = d.getStepZ();
					this.ceilingLaneCoord = (d.getAxis() == Direction.Axis.X) ? this.mob.getZ() : this.mob.getX();
					this.ceilingBottomY = ceilY;
					this.ceilingEntryPos = this.mob.position();
					this.lastProgressPos = this.mob.position();
					this.mob.setGoalClimbingActive(true);
					this.mob.setClimbDescending(false);
					this.mob.setClimbFace(Direction.UP);
					this.mob.setPerchedOnTrunk(true);
					return true;
				}
			}
			return false;
		}

		private void tickCeilingCrawl() {
			this.mob.getNavigation().stop();
			this.mob.setGoalClimbingActive(true);
			this.mob.setClimbFace(Direction.UP);
			this.mob.setPerchedOnTrunk(true);
			this.mob.resetFallDistance();

			double detectedCeilY = this.mob.findCeilingBottomY();
			if (!Double.isNaN(detectedCeilY)) {
				this.ceilingBottomY = detectedCeilY;
			}
			// Strictly hold maxY 0.005 blocks BELOW the ceiling bottom so the gecko's head never pops above a block edge and snags!
			double targetY = Double.isNaN(this.ceilingBottomY)
				? this.mob.getY()
				: (this.ceilingBottomY - this.mob.getBbHeight() - 0.005D);
			double vy = Mth.clamp((targetY - this.mob.getY()) * 0.45D, -0.06D, 0.02D);

			if (this.phaseTicks > (this.ceilingDuration * 2) / 3) {
				this.ceilingReturning = true;
			}

			// Brief upside-down pause in the middle to hang and look around
			boolean pausingUpsideDown = !this.ceilingReturning && this.phaseTicks > this.ceilingDuration / 3;
			if (pausingUpsideDown) {
				this.mob.setDeltaMovement(0.0D, vy, 0.0D);
				this.lastProgressPos = this.mob.position();
				return;
			}

			Level level = this.mob.level();
			double probeCeilY = (Double.isNaN(this.ceilingBottomY) ? this.mob.getBoundingBox().maxY : this.ceilingBottomY) + 0.05D;

			if (!this.ceilingReturning) {
				double nextX = this.mob.getX() + this.ceilingDirX * 0.42D;
				double nextZ = this.mob.getZ() + this.ceilingDirZ * 0.42D;
				boolean hasCeilAhead = this.mob.hasCeilingAt(nextX, probeCeilY, nextZ);
				boolean openAhead = level.noCollision(
					this.mob,
					this.mob.getBoundingBox().deflate(0.02D).move(this.ceilingDirX * 0.14D, -0.01D, this.ceilingDirZ * 0.14D)
				);

				if (!hasCeilAhead || !openAhead) {
					this.ceilingReturning = true;
					this.phaseTicks = Math.max(this.phaseTicks, (this.ceilingDuration * 2) / 3 + 1);
					this.stuckTicks = 0;
					this.lastProgressPos = this.mob.position();
					this.mob.setDeltaMovement(0.0D, vy, 0.0D);
					return;
				}

				double vx = this.ceilingDirX * 0.095D;
				double vz = this.ceilingDirZ * 0.095D;
				// Gently hold lateral lane under narrow 1-block branches so the hitbox never drifts off the side edge
				if (Math.abs(this.ceilingDirX) > 0.5D) {
					vz += Mth.clamp((this.ceilingLaneCoord - this.mob.getZ()) * 0.20D, -0.04D, 0.04D);
				} else {
					vx += Mth.clamp((this.ceilingLaneCoord - this.mob.getX()) * 0.20D, -0.04D, 0.04D);
				}
				float yaw = (float) (Mth.atan2(vz, vx) * Mth.RAD_TO_DEG) - 90.0F;
				this.mob.setYRot(yaw);
				this.mob.yBodyRot = yaw;
				this.mob.yHeadRot = yaw;
				this.mob.setDeltaMovement(vx, vy, vz);

				if (this.phaseTicks % 8 == 0) {
					if (this.mob.position().distanceToSqr(this.lastProgressPos) < 0.015D) {
						// Outward path stalled on an overhang step — turn around cleanly back toward the trunk!
						this.ceilingReturning = true;
						this.phaseTicks = Math.max(this.phaseTicks, (this.ceilingDuration * 2) / 3 + 1);
						this.stuckTicks = 0;
					}
					this.lastProgressPos = this.mob.position();
				}
				return;
			}

			// Returning directly toward the exact trunk entry anchor where we latched onto the ceiling!
			double goalX = this.ceilingEntryPos.x + (this.climbDir != null ? this.climbDir.getStepX() * 0.08D : 0.0D);
			double goalZ = this.ceilingEntryPos.z + (this.climbDir != null ? this.climbDir.getStepZ() * 0.08D : 0.0D);
			double toX = goalX - this.mob.getX();
			double toZ = goalZ - this.mob.getZ();
			double horizDist = Math.hypot(toX, toZ);

			if (this.climbDir != null && (this.mob.hasAdjacentLog(this.climbDir) || horizDist <= 0.18D)) {
				this.transitionCeilingToClimbDown();
				return;
			}

			double inv = 1.0D / Math.max(0.001D, horizDist);
			double dirX = toX * inv;
			double dirZ = toZ * inv;

			// Before stepping back, ensure ceiling still covers our path; if lost, drop cleanly instead of wedging on an edge
			if (!this.mob.hasCeilingAt(this.mob.getX() + dirX * 0.25D, probeCeilY, this.mob.getZ() + dirZ * 0.25D)) {
				this.stuckTicks = 99;
				return;
			}

			float yaw = (float) (Mth.atan2(dirZ, dirX) * Mth.RAD_TO_DEG) - 90.0F;
			this.mob.setYRot(yaw);
			this.mob.yBodyRot = yaw;
			this.mob.yHeadRot = yaw;
			this.mob.setDeltaMovement(dirX * 0.095D, vy, dirZ * 0.095D);

			if (this.phaseTicks % 8 == 0) {
				if (this.mob.position().distanceToSqr(this.lastProgressPos) < 0.015D) {
					if (this.climbDir != null && horizDist <= 0.45D) {
						this.transitionCeilingToClimbDown();
						return;
					}
					this.stuckTicks += 8;
				} else {
					this.stuckTicks = 0;
					this.lastProgressPos = this.mob.position();
				}
			}
		}

		private void transitionCeilingToClimbDown() {
			if (this.climbDir == null) {
				this.stuckTicks = 99;
				return;
			}
			// Step 0.09 blocks clear below the ceiling corner so maxY never wedges against the ceiling underside when latching onto the trunk!
			double baseTop = Double.isNaN(this.ceilingBottomY)
				? (this.ceilingEntryPos.y + this.mob.getBbHeight())
				: this.ceilingBottomY;
			double stepDownY = Math.min(this.mob.getY(), baseTop - this.mob.getBbHeight() - 0.09D);
			double dy = stepDownY - this.mob.getY();
			if (dy < 0.0D && this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().move(0.0D, dy, 0.0D))) {
				this.mob.setPos(this.mob.getX(), stepDownY, this.mob.getZ());
			}

			if (!this.mob.hasAdjacentLog(this.climbDir)) {
				// Nudge horizontally toward the saved ceilingEntryPos flush against the trunk if collision-free
				double dx = this.ceilingEntryPos.x - this.mob.getX();
				double dz = this.ceilingEntryPos.z - this.mob.getZ();
				if (dx * dx + dz * dz < 0.36D && this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().move(dx, 0.0D, dz))) {
					this.mob.setPos(this.ceilingEntryPos.x, this.mob.getY(), this.ceilingEntryPos.z);
				}
			}

			if (this.mob.hasAdjacentLog(this.climbDir)) {
				this.enterClimbDown();
			} else {
				// Trunk ended above this point — release cleanly so gravity drops the gecko gently without freezing!
				this.stuckTicks = 99;
			}
		}

		private void enterPerch() {
			this.phase = Phase.PERCH;
			this.phaseTicks = 0;
			this.stuckTicks = 0;
			this.perchDuration = 35 + this.mob.getRandom().nextInt(45);
			this.mob.setGoalClimbingActive(true);
			this.mob.setClimbDescending(false);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setPerchedOnTrunk(true);
			this.mob.setDeltaMovement(Vec3.ZERO);
		}

		private void tickPerch() {
			this.mob.getNavigation().stop();
			this.mob.setGoalClimbingActive(true);
			this.faceIntoTrunk(this.climbDir);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setDeltaMovement(Vec3.ZERO);
			this.mob.resetFallDistance();

			if (this.phaseTicks >= this.perchDuration) {
				this.enterClimbDown();
			}
		}

		private void enterClimbDown() {
			this.phase = Phase.CLIMB_DOWN;
			this.phaseTicks = 0;
			this.stuckTicks = 0;
			this.lastProgressPos = this.mob.position();
			this.mob.setGoalClimbingActive(true);
			this.mob.setPerchedOnTrunk(false);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setClimbDescending(true);
			this.faceIntoTrunk(this.climbDir);
			Vec3 barkPush = this.computeCenteredTrunkPush(0.075D);
			this.mob.setDeltaMovement(barkPush.x, -0.115D, barkPush.z);
		}

		private void tickClimbDown() {
			this.mob.getNavigation().stop();
			this.mob.setGoalClimbingActive(true);
			this.faceIntoTrunk(this.climbDir);
			BlockPos detectedLog = this.mob.findAdjacentLogPos(this.climbDir);
			if (detectedLog != null) {
				this.activeLogPos = detectedLog;
			}
			this.mob.setClimbFace(this.climbDir);
			this.mob.setClimbDescending(true);
			this.mob.resetFallDistance();
			// Crawl smoothly head-first back down the centered trunk column toward the ground from ANY height!
			Vec3 barkPush = this.computeCenteredTrunkPush(0.075D);
			this.mob.setDeltaMovement(barkPush.x, -0.115D, barkPush.z);

			if (this.phaseTicks % 10 == 0) {
				if (Math.abs(this.mob.getY() - this.lastProgressPos.y) < 0.08D) {
					this.stuckTicks += 10;
					if (this.stuckTicks >= 20 && this.climbDir != null) {
						// Step slightly off any snagging side ledge so gravity finishes the drop cleanly
						this.mob.setDeltaMovement(-this.climbDir.getStepX() * 0.08D, -0.09D, -this.climbDir.getStepZ() * 0.08D);
					}
				} else {
					this.stuckTicks = 0;
					this.lastProgressPos = this.mob.position();
				}
			}
		}

		private void faceIntoTrunk(final Direction dir) {
			float wallYaw = dir.toYRot();
			this.mob.setYRot(wallYaw);
			this.mob.yBodyRot = wallYaw;
			this.mob.yHeadRot = wallYaw;
		}

		@Override
		public void stop() {
			this.mob.setGoalClimbingActive(false);
			this.mob.setPerchedOnTrunk(false);
			this.mob.setClimbDescending(false);
			this.mob.setClimbFace(null);
			this.mob.getNavigation().stop();
			this.trunkBase = null;
			this.activeLogPos = null;
			this.standBase = null;
			this.climbDir = null;
			this.ceilingReturning = false;
			this.ceilingBottomY = Double.NaN;
			this.stuckTicks = 0;
			// Short cooldown so geckos enthusiastically climb trees often!
			this.cooldown = 30 + this.mob.getRandom().nextInt(40);
		}

		private boolean findNearbyTreeTrunk() {
			Level level = this.mob.level();
			BlockPos origin = this.mob.blockPosition();
			BlockPos bestTrunk = null;
			BlockPos bestStand = null;
			Direction bestDir = null;
			double bestTargetY = 0.0D;
			double bestScore = Double.MAX_VALUE;

			// Deterministic scan (radius 9) guarantees finding any nearby wooden tree trunk (#minecraft:logs)
			BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
			int radius = 9;
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx == 0 && dz == 0) {
						continue;
					}
					for (int dy = -1; dy <= 1; dy++) {
						cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
						if (!level.getBlockState(cursor).is(BlockTags.LOGS)) {
							continue;
						}
						BlockPos candidateLog = cursor.immutable();
						if (!level.getBlockState(candidateLog.above()).is(BlockTags.LOGS)) {
							continue;
						}
						// Find an open walkable side around the trunk base with clear air above to climb up to 24 blocks!
						for (Direction side : HORIZONTAL_DIRS) {
							BlockPos stand = candidateLog.relative(side);
							BlockPos floor = stand.below();
							if (level.getBlockState(floor).getCollisionShape(level, floor).isEmpty()) {
								continue;
							}
							if (!level.getBlockState(stand).getCollisionShape(level, stand).isEmpty()
								|| !level.getBlockState(stand.above()).getCollisionShape(level, stand.above()).isEmpty()) {
								continue;
							}
							int climbableHeight = 0;
							for (int h = 0; h < 24; h++) {
								BlockPos logAtH = candidateLog.above(h);
								BlockPos airAtH = stand.above(h);
								if (level.getBlockState(logAtH).is(BlockTags.LOGS)
									&& level.getBlockState(airAtH).getCollisionShape(level, airAtH).isEmpty()) {
									climbableHeight = h + 1;
								} else {
									break;
								}
							}
							if (climbableHeight < 2) {
								continue;
							}

							// Prefer nearby trees with slight jitter so multiple geckos pick varied sides/trunks
							double score = origin.distSqr(stand) + this.mob.getRandom().nextDouble() * 4.0D;
							if (score < bestScore) {
								bestScore = score;
								bestTrunk = candidateLog;
								bestStand = stand;
								bestDir = side.getOpposite(); // direction FROM stand INTO trunk
								int maxClimb = Math.min(climbableHeight - 1, 20);
								// Pick full tall climb height up to canopy ceiling (not capped at 4-6 blocks!)
								int minClimb = Math.min(2, maxClimb);
								int chosenH = minClimb + this.mob.getRandom().nextInt(Math.max(1, maxClimb - minClimb + 1));
								bestTargetY = stand.getY() + chosenH + 0.35D;
							}
						}
						break;
					}
				}
			}

			if (bestTrunk == null || bestStand == null || bestDir == null) {
				return false;
			}
			this.trunkBase = bestTrunk;
			this.standBase = bestStand;
			this.climbDir = bestDir;
			this.targetClimbY = bestTargetY;
			return true;
		}
	}
}
