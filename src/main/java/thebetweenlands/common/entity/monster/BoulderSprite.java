package thebetweenlands.common.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import java.util.EnumSet;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jetbrains.annotations.Nullable;
import thebetweenlands.api.entity.EntityWithLootMultiplier;
import thebetweenlands.common.entity.BLEntity;
import thebetweenlands.common.registries.AdvancementCriteriaRegistry;
import thebetweenlands.common.registries.SoundRegistry;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

public class BoulderSprite extends Monster implements BLEntity, IEntityWithComplexSpawn, EntityWithLootMultiplier {
	public static final byte EVENT_STEP = 40;

	private static final ResourceLocation ROLLING_ATTACK_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("thebetweenlands", "rolling_attack");
	private static final EntityDataAccessor<Float> ROLL_SPEED = SynchedEntityData.defineId(BoulderSprite.class, EntityDataSerializers.FLOAT);

	protected boolean isAiHiding = false;

	private float prevRollAnimationInAirWeight = 0.0F;
	private float prevRollAnimation = 0.0F;
	private float prevRollAnimationWeight = 0.0F;
	private float rollAnimationInAirWeight = 0.0F;
	private float rollAnimationSpeed = 0.0F;
	private float rollAnimation = 0.0F;
	private float rollAnimationWeight = 0.0F;

	private boolean rollSoundPlayed = false;

	protected double rollingSpeed = 0;
	protected int rollingTicks = 0;
	protected int rollingAccelerationTime = 0;
	protected int rollingDecelerationTime = 0;
	protected int rollingDuration = 0;
	protected Vec3 rollingDir = null;

	protected long stalactitesSeed = 0;
	protected int numStalactites = 0;
	protected int[] stalactiteHeights = new int[0];

	public BoulderSprite(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 10;
		this.setStalactitesSeed(level.getRandom().nextLong());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ROLL_SPEED, 0.0F);
	}

	public static AttributeSupplier.Builder registerAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 50.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.2D)
			.add(Attributes.FOLLOW_RANGE, 28.0D)
			.add(Attributes.ATTACK_DAMAGE, 4.0D)
			.add(Attributes.STEP_HEIGHT, 1.1D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new RollFromHideoutGoal(this));
		this.goalSelector.addGoal(3, new FindHideoutGoal(this));
		this.goalSelector.addGoal(4, new BoulderSpriteRollGoal(this));
		this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.9D));
		this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	protected void setStalactitesSeed(long seed) {
		this.stalactitesSeed = seed;

		Random seededRng = new Random();
		seededRng.setSeed(this.stalactitesSeed);

		if (seededRng.nextInt(2) == 0) {
			this.numStalactites = 2 + seededRng.nextInt(5);
		} else {
			this.numStalactites = 0;
		}

		this.stalactiteHeights = new int[this.numStalactites];
		for (int i = 0; i < this.numStalactites; i++) {
			this.stalactiteHeights[i] = 1 + seededRng.nextInt(3);
		}
	}

	public long getStalactitesSeed() {
		return this.stalactitesSeed;
	}

	public int getNumStalactites() {
		return this.numStalactites;
	}

	public int[] getStalactiteHeights() {
		return this.stalactiteHeights;
	}

	@Override
	public void writeSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
		buffer.writeLong(this.stalactitesSeed);
	}

	@Override
	public void readSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
		this.setStalactitesSeed(buffer.readLong());
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);

		tag.putDouble("rollingSpeed", this.rollingSpeed);
		tag.putInt("rollingTicks", this.rollingTicks);
		tag.putInt("rollingAccelerationTime", this.rollingAccelerationTime);
		tag.putInt("rollingDecelerationTime", this.rollingDecelerationTime);
		tag.putInt("rollingDuration", this.rollingDuration);

		if (this.rollingDir != null) {
			tag.putDouble("rollingDirX", this.rollingDir.x);
			tag.putDouble("rollingDirY", this.rollingDir.y);
			tag.putDouble("rollingDirZ", this.rollingDir.z);
		}

		tag.putLong("stalactitesSeed", this.stalactitesSeed);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);

		this.rollingSpeed = tag.getDouble("rollingSpeed");
		this.rollingTicks = tag.getInt("rollingTicks");
		this.rollingAccelerationTime = tag.getInt("rollingAccelerationTime");
		this.rollingDecelerationTime = tag.getInt("rollingDecelerationTime");
		this.rollingDuration = tag.getInt("rollingDuration");

		if (tag.contains("rollingDirX")) {
			this.rollingDir = new Vec3(tag.getDouble("rollingDirX"), tag.getDouble("rollingDirY"), tag.getDouble("rollingDirZ"));
		}

		this.setStalactitesSeed(tag.getLong("stalactitesSeed"));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundRegistry.BOULDER_SPRITE_LIVING.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundRegistry.BOULDER_SPRITE_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundRegistry.BOULDER_SPRITE_DEATH.get();
	}

	protected void playRollSound() {
		this.playSound(SoundRegistry.BOULDER_SPRITE_ROLL.get(), this.getSoundVolume(), this.getVoicePitch());
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		if (!this.isRolling()) {
			this.playSound(SoundEvents.STONE_HIT, 0.6F, 1.0F);
		} else {
			this.playSound(SoundEvents.STONE_HIT, 0.35F, 1.0F);
			this.playSound(SoundEvents.GRAVEL_BREAK, 0.08F, 1.0F);
		}

		this.level().broadcastEntityEvent(this, EVENT_STEP);
	}

	@Override
	public void handleEntityEvent(byte id) {
		super.handleEntityEvent(id);

		if (id == EVENT_STEP) {
			BlockState state = this.level().getBlockState(this.blockPosition());
			if (!state.isAir()) {
				for (int i = 0; i < 24; i++) {
					double dx = this.getRandom().nextDouble() - 0.5D;
					double dy = this.getRandom().nextDouble();
					double dz = this.getRandom().nextDouble() - 0.5D;
					this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state),
						this.getX() + this.getDeltaMovement().x + dx,
						this.getY() + this.getDeltaMovement().y + dy,
						this.getZ() + this.getDeltaMovement().z + dz,
						dx * 0.2D, dy * 0.2D, dz * 0.2D);
				}
			}
		}
	}

	@Nullable
	@Override
	public Map<String, Float> getLootModifiers(@Nullable net.minecraft.world.level.storage.loot.LootContext context, boolean isEntityProperty) {
		int stalactiteBlocks = IntStream.of(this.stalactiteHeights).sum();
		return Map.of(
			"stalactites", (float) this.numStalactites,
			"stalactite_blocks", (float) stalactiteBlocks);
	}

	@Override
	public void knockback(double strength, double x, double z) {
		// 滚石不会被击退
	}

	@Override
	public boolean isPushable() {
		return !this.isRolling();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) {
			return false;
		}

		if (source.getEntity() instanceof LivingEntity attacker) {
			ItemStack stack = attacker.getMainHandItem();
			if (!stack.isEmpty() && stack.getItem() instanceof PickaxeItem) {
				amount *= 3.0F;
			}
		}

		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		return super.doHurtTarget(target);
	}

	public void startRolling(int duration, int accelerationTime, int decelerationTime, Vec3 dir, double rollingSpeed) {
		this.rollingTicks = duration;
		this.rollingAccelerationTime = accelerationTime;
		this.rollingDecelerationTime = decelerationTime;
		this.rollingDuration = duration;
		this.rollingDir = dir;
		this.rollingSpeed = rollingSpeed + 1.5D;
	}

	public int getRollingTicks() {
		return this.rollingTicks;
	}

	public void stopRolling() {
		this.rollingTicks = Math.min(this.rollingDecelerationTime, this.rollingTicks);
	}

	public boolean isRolling() {
		return this.entityData.get(ROLL_SPEED) > 0.04F;
	}

	public void setRollSpeed(float speed) {
		this.rollAnimationSpeed = speed;
	}

	@Override
	public void tick() {
		this.updateHiding();
		super.tick();

		if (!this.level().isClientSide()) {
			double horizSpeed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);

			if (horizSpeed > 0.05D) {
				this.entityData.set(ROLL_SPEED, (float) Math.min(1.0D, 0.05D + (horizSpeed - 0.05D) * 1.5D));
				if (!this.rollSoundPlayed) {
					this.playRollSound();
				}
				this.rollSoundPlayed = true;
			} else {
				this.entityData.set(ROLL_SPEED, 0.0F);
				this.rollSoundPlayed = false;
			}

			AttributeInstance attackAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE);

			if (this.isRolling() && attackAttribute != null) {
				if (this.horizontalCollision) {
					this.bumpWallFromMotion();
				}

				attackAttribute.removeModifier(ROLLING_ATTACK_MODIFIER_ID);
				attackAttribute.addTransientModifier(new AttributeModifier(ROLLING_ATTACK_MODIFIER_ID,
					Math.min(Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z) * 20.0F, 10.0F),
					AttributeModifier.Operation.ADD_VALUE));

				Vec3 motionDir = new Vec3(this.getDeltaMovement().x, 0, this.getDeltaMovement().z).normalize();
				List<Entity> collidingEntities = this.level().getEntities(this,
					this.getBoundingBox().inflate(0.35D, 0, 0.35D),
					e -> e != this && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && e.isPickable());

				for (Entity collidingEntity : collidingEntities) {
					if (collidingEntity.invulnerableTime <= 0) {
						double dot = motionDir.dot(collidingEntity.position().subtract(this.position()));
						if (dot >= -0.5D && dot <= this.getBbWidth() * 0.5D) {
							if (this.doHurtTarget(collidingEntity) && collidingEntity instanceof LivingEntity living) {
								living.knockback(3.0F, -this.getDeltaMovement().x, -this.getDeltaMovement().z);

								if (collidingEntity instanceof ServerPlayer player) {
									AdvancementCriteriaRegistry.ROLLED_OVER_BY_BOULDER_SPRITE.get().trigger(player);
								}
							}
						}
					}
				}
			} else if (attackAttribute != null) {
				attackAttribute.removeModifier(ROLLING_ATTACK_MODIFIER_ID);
			}

			if (this.rollingTicks > 0 && this.rollingDir != null) {
				double speed;

				if (this.rollingDuration - this.rollingTicks < this.rollingAccelerationTime) {
					speed = 0.5D + (this.rollingSpeed - 0.5D) / this.rollingAccelerationTime * (this.rollingDuration - this.rollingTicks);
				} else if (this.rollingTicks < this.rollingDecelerationTime) {
					speed = 0.5D + (this.rollingSpeed - 0.5D) / this.rollingDecelerationTime * this.rollingTicks;
				} else {
					speed = this.rollingSpeed;
				}

				this.getMoveControl().setWantedPosition(this.getX() + this.rollingDir.x, this.getY(), this.getZ() + this.rollingDir.z, speed);

				this.rollingTicks--;
			}
		} else {
			if (this.isAlive() && this.isRolling()) {
				this.setRollSpeed(this.entityData.get(ROLL_SPEED));
			}

			this.updateRollAnimationState();

			if (this.onGround()) {
				double particleTiming = 0.75D;
				if (this.prevRollAnimation % 1 < particleTiming && this.rollAnimation % 1 >= particleTiming) {
					BlockPos posBelow = this.blockPosition().below();
					BlockState stateBelow = this.level().getBlockState(posBelow);
					if (!stateBelow.isAir()) {
						for (int i = 0; i < 28; i++) {
							double dx = this.getRandom().nextDouble() - 0.5D;
							double dz = this.getRandom().nextDouble() - 0.5D;
							this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, stateBelow),
								this.getX() + this.getDeltaMovement().x + dx, this.getY() - 0.2D, this.getZ() + this.getDeltaMovement().z + dz,
								dx * 0.3D, 0.3D, dz * 0.3D);
						}
					}
				}
			}
		}
	}

	private void bumpWallFromMotion() {
		if (!this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
			this.stopRolling();
			return;
		}

		Vec3 motion = this.getDeltaMovement();
		BlockPos base = this.blockPosition();

		for (int so = -1; so <= 1; so++) {
			for (int yo = 0; yo <= 1; yo++) {
				BlockPos pos = base.offset(
					motion.x > 0 ? 1 : motion.x < 0 ? -1 : 0,
					yo,
					motion.z > 0 ? 1 : motion.z < 0 ? -1 : 0).offset(
					motion.x == 0 ? so : 0, 0, motion.z == 0 ? so : 0);

				BlockState hitState = this.level().getBlockState(pos);
				float hardness = hitState.getDestroySpeed(this.level(), pos);

				if (!hitState.isAir() && hardness >= 0 && hardness <= 2.5F && this.getRandom().nextInt(yo + so + 2) == 0) {
					if (!this.level().isClientSide()) {
						this.level().destroyBlock(pos, false, this);
					}
				}
			}
		}

		this.stopRolling();
	}

	protected void updateRollAnimationState() {
		this.prevRollAnimationInAirWeight = this.rollAnimationInAirWeight;
		this.prevRollAnimation = this.rollAnimation;
		this.prevRollAnimationWeight = this.rollAnimationWeight;

		if (this.rollAnimationSpeed > 0) {
			if (!this.onGround()) {
				this.rollAnimationInAirWeight = Math.min(1, this.rollAnimationInAirWeight + 0.2F);
			} else {
				this.rollAnimationInAirWeight = Math.max(0, this.rollAnimationInAirWeight - 0.2F);
			}

			if (this.rollAnimationSpeed < 0.04F) {
				double p = this.rollAnimation % 1;
				double incr = Math.pow((1 - (this.rollAnimation % 1)) * this.rollAnimationSpeed, 0.65D);
				this.rollAnimation += incr;
				this.rollAnimationWeight = (float) Math.max(0, this.rollAnimationWeight - incr / (1 - (this.rollAnimation % 1)) / 4);
				if (this.rollAnimation % 1 < p) {
					this.prevRollAnimation = this.rollAnimation = 0;
					this.prevRollAnimationWeight = this.rollAnimationWeight = 0;
					this.rollAnimationSpeed = 0;
					this.rollAnimationInAirWeight = 0;
				}
			} else {
				this.rollAnimation += this.rollAnimationSpeed;
				this.rollAnimationWeight = Math.min(1, this.rollAnimationWeight + 0.1F);
				this.rollAnimationSpeed *= 0.5F;
			}
		}
	}

	public float getRollAnimation(float partialTicks) {
		return this.prevRollAnimation + (this.rollAnimation - this.prevRollAnimation) * partialTicks;
	}

	public float getRollAnimationWeight(float partialTicks) {
		return this.prevRollAnimationWeight + (this.rollAnimationWeight - this.prevRollAnimationWeight) * partialTicks;
	}

	public float getRollAnimationInAirWeight(float partialTicks) {
		return this.prevRollAnimationInAirWeight + (this.rollAnimationInAirWeight - this.prevRollAnimationInAirWeight) * partialTicks;
	}

	public boolean isHiddenOrInWall() {
		return this.isAiHiding || this.isInWall();
	}

	public static class BoulderSpriteRollGoal extends Goal {
		protected final BoulderSprite entity;

		protected int cooldown = 18;
		protected Vec3 rollDir;

		public BoulderSpriteRollGoal(BoulderSprite entity) {
			this.entity = entity;
			this.setFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.cooldown-- <= 0) {
				return this.entity.isAlive()
					&& this.entity.getTarget() != null
					&& this.entity.getRollingTicks() <= 0
					&& this.entity.onGround()
					&& this.entity.getTarget().isAlive()
					&& this.entity.getSensing().hasLineOfSight(this.entity.getTarget());
			}
			return false;
		}

		@Override
		public void start() {
			LivingEntity target = this.entity.getTarget();
			if (target != null) {
				this.rollDir = new Vec3(target.getX() - this.entity.getX(), 0, target.getZ() - this.entity.getZ()).normalize();
				this.entity.startRolling(160, 35, 15, this.rollDir, 1.8D);
			}
		}

		@Override
		public void stop() {
			this.cooldown = 20 + this.entity.getRandom().nextInt(26);
		}

		@Override
		public boolean canContinueToUse() {
			// 滚动期间占住移动任务
			if (this.entity.getRollingTicks() > 0) {
				LivingEntity target = this.entity.getTarget();
				if (target != null && this.rollDir != null) {
					double overshoot = this.rollDir.dot(new Vec3(this.entity.getX() - target.getX(), 0, this.entity.getZ() - target.getZ()));
					if (overshoot >= 2) {
						this.entity.stopRolling();
					}
				}
				return true;
			}
			return false;
		}
	}

	// 巢穴：找个实心方块钻进去，躲着等猎物
	@javax.annotation.Nullable
	protected BlockPos hideout = null;

	@javax.annotation.Nullable
	protected Direction hideoutEntrance = null;

	public void setHideout(@javax.annotation.Nullable BlockPos pos) {
		this.hideout = pos;
	}

	@javax.annotation.Nullable
	public BlockPos getHideout() {
		return this.hideout;
	}

	public void setHideoutEntrance(@javax.annotation.Nullable Direction entrance) {
		this.hideoutEntrance = entrance;
	}

	@javax.annotation.Nullable
	public Direction getHideoutEntrance() {
		return this.hideoutEntrance;
	}

	protected boolean isValidHideoutBlock(BlockPos pos) {
		BlockState state = this.level().getBlockState(pos);
		return !state.isAir() && state.isSolid();
	}

	private void updateHiding() {
		this.noPhysics = this.isAiHiding;
		this.setInvisible(this.isAiHiding);
	}

	protected static class FindHideoutGoal extends Goal {
		private final BoulderSprite sprite;
		private int cooldown;

		public FindHideoutGoal(BoulderSprite sprite) {
			this.sprite = sprite;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.sprite.isAiHiding) {
				return false;
			}

			if (--this.cooldown > 0) {
				return false;
			}

			this.cooldown = 40;

			return this.sprite.getRandom().nextInt(10) == 0 && this.findHideout();
		}

		private boolean findHideout() {
			BlockPos origin = this.sprite.blockPosition();

			for (int i = 0; i < 32; i++) {
				BlockPos pos = origin.offset(this.sprite.getRandom().nextInt(16) - 8, this.sprite.getRandom().nextInt(3) - 1, this.sprite.getRandom().nextInt(16) - 8);

				if (!this.sprite.isValidHideoutBlock(pos)) {
					continue;
				}

				for (Direction dir : Direction.Plane.HORIZONTAL) {
					if (this.sprite.level().isEmptyBlock(pos.relative(dir))) {
						this.sprite.setHideout(pos);
						this.sprite.setHideoutEntrance(dir.getOpposite());
						return true;
					}
				}
			}

			return false;
		}

		@Override
		public void tick() {
			BlockPos target = this.sprite.getHideout();

			if (target == null) {
				return;
			}

			if (this.sprite.position().distanceToSqr(Vec3.atCenterOf(target)) <= 0.5D) {
				this.sprite.isAiHiding = true;
				return;
			}

			this.sprite.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 1.0D);
		}

		@Override
		public boolean canContinueToUse() {
			return !this.sprite.isAiHiding && this.sprite.getHideout() != null;
		}

		@Override
		public void stop() {
			if (!this.sprite.isAiHiding) {
				this.sprite.setHideout(null);
			}
		}
	}

	protected static class RollFromHideoutGoal extends Goal {
		private final BoulderSprite sprite;

		public RollFromHideoutGoal(BoulderSprite sprite) {
			this.sprite = sprite;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return this.sprite.isAiHiding && this.sprite.getTarget() != null && this.sprite.getRandom().nextInt(10) == 0;
		}

		@Override
		public void start() {
			LivingEntity target = this.sprite.getTarget();

			if (target == null) {
				return;
			}

			Vec3 dir = new Vec3(target.getX() - this.sprite.getX(), 0, target.getZ() - this.sprite.getZ()).normalize();

			this.sprite.isAiHiding = false;
			this.sprite.setHideout(null);
			this.sprite.startRolling(80, 10, 10, dir, 1.0D);
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}
	}

}
