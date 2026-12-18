package thebetweenlands.common.entity.draeton;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import thebetweenlands.api.entity.DraetonPuller;
import thebetweenlands.common.entity.monster.chiromaw.TameChiromaw;
import thebetweenlands.common.registries.EntityRegistry;

/**
 * 拉飞艇的驯服奇罗姆
 */
public class PullerChiromaw extends TameChiromaw implements DraetonPuller, IEntityWithComplexSpawn {
	private int carriageId = -1;
	private int pullerId = -1;

	private DraetonPhysicsPart puller;

	public PullerChiromaw(EntityType<? extends PullerChiromaw> type, Level level) {
		super(type, level);
	}

	public PullerChiromaw(EntityType<? extends PullerChiromaw> type, Level level, Draeton carriage, DraetonPhysicsPart puller) {
		this(type, level);
		this.setPuller(carriage, puller);
	}

	@Override
	public Draeton getCarriage() {
		Entity entity = this.level().getEntity(this.carriageId);
		return entity instanceof Draeton draeton ? draeton : null;
	}

	@Override
	public void setPuller(Draeton carriage, DraetonPhysicsPart puller) {
		this.puller = puller;
		this.pullerId = puller.id;
		this.carriageId = carriage.getId();
	}

	@Override
	public float getPull(float pull) {
		return pull;
	}

	@Override
	public float getCarriageDrag(float drag) {
		return drag;
	}

	@Override
	public float getDrag(float drag) {
		return drag;
	}

	@Override
	public Entity createReleasedEntity() {
		TameChiromaw chiromaw = new TameChiromaw(EntityRegistry.TAME_CHIROMAW.get(), this.level());
		chiromaw.load(this.saveWithoutId(new CompoundTag()));
		chiromaw.setNoAi(false);
		chiromaw.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
		return chiromaw;
	}

	@Override
	public void spawnReleasedEntity() {
		if (!this.level().isClientSide()) {
			this.level().addFreshEntity(this.createReleasedEntity());
			this.discard();
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_FALL)) {
			return false;
		}

		return super.hurt(source, amount);
	}

	@Override
	public boolean save(CompoundTag compound) {
		// 由车厢保存
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean isNoAi() {
		return this.puller == null || this.puller.carriage.isControlling(this.puller);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.puller == null || !this.puller.isActive) {
			if (!this.level().isClientSide()) {
				if (this.isAlive()) {
					this.discard();
				}
			} else {
				Entity entity = this.level().getEntity(this.carriageId);

				if (entity instanceof Draeton draeton) {
					DraetonPhysicsPart part = draeton.getPhysicsPartById(this.pullerId);

					if (part != null) {
						this.puller = part;
						part.setEntity(this);
					}
				}
			}
		} else if (this.puller.carriage.isControlling(this.puller)) {
			this.setPos(this.puller.x, this.puller.y, this.puller.z);

			float yaw = (float) Math.toDegrees(Math.atan2(this.puller.motionZ, this.puller.motionX)) - 90.0F;
			float pitch = (float) Math.toDegrees(-Math.atan2(this.puller.motionY, Math.sqrt(this.puller.motionX * this.puller.motionX + this.puller.motionZ * this.puller.motionZ)));

			this.setYRot(yaw);
			this.yBodyRot = yaw;
			this.yBodyRotO = yaw;
			this.setYHeadRot(yaw);
			this.setXRot(pitch);
			this.setOnGround(false);
		} else {
			this.puller.x = this.getX();
			this.puller.y = this.getY();
			this.puller.z = this.getZ();
		}
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
		buffer.writeInt(this.carriageId);
		buffer.writeInt(this.pullerId);
	}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf buffer) {
		this.carriageId = buffer.readInt();
		this.pullerId = buffer.readInt();
	}
}
