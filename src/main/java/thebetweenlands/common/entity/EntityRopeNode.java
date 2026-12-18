package thebetweenlands.common.entity;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.config.BetweenlandsConfig;
import thebetweenlands.common.registries.AdvancementCriteriaRegistry;
import thebetweenlands.common.registries.BlockRegistry;
import thebetweenlands.common.registries.ItemRegistry;

public class EntityRopeNode extends Entity {
	private static final EntityDataAccessor<Integer> DW_PREV_NODE = SynchedEntityData.defineId(EntityRopeNode.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DW_NEXT_NODE = SynchedEntityData.defineId(EntityRopeNode.class, EntityDataSerializers.INT);

	public static final double ROPE_LENGTH = 4.0D;
	public static final double ROPE_LENGTH_MAX = 12.0D;

	private boolean canExtend = true;
	private boolean pickUp = false;
	private int despawnTimer = 0;

	private UUID nextNodeUUID;
	private UUID prevNodeUUID;

	private int cachedPrevNodeDW = -1;
	private int cachedNextNodeDW = -1;

	private Entity cachedNextNodeEntity;
	private Entity cachedPrevNodeEntity;

	private BlockPos lightBlock = null;

	public EntityRopeNode(EntityType<? extends EntityRopeNode> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DW_PREV_NODE, -1);
		builder.define(DW_NEXT_NODE, -1);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag compound) {
		this.setNextNodeUUID(compound.hasUUID("nextNodeUUID") ? compound.getUUID("nextNodeUUID") : null);
		this.setPreviousNodeUUID(compound.hasUUID("previousNodeUUID") ? compound.getUUID("previousNodeUUID") : null);
		this.pickUp = compound.getBoolean("pickUp");
		this.canExtend = compound.getBoolean("canExtend");
		this.despawnTimer = compound.getInt("despawnTimer");
		this.lightBlock = compound.contains("lightBlock") ? BlockPos.of(compound.getLong("lightBlock")) : null;
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag compound) {
		if (this.getNextNodeUUID() != null) {
			compound.putUUID("nextNodeUUID", this.getNextNodeUUID());
		}

		if (this.getPreviousNodeUUID() != null) {
			compound.putUUID("previousNodeUUID", this.getPreviousNodeUUID());
		}

		compound.putBoolean("pickUp", this.pickUp);
		compound.putBoolean("canExtend", this.canExtend);
		compound.putInt("despawnTimer", this.despawnTimer);

		if (this.lightBlock != null) {
			compound.putLong("lightBlock", this.lightBlock.asLong());
		}
	}

	@Override
	public void tick() {
		super.tick();

		boolean attached = this.isAttached();

		if (!attached) {
			this.updateInWaterStateAndDoWaterCurrentPushing();
			this.move(MoverType.SELF, this.getDeltaMovement());
		}

		boolean prevAttached = attached;
		attached = this.isAttached();

		if (attached && !prevAttached) {
			this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.METAL_STEP, SoundSource.PLAYERS, 1.0F, 1.5F);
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

			if (this.isAlive()) {
				if (attached) {
					BlockPos pos = this.blockPosition();

					if (this.lightBlock != null && !this.lightBlock.equals(pos)) {
						if (this.level().isLoaded(this.lightBlock) && this.level().getBlockState(this.lightBlock).is(BlockRegistry.CAVING_ROPE_LIGHT.get())) {
							this.level().removeBlock(this.lightBlock, false);
						}

						this.lightBlock = null;
					}

					if (this.lightBlock == null && this.level().isEmptyBlock(pos)) {
						this.level().setBlock(pos, BlockRegistry.CAVING_ROPE_LIGHT.get().defaultBlockState(), 3);
						this.lightBlock = pos;
					}
				} else if (this.lightBlock != null) {
					if (this.level().isLoaded(this.lightBlock) && this.level().getBlockState(this.lightBlock).is(BlockRegistry.CAVING_ROPE_LIGHT.get())) {
						this.level().removeBlock(this.lightBlock, false);
					}

					this.lightBlock = null;
				}
			}
		} else {
			nextNode = this.getNextNode();
			prevNode = this.getPreviousNode();
		}

		if (!this.level().isClientSide() && nextNode instanceof Player player) {
			if (player.distanceTo(this) > 1.5D) {
				this.pickUp = true;
			}

			if (this.pickUp && player.getBoundingBox().inflate(0.4D).intersects(this.getBoundingBox())) {
				this.removeNode(nextNode);

				if (player.getInventory().add(new ItemStack(ItemRegistry.CAVING_ROPE.get()))) {
					this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
				} else {
					ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(ItemRegistry.CAVING_ROPE.get()));
					itemEntity.setPickUpDelay(0);
					this.level().addFreshEntity(itemEntity);
				}
			}

			if (player.distanceTo(this) < ROPE_LENGTH - 1) {
				this.canExtend = true;
			}

			if (this.canExtend && player.distanceTo(this) > ROPE_LENGTH + 1) {
				for (ItemStack stack : player.getInventory().items) {
					if (!stack.isEmpty() && stack.is(ItemRegistry.CAVING_ROPE.get())) {
						Vec3 connection = this.getConnectionToNext();

						if (connection != null) {
							stack.shrink(1);

							Vec3 newPos = player.position().add(connection.scale(-0.5D)).add(0, 0.1D, 0);
							BlockHitResult result = this.level().clip(new ClipContext(player.position(), newPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

							if (result.getType() == HitResult.Type.BLOCK && result.getLocation().distanceToSqr(player.position()) < newPos.distanceToSqr(player.position())) {
								newPos = result.getLocation().add(result.getLocation().subtract(this.position()).normalize().scale(0.1D));
							}

							EntityRopeNode rope = this.extendRope(player, newPos.x, newPos.y, newPos.z);

							if (rope.isAttached()) {
								this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.METAL_STEP, SoundSource.PLAYERS, 1.0F, 1.5F);
							}

							break;
						}
					}
				}
			}

			if (player.distanceTo(this) > ROPE_LENGTH_MAX) {
				player.displayClientMessage(Component.translatable("item.thebetweenlands.caving_rope.disconnected"), true);
				this.setNextNode(null);
			}
		}

		this.setDeltaMovement(this.getDeltaMovement().scale(0.88D));

		if (!attached && !this.onGround() && !this.isInWater()) {
			boolean isFloating = false;

			if (nextNode != null && this.distanceTo(nextNode) >= ROPE_LENGTH) {
				Vec3 connection = this.getConnectionToNext();

				if (connection != null) {
					double mx = connection.x * 0.02D;
					double my = connection.y * 0.02D;
					double mz = connection.z * 0.02D;
					double len = Math.sqrt(mx * mx + my * my + mz * mz);

					if (len > 0.5D) {
						mx /= len * 0.5D;
						my /= len * 0.5D;
						mz /= len * 0.5D;
					}

					if (prevNode != null && prevNode.position().distanceTo(new Vec3(this.getX() + mx, this.getY() + my, this.getZ() + mz)) < ROPE_LENGTH + 1) {
						this.setDeltaMovement(this.getDeltaMovement().add(mx, my, mz));
						isFloating = true;
					}
				}
			}

			if (!isFloating) {
				this.setDeltaMovement(this.getDeltaMovement().add(0, -0.28D, 0));
			}

			if (nextNode != null) {
				Vec3 nextPoint = this.position().add(this.getDeltaMovement());
				Vec3 tetherPoint = nextNode.position();

				if (tetherPoint.distanceTo(nextPoint) >= ROPE_LENGTH) {
					Vec3 constrainedPoint = nextPoint.subtract(tetherPoint).normalize().scale(ROPE_LENGTH).add(tetherPoint);
					Vec3 diff = this.position().subtract(constrainedPoint);
					this.setDeltaMovement(diff.scale(-1));
				}
			}

			if (prevNode != null) {
				Vec3 nextPoint = this.position().add(this.getDeltaMovement());
				Vec3 tetherPoint = prevNode.position();

				if (tetherPoint.distanceTo(nextPoint) >= ROPE_LENGTH) {
					Vec3 constrainedPoint = nextPoint.subtract(tetherPoint).normalize().scale(ROPE_LENGTH).add(tetherPoint);
					Vec3 diff = this.position().subtract(constrainedPoint).scale(0.8D);
					this.setDeltaMovement(diff.scale(-1));
				}
			}

			double speed = this.getDeltaMovement().length();

			if (speed > 0.05D) {
				this.setDeltaMovement(this.getDeltaMovement().scale(0.05D / speed));
			}
		} else {
			this.setDeltaMovement(Vec3.ZERO);
		}

		if (!this.level().isClientSide()) {
			if (nextNode == null) {
				if (prevNode == null) {
					this.discard();
				} else {
					this.despawnTimer++;

					if (this.despawnTimer >= BetweenlandsConfig.cavingRopeDespawnTime * 20) {
						if (prevNode instanceof EntityRopeNode prevRopeNode) {
							prevRopeNode.setNextNode(null);
							prevRopeNode.despawn();
						}

						this.discard();
					}
				}
			} else {
				this.despawnTimer = 0;
			}
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (!this.level().isClientSide()) {
			Entity prevNode = this.getPreviousNodeByUUID();
			Entity nextNode = this.getNextNodeByUUID();

			if (prevNode != null) {
				if (nextNode == null) {
					EntityRopeNode connectedRopeNode = null;

					for (EntityRopeNode ropeNode : this.level().getEntitiesOfClass(EntityRopeNode.class, player.getBoundingBox().inflate(ROPE_LENGTH_MAX + 2.0D))) {
						if (ropeNode.getNextNodeByUUID() == player) {
							connectedRopeNode = ropeNode;
							break;
						}
					}

					if (connectedRopeNode != null) {
						player.displayClientMessage(Component.translatable("item.thebetweenlands.caving_rope.already_connected"), true);
						return InteractionResult.FAIL;
					}

					this.setNextNode(player);

					return InteractionResult.SUCCESS;
				} else if (!(nextNode instanceof EntityRopeNode)) {
					this.setNextNode(null);
					return InteractionResult.SUCCESS;
				}
			}

			if (nextNode instanceof EntityRopeNode endNode) {
				while (endNode.getNextNodeByUUID() instanceof EntityRopeNode && endNode.getNextNodeByUUID() != this) {
					endNode = (EntityRopeNode) endNode.getNextNodeByUUID();
				}

				if (endNode.getNextNodeByUUID() == null && endNode.getPreviousNodeByUUID() instanceof EntityRopeNode previousNode) {
					previousNode.setNextNode(null);
					endNode.discard();

					if (player.getInventory().add(new ItemStack(ItemRegistry.CAVING_ROPE.get()))) {
						this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
					} else {
						ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(ItemRegistry.CAVING_ROPE.get()));
						itemEntity.setPickUpDelay(0);
						this.level().addFreshEntity(itemEntity);
					}

					return InteractionResult.SUCCESS;
				}
			}
		}

		return this.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	@Override
	public boolean canBeCollidedWith() {
		return true;
	}

	@Override
	public void remove(RemovalReason reason) {
		super.remove(reason);

		if (this.lightBlock != null && this.level().isLoaded(this.lightBlock) && this.level().getBlockState(this.lightBlock).is(BlockRegistry.CAVING_ROPE_LIGHT.get())) {
			this.level().removeBlock(this.lightBlock, false);
		}

		this.lightBlock = null;
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 1024.0D;
	}

	public void removeNode(Entity nextConnectionNode) {
		Entity prevNode = this.getPreviousNodeByUUID();

		if (prevNode instanceof EntityRopeNode previousNode) {
			previousNode.setNextNode(nextConnectionNode);
			previousNode.canExtend = false;
		}

		this.discard();
	}

	public void despawn() {
		this.despawnTimer = BetweenlandsConfig.cavingRopeDespawnTime * 20;
	}

	public boolean isAttached() {
		return !this.level().noCollision(this, this.getBoundingBox().inflate(0.1D));
	}

	public EntityRopeNode extendRope(Entity entity, double x, double y, double z) {
		EntityRopeNode ropeNode = new EntityRopeNode((EntityType<EntityRopeNode>) this.getType(), this.level());
		ropeNode.moveTo(x, y, z, 0, 0);
		ropeNode.setPreviousNode(this);
		ropeNode.setNextNode(entity);
		this.setNextNode(ropeNode);
		this.level().addFreshEntity(ropeNode);

		if (entity instanceof ServerPlayer serverPlayer) {
			AdvancementCriteriaRegistry.CAVING_ROPE_PLACED.get().trigger(serverPlayer);
		}

		return ropeNode;
	}

	public Vec3 getConnectionToNext() {
		Entity nextNode = this.level().isClientSide() ? this.getNextNode() : this.getNextNodeByUUID();

		if (nextNode != null) {
			return new Vec3(nextNode.getX() - this.getX(), nextNode.getY() - this.getY(), nextNode.getZ() - this.getZ());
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

	public Entity getNextNode() {
		if (this.cachedNextNodeEntity == null || !this.cachedNextNodeEntity.isAlive() || this.cachedNextNodeEntity.getId() != this.entityData.get(DW_NEXT_NODE)) {
			this.cachedNextNodeEntity = this.level().getEntity(this.entityData.get(DW_NEXT_NODE));
		}

		return this.cachedNextNodeEntity;
	}

	public Entity getPreviousNode() {
		if (this.cachedPrevNodeEntity == null || !this.cachedPrevNodeEntity.isAlive() || this.cachedPrevNodeEntity.getId() != this.entityData.get(DW_PREV_NODE)) {
			this.cachedPrevNodeEntity = this.level().getEntity(this.entityData.get(DW_PREV_NODE));
		}

		return this.cachedPrevNodeEntity;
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
}
