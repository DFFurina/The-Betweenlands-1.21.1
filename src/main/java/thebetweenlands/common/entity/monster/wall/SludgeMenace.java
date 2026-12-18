package thebetweenlands.common.entity.monster.wall;

import thebetweenlands.api.particle.ParticleArgs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;
import thebetweenlands.api.entity.MusicPlayer;
import thebetweenlands.api.entity.ScreenShaker;
import thebetweenlands.api.entity.bossbar.BetweenlandsBoss;
import thebetweenlands.api.entity.bossbar.BetweenlandsServerBossBar;
import thebetweenlands.api.entity.spawning.WeightProvider;
import thebetweenlands.api.audio.EntityMusicLayers;
import thebetweenlands.client.particle.ParticleFactory;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.monster.LargeSludgeWorm;
import thebetweenlands.common.entity.monster.Leech;
import thebetweenlands.common.entity.monster.SludgeWormEggSac;
import thebetweenlands.common.entity.projectile.SludgeBall;
import thebetweenlands.common.entity.projectile.SludgeJet;
import thebetweenlands.common.registries.EntityRegistry;
import thebetweenlands.common.registries.ParticleRegistry;
import thebetweenlands.common.registries.SoundRegistry;
import thebetweenlands.common.world.storage.location.EnumLocationType;
import thebetweenlands.common.world.storage.location.LocationSludgeWormDungeon;
import thebetweenlands.common.world.storage.location.LocationStorage;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class SludgeMenace extends WallRoot implements ScreenShaker, BetweenlandsBoss, MusicPlayer {

	public static final byte EVENT_START_ACTION = 90;
	public static final byte EVENT_SLAM_HIT = 91;

	public static final byte EVENT_ADD_LEECH_BULGE = 92;
	public static final byte EVENT_ADD_EGG_SAC_BULGE = 93;
	public static final byte EVENT_ADD_LARGE_SLUDGE_WORM_BULGE = 94;
	public static final byte EVENT_ADD_SLUDGE_BALL_SERIES_BULGE = 95;
	public static final byte EVENT_ADD_SLUDGE_BALL_BULGE = 96;

	private static final EntityDataAccessor<Integer> ACTION_STATE = SynchedEntityData.defineId(SludgeMenace.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> SUCKING = SynchedEntityData.defineId(SludgeMenace.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Optional<UUID>> BOSS_BAR_ID = SynchedEntityData.defineId(SludgeMenace.class, EntityDataSerializers.OPTIONAL_UUID);

	/** 渲染器读的当前帧编号 */
	public int renderedFrame = -1;

	public enum ActionState {
		IDLE, SLAM, POKE, SWING, SPIT_MOBS, STUNNED, DEATH
	}

	/** 尖端隆起，成熟后孵出对应实体 */
	public enum BulgeType implements WeightProvider {
		LEECH(2, 25, 1, 0.01F, 0.8F, 1.0F, EVENT_ADD_LEECH_BULGE) {
			@Override
			public Entity create(Level level) {
				return new Leech(EntityRegistry.LEECH.get(), level);
			}

			@Override
			public boolean matches(Entity entity) {
				return entity instanceof Leech;
			}
		},
		EGG_SAC(3, 15, 1, 0.01F, 0.9F, 1.0F, EVENT_ADD_EGG_SAC_BULGE) {
			@Override
			public Entity create(Level level) {
				return new SludgeWormEggSac(EntityRegistry.SLUDGE_WORM_EGG_SAC.get(), level);
			}

			@Override
			public boolean matches(Entity entity) {
				return entity instanceof SludgeWormEggSac;
			}
		},
		LARGE_SLUDGE_WORM(1, 10, 1, 0.01F, 1.2F, 1.6F, EVENT_ADD_LARGE_SLUDGE_WORM_BULGE) {
			@Override
			public Entity create(Level level) {
				return new LargeSludgeWorm(EntityRegistry.LARGE_SLUDGE_WORM.get(), level);
			}

			@Override
			public boolean matches(Entity entity) {
				return entity instanceof LargeSludgeWorm;
			}
		},
		SLUDGE_BALL_SERIES(6, 50, 12, 0.07F, 0.7F, 1.0F, EVENT_ADD_SLUDGE_BALL_SERIES_BULGE) {
			@Override
			public Entity create(Level level) {
				return new SludgeBall(level, null, false);
			}

			@Override
			public boolean matches(Entity entity) {
				return entity instanceof SludgeBall;
			}
		},
		SLUDGE_BALL(6, 30, 1, 0.01F, 0.7F, 1.0F, EVENT_ADD_SLUDGE_BALL_BULGE) {
			@Override
			public Entity create(Level level) {
				return new SludgeBall(level, null, false);
			}

			@Override
			public boolean matches(Entity entity) {
				return entity instanceof SludgeBall;
			}
		};

		public final int maxEntityCount;
		public final short spawnWeight;
		public final int spawnSeries;
		public final float speed;
		public final float size;
		public final float length;
		public final byte eventId;

		BulgeType(int maxEntityCount, int spawnWeight, int spawnSeries, float speed, float size, float length, byte eventId) {
			this.maxEntityCount = maxEntityCount;
			this.spawnWeight = (short) spawnWeight;
			this.spawnSeries = spawnSeries;
			this.speed = speed;
			this.size = size;
			this.length = length;
			this.eventId = eventId;
		}

		/** 生成对应实体，SludgeBall 的 owner 由调用方补 */
		public abstract Entity create(Level level);

		/** 判断实体是否属于本类型（用于数量上限检查） */
		public abstract boolean matches(Entity entity);

		public static @Nullable BulgeType byEventId(byte eventId) {
			for (BulgeType type : values()) {
				if (type.eventId == eventId) {
					return type;
				}
			}
			return null;
		}

		@Override
		public short getWeight() {
			return this.spawnWeight;
		}
	}

	public static class Bulge {
		public float renderPosition;
		public float renderSize;

		public BulgeType type;
		protected float prevSize;
		protected float size;
		protected float prevPosition;
		protected float position;
	}

	protected final List<Bulge> bulges = new ArrayList<>();
	protected int bulgeSpawnCooldown = 0;
	protected int spawnSeriesCount = 0;
	protected BulgeType spawnSeriesType = null;

	protected ActionState actionState = ActionState.IDLE;
	protected int actionTimer = 0;

	protected Vec3 actionTargetPos = null;

	protected int screenShakeTimer = 0;

	protected int hitCounter = 0;
	protected float damageCounter = 0.0F;

	protected int deathTicks = 0;
	private Vec3 deathSpazzMotion = Vec3.ZERO;

	private final BetweenlandsServerBossBar bossInfo;

	public SludgeMenace(EntityType<? extends AbstractMovingWallCreature> type, Level level) {
		super(type, level);
		//经验在死亡动作里手动掉，避免原版再掉一份
		this.xpReward = 0;
		this.bossInfo = new BetweenlandsServerBossBar(this.getDisplayName(), BossType.NORMAL_BOSS);
	}

	public static AttributeSupplier.Builder registerAttributes() {
		return WallRoot.registerAttributes()
			.add(Attributes.MAX_HEALTH, 600.0D)
			.add(Attributes.ATTACK_DAMAGE, 6.0D);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ACTION_STATE, ActionState.IDLE.ordinal());
		builder.define(SUCKING, false);
		builder.define(BOSS_BAR_ID, Optional.empty());
	}

	//TODO 掉落表：1.12 的 LootTableRegistry.SLUDGE_MENACE 在 1.21 仓库里还没有，注册后在这里覆盖 getLootTable()

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new SludgeMenaceArmAttackGoal(this));
		this.goalSelector.addGoal(3, new SludgeMenaceActionGoal(this, 10, 40));
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
		SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
		//固定贴在脚下方块上，朝上、正面朝北
		this.setPositionToAnchor(this.blockPosition().below(), Direction.UP, Direction.NORTH);
		return data;
	}

	@Override
	protected float[][] getArmCrossSection() {
		float w = this.getFullArmWidth();
		return new float[][] {
			{-w, w},
			{-w, -w},
			{w, -w},
			{w, w}
		};
	}

	@Override
	protected float getNodeSize(int node) {
		return 0.2F + node / (float) this.getNumSegments() * 0.75F;
	}

	@Override
	protected int getNumSegments() {
		return 16;
	}

	@Override
	protected float getFullArmWidth() {
		return 0.55F;
	}

	@Override
	protected float getArmLengthSlack() {
		return 0.25F;
	}

	@Override
	public float getArmLength() {
		//1.12 的 MAX_ARM_LENGTH
		return 9.0F;
	}

	@Override
	public float getArmSize(float partialTicks) {
		if (this.tickCount < 10) {
			return (float) Math.pow((this.tickCount + partialTicks) / 10.0F, 6.0F);
		} else if (!this.isAlive()) {
			return (float) Math.max(0, 1 - Math.pow(this.deathTicks / 130.0F, 8.0F));
		}
		return super.getArmSize(partialTicks);
	}

	@Override
	public boolean canResideInBlock(BlockPos pos, Direction facing, Direction facingUp) {
		return this.isValidBlockForMovement(pos, this.level().getBlockState(pos));
	}

	@Override
	protected boolean isValidBlockForMovement(BlockPos pos, BlockState state) {
		return state.isSolidRender(this.level(), pos) && state.isCollisionShapeFullBlock(this.level(), pos) && state.getDestroySpeed(this.level(), pos) > 0;
	}

	@Override
	protected boolean isTravelBlocked() {
		//只在被挡住、当前锚点无效或身处史莱姆蠕虫地牢时移动
		if (super.isTravelBlocked() || this.checkAnchorHere(AnchorChecks.BLOCKS) == 0) {
			return true;
		}
		for (LocationStorage loc : LocationStorage.getLocations(this.level(), this.getBoundingBox())) {
			if (loc.getType() == EnumLocationType.SLUDGE_WORM_DUNGEON && loc.isInside(this)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(DamageSource source) {
		return SoundRegistry.SLUDGE_MENACE_HURT.get();
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return SoundRegistry.SLUDGE_MENACE_DEATH.get();
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundRegistry.SLUDGE_MENACE_LIVING.get();
	}

	@Override
	public int getAmbientSoundInterval() {
		return 100;
	}

	public ActionState getActionState() {
		return this.actionState;
	}

	public int getActionTimer() {
		return this.actionTimer;
	}

	public boolean isSuckingTarget() {
		return this.getEntityData().get(SUCKING);
	}

	private void setSucking(boolean sucking) {
		this.getEntityData().set(SUCKING, sucking);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("death_ticks", this.deathTicks);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.deathTicks = tag.getInt("death_ticks");
		if (this.hasCustomName()) {
			this.bossInfo.setName(this.getDisplayName());
		}
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.bossInfo.setName(this.getDisplayName());
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
		if (!this.getEntityData().get(BOSS_BAR_ID).isPresent() || this.bossInfo.getId() != this.getBossBarId()) {
			this.getEntityData().set(BOSS_BAR_ID, Optional.of(this.bossInfo.getId()));
		}
	}

	@Override
	public @Nullable UUID getBossBarId() {
		return this.getEntityData().get(BOSS_BAR_ID).orElse(null);
	}

	//Boss 音乐
	@Override
	public @Nullable SoundEvent getMusicFile(@Nullable Player listener) {
		return SoundRegistry.PIT_OF_DECAY_LOOP.get();
	}

	@Override
	public double getMusicRange(@Nullable Player listener) {
		return 32.0D;
	}

	@Override
	public boolean isMusicActive(@Nullable Player listener) {
		return this.isAlive();
	}

	@Override
	public int getMusicLayer(@Nullable Player listener) {
		return EntityMusicLayers.BOSS;
	}

	@Override
	public float getShakeIntensity(Entity viewer) {
		if (this.screenShakeTimer > 0) {
			float dstMul = Mth.clamp(1.0F - this.distanceTo(viewer) / 24.0F, 0, 1);
			return dstMul * this.screenShakeTimer / 10.0F * 0.2F;
		}
		return 0;
	}

	@Override
	public AABB getBoundingBoxForCulling() {
		AABB box = super.getBoundingBoxForCulling();
		for (PartEntity<?> part : this.getParts()) {
			box = box.minmax(part.getBoundingBox());
		}
		return box;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public void tick() {
		if (this.level().isClientSide()) {
			this.actionState = ActionState.values()[this.getEntityData().get(ACTION_STATE)];
		}

		if (this.actionState != ActionState.IDLE) {
			this.actionTimer++;
		} else {
			this.actionTimer = 0;
		}

		Vec3 armGravity = new Vec3(0, 0.5F, 0);

		switch (this.actionState) {
			case SLAM -> armGravity = Vec3.ZERO;
			case POKE -> armGravity = new Vec3(0, 0.8F, 0);
			case STUNNED -> {
				float str = 0.2F;
				armGravity = new Vec3((this.getRandom().nextFloat() - 0.5F) * str, (this.getRandom().nextFloat() - 0.5F) * str, (this.getRandom().nextFloat() - 0.5F) * str);
			}
			default -> {
			}
		}

		int segIdx = 0;
		for (ArmSegment segment : this.armSegments) {
			segment.motion = armGravity.scale(1 - segIdx / (float) this.armSegments.size());
			segIdx++;
		}

		if (this.screenShakeTimer > 0) {
			this.screenShakeTimer--;
		}

		//出场动画：手臂从根部笔直伸出
		if (this.tickCount < 10 && this.rootTip != null) {
			Vec3 fwd = new Vec3(this.getFacing().step());
			Vec3 straightPos = this.position().add(fwd.scale(this.getArmSize(1) * (this.getArmLength() + 1)));
			this.rootTip.setPos(straightPos.x, straightPos.y, straightPos.z);
		}

		super.tick();

		this.updateBulges(this.getParts());

		if (this.level().isClientSide()) {
			this.spawnTipParticles();
		} else if (this.isAlive()) {
			this.healWhenAlone();
		}
	}

	/** 附近没有玩家时缓慢回血 */
	protected void healWhenAlone() {
		if (this.tickCount % 12 != 0 || this.getHealth() >= this.getMaxHealth()) {
			return;
		}

		final double rangeXZ = 14;
		final double rangeY = 13;

		List<Player> nearby = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(rangeXZ, rangeXZ, rangeXZ),
			p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(this.getX(), this.getY(), this.getZ()) <= rangeXZ * rangeXZ && Math.abs(p.getY() - this.getY()) <= rangeY);

		if (nearby.isEmpty()) {
			this.heal(1);
		}
	}

	protected void updateBulges(PartEntity<?>[] parts) {
		Iterator<Bulge> it = this.bulges.iterator();

		while (it.hasNext()) {
			Bulge bulge = it.next();

			bulge.prevPosition = bulge.position;
			bulge.prevSize = bulge.size;

			bulge.position += bulge.type.speed;

			if (bulge.position >= 0.95F) {
				bulge.size -= 0.1F;

				if (bulge.size < 0.0F) {
					bulge.size = 0.0F;
				}
			}

			if (bulge.position >= 1.0F) {
				bulge.position = 1.0F;

				it.remove();

				if (!this.level().isClientSide() && parts.length >= 2) {
					this.spawnBulgeEntity(bulge.type, parts);
				}
			}
		}
	}

	/** 隆起成熟，从尖端吐出实体 */
	protected void spawnBulgeEntity(BulgeType type, PartEntity<?>[] parts) {
		Vec3 dir = parts[parts.length - 1].position().subtract(parts[parts.length - 2].position());

		if (dir.lengthSqr() < 1.0E-6D) {
			dir = new Vec3(this.getFacing().step());
		}

		dir = dir.normalize();

		Entity mob = type.create(this.level());

		if (mob == null) {
			return;
		}

		if (mob instanceof SludgeBall ball) {
			ball.setOwner(this);
		}

		float spawnOffset = -0.5F;
		Vec3 tip = this.rootTip.position();

		mob.moveTo(tip.x + dir.x * spawnOffset, tip.y + dir.y * spawnOffset, tip.z + dir.z * spawnOffset, 0, 0);
		mob.setDeltaMovement(dir.scale(0.85D));

		if (mob instanceof Leech leech && this.getTarget() != null) {
			leech.setTarget(this.getTarget());
		}

		this.level().addFreshEntity(mob);

		this.playSound(SoundRegistry.SLUDGE_MENACE_SPIT.get(), 1, 1);
	}

	/** 尖端烟雾粒子 */
	protected void spawnTipParticles() {
		PartEntity<?>[] parts = this.getParts();

		if (parts.length <= 2) {
			return;
		}

		Vec3 dir = parts[parts.length - 1].position().subtract(parts[parts.length - 2].position());

		if (dir.lengthSqr() < 1.0E-6D) {
			return;
		}

		dir = dir.normalize().add((this.getRandom().nextFloat() - 0.5F) * 0.5F, 0, (this.getRandom().nextFloat() - 0.5F) * 0.5F).scale(0.1D);

		double x = parts[parts.length - 1].getX();
		double y = parts[parts.length - 1].getY() + parts[parts.length - 1].getBbHeight() / 2;
		double z = parts[parts.length - 1].getZ();

		int color = FastColor.ARGB32.color(100, 70, 0);

		TheBetweenlands.createParticle(ParticleRegistry.GAS_CLOUD.get(), this.level(), x, y, z,
			ParticleArgs.get().withMotion(dir.x, dir.y, dir.z).withColor(color).withScale(3.5F));

		TheBetweenlands.createParticle(ParticleRegistry.GAS_CLOUD.get(), this.level(), x, y, z,
			ParticleArgs.get().withMotion(dir.x, dir.y, dir.z).withColor(color).withScale(2.5F));
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean damaged = super.doHurtTarget(target);

		this.playSound(SoundRegistry.SLUDGE_MENACE_ATTACK.get(), 1, 1);

		if (this.actionState == ActionState.SWING) {
			if (!damaged && target instanceof LivingEntity living && living.isBlocking() && this.getRandom().nextInt(3) == 0) {
				//格挡成功有几率被震晕
				this.startAction(ActionState.STUNNED);
			} else if (damaged && target instanceof LivingEntity living) {
				double dx = this.rootTip.getX() - this.getX();
				double dz = this.rootTip.getZ() - this.getZ();

				double len = Math.sqrt(dx * dx + dz * dz);

				if (len > 1.0E-4D) {
					dx /= len;
					dz /= len;
				}

				living.push(dz * 1.75D, 0.35D, -dx * 1.75D);
				living.hurtMarked = true;
			}
		}

		return damaged;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_FIRE)) {
			return false;
		}

		if (super.hurt(source, amount)) {
			if (!this.level().isClientSide() && this.actionState == ActionState.POKE) {
				this.damageCounter += amount;
				this.hitCounter++;

				//吸取被打断
				if ((this.damageCounter >= 15 || this.hitCounter >= 6) && this.isSuckingTarget()) {
					this.startAction(ActionState.IDLE);
				}
			}

			return true;
		}

		return false;
	}

	@Override
	protected void tickDeath() {
		this.bossInfo.setProgress(0);

		++this.deathTicks;

		if (!this.level().isClientSide()) {
			if (this.actionState != ActionState.DEATH) {
				this.startAction(ActionState.DEATH);
			}

			if (this.deathTicks > 100 && this.deathTicks % 5 == 0) {
				this.spawnXp(800);
			}

			if (this.deathTicks > 130) {
				this.spawnXp(3000);
				this.defeatDungeon();
				this.discard();
			}
		}
	}

	private void spawnXp(int amount) {
		int xp = amount;
		while (xp > 0) {
			int dropXP = ExperienceOrb.getExperienceValue(xp);
			xp -= dropXP;
			this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), dropXP));
		}
	}

	/** 解除地牢方块守卫并标记地牢已通关 */
	private void defeatDungeon() {
		for (LocationStorage location : LocationStorage.getLocations(this.level(), this.position().add(0, 2, 0))) {
			if (location.getType() != EnumLocationType.SLUDGE_WORM_DUNGEON) {
				continue;
			}

			if (location.getGuard() != null) {
				location.getGuard().clear(this.level());
				location.setDirty(true);
			}

			if (location instanceof LocationSludgeWormDungeon dungeon) {
				dungeon.setDefeated(true);
			}
		}
	}

	@Override
	protected Vec3 updateTargetTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		return switch (this.actionState) {
			case IDLE -> this.updateIdleTargetTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			case SLAM -> this.updateSlamTargetTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			case POKE -> this.updatePokeTargetTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			case SWING -> this.updateSwingTargetTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			case SPIT_MOBS -> this.updateSpitMobsTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			case STUNNED -> this.updateStunnedTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
			default -> this.updateDeathTipPos(armStartWorld, maxArmLength, dirFwd, dirUp);
		};
	}

	protected Vec3 updateDeathTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		if (this.getRandom().nextInt(2) == 0) {
			float vel = 2.0F + this.getRandom().nextFloat() * 4.0F;
			this.deathSpazzMotion = new Vec3((this.getRandom().nextFloat() - 0.5F) * vel, (this.getRandom().nextFloat() - 0.5F) * vel + 1.25F, (this.getRandom().nextFloat() - 0.5F) * vel);
		}

		return this.rootTip.position().add(this.deathSpazzMotion);
	}

	protected Vec3 updateStunnedTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		if (this.actionTimer >= 150) {
			this.startAction(ActionState.IDLE);
		}

		Vec3 moveDir = this.position().subtract(this.rootTip.position()).normalize().scale(0.02F);

		float str = 0.2F;

		return this.rootTip.position().add((this.getRandom().nextFloat() - 0.5F) * str + moveDir.x, (this.getRandom().nextFloat() - 0.5F) * str + 0.01F, (this.getRandom().nextFloat() - 0.5F) * str + moveDir.z);
	}

	protected Vec3 updateSpitMobsTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		if (this.actionTimer < 200 && this.bulgeSpawnCooldown-- <= 0) {
			if (this.spawnSeriesType == null) {
				this.pickAndAddBulge();
			} else {
				this.addBulge(this.spawnSeriesType);

				this.spawnSeriesCount--;

				if (this.spawnSeriesCount <= 0) {
					this.spawnSeriesCount = 0;
					this.spawnSeriesType = null;
				}
			}

			if (this.spawnSeriesType == null) {
				this.bulgeSpawnCooldown = 15 + this.getRandom().nextInt(15);
			} else {
				this.bulgeSpawnCooldown = 4;
			}
		}

		if (this.actionTimer >= 200 && this.bulges.isEmpty()) {
			this.startAction(ActionState.IDLE);
		}

		float furthestPos = 0.0F;
		Bulge nextBulge = null;

		for (Bulge bulge : this.bulges) {
			if (bulge.position > furthestPos) {
				furthestPos = bulge.position;
				nextBulge = bulge;
			}
		}

		this.armMovementTicks++;

		Vec3 targetTipPos = armStartWorld.add(dirFwd.scale(maxArmLength + 1.0F));

		LivingEntity target = this.getTarget();

		if (nextBulge != null && nextBulge.type == BulgeType.LARGE_SLUDGE_WORM) {
			float rx = (float) Math.cos(this.tickCount * 0.05F);
			float rz = (float) Math.sin(this.tickCount * 0.05F);

			targetTipPos = armStartWorld.add(dirFwd.scale(maxArmLength / 2)).add(rx * 2, 0, rz * 2);
		} else if (nextBulge != null && nextBulge.type == BulgeType.LEECH && target != null) {
			Vec3 bendPos = armStartWorld.add(dirFwd.scale(maxArmLength));

			Vec3 targetDir = target.position().subtract(bendPos).normalize().scale(5);

			targetTipPos = bendPos.add(targetDir);
		} else {
			float idleX = Mth.cos(this.armMovementTicks / 9.0F) * 0.75F;
			float idleY = Mth.sin(this.armMovementTicks / 7.0F) * 0.75F;
			float idleZ = (Mth.cos(this.armMovementTicks / 15.0F) + 1) * 0.25F;

			float forwardPos = (float) dirFwd.dot(targetTipPos.subtract(armStartWorld));
			float offsetZ = 0.0F;
			if (forwardPos < 1.0F) {
				offsetZ = 1.0F - forwardPos;
			}

			targetTipPos = targetTipPos.add(dirUp.scale(idleY)).add(dirFwd.cross(dirUp).scale(idleX)).add(dirFwd.scale(offsetZ - idleZ));
		}

		Vec3 tipPos = this.rootTip.position();

		Vec3 diff = targetTipPos.subtract(tipPos);

		targetTipPos = tipPos.add(diff.normalize().scale(Math.min(diff.length(), 0.5D)));

		return targetTipPos;
	}

	/** 按权重从可用类型里挑一个隆起，系列类型顺带开系列 */
	private void pickAndAddBulge() {
		List<BulgeType> available = new ArrayList<>();

		AABB checkAabb = this.getBoundingBox().inflate(12, 1, 12).expandTowards(0, 11, 0);

		Map<BulgeType, Integer> counts = new EnumMap<>(BulgeType.class);
		for (Bulge bulge : this.bulges) {
			counts.merge(bulge.type, 1, Integer::sum);
		}

		for (BulgeType bulgeType : BulgeType.values()) {
			int existing = this.level().getEntitiesOfClass(Entity.class, checkAabb, bulgeType::matches).size() + counts.getOrDefault(bulgeType, 0);
			if (existing < bulgeType.maxEntityCount && (bulgeType.spawnSeries <= 1 || this.bulges.isEmpty())) {
				available.add(bulgeType);
			}
		}

		if (available.isEmpty()) {
			return;
		}

		int totalWeight = 0;
		for (BulgeType bulgeType : available) {
			totalWeight += bulgeType.spawnWeight;
		}

		int rnd = this.getRandom().nextInt(Math.max(1, totalWeight));
		BulgeType picked = available.get(available.size() - 1);

		for (BulgeType bulgeType : available) {
			rnd -= bulgeType.spawnWeight;
			if (rnd < 0) {
				picked = bulgeType;
				break;
			}
		}

		this.addBulge(picked);

		if (picked.spawnSeries > 1) {
			this.spawnSeriesCount = picked.spawnSeries;
			this.spawnSeriesType = picked;
		}
	}

	protected Vec3 updateSwingTargetTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		float prevDrive = (this.actionTimer - 1) * 0.07F * (1.0F + (this.actionTimer - 1) / 300.0F * 2.0F);
		float drive = this.actionTimer * 0.07F * (1.0F + this.actionTimer / 300.0F * 2.0F);

		float prevDriveMod = prevDrive % ((float) Math.PI * 2);
		float driveMod = drive % ((float) Math.PI * 2);

		if (prevDriveMod <= 1F && driveMod > 1F) {
			this.playSound(SoundRegistry.SLUDGE_MENACE_ATTACK.get(), 1, 1);
		}

		if (this.actionTimer >= 300) {
			this.startAction(ActionState.IDLE);
		}

		float swingLength = maxArmLength + 0.2F;

		Vec3 targetTipPos = armStartWorld.add(Math.cos(drive) * swingLength, 1.8F + (Math.sin(drive * 0.28F) + 1) * 2.2F, Math.sin(drive) * swingLength);

		Vec3 tipPos = this.rootTip.position();

		Vec3 diff = targetTipPos.subtract(tipPos);

		targetTipPos = tipPos.add(diff.normalize().scale(Math.min(diff.length(), 0.5D + this.actionTimer / 300.0F * 2.5D)));

		return targetTipPos;
	}

	protected Vec3 updatePokeTargetTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		LivingEntity target = this.getTarget();

		if (this.isSuckingTarget()) {
			if (target == null || !target.isAlive() || target.getHealth() <= 4.0F || this.actionTimer >= 200) {
				this.startAction(ActionState.IDLE);
			} else {
				Vec3 tip = this.rootTip.position();

				//把目标拖向尖端
				Vec3 suckVec = tip.subtract(target.position());

				if (suckVec.length() > 0.25D) {
					target.setDeltaMovement(suckVec.normalize().scale(0.35D));
					target.hurtMarked = true;
				}

				if (!this.level().isClientSide() && this.tickCount % 10 == 0) {
					float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

					if (target.hurt(this.damageSources().mobAttack(this), dmg * 0.5F)) {
						this.heal(dmg * 1.5F);
					}
				}

				this.armMovementTicks++;

				float idleX = Mth.cos(this.armMovementTicks / 4.0F) * 0.75F;
				float idleY = Mth.sin(this.armMovementTicks / 3.0F) * 0.75F;
				float idleZ = (Mth.cos(this.armMovementTicks / 8.0F) + 1) * 0.25F;

				return target.position().add(idleX, idleY + 1.5F, idleZ);
			}
		}

		this.damageCounter = 0.0F;
		this.hitCounter = 0;

		float drive = this.actionTimer;

		if (drive < 43 && target != null) {
			this.actionTargetPos = target.position();
		}

		if (drive < 40) {
			Vec3 bendPos = armStartWorld.add(dirFwd.scale(maxArmLength));

			Vec3 targetDir = new Vec3(3, 0, 0);

			if (target != null) {
				targetDir = target.position().subtract(bendPos).normalize().scale(5);
			}

			return bendPos.add(targetDir);
		} else if (drive < 48) {
			float speed = (drive - 40) / 8.0F * 4.0F;

			Vec3 targetTipPos = armStartWorld.add(dirFwd.scale(maxArmLength));

			if (this.actionTargetPos != null) {
				targetTipPos = this.actionTargetPos.add(0, target != null ? target.getBbHeight() / 2.0D : 0, 0);
			}

			Vec3 tipPos = this.rootTip.position();

			Vec3 tipDiff = targetTipPos.subtract(tipPos);

			return tipPos.add(tipDiff.normalize().scale(Math.min(tipDiff.length(), speed)));
		}

		//冲到位置后抓住目标开始吸取
		if (target != null && this.rootTip.position().distanceTo(target.position().add(0, target.getBbHeight() / 2.0D, 0)) < 3.5D) {
			this.setSucking(true);
		} else if (this.actionTimer >= 70) {
			this.startAction(ActionState.IDLE);
		}

		return this.rootTip.position();
	}

	protected Vec3 updateSlamTargetTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		float drive = this.actionTimer;
		LivingEntity target = this.getTarget();

		if (drive < 58 && target != null) {
			this.actionTargetPos = target.position();
		}

		float rot;

		if (drive < 20) {
			rot = (float) Math.PI / 2;
		} else if (drive < 60) {
			float slap = (drive - 20) / 40.0F;
			float s = 6;
			float a = 6;
			rot = (float) Math.pow(slap, a + slap * s) * (float) (Math.PI / 2) + (float) Math.PI / 2;
		} else {
			rot = (float) Math.PI;
		}

		Vec3 targetDir = new Vec3(maxArmLength + 1, 0, 0);

		if (this.actionTargetPos != null) {
			targetDir = armStartWorld.subtract(this.actionTargetPos).normalize().scale(maxArmLength + 1.0F);
		}

		if (this.actionTimer >= 90) {
			this.startAction(ActionState.IDLE);
		}

		if (!this.level().isClientSide() && this.actionTimer == 63) {
			this.startSlamHit();

			for (PartEntity<?> part : this.getParts()) {
				BlockPos pos = part.blockPosition().below();

				BlockPos spawnPos = null;

				if (!this.level().isEmptyBlock(pos)) {
					spawnPos = pos;
				} else {
					for (int i = 0; i < 5; i++) {
						pos = pos.above();

						if (this.level().isEmptyBlock(pos)) {
							spawnPos = pos.below();
							break;
						}
					}
				}

				if (spawnPos != null) {
					SludgeJet jet = new SludgeJet(EntityRegistry.SLUDGE_JET.get(), this.level());
					jet.moveTo(part.getX() + this.getRandom().nextFloat() - 0.5F, spawnPos.getY() + 0.5D, part.getZ() + this.getRandom().nextFloat() - 0.5F, 0, 0);
					this.level().addFreshEntity(jet);
				}
			}
		}

		Vec3 targetTipPos = armStartWorld.add(targetDir.x * Math.cos(rot), Math.sin(rot) * targetDir.length(), targetDir.z * Math.cos(rot));

		Vec3 tipPos = this.rootTip.position();

		Vec3 diff = targetTipPos.subtract(tipPos);

		targetTipPos = tipPos.add(diff.normalize().scale(Math.min(diff.length(), 0.5D + this.actionTimer / 90.0F * 5.0D)));

		return targetTipPos;
	}

	protected Vec3 updateIdleTargetTipPos(Vec3 armStartWorld, float maxArmLength, Vec3 dirFwd, Vec3 dirUp) {
		float flailingStrength = this.swinging ? (1 - this.attackAnim) : this.hurtTime > 0 ? (this.hurtTime / (float) this.hurtDuration) * 0.5F : 0.0F;

		this.armMovementTicks += 1 + (int) (flailingStrength * 10);

		float idleX = Mth.cos(this.armMovementTicks / 9.0F) * 1.25F;
		float idleY = Mth.sin(this.armMovementTicks / 7.0F) * 0.25F;
		float idleZ = (Mth.cos(this.armMovementTicks / 15.0F) + 1) * 0.75F;

		Vec3 targetTipPos = armStartWorld.add(dirFwd.scale(maxArmLength));

		LivingEntity target = this.getTarget();

		if (target != null) {
			targetTipPos = target.position().add(0, target.getBbHeight() / 2, 0);
		}

		float forwardPos = (float) dirFwd.dot(targetTipPos.subtract(armStartWorld));
		float offsetZ = 0.0F;
		if (forwardPos < 1.0F) {
			offsetZ = 1.0F - forwardPos;
		}

		targetTipPos = targetTipPos.add(dirUp.scale(idleY)).add(dirFwd.cross(dirUp).scale(idleX)).add(dirFwd.scale(offsetZ - idleZ));

		Vec3 tipPos = this.rootTip.position();

		Vec3 tipDiff = targetTipPos.subtract(tipPos);

		targetTipPos = tipPos.add(tipDiff.normalize().scale(Math.min(tipDiff.length(), 0.125D + flailingStrength * 0.8D)));

		return targetTipPos;
	}

	@Override
	public void handleEntityEvent(byte id) {
		super.handleEntityEvent(id);

		BulgeType bulgeType = BulgeType.byEventId(id);

		if (bulgeType != null) {
			this.addBulge(bulgeType);
		} else if (id == EVENT_START_ACTION) {
			this.startAction(ActionState.values()[this.getEntityData().get(ACTION_STATE)]);
		} else if (id == EVENT_SLAM_HIT) {
			this.startSlamHit();
		}
	}

	protected void startAction(ActionState action) {
		this.actionState = action;
		this.actionTimer = 0;
		this.setSucking(false);

		if (!this.level().isClientSide()) {
			this.getEntityData().set(ACTION_STATE, action.ordinal());
			this.level().broadcastEntityEvent(this, EVENT_START_ACTION);
		}
	}

	protected void startSlamHit() {
		this.screenShakeTimer = 10;

		this.playSound(SoundRegistry.WALL_SLAM.get(), 2, 1);
		this.playSound(SoundRegistry.SLUDGE_MENACE_ATTACK.get(), 1, 1);

		if (!this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, EVENT_SLAM_HIT);
		}
	}

	protected void addBulge(BulgeType type) {
		Bulge bulge = new Bulge();
		bulge.prevSize = bulge.size = type.size;
		bulge.prevPosition = bulge.position = 0.0F;
		bulge.renderSize = type.size;
		bulge.renderPosition = 0.0F;
		bulge.type = type;

		this.bulges.add(bulge);

		if (!this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, type.eventId);
		}
	}

	/** 渲染器用：带插值的隆起列表 */
	public List<Bulge> getBulges(float partialTicks) {
		for (Bulge bulge : this.bulges) {
			bulge.renderPosition = bulge.prevPosition + (bulge.position - bulge.prevPosition) * partialTicks;
			bulge.renderSize = bulge.prevSize + (bulge.size - bulge.prevSize) * partialTicks;
		}
		return this.bulges;
	}

	/** 手臂扫到任何一段都会攻击 */
	protected static class SludgeMenaceArmAttackGoal extends Goal {
		protected final SludgeMenace menace;
		protected int attackTicks;

		public SludgeMenaceArmAttackGoal(SludgeMenace entity) {
			this.menace = entity;
		}

		@Override
		public boolean canUse() {
			return this.menace.isAlive() && this.menace.getTarget() != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.canUse();
		}

		@Override
		public void tick() {
			Entity target = this.menace.getTarget();

			if (this.attackTicks > 0) {
				this.attackTicks--;
				return;
			}

			if (target == null || !this.menace.isAlive()) {
				return;
			}

			AABB targetAabb = target.getBoundingBox();

			boolean attacked = false;

			Set<Entity> attackedSet = new HashSet<>();

			for (PartEntity<?> part : this.menace.getParts()) {
				if (!attackedSet.contains(target) && targetAabb.intersects(part.getBoundingBox())) {
					attacked = true;

					if (this.menace.doHurtTarget(target)) {
						attackedSet.add(target);
					}
				}

				List<LivingEntity> collidingList = this.menace.level().getEntitiesOfClass(LivingEntity.class, part.getBoundingBox(), e -> !(e instanceof Enemy) && e != target && !attackedSet.contains(e));

				for (LivingEntity colliding : collidingList) {
					attacked = true;

					if (this.menace.doHurtTarget(colliding)) {
						attackedSet.add(colliding);
					}
				}
			}

			if (attacked) {
				this.menace.swing(InteractionHand.MAIN_HAND);
				this.attackTicks = 20;
			}
		}
	}

	/** 空闲一段时间后随机挑一个动作 */
	protected static class SludgeMenaceActionGoal extends Goal {
		protected final SludgeMenace menace;

		protected int cooldown;
		protected final int minCooldown;
		protected final int maxCooldown;

		public SludgeMenaceActionGoal(SludgeMenace entity, int minCooldown, int maxCooldown) {
			this.menace = entity;
			this.minCooldown = minCooldown;
			this.maxCooldown = maxCooldown;
			this.cooldown = this.minCooldown;
		}

		@Override
		public boolean canUse() {
			if (this.menace.actionState == ActionState.IDLE && this.menace.getTarget() != null && this.menace.isAlive()) {
				return this.cooldown-- <= 0;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return false;
		}

		@Override
		public void start() {
			int nr = this.menace.getRandom().nextInt(100);

			if (nr <= 17) {
				this.menace.startAction(ActionState.SPIT_MOBS);
			} else if (nr <= 34) {
				this.menace.startAction(ActionState.SWING);
			} else if (nr <= 67) {
				this.menace.startAction(ActionState.POKE);
			} else {
				this.menace.startAction(ActionState.SLAM);
			}
		}

		@Override
		public void stop() {
			this.cooldown = this.minCooldown + this.menace.getRandom().nextInt(Math.max(1, this.maxCooldown - this.minCooldown));
		}
	}
}
