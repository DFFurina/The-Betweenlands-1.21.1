package thebetweenlands.common.entity;

import java.util.function.Supplier;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.registries.SoundRegistry;

/**
 * 延迟复活：由 Simulacrum 的复活效果生成，倒计时结束后在原位重新生成被杀死的实体
 */
public class EntityResurrection extends Entity {
	protected static final byte EVENT_RESPAWN = 80;

	private Supplier<Vec3> positionSupplier;
	private CompoundTag entityNbt;
	private int timer;
	private int resurrectionTime;
	private boolean respawning = false;

	public EntityResurrection(EntityType<? extends EntityResurrection> type, Level level) {
		super(type, level);
	}

	public EntityResurrection(EntityType<? extends EntityResurrection> type, Level level, CompoundTag entityNbt, Supplier<Vec3> positionSupplier, int resurrectionTime) {
		this(type, level);
		this.entityNbt = entityNbt;
		this.positionSupplier = positionSupplier;
		this.resurrectionTime = resurrectionTime;
	}

	@Override
	protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag compound) {
		this.timer = compound.getInt("respawnTimer");
		this.entityNbt = compound.getCompound("entityNbt");
		this.resurrectionTime = compound.getInt("resurrectionTime");
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag compound) {
		compound.putInt("respawnTimer", this.timer);
		compound.put("entityNbt", this.entityNbt);
		compound.putInt("resurrectionTime", this.resurrectionTime);
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level().isClientSide()) {
			if (this.positionSupplier != null) {
				Vec3 newPosition = this.positionSupplier.get();

				if (newPosition != null) {
					this.moveTo(newPosition.x, newPosition.y, newPosition.z, this.getYRot(), this.getXRot());
				}
			}

			if (this.timer++ > this.resurrectionTime - 20) {
				this.level().broadcastEntityEvent(this, EVENT_RESPAWN);

				if (this.timer > this.resurrectionTime) {
					if (this.level() instanceof ServerLevel serverLevel && this.entityNbt != null) {
						Entity entity = EntityType.create(this.entityNbt, this.level()).orElse(null);

						if (entity != null) {
							if (serverLevel.getEntity(entity.getUUID()) == null) {
								if (entity instanceof LivingEntity living) {
									living.setHealth(Math.max(living.getHealth(), living.getMaxHealth() * 0.5F));
								}

								entity.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
								entity.setDeltaMovement(Vec3.ZERO);
								this.level().addFreshEntity(entity);
								this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundRegistry.RESURRECTION.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
							} else {
								entity.discard();
							}
						}
					}

					this.discard();
				}
			}
		} else if (this.respawning) {
			this.spawnParticles();
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		super.handleEntityEvent(id);

		if (id == EVENT_RESPAWN) {
			this.respawning = true;
		}
	}

	private void spawnParticles() {
		for (int i = 0; i < 3; i++) {
			this.level().addParticle(ParticleTypes.LARGE_SMOKE,
				this.getX() + (this.random.nextFloat() - 0.5F) * 2,
				this.getY() + 1 + (this.random.nextFloat() - 0.5F) * 2,
				this.getZ() + (this.random.nextFloat() - 0.5F) * 2,
				(this.random.nextFloat() - 0.5F) * 0.1F,
				(this.random.nextFloat() - 0.5F) * 0.1F,
				(this.random.nextFloat() - 0.5F) * 0.1F);
		}
	}
}
