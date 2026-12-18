package thebetweenlands.common.entity;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.item.misc.GrapplingHookItem;
import thebetweenlands.common.registries.SoundRegistry;
import thebetweenlands.util.PlayerUtil;

public class EntityGrapplingHookNode extends Entity {
	private static final EntityDataAccessor<Integer> DW_PREV_NODE = SynchedEntityData.defineId(EntityGrapplingHookNode.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DW_NEXT_NODE = SynchedEntityData.defineId(EntityGrapplingHookNode.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DW_CURRENT_ROPE_LENGTH = SynchedEntityData.defineId(EntityGrapplingHookNode.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> DW_ATTACHED = SynchedEntityData.defineId(EntityGrapplingHookNode.class, EntityDataSerializers.BOOLEAN);

	private UUID nextNodeUUID;
	private UUID prevNodeUUID;

	private int cachedPrevNodeDW = -1;
	private int cachedNextNodeDW = -1;

	private Entity cachedNextNodeEntity;
	private Entity cachedPrevNodeEntity;

	protected boolean isExtending = false;
	protected boolean climbing = false;

	protected double correctionX;
	protected double correctionY;
	protected double correctionZ;

	protected int pullCounter = 0;

	// 绳索段的节点数，只记录在承载节点上
	protected int nodeCount = 0;
	protected int maxNodeCount;

	protected Vec3 prevWeightPos;
	protected Vec3 weightPos;

	public EntityGrapplingHookNode(EntityType<? extends EntityGrapplingHookNode> type, Level level) {
		super(type, level);
	}

	public EntityGrapplingHookNode(EntityType<? extends EntityGrapplingHookNode> type, Level level, int nodeCount, int maxNodeCount) {
		this(type, level);
		this.nodeCount = nodeCount;
		this.maxNodeCount = maxNodeCount;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DW_PREV_NODE, -1);
		builder.define(DW_NEXT_NODE, -1);
		builder.define(DW_CURRENT_ROPE_LENGTH, this.getDefaultRopeLength());
		builder.define(DW_ATTACHED, false);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag compound) {
		this.setNextNodeUUID(compound.hasUUID("nextNodeUUID") ? compound.getUUID("nextNodeUUID") : null);
		this.setPreviousNodeUUID(compound.hasUUID("previousNodeUUID") ? compound.getUUID("previousNodeUUID") : null);

		if (compound.contains("ropeLength")) {
			this.setCurrentRopeLength(compound.getFloat("ropeLength"));
		} else {
			this.setCurrentRopeLength(this.getDefaultRopeLength());
		}

		this.nodeCount = compound.getInt("nodeCount");
		this.maxNodeCount = compound.getInt("maxNodeCount");
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag compound) {
		if (this.getNextNodeUUID() != null) {
			compound.putUUID("nextNodeUUID", this.getNextNodeUUID());
		}

		if (this.getPreviousNodeUUID() != null) {
			compound.putUUID("previousNodeUUID", this.getPreviousNodeUUID());
		}

		compound.putFloat("ropeLength", this.getCurrentRopeLength());
		compound.putInt("nodeCount", this.nodeCount);
		compound.putInt("maxNodeCount", this.maxNodeCount);
	}

	@Override
	public Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions dimensions, float partialTick) {
		return new Vec3(0.0D, 0.01D, 0.0D);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.tickCount < 2) {
			// 实体追踪器在前两 tick 会覆盖客户端位置，等它稳定下来再动
			return;
		}

		boolean attached = this.isAttached();

		if (!this.level().isClientSide()) {
			this.entityData.set(DW_ATTACHED, attached);
		}

		Entity nextNode;
		Entity prevNode;

		if (!this.level().isClientSide()) {
			nextNode = this.getNextNodeByUUID();
			prevNode = this.getPreviousNodeByUUID();

			if (nextNode != null && nextNode.getId() != this.cachedNextNodeDW) {
				this.entityData.set(DW_NEXT_NODE, nextNode.getId());
				this.cachedNextNodeDW = nextNode.getId();
			} else if (nextNode == null && this.cachedNextNodeDW != -1) {
				this.entityData.set(DW_NEXT_NODE, -1);
				this.cachedNextNodeDW = -1;
			}

			if (prevNode != null && prevNode.getId() != this.cachedPrevNodeDW) {
				this.entityData.set(DW_PREV_NODE, prevNode.getId());
				this.cachedPrevNodeDW = prevNode.getId();
			} else if (prevNode == null && this.cachedPrevNodeDW != -1) {
				this.entityData.set(DW_PREV_NODE, -1);
				this.cachedPrevNodeDW = -1;
			}
		} else {
			nextNode = this.getNextNodeClient();
			prevNode = this.getPreviousNodeClient();
		}

		if (!this.isMountNode() || prevNode == null) {
			this.setCurrentRopeLength(this.getDefaultRopeLength());
		}

		if (!this.level().isClientSide() && nextNode != null) {
			if (nextNode instanceof EntityGrapplingHookNode mountNode && mountNode.isMountNode()) {
				if (mountNode.isExtending && nextNode.getY() < this.getY() && nextNode.distanceTo(this) > this.getDefaultRopeLength() - 0.2D) {
					if (mountNode.nodeCount < mountNode.maxNodeCount) {
						Vec3 connection = this.getConnectionToNext();

						if (connection != null) {
							Vec3 newNodePos = mountNode.position().add(connection.scale(-0.5D)).add(0, 0.1D, 0);
							Vec3 rayStart = mountNode.position().add(0, mountNode.getBbHeight(), 0);

							BlockHitResult result = this.level().clip(new ClipContext(rayStart, newNodePos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

							if (result.getType() == HitResult.Type.BLOCK && result.getLocation().distanceToSqr(rayStart) < newNodePos.distanceToSqr(rayStart)) {
								newNodePos = result.getLocation().add(result.getLocation().subtract(this.position().add(0, this.getBbHeight(), 0)).normalize().scale(0.1D));
							}

							EntityGrapplingHookNode newNode = this.extendRope(mountNode, newNodePos.x, newNodePos.y, newNodePos.z);

							if (newNode != null) {
								newNode.setCurrentRopeLength((float) connection.length() / 4);
								this.setCurrentRopeLength((float) connection.length() / 4);

								if (mountNode.getCurrentRopeLength() < this.getDefaultRopeLength() - 0.05F) {
									mountNode.setCurrentRopeLength(0.05F);
								}
							}
						}
					} else {
						Entity controller = mountNode.getControllingPassenger();

						if (controller instanceof Player player) {
							player.displayClientMessage(Component.translatable("chat.grappling_hook.max_length"), true);
						}
					}
				}

				if (nextNode.position().distanceTo(new Vec3(this.getX(), this.getY() + this.getBbHeight() - nextNode.getBbHeight(), this.getZ())) > this.getMaxRopeLength()) {
					EntityGrapplingHookNode mountNodeOfChain = this.getMountNode();

					if (mountNodeOfChain != null) {
						Entity controller = mountNodeOfChain.getControllingPassenger();

						if (controller instanceof Player player) {
							player.displayClientMessage(Component.translatable("chat.grappling_hook.disconnected"), true);
						}

						if (controller instanceof LivingEntity living) {
							for (ItemStack stack : living.getHandSlots()) {
								if (!stack.isEmpty() && stack.getItem() instanceof GrapplingHookItem hook) {
									hook.onGrapplingHookRipped(stack, controller);
								}
							}
						}
					}

					this.setNextNode(null);
				}
			}
		}

		float friction = 1.0F;

		if (this.onGround() || this.horizontalCollision || this.verticalCollision) {
			friction = 0.5F;
		}

		this.setDeltaMovement(this.getDeltaMovement().scale(0.98D * friction));
		this.correctionX *= 0.5D * friction;
		this.correctionY *= 0.5D * friction;
		this.correctionZ *= 0.5D * friction;

		if (!attached) {
			this.updateInWaterStateAndDoWaterCurrentPushing();
			this.move(MoverType.SELF, new Vec3(this.getDeltaMovement().x + this.correctionX, this.getDeltaMovement().y + this.correctionY, this.getDeltaMovement().z + this.correctionZ));

			if (this.isAttached()) {
				this.playSound(SoundRegistry.ROPE_GRAB.get(), 0.6F, 0.8F + this.level().getRandom().nextFloat() * 0.3F);
			}
		}

		boolean isMovable = this.isMovable();

		if (isMovable && !this.climbing) {
			this.setDeltaMovement(this.getDeltaMovement().add(0, -0.08D, 0));
		}

		if (prevNode instanceof EntityGrapplingHookNode previous) {
			boolean isPullable = this.isPullable();

			if (isPullable && isMovable) {
				if (nextNode instanceof EntityGrapplingHookNode) {
					this.constrainMotion(previous, nextNode, 0.99D, 0.0D, 1.0D);
				}

				this.constrainMotion(previous, previous, 0.99D, -Double.MAX_VALUE, 0.1D);
			}

			Vec3 diff = previous.position().add(0, previous.getBbHeight(), 0).subtract(this.position().add(0, this.getBbHeight(), 0));

			if (diff.length() > this.getCurrentRopeLength()) {
				double correction = diff.length() - this.getCurrentRopeLength();
				Vec3 forceVec = diff.normalize().scale(correction * 0.5D);

				boolean isThisCorrectable = isPullable && isMovable;
				boolean isOtherCorrectable = previous.isPullable() && previous.isMovable();

				float factor = !isThisCorrectable || !isOtherCorrectable ? 2.0F : 1.0F;

				if (isThisCorrectable) {
					this.correctionX += forceVec.x * factor;
					this.correctionY += forceVec.y * factor;
					this.correctionZ += forceVec.z * factor;
				}

				if (isOtherCorrectable) {
					previous.correctionX += -forceVec.x * factor;
					previous.correctionY += -forceVec.y * factor;
					previous.correctionZ += -forceVec.z * factor;
				}
			}
		}

		this.hasImpulse = true;

		if (!this.isMovable()) {
			this.setDeltaMovement(Vec3.ZERO);
		}

		this.checkForEntityCollisions(prevNode, nextNode);

		if (this.level().isClientSide() && this.isMountNode()) {
			this.updateWeight();
		}

		this.climbing = false;

		Entity controller = this.getControllingPassenger();

		if (controller instanceof LivingEntity living) {
			this.handleControllerMovement(living);
		}

		boolean hasValidUser = false;

		if (controller != null && this.isMountNode()) {
			for (ItemStack stack : ((LivingEntity) controller).getHandSlots()) {
				if (!stack.isEmpty() && stack.getItem() instanceof GrapplingHookItem hook && hook.canRideGrapplingHook(stack, controller)) {
					hasValidUser = true;
					break;
				}
			}
		}

		if (!this.level().isClientSide() && (nextNode == null || (this.isMountNode() && (!hasValidUser || prevNode == null)))) {
			this.discard();
		}
	}

	protected void updateWeight() {
		final double weightRopeLength = 2.0D;

		Vec3 tether = this.position().add(0, this.getBbHeight(), 0);

		if (this.weightPos == null) {
			this.prevWeightPos = this.weightPos = tether.add(0, -weightRopeLength, 0);
		}

		this.prevWeightPos = this.weightPos;
		this.weightPos = this.weightPos.add(0, -0.5D, 0);

		if (this.weightPos.distanceTo(tether) > weightRopeLength) {
			this.weightPos = tether.add(this.weightPos.subtract(tether).normalize().scale(weightRopeLength));
		}
	}

	protected void constrainMotion(Entity parentNode, Entity constraintNode, double ropeFriction, double constraintMin, double constraintDampening) {
		Vec3 nextPoint = new Vec3(this.getX() + this.getDeltaMovement().x - parentNode.getDeltaMovement().x, this.getY() + this.getBbHeight() + this.getDeltaMovement().y - parentNode.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z - parentNode.getDeltaMovement().z);
		Vec3 tetherPoint = new Vec3(constraintNode.getX(), constraintNode.getY() + constraintNode.getBbHeight(), constraintNode.getZ());
		float currentRopeLength = this.getCurrentRopeLength();

		if (tetherPoint.distanceTo(nextPoint) >= currentRopeLength) {
			Vec3 constrainedPoint = nextPoint.subtract(tetherPoint).normalize();
			constrainedPoint = constrainedPoint.scale(currentRopeLength).add(tetherPoint.x, tetherPoint.y, tetherPoint.z);

			Vec3 fwd = tetherPoint.subtract(constrainedPoint).normalize();
			Vec3 relMotion = new Vec3(this.getDeltaMovement().x - parentNode.getDeltaMovement().x, this.getDeltaMovement().y - parentNode.getDeltaMovement().y, this.getDeltaMovement().z - parentNode.getDeltaMovement().z);

			Vec3 side = fwd.cross(new Vec3(0, 1, 0)).normalize();
			Vec3 up = side.cross(fwd).normalize();

			Vec3 newMotion = side.scale(side.dot(relMotion)).add(up.scale(up.dot(relMotion))).add(fwd.scale(Math.max(constraintMin, fwd.dot(relMotion) * constraintDampening)));

			this.setDeltaMovement(new Vec3(parentNode.getDeltaMovement().x + newMotion.x, parentNode.getDeltaMovement().y + newMotion.y, parentNode.getDeltaMovement().z + newMotion.z).scale(ropeFriction));
		}
	}

	protected boolean isMovable() {
		return !this.isAttached() && !this.onGround() && !this.isInWater();
	}

	protected boolean isPullable() {
		return !this.isMountNode() || this.getCurrentRopeLength() < this.getDefaultRopeLength() - 0.05D;
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction callback) {
		super.positionRider(passenger, callback);
		PlayerUtil.resetFloating(passenger);
	}

	/**
	 * 玩家输入；服务端玩家读客户端输入包，其余情况直接读本地输入
	 */
	private static float[] getControllerInput(LivingEntity controller) {
		float forward = controller.zza;
		float strafe = controller.xxa;
		boolean jumping = controller.jumping;

		if (jumping && controller instanceof ServerPlayer) {
			// 服务端只拿得到跳跃/潜行，输包不带移动方向：潜行放绳，否则收绳
			forward = controller.isShiftKeyDown() ? -1.0F : 1.0F;
		}

		return new float[] {forward, strafe, jumping ? 1.0F : 0.0F};
	}

	protected void handleControllerMovement(LivingEntity controller) {
		this.isExtending = false;
		controller.resetFallDistance();

		if (this.level().isClientSide()) {
			return;
		}

		float[] input = getControllerInput(controller);
		float forward = input[0];
		float strafe = input[1];
		boolean jumping = input[2] > 0.0F;

		if (jumping) {
			if (forward > 0) {
				boolean canReelIn = false;
				Entity checkRopeNode = this.getPreviousNode();

				while (checkRopeNode instanceof EntityGrapplingHookNode node) {
					if (node.isAttached()) {
						canReelIn = true;
						break;
					}

					checkRopeNode = node.getPreviousNode();
				}

				if (canReelIn) {
					Entity prevNode = this.getPreviousNode();

					if (prevNode instanceof EntityGrapplingHookNode) {
						Vec3 dir = prevNode.position().subtract(this.position()).normalize();

						// 踩台阶需要着地状态
						this.setOnGround(true);
						this.move(MoverType.SELF, new Vec3(dir.x * 0.25D, dir.y * 0.25D, dir.z * 0.52D));

						if (this.horizontalCollision && dir.y > 0) {
							this.setOnGround(true);
							this.move(MoverType.SELF, new Vec3(0, 0.2D, 0));
							this.climbing = true;
						}

						if (prevNode.getBoundingBox().intersects(this.getBoundingBox())) {
							((EntityGrapplingHookNode) prevNode).removeNode(this);
							this.setCurrentRopeLength(this.getDefaultRopeLength() - 0.1F);
						} else {
							this.setCurrentRopeLength(Math.min(this.getDefaultRopeLength() - 0.1F, (float) prevNode.position().distanceTo(new Vec3(this.getX(), this.getY() + this.getBbHeight() - prevNode.getBbHeight(), this.getZ()))));
						}

						if (this.pullCounter % 24 == 0) {
							this.level().playSound(null, controller.getX(), controller.getY(), controller.getZ(), SoundRegistry.ROPE_PULL.get(), SoundSource.PLAYERS, 1.5F, 1.0F);
						}

						this.pullCounter++;
					}
				}
			} else if (forward < 0) {
				this.pullCounter = 0;
				this.setCurrentRopeLength(Math.min(this.getDefaultRopeLength() - 0.1F, this.getCurrentRopeLength() + 0.2F));
				this.isExtending = true;
			}
		} else {
			this.pullCounter = 0;

			if ((Math.abs(forward) > 0.05D || Math.abs(strafe) > 0.05D) && !this.onGround()) {
				int count = 0;
				double swingX = 0;
				double swingZ = 0;
				float yaw = controller.getYRot();

				if (forward > 0) {
					swingX += Math.cos(Math.toRadians(yaw + 90));
					swingZ += Math.sin(Math.toRadians(yaw + 90));
					count++;
				}

				if (forward < 0) {
					swingX += Math.cos(Math.toRadians(yaw - 90));
					swingZ += Math.sin(Math.toRadians(yaw - 90));
					count++;
				}

				if (strafe > 0) {
					swingX += Math.cos(Math.toRadians(yaw));
					swingZ += Math.sin(Math.toRadians(yaw));
					count++;
				}

				if (strafe < 0) {
					swingX += Math.cos(Math.toRadians(yaw + 180));
					swingZ += Math.sin(Math.toRadians(yaw + 180));
					count++;
				}

				swingX /= count;
				swingZ /= count;

				double swingStrength = 0.05D;

				this.setDeltaMovement(this.getDeltaMovement().add(swingX * swingStrength, 0, swingZ * swingStrength));

				int incr = 0;
				Entity prev = this.getPreviousNode();

				while (prev instanceof EntityGrapplingHookNode prevHook && !prevHook.isAttached()) {
					if (!prev.onGround()) {
						prevHook.setDeltaMovement(prevHook.getDeltaMovement().add(swingX * swingStrength / (1 + incr * 2), 0, swingZ * swingStrength / (1 + incr * 2)));
					}

					prev = prevHook.getPreviousNode();
					incr++;
				}
			}
		}
	}

	protected void checkForEntityCollisions(Entity prevNode, Entity nextNode) {
		if (this.level().isClientSide() || prevNode == null) {
			return;
		}

		double velocity = Math.sqrt((this.getX() - this.xOld) * (this.getX() - this.xOld) + (this.getY() - this.yOld) * (this.getY() - this.yOld) + (this.getZ() - this.zOld) * (this.getZ() - this.zOld));

		EntityGrapplingHookNode mountNode = this.getMountNode();

		if (mountNode != null) {
			Entity user = mountNode.getControllingPassenger();

			if (user != null && velocity > 0.25D) {
				List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, new AABB(this.getX(), this.getY(), this.getZ(), prevNode.getX(), prevNode.getY(), prevNode.getZ()));

				for (LivingEntity entity : entities) {
					if (entity != user) {
						var intersect = entity.getBoundingBox().clip(this.position(), prevNode.position());

						if (intersect.isPresent()) {
							DamageSource source = user instanceof LivingEntity livingUser ? this.level().damageSources().mobAttack(livingUser) : this.level().damageSources().generic();
							entity.hurt(source, 3.0F + (float) Math.min((velocity - 0.25D) * 1.5D, 4));
						}
					}
				}
			}
		}
	}

	@Override
	public boolean canBeCollidedWith() {
		return !this.isMountNode();
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 4096.0D;
	}

	@Override
	@Nullable
	public LivingEntity getControllingPassenger() {
		return this.getPassengers().isEmpty() ? null : (LivingEntity) this.getPassengers().getFirst();
	}

	@Override
	public boolean isControlledByLocalInstance() {
		return false;
	}

	@Override
	public boolean shouldRiderSit() {
		return false;
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		passenger.setDeltaMovement(this.getDeltaMovement().multiply(1.5D, 1.0D, 1.5D));
	}

	@Override
	public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	public boolean isAttached() {
		if (this.level().isClientSide()) {
			return this.entityData.get(DW_ATTACHED);
		}

		return !this.isMountNode() && !this.level().noCollision(this, this.getBoundingBox().inflate(0.1D));
	}

	public EntityGrapplingHookNode extendRope(Entity entity, double x, double y, double z) {
		EntityGrapplingHookNode mountNode = this.getMountNode();

		if (mountNode != null && mountNode.nodeCount < mountNode.maxNodeCount) {
			EntityGrapplingHookNode ropeNode = new EntityGrapplingHookNode((EntityType<EntityGrapplingHookNode>) this.getType(), this.level());
			ropeNode.moveTo(x, y, z, 0, 0);

			ropeNode.setPreviousNode(this);
			this.setNextNode(ropeNode);
			ropeNode.setNextNode(entity);

			if (entity instanceof EntityGrapplingHookNode hook) {
				hook.setPreviousNode(ropeNode);
			}

			this.level().addFreshEntity(ropeNode);

			mountNode.nodeCount++;

			return ropeNode;
		}

		return null;
	}

	public void removeNode(Entity nextConnectionNode) {
		Entity prevNode = this.getPreviousNodeByUUID();

		if (prevNode instanceof EntityGrapplingHookNode hook) {
			hook.setNextNode(nextConnectionNode);

			if (nextConnectionNode instanceof EntityGrapplingHookNode nextHook) {
				nextHook.setPreviousNode(prevNode);
			}
		}

		EntityGrapplingHookNode mountNode = this.getMountNode();

		if (mountNode != null) {
			mountNode.nodeCount = Math.max(0, mountNode.nodeCount - 1);
		}

		this.discard();
	}

	public Vec3 getConnectionToNext() {
		Entity nextNode = this.level().isClientSide() ? this.getNextNodeClient() : this.getNextNodeByUUID();

		if (nextNode != null) {
			return new Vec3(nextNode.getX() - this.getX(), nextNode.getY() + nextNode.getBbHeight() - (this.getY() + this.getBbHeight()), nextNode.getZ() - this.getZ());
		}

		return null;
	}

	public void setNextNodeUUID(UUID uuid) {
		this.nextNodeUUID = uuid;

		if (this.cachedNextNodeEntity != null && !this.cachedNextNodeEntity.getUUID().equals(uuid)) {
			this.cachedNextNodeEntity = null;
		}
	}

	public UUID getNextNodeUUID() {
		return this.nextNodeUUID;
	}

	public void setNextNode(Entity entity) {
		this.cachedNextNodeEntity = entity;
		this.setNextNodeUUID(entity == null ? null : entity.getUUID());
	}

	public Entity getNextNodeByUUID() {
		if (this.cachedNextNodeEntity != null && this.cachedNextNodeEntity.isAlive() && this.cachedNextNodeEntity.getUUID().equals(this.nextNodeUUID)) {
			return this.cachedNextNodeEntity;
		}

		UUID uuid = this.nextNodeUUID;
		Entity entity = uuid == null ? null : this.getEntityByUUID(uuid);
		this.cachedNextNodeEntity = entity;
		return entity;
	}

	public void setPreviousNodeUUID(UUID uuid) {
		this.prevNodeUUID = uuid;

		if (this.cachedPrevNodeEntity != null && !this.cachedPrevNodeEntity.getUUID().equals(uuid)) {
			this.cachedPrevNodeEntity = null;
		}
	}

	public UUID getPreviousNodeUUID() {
		return this.prevNodeUUID;
	}

	public void setPreviousNode(Entity entity) {
		this.cachedPrevNodeEntity = entity;
		this.setPreviousNodeUUID(entity == null ? null : entity.getUUID());
	}

	public Entity getPreviousNodeByUUID() {
		if (this.cachedPrevNodeEntity != null && this.cachedPrevNodeEntity.isAlive() && this.cachedPrevNodeEntity.getUUID().equals(this.prevNodeUUID)) {
			return this.cachedPrevNodeEntity;
		}

		UUID uuid = this.prevNodeUUID;
		Entity entity = uuid == null ? null : this.getEntityByUUID(uuid);
		this.cachedPrevNodeEntity = entity;
		return entity;
	}

	public Entity getNextNodeClient() {
		if (this.cachedNextNodeEntity == null || !this.cachedNextNodeEntity.isAlive() || this.cachedNextNodeEntity.getId() != this.entityData.get(DW_NEXT_NODE)) {
			this.cachedNextNodeEntity = this.level().getEntity(this.entityData.get(DW_NEXT_NODE));
		}

		return this.cachedNextNodeEntity;
	}

	public Entity getPreviousNodeClient() {
		if (this.cachedPrevNodeEntity == null || !this.cachedPrevNodeEntity.isAlive() || this.cachedPrevNodeEntity.getId() != this.entityData.get(DW_PREV_NODE)) {
			this.cachedPrevNodeEntity = this.level().getEntity(this.entityData.get(DW_PREV_NODE));
		}

		return this.cachedPrevNodeEntity;
	}

	public Entity getNextNode() {
		return this.level().isClientSide() ? this.getNextNodeClient() : this.getNextNodeByUUID();
	}

	public Entity getPreviousNode() {
		return this.level().isClientSide() ? this.getPreviousNodeClient() : this.getPreviousNodeByUUID();
	}

	private Entity getEntityByUUID(UUID uuid) {
		if (this.level() instanceof ServerLevel serverLevel) {
			return serverLevel.getEntity(uuid);
		}

		for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(24))) {
			if (uuid.equals(entity.getUUID())) {
				return entity;
			}
		}

		return null;
	}

	public boolean isMountNode() {
		return this.getNextNode() instanceof LivingEntity;
	}

	public float getCurrentRopeLength() {
		return this.entityData.get(DW_CURRENT_ROPE_LENGTH);
	}

	public void setCurrentRopeLength(float length) {
		this.entityData.set(DW_CURRENT_ROPE_LENGTH, length);
	}

	protected float getDefaultRopeLength() {
		return 2.0F;
	}

	protected float getMaxRopeLength() {
		return 12.0F;
	}

	public EntityGrapplingHookNode getMountNode() {
		Entity node = this;

		while (node instanceof EntityGrapplingHookNode hookNode) {
			if (hookNode.isMountNode()) {
				return hookNode;
			}

			node = hookNode.getNextNode();
		}

		return null;
	}

	public Vec3 getWeightPos(float partialTick) {
		if (this.weightPos == null) {
			return new Vec3(this.xOld + (this.getX() - this.xOld) * partialTick, this.yOld + (this.getY() - this.yOld) * partialTick, this.zOld + (this.getZ() - this.zOld) * partialTick);
		}

		return this.prevWeightPos.add(this.weightPos.subtract(this.prevWeightPos).scale(partialTick));
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(thebetweenlands.common.registries.ItemRegistry.GRAPPLING_HOOK.get());
	}
}
