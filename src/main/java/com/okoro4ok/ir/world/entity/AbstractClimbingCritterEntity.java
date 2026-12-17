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
			this.setPerchedOnTrunk(false);
			this.setClimbFace(null);
			return;
		}

		// Upside-down ceiling clinging: stay attached as long as a solid ceiling block sits directly overhead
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

		// Safety guard: never stay gravity-disabled unless an actual wooden log is flush beside us
		if (this.perchedOnTrunk) {
			if (current != null && this.hasAdjacentLog(current)) {
				this.resetFallDistance();
				return;
			}
			this.setPerchedOnTrunk(false);
		}

		// Stay attached only while an actual wooden log (#minecraft:logs) is tightly against the body
		if (current != null && this.hasAdjacentLog(current) && (!this.onGround() || this.horizontalCollision)) {
			this.resetFallDistance();
			return;
		}

		if (this.horizontalCollision || (!this.onGround() && this.getDeltaMovement().y > -0.20D)) {
			Direction detected = this.detectBestLogFace();
			this.setClimbFace(detected);
			if (detected != null) {
				this.resetFallDistance();
			}
		} else {
			this.setClimbFace(null);
		}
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
		AABB box = this.getBoundingBox();
		double probe = 0.14D;
		double shrink = 0.12D;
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
			return false;
		}

		Level level = this.level();
		int x0 = Mth.floor(logProbe.minX);
		int y0 = Mth.floor(logProbe.minY);
		int z0 = Mth.floor(logProbe.minZ);
		int x1 = Mth.floor(logProbe.maxX);
		int y1 = Mth.floor(logProbe.maxY);
		int z1 = Mth.floor(logProbe.maxZ);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					cursor.set(x, y, z);
					BlockState state = level.getBlockState(cursor);
					if (state.is(BlockTags.LOGS) && !state.getCollisionShape(level, cursor).isEmpty()) {
						return true;
					}
				}
			}
		}
		return false;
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
		private @Nullable BlockPos standBase;
		private @Nullable Direction climbDir;
		private double targetClimbY;
		private double ceilingDirX;
		private double ceilingDirZ;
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
				case CEILING_CRAWL -> this.phaseTicks < this.ceilingDuration && this.mob.hasCeilingAbove();
				case PERCH -> this.phaseTicks < this.perchDuration && this.mob.hasAdjacentLog(this.climbDir);
				case CLIMB_DOWN -> this.phaseTicks < 360 && !this.mob.onGround() && this.mob.hasAdjacentLog(this.climbDir);
			};
		}

		@Override
		public void start() {
			this.phase = Phase.APPROACH;
			this.phaseTicks = 0;
			this.stuckTicks = 0;
			this.lastProgressPos = this.mob.position();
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
			this.mob.setClimbDescending(false);
			this.faceIntoTrunk(this.climbDir);

			// Check if ceiling / overhanging canopy leaves / branch directly above would allow upside-down ceiling crawl!
			boolean ceilingOverhead = this.mob.hasCeilingAbove();
			boolean reachedHeight = this.mob.getY() >= this.targetClimbY;

			if (ceilingOverhead && !this.mob.onGround()) {
				// Enthusiastically transition onto the underside of branches/canopy/ceilings to crawl upside-down!
				if (this.tryEnterCeilingCrawl()) {
					return;
				}
				if (this.mob.hasAdjacentLog(this.climbDir)) {
					this.enterPerch();
					return;
				}
			}

			if (reachedHeight && this.mob.hasAdjacentLog(this.climbDir) && !this.mob.onGround()) {
				this.enterPerch();
				return;
			}

			// Check if we're still adjacent to the wooden trunk (or stepping onto it during initial latch)
			boolean onLog = this.mob.hasAdjacentLog(this.climbDir);
			if (!onLog && this.phaseTicks > 24) {
				this.stuckTicks = 99;
				return;
			}

			if (onLog) {
				this.mob.setClimbFace(this.climbDir);
				this.mob.resetFallDistance();
			}

			// Press straight into the wooden log center and ascend smoothly up to ANY trunk height!
			double pushX;
			double pushZ;
			if (onLog) {
				pushX = this.climbDir.getStepX() * 0.08D;
				pushZ = this.climbDir.getStepZ() * 0.08D;
			} else {
				double toLogX = (this.trunkBase.getX() + 0.5D) - this.mob.getX();
				double toLogZ = (this.trunkBase.getZ() + 0.5D) - this.mob.getZ();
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

		private boolean tryEnterCeilingCrawl() {
			if (this.climbDir == null) {
				return false;
			}
			Level level = this.mob.level();
			BlockPos cur = this.mob.blockPosition();
			// Prefer crawling outward away from the trunk under canopy/ceiling blocks
			Direction outward = this.climbDir.getOpposite();
			Direction[] candidates = { outward, outward.getClockWise(), outward.getCounterClockWise() };
			for (Direction d : candidates) {
				BlockPos next = cur.relative(d);
				BlockPos ceil = next.above();
				if (level.getBlockState(next).getCollisionShape(level, next).isEmpty()
					&& !level.getBlockState(ceil).getCollisionShape(level, ceil).isEmpty()) {
					this.phase = Phase.CEILING_CRAWL;
					this.phaseTicks = 0;
					this.ceilingDuration = 55 + this.mob.getRandom().nextInt(65);
					this.ceilingDirX = d.getStepX();
					this.ceilingDirZ = d.getStepZ();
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
			this.mob.setClimbFace(Direction.UP);
			this.mob.setPerchedOnTrunk(true);
			this.mob.resetFallDistance();

			// First half: scuttle outward upside-down under ceiling/branches; second half: scuttle back toward trunk to descend!
			boolean returningToTrunk = this.phaseTicks > (this.ceilingDuration * 2) / 3;
			double dirX = returningToTrunk ? -this.ceilingDirX : this.ceilingDirX;
			double dirZ = returningToTrunk ? -this.ceilingDirZ : this.ceilingDirZ;

			// Brief upside-down pause in the middle to hang and look around!
			boolean pausingUpsideDown = this.phaseTicks > this.ceilingDuration / 3 && this.phaseTicks <= (this.ceilingDuration * 2) / 3;
			if (pausingUpsideDown) {
				this.mob.setDeltaMovement(0.0D, 0.04D, 0.0D);
				return;
			}

			// Check if ceiling continues ahead; if edge is reached, turn around back toward trunk
			BlockPos ahead = BlockPos.containing(this.mob.getX() + dirX * 0.55D, this.mob.getY(), this.mob.getZ() + dirZ * 0.55D);
			BlockPos ceilAhead = ahead.above();
			Level level = this.mob.level();
			boolean hasCeilAhead = !level.getBlockState(ceilAhead).getCollisionShape(level, ceilAhead).isEmpty();
			boolean openAhead = level.getBlockState(ahead).getCollisionShape(level, ahead).isEmpty();

			if (!returningToTrunk && (!hasCeilAhead || !openAhead)) {
				this.phaseTicks = Math.max(this.phaseTicks, (this.ceilingDuration * 2) / 3 + 1);
				this.mob.setDeltaMovement(0.0D, 0.04D, 0.0D);
				return;
			}

			// Reached back against the trunk while returning — seamlessly transition to head-first CLIMB_DOWN!
			if (returningToTrunk && this.climbDir != null && this.mob.hasAdjacentLog(this.climbDir)) {
				this.mob.setPerchedOnTrunk(false);
				this.mob.setClimbFace(this.climbDir);
				this.mob.setClimbDescending(true);
				this.phase = Phase.CLIMB_DOWN;
				this.phaseTicks = 0;
				return;
			}

			float yaw = (float) (Mth.atan2(dirZ, dirX) * Mth.RAD_TO_DEG) - 90.0F;
			this.mob.setYRot(yaw);
			this.mob.yBodyRot = yaw;
			this.mob.yHeadRot = yaw;
			// Small upward bias keeps feet firmly pressed against the underside of the ceiling block
			this.mob.setDeltaMovement(dirX * 0.095D, 0.04D, dirZ * 0.095D);
		}

		private void enterPerch() {
			this.phase = Phase.PERCH;
			this.phaseTicks = 0;
			this.perchDuration = 35 + this.mob.getRandom().nextInt(45);
			this.mob.setClimbDescending(false);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setPerchedOnTrunk(true);
			this.mob.setDeltaMovement(Vec3.ZERO);
		}

		private void tickPerch() {
			this.mob.getNavigation().stop();
			this.faceIntoTrunk(this.climbDir);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setDeltaMovement(Vec3.ZERO);
			this.mob.resetFallDistance();

			if (this.phaseTicks >= this.perchDuration) {
				this.mob.setPerchedOnTrunk(false);
				this.mob.setClimbDescending(true);
				this.phase = Phase.CLIMB_DOWN;
				this.phaseTicks = 0;
			}
		}

		private void tickClimbDown() {
			this.mob.getNavigation().stop();
			this.faceIntoTrunk(this.climbDir);
			this.mob.setClimbFace(this.climbDir);
			this.mob.setClimbDescending(true);
			this.mob.resetFallDistance();
			// Crawl smoothly head-first back down the trunk toward the ground from ANY height!
			double pushX = this.climbDir.getStepX() * 0.07D;
			double pushZ = this.climbDir.getStepZ() * 0.07D;
			this.mob.setDeltaMovement(pushX, -0.115D, pushZ);
		}

		private void faceIntoTrunk(final Direction dir) {
			float wallYaw = dir.toYRot();
			this.mob.setYRot(wallYaw);
			this.mob.yBodyRot = wallYaw;
			this.mob.yHeadRot = wallYaw;
		}

		@Override
		public void stop() {
			this.mob.setPerchedOnTrunk(false);
			this.mob.setClimbDescending(false);
			this.mob.getNavigation().stop();
			if (this.mob.onGround() || this.mob.isClimbingCeiling()) {
				this.mob.setClimbFace(null);
			}
			this.trunkBase = null;
			this.standBase = null;
			this.climbDir = null;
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
