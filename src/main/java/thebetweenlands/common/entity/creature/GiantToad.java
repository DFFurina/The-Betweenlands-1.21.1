package thebetweenlands.common.entity.creature;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import thebetweenlands.api.entity.RingOfGatheringMinion;
import thebetweenlands.client.model.ControlledAnimation;
import thebetweenlands.common.entity.BLEntity;
import thebetweenlands.common.registries.ItemRegistry;
import thebetweenlands.common.registries.SoundRegistry;

import java.util.List;
import java.util.UUID;

public class GiantToad extends TamableAnimal implements BLEntity, RingOfGatheringMinion {
	private static final EntityDataAccessor<Byte> DW_SWIM_STROKE = SynchedEntityData.defineId(GiantToad.class, EntityDataSerializers.BYTE);

	private int temper = 0;
	private int ticksOnGround = 0;
	private int strokeTicks = 0;
	private boolean prevOnGround;

	public final ControlledAnimation leapingAnim = new ControlledAnimation(4);
	public final ControlledAnimation swimmingAnim = new ControlledAnimation(8);
	public final ControlledAnimation waterStanceAnim = new ControlledAnimation(4);

	public GiantToad(EntityType<? extends TamableAnimal> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.xpReward = 8;
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new AmphibiousPathNavigation(this, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DW_SWIM_STROKE, (byte) 0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.0D));
		this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D, 40));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	public static AttributeSupplier.Builder registerAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MOVEMENT_SPEED, 0.05D)
			.add(Attributes.MAX_HEALTH, 60.0D)
			.add(Attributes.ATTACK_DAMAGE, 4.0D)
			.add(Attributes.STEP_HEIGHT, 1.0D);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("temper", this.temper);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.temper = tag.getInt("temper");
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ItemRegistry.DRAGONFLY_WING.get());
	}

	@Override
	public void tick() {
		this.prevOnGround = this.onGround();
		super.tick();

		if (this.onGround()) {
			this.ticksOnGround++;
		} else {
			this.ticksOnGround = 0;
		}

		if (!this.level().isClientSide()) {
			if (this.strokeTicks > 0) {
				this.strokeTicks--;
				this.entityData.set(DW_SWIM_STROKE, (byte) 1);
			} else {
				this.entityData.set(DW_SWIM_STROKE, (byte) 0);
			}

			if (this.getRandom().nextInt(900) == 0 && this.deathTime == 0) {
				this.heal(1.0F);
			}
			this.setAirSupply(20);
			this.pathMovement();

			if (this.isVehicle() && this.getControllingPassenger() instanceof LivingEntity rider) {
				this.attackRiderTargets(rider);
			}
		} else {
			this.updateAnimations();
		}
	}

	private void pathMovement() {
		Path path = this.getNavigation().getPath();
		if (path == null || path.isDone() || this.isImmobile()) {
			return;
		}
		int index = path.getNextNodeIndex();
		if (index >= path.getNodeCount()) {
			return;
		}
		Node nextHopSpot = path.getNode(index);
		float x = (float) (nextHopSpot.x - this.getX());
		float z = (float) (nextHopSpot.z - this.getZ());
		float angle = (float) Math.atan2(z, x);
		float distance = (float) Math.sqrt(x * x + z * z);

		if (this.isInWater()) {
			if (distance > 1.0F) {
				if (this.strokeTicks == 0) {
					double speedMultiplier = Math.min(distance, 4.0F) / 4.0F * 0.8F + 0.2F;
					this.setDeltaMovement(this.getDeltaMovement().add(speedMultiplier * 0.8F * Mth.cos(angle), 0.0D, speedMultiplier * 0.8F * Mth.sin(angle)));
					this.hurtMarked = true;
					this.level().broadcastEntityEvent(this, (byte) 8);
					this.strokeTicks = 40;
				} else if (this.horizontalCollision) {
					this.setDeltaMovement(this.getDeltaMovement().add(0.01D * Mth.cos(angle), 0.0D, 0.01D * Mth.sin(angle)));
				}
			} else {
				path.advance();
			}
		} else if (this.onGround()) {
			if (distance > 1.0F) {
				if (this.ticksOnGround > 20) {
					double speedMultiplier = Math.min(distance, 2.0F) / 2.0F * 0.8F + 0.2F;
					this.setDeltaMovement(this.getDeltaMovement().add(
						speedMultiplier * 0.5D * Mth.cos(angle),
						speedMultiplier * 0.6D + Mth.clamp((nextHopSpot.y - this.getY()) / 6.0D, 0.0D, 0.3D),
						speedMultiplier * 0.5D * Mth.sin(angle)));
					this.hurtMarked = true;
				} else if (this.horizontalCollision) {
					this.setDeltaMovement(this.getDeltaMovement().add(0.01D * Mth.cos(angle), 0.0D, 0.01D * Mth.sin(angle)));
				}
			} else {
				path.advance();
			}
		}
	}

	private void attackRiderTargets(LivingEntity rider) {
		List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6D));
		LivingEntity closestTarget = null;
		float lastAngDiff = 0.0F;

		for (LivingEntity target : targets) {
			if (target.getLastHurtByMob() == rider || rider.getLastHurtByMob() == target) {
				float x = (float) (target.getX() - this.getX());
				float z = (float) (target.getZ() - this.getZ());
				float angle = (float) Math.atan2(z, x);
				float angDiff = Math.abs(this.getYRot() % 360.0F - (float) Math.toDegrees(angle) % 360.0F + 90) % 360.0F;
				float angDiffWrapped = Math.min(angDiff, Math.abs(360.0F - angDiff));

				// 只咬正前方 ±50 度内的目标
				if (angDiffWrapped <= 50 && (angDiffWrapped < lastAngDiff || closestTarget == null)) {
					closestTarget = target;
					lastAngDiff = angDiffWrapped;
				}
			}
		}

		if (closestTarget == null) {
			return;
		}

		float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
		if (!closestTarget.hurt(this.damageSources().mobAttack(rider), attackDamage)) {
			return;
		}

		boolean doesJump = true;
		if (this.getRandom().nextInt(35) == 0 && rider.doHurtTarget(closestTarget)) {
			doesJump = false;
		}

		float x = (float) (closestTarget.getX() - this.getX());
		float z = (float) (closestTarget.getZ() - this.getZ());

		if (doesJump && ((this.onGround() && this.ticksOnGround >= 5) || (this.isInWater() && this.strokeTicks == 0))) {
			float angle = (float) Math.atan2(z, x);
			if (!this.isInWater()) {
				this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.4D, 0.0D));
			}
			this.setDeltaMovement(this.getDeltaMovement().add(0.5D * Mth.cos(angle), 0.0D, 0.5D * Mth.sin(angle)));
			this.hurtMarked = true;
			if (this.isInWater()) {
				this.strokeTicks = 20;
				this.level().broadcastEntityEvent(this, (byte) 8);
			}
		}

		closestTarget.knockback(attackDamage / 2.5F, -x, -z);
	}

	private void updateAnimations() {
		this.waterStanceAnim.updateTimer();
		if (this.isInWater()) {
			this.waterStanceAnim.increaseTimer();
		} else {
			this.waterStanceAnim.decreaseTimer();
		}

		this.leapingAnim.updateTimer();
		if (this.isInWater() || this.onGround() || this.prevOnGround) {
			this.leapingAnim.decreaseTimer();
		} else {
			this.leapingAnim.increaseTimer();
		}

		this.swimmingAnim.updateTimer();
		if (this.entityData.get(DW_SWIM_STROKE) == 1) {
			if (this.strokeTicks < 20) {
				this.strokeTicks++;
			}
		} else {
			this.strokeTicks = 0;
		}

		if (this.isInWater() && this.entityData.get(DW_SWIM_STROKE) == 1 && this.strokeTicks < 12) {
			this.swimmingAnim.increaseTimer();
		} else {
			this.swimmingAnim.decreaseTimer();
		}
	}

	public float getLeapProgress(float partialTicks) {
		return this.leapingAnim.getAnimationProgressSinSqrt(partialTicks);
	}

	public float getSwimProgress(float partialTicks) {
		return Math.min((1F - (float) Math.pow(1 - this.swimmingAnim.getAnimationFraction(partialTicks), 2)) * 2.5F * this.swimmingAnim.getAnimationFraction(partialTicks), 1.0F);
	}

	public float getWaterStanceProgress(float partialTicks) {
		return this.waterStanceAnim.getAnimationProgressSinSqrt(partialTicks);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundRegistry.GIANT_TOAD_LIVING.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundRegistry.GIANT_TOAD_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundRegistry.GIANT_TOAD_DEATH.get();
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.FROG_STEP, 0.15F, 1.0F);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		boolean holdsWings = held.is(ItemRegistry.DRAGONFLY_WING.get());

		if (!this.isVehicle() && this.isTame() && (!holdsWings || this.getHealth() >= this.getMaxHealth()) && !player.isShiftKeyDown() && !this.level().isClientSide()) {
			player.startRiding(this);
			return InteractionResult.SUCCESS;
		}

		if (holdsWings) {
			if (!this.isTame()) {
				if (!this.level().isClientSide()) {
					this.temper += this.getRandom().nextInt(4) + 1;
					if (this.temper >= 30) {
						this.level().broadcastEntityEvent(this, (byte) 7);
						this.tame(player);
						this.temper = 0;
						this.setOrderedToSit(false);
					} else {
						this.level().broadcastEntityEvent(this, (byte) 6);
					}
					if (!player.getAbilities().instabuild) {
						held.shrink(1);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (this.getHealth() < this.getMaxHealth()) {
				if (!this.level().isClientSide()) {
					this.level().broadcastEntityEvent(this, (byte) 6);
					this.heal(4.0F);
					if (!player.getAbilities().instabuild) {
						held.shrink(1);
					}
				}
				return InteractionResult.SUCCESS;
			}
		}

		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isPushable() {
		return !this.isVehicle();
	}

	@Override
	public boolean hurt(DamageSource source, float damage) {
		Entity entity = source.getEntity();
		return !(this.isVehicle() && this.getControllingPassenger() != null && this.getControllingPassenger().equals(entity)) && super.hurt(source, damage);
	}

	@Override
	public boolean isImmobile() {
		return this.isVehicle() || super.isImmobile();
	}

	@Override
	public void travel(Vec3 travelVector) {
		if (!(this.isVehicle() && this.getControllingPassenger() instanceof LivingEntity rider)) {
			super.travel(travelVector);
			return;
		}

		this.setYRot(rider.getYRot());
		this.yRotO = rider.getYRot();
		this.setXRot(rider.getXRot() * 0.5F);
		this.yHeadRot = this.getYRot();
		this.yBodyRot = this.getYRot();

		float strafing = rider.xxa * 0.5F;
		float forward = rider.zza;

		if (forward <= 0.0F) {
			forward *= 0.25F;
		}

		boolean onWaterSurface = this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() + 1.0D, this.getZ())).liquid();
		float yaw = (float) Math.toRadians(this.getYRot() + 90);
		float yawSide = (float) Math.toRadians(this.getYRot());

		if (!this.isInWater() || !onWaterSurface) {
			if (this.onGround() && forward != 0.0F && !this.level().isClientSide() && this.ticksOnGround > 4) {
				this.setDeltaMovement(this.getDeltaMovement().add(
					forward / 1.5F * Mth.cos(yaw) + strafing / 2.0F * Mth.cos(yawSide),
					0.5D,
					forward / 1.5F * Mth.sin(yaw) + strafing / 2.0F * Mth.sin(yawSide)));
				this.hurtMarked = true;
			}
		} else {
			if (this.getDeltaMovement().y() < 0.0D && this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() + 0.9D, this.getZ())).liquid()) {
				this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.05D, 1.0D));
			}
			if (this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() + 1.1D, this.getZ())).liquid()) {
				this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.02D, 0.0D));
			}

			if (!this.level().isClientSide() && this.horizontalCollision) {
				this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.2D, 0.0D));
				this.strokeTicks = 0;
			}

			if (!this.level().isClientSide() && forward > 0.0F && this.strokeTicks == 0) {
				this.setDeltaMovement(this.getDeltaMovement().add(
					forward / 1.25F * Mth.cos(yaw) + strafing / 1.25F * Mth.cos(yawSide),
					0.0D,
					forward / 1.25F * Mth.sin(yaw) + strafing / 1.25F * Mth.sin(yawSide)));
				this.hurtMarked = true;
				this.level().broadcastEntityEvent(this, (byte) 8);
				this.strokeTicks = 20;
			}
		}

		if (!this.level().isClientSide() && forward > 0.0F) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.05D * Mth.cos(yaw), 0.0D, 0.05D * Mth.sin(yaw)));
		}

		super.travel(Vec3.ZERO);
	}

	private void spawnToadParticles(boolean isHeart) {
		for (int i = 0; i < 7; i++) {
			double dx = this.getRandom().nextGaussian() * 0.02D;
			double dy = this.getRandom().nextGaussian() * 0.02D;
			double dz = this.getRandom().nextGaussian() * 0.02D;
			this.level().addParticle(isHeart ? net.minecraft.core.particles.ParticleTypes.HEART : net.minecraft.core.particles.ParticleTypes.SMOKE,
				this.getX() + this.getRandom().nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(),
				this.getY() + 0.5D + this.getRandom().nextFloat() * this.getBbHeight(),
				this.getZ() + this.getRandom().nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(),
				dx, dy, dz);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 8) {
			this.strokeTicks = 0;
		} else if (id == 7) {
			this.spawnToadParticles(true);
		} else if (id == 6) {
			this.spawnToadParticles(false);
			this.playSound(SoundEvents.GENERIC_EAT, this.getSoundVolume(), this.getVoicePitch());
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Nullable
	@Override
	public LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengers().isEmpty();
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
		if (y < -6.0D) {
			super.checkFallDamage(y + 6.0D, onGround, state, pos);
		}
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob other) {
		return null;
	}

	@Override
	public CompoundTag returnToRing(UUID userId) {
		return this.saveWithoutId(new CompoundTag());
	}

	@Override
	public boolean returnFromRing(Entity user, CompoundTag tag) {
		double prevX = this.getX();
		double prevY = this.getY();
		double prevZ = this.getZ();
		float prevYaw = this.getYRot();
		float prevPitch = this.getXRot();
		this.load(tag);
		this.setPos(prevX, prevY, prevZ);
		this.setYRot(prevYaw);
		this.setXRot(prevPitch);
		if (!this.isAlive()) {
			this.setHealth(this.getMaxHealth());
		}
		this.level().addFreshEntity(this);
		return true;
	}

	@Override
	public boolean shouldReturnOnUnload(boolean isOwnerLoggedIn) {
		return RingOfGatheringMinion.super.shouldReturnOnUnload(isOwnerLoggedIn) && !this.isOrderedToSit();
	}

	@Nullable
	@Override
	public UUID getRingOwnerUUID() {
		return this.getOwnerUUID();
	}
}
