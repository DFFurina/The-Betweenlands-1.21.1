package thebetweenlands.common.entity.draeton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.world.SimpleMenuProvider;
import thebetweenlands.common.network.clientbound.SyncDraetonPartsPacket;
import thebetweenlands.common.network.clientbound.SyncDraetonLeakagesPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import thebetweenlands.api.entity.DraetonPuller;
import thebetweenlands.api.entity.NonDismountable;
import thebetweenlands.common.item.misc.MobItem;
import thebetweenlands.common.inventory.DraetonMenu;
import thebetweenlands.common.registries.FluidRegistry;
import thebetweenlands.common.registries.ItemRegistry;
import thebetweenlands.common.registries.SoundRegistry;
import thebetweenlands.util.Matrix;
import thebetweenlands.util.PlayerUtil;

/**
 * 飞艇本体。车体自己做物理，拉索/锚是 DraetonPhysicsPart，交互用 DraetonInteractionPart。
 * 生成：new Draeton(EntityType, Level)，尺寸建议 1.5 x 1.5，MobCategory.MISC。
 */
public class Draeton extends Entity implements IEntityWithComplexSpawn, NonDismountable {

	public static final int UPGRADE_SLOTS = 6;
	public static final int PULLER_SLOTS = 6;
	public static final int STORAGE_SLOTS = 4;
	public static final int FURNACE_SLOTS = 16;
	public static final int LEAKAGE_SLOTS = 16;

	private static final EntityDataAccessor<Integer> TIME_SINCE_HIT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DAMAGE_TAKEN = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> ANCHOR_DEPLOYED = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> ANCHOR_FIXATED = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> ANCHOR_LENGTH = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<BlockPos> ANCHOR_POS = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BLOCK_POS);

	private static final EntityDataAccessor<ItemStack> UPGRADE_1_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> UPGRADE_2_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> UPGRADE_3_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> UPGRADE_4_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> UPGRADE_5_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> UPGRADE_6_CONTENT = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.ITEM_STACK);
	private static final List<EntityDataAccessor<ItemStack>> UPGRADE_CONTENT = List.of(UPGRADE_1_CONTENT, UPGRADE_2_CONTENT, UPGRADE_3_CONTENT, UPGRADE_4_CONTENT, UPGRADE_5_CONTENT, UPGRADE_6_CONTENT);

	private static final EntityDataAccessor<Boolean> STORAGE_1_OPEN = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> STORAGE_2_OPEN = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> STORAGE_3_OPEN = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> STORAGE_4_OPEN = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.BOOLEAN);
	private static final List<EntityDataAccessor<Boolean>> STORAGE_OPEN = List.of(STORAGE_1_OPEN, STORAGE_2_OPEN, STORAGE_3_OPEN, STORAGE_4_OPEN);

	private static final EntityDataAccessor<Integer> BURNER_FUEL = SynchedEntityData.defineId(Draeton.class, EntityDataSerializers.INT);

	private Vec3 prevBalloonPos = Vec3.ZERO;
	private Vec3 balloonPos = Vec3.ZERO;
	private Vec3 balloonMotion = Vec3.ZERO;

	private boolean loading = false;

	private final SimpleContainer upgrades = new SimpleContainer(UPGRADE_SLOTS) {
		@Override
		public void setItem(int index, ItemStack stack) {
			// 拆掉熔炉升级时把里面的东西吐出来
			if (!Draeton.this.loading && !Draeton.this.level().isClientSide() && index >= 0 && index < 4 && (stack.isEmpty() || !Draeton.this.isFurnaceUpgrade(stack))) {
				Draeton.this.dropFurnaceContent(index);
			}
			super.setItem(index, stack);
		}
	};
	private final SimpleContainer pullers = new SimpleContainer(PULLER_SLOTS);
	private final SimpleContainer burner = new SimpleContainer(1);
	private final SimpleContainer furnaces = new SimpleContainer(FURNACE_SLOTS);

	public final List<DraetonPhysicsPart> physicsParts = new ArrayList<>();

	private int lerpSteps;
	private double lerpX;
	private double lerpY;
	private double lerpZ;
	private double lerpYaw;
	private double lerpPitch;

	private final List<Entity> loadedPullers = new ArrayList<>();

	private int nextPartId = 0;

	public float prevRotationRoll, rotationRoll;

	private boolean descend = false;

	private final DraetonInteractionPart[] parts;
	public final DraetonInteractionPart guiPart;
	public final DraetonInteractionPart upgradePart1;
	public final DraetonInteractionPart upgradePart2;
	public final DraetonInteractionPart upgradePart3;
	public final DraetonInteractionPart upgradePart4;
	public final DraetonInteractionPart upgradeAnchorPart;
	public final DraetonInteractionPart upgradeFramePart;
	public final DraetonInteractionPart burnerPart;
	public final DraetonInteractionPart balloonFront;
	public final DraetonInteractionPart balloonMiddle;
	public final DraetonInteractionPart balloonBack;

	private final DraetonInteractionPart[] leakageParts;

	@Nullable
	private DraetonPhysicsPart anchorPhysicsPart;

	protected boolean dropContents = true;

	public float upgradeCounterRoll = 0.0f;
	public float upgradeOpenTicks = 0.0f;

	private final int[] storageUsers = new int[STORAGE_SLOTS];
	private final int[] prevStorageOpenTicks = new int[STORAGE_SLOTS];
	private final int[] storageOpenTicks = new int[STORAGE_SLOTS];

	private boolean turnSoundRoll = false;
	private boolean turnSoundPitch = false;

	protected int fuelConversion = 6;
	protected int maxFuel = 1000 * this.fuelConversion * 4;

	private boolean wasBurnerRunning = false;

	private boolean playLeakLoop = false;
	private int prevLeakCount = 0;

	private List<DraetonLeakage> leakages = new ArrayList<>();

	protected int movementSyncTicks = 10;

	protected float crashSpeedThreshold = 0.25f;
	protected int crashCooldown = 20;

	protected float minAnchorLength = 0.25f;
	protected float maxAnchorLength = 8.0f;

	protected int anchorRetractTicks = 0;

	public float prevPulleyRotation = 0;
	public float pulleyRotation = 0;

	protected int pulleyRotationTicks = 0;

	protected final Map<Player, Integer> unmountTicks = new HashMap<>();
	protected final Map<Player, Integer> notSneakingTicks = new HashMap<>();

	protected double waterLevel = 0;

	public Draeton(EntityType<? extends Draeton> type, Level level) {
		super(type, level);

		this.guiPart = new DraetonInteractionPart(this, "gui", 0.5f, 0.5f, false);
		this.upgradePart1 = new DraetonInteractionPart(this, "upgrade_1", 0.5f, 0.75f, false);
		this.upgradePart2 = new DraetonInteractionPart(this, "upgrade_2", 0.5f, 0.75f, false);
		this.upgradePart3 = new DraetonInteractionPart(this, "upgrade_3", 0.5f, 0.75f, false);
		this.upgradePart4 = new DraetonInteractionPart(this, "upgrade_4", 0.5f, 0.75f, false);
		this.burnerPart = new DraetonInteractionPart(this, "burner", 0.75f, 0.2f, false);
		this.upgradeAnchorPart = new DraetonInteractionPart(this, "upgrade_anchor", 0.5f, 0.75f, false);
		this.upgradeFramePart = new DraetonInteractionPart(this, "upgrade_frame", 0.5f, 0.5f, false);
		this.balloonFront = new DraetonInteractionPart(this, "balloon_front", 1.5f, 1.0f, true);
		this.balloonMiddle = new DraetonInteractionPart(this, "balloon_middle", 1.5f, 1.0f, true);
		this.balloonBack = new DraetonInteractionPart(this, "balloon_back", 1.5f, 1.0f, true);

		DraetonInteractionPart[] mainParts = new DraetonInteractionPart[]{
				this.guiPart, this.upgradePart1, this.upgradePart2, this.upgradePart3, this.upgradePart4,
				this.burnerPart, this.upgradeAnchorPart, this.upgradeFramePart,
				this.balloonFront, this.balloonMiddle, this.balloonBack
		};

		this.leakageParts = new DraetonInteractionPart[LEAKAGE_SLOTS];
		for (int i = 0; i < LEAKAGE_SLOTS; i++) {
			this.leakageParts[i] = new DraetonInteractionPart(this, "leakage_" + i, 0.5f, 0.5f, false);
		}

		this.parts = new DraetonInteractionPart[mainParts.length + LEAKAGE_SLOTS];
		System.arraycopy(mainParts, 0, this.parts, 0, mainParts.length);
		System.arraycopy(this.leakageParts, 0, this.parts, mainParts.length, LEAKAGE_SLOTS);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(TIME_SINCE_HIT, 0);
		builder.define(DAMAGE_TAKEN, 0.0f);
		builder.define(ANCHOR_DEPLOYED, false);
		builder.define(ANCHOR_FIXATED, false);
		builder.define(ANCHOR_LENGTH, 0.0f);
		builder.define(ANCHOR_POS, BlockPos.ZERO);
		for (EntityDataAccessor<ItemStack> param : UPGRADE_CONTENT) {
			builder.define(param, ItemStack.EMPTY);
		}
		for (EntityDataAccessor<Boolean> param : STORAGE_OPEN) {
			builder.define(param, false);
		}
		builder.define(BURNER_FUEL, 0);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);

		if (this.level().isClientSide()) {
			for (int i = 0; i < UPGRADE_SLOTS; i++) {
				EntityDataAccessor<ItemStack> param = UPGRADE_CONTENT.get(i);
				if (param.equals(key)) {
					this.upgrades.setItem(i, this.entityData.get(param));
				}
			}
		}

		if (ANCHOR_DEPLOYED.equals(key)) {
			if (this.isAnchorDeployed()) {
				if (!this.level().isClientSide()) {
					this.setAnchorLength(this.maxAnchorLength);
				} else {
					this.pulleyRotationTicks = 10;
				}
			}

			if (this.level().isClientSide() && !this.isAnchorDeployed()) {
				this.playPulleySound();
			}
		}
	}

	@Override
	public void onAddedToLevel() {
		super.onAddedToLevel();

		// lerp 从真实位置起步
		this.lerpX = this.getX();
		this.lerpY = this.getY();
		this.lerpZ = this.getZ();
		this.lerpYaw = this.getYRot();
		this.lerpPitch = this.getXRot();

		this.prevBalloonPos = this.balloonPos = this.position().add(0, 2, 0);

		if (!this.level().isClientSide()) {
			this.anchorPhysicsPart = new DraetonPhysicsPart(DraetonPhysicsPart.Type.ANCHOR, this, this.nextPartId++, 0);
			this.physicsParts.add(this.anchorPhysicsPart);
		}
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		ListTag list = new ListTag();
		for (DraetonPhysicsPart part : this.physicsParts) {
			if (part.type != DraetonPhysicsPart.Type.PULLER) {
				continue;
			}

			CompoundTag tag = new CompoundTag();
			tag.putInt("Slot", part.slot);
			tag.putDouble("x", part.x);
			tag.putDouble("y", part.y);
			tag.putDouble("z", part.z);

			Entity entity = part.getEntity();
			if (entity != null && entity.isAlive()) {
				CompoundTag entityNbt = new CompoundTag();
				entity.saveWithoutId(entityNbt);
				entityNbt.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
				tag.put("Entity", entityNbt);
			}

			list.add(tag);
		}
		nbt.put("PhysicsParts", list);

		nbt.putBoolean("AnchorDeployed", this.isAnchorDeployed());
		nbt.putBoolean("AnchorFixated", this.isAnchorFixated());
		nbt.put("AnchorPos", NbtUtils.writeBlockPos(this.getAnchorPos()));

		this.saveItems(nbt, "Upgrades", this.upgrades);
		this.saveItems(nbt, "Pullers", this.pullers);
		this.saveItems(nbt, "FurnacesInventory", this.furnaces);
		this.saveItems(nbt, "BurnerInventory", this.burner);

		nbt.putInt("BurnerFuel", this.getBurnerFuel());

		ListTag leakagesNbt = new ListTag();
		for (DraetonLeakage leakage : this.leakages) {
			leakagesNbt.add(leakage.save());
		}
		nbt.put("Leakages", leakagesNbt);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		this.loading = true;

		this.lerpX = this.getX();
		this.lerpY = this.getY();
		this.lerpZ = this.getZ();
		this.lerpYaw = this.getYRot();
		this.lerpPitch = this.getXRot();

		this.loadedPullers.clear();
		this.physicsParts.clear();
		this.anchorPhysicsPart = null;

		ListTag list = nbt.getList("PhysicsParts", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag tag = list.getCompound(i);

			DraetonPhysicsPart part = new DraetonPhysicsPart(DraetonPhysicsPart.Type.PULLER, this, this.nextPartId++, tag.getInt("Slot"));

			Vec3 partPos = new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));

			final Vec3 pos = this.position().add(this.getPullPoint(part, 1));

			// 超出绳长的部件拉回来，否则拉索实体会一生成就被卸载
			Vec3 diff = partPos.subtract(pos);
			if (diff.length() > this.getMaxTetherLength(part)) {
				partPos = pos.add(diff.normalize().scale(this.getMaxTetherLength(part)));
			}

			part.x = partPos.x;
			part.y = partPos.y;
			part.z = partPos.z;

			if (tag.contains("Entity", Tag.TAG_COMPOUND)) {
				Entity entity = EntityType.loadEntityRecursive(tag.getCompound("Entity"), this.level(), e -> e);

				if (entity instanceof DraetonPuller puller) {
					puller.setPuller(this, part);
					part.setEntity(puller);
					entity.moveTo(part.x, part.y, part.z, 0.0f, 0.0f);
					this.loadedPullers.add(entity);
				} else if (entity != null) {
					entity.discard();
				}
			}

			this.physicsParts.add(part);
		}

		this.setAnchorDeployed(nbt.getBoolean("AnchorDeployed"));
		this.setAnchorPos(NbtUtils.readBlockPos(nbt, "AnchorPos").orElse(BlockPos.ZERO), nbt.getBoolean("AnchorFixated"));

		this.loadItems(nbt, "Upgrades", this.upgrades);
		this.loadItems(nbt, "Pullers", this.pullers);
		this.loadItems(nbt, "FurnacesInventory", this.furnaces);
		this.loadItems(nbt, "BurnerInventory", this.burner);

		this.setBurnerFuel(nbt.getInt("BurnerFuel"));

		this.leakages.clear();
		ListTag leakagesNbt = nbt.getList("Leakages", Tag.TAG_COMPOUND);
		for (int i = 0; i < leakagesNbt.size(); i++) {
			this.leakages.add(DraetonLeakage.load(leakagesNbt.getCompound(i)));
		}

		this.loading = false;
	}

	private void saveItems(CompoundTag parent, String key, Container container) {
		ListTag list = new ListTag();
		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			CompoundTag tag = new CompoundTag();
			tag.putInt("Slot", i);
			tag.put("Item", stack.save(this.level().registryAccess()));
			list.add(tag);
		}
		parent.put(key, list);
	}

	private void loadItems(CompoundTag parent, String key, Container container) {
		container.clearContent();
		ListTag list = parent.getList(key, Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag tag = list.getCompound(i);
			int slot = tag.getInt("Slot");
			if (slot < 0 || slot >= container.getContainerSize()) {
				continue;
			}
			container.setItem(slot, ItemStack.parseOptional(this.level().registryAccess(), tag.getCompound("Item")));
		}
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buf) {
		buf.writeInt(this.leakages.size());
		for (DraetonLeakage leakage : this.leakages) {
			buf.writeFloat((float) leakage.pos.x);
			buf.writeFloat((float) leakage.pos.y);
			buf.writeFloat((float) leakage.pos.z);
			buf.writeFloat((float) leakage.dir.x);
			buf.writeFloat((float) leakage.dir.y);
			buf.writeFloat((float) leakage.dir.z);
			buf.writeVarInt(leakage.age);
		}

		buf.writeInt(this.physicsParts.size());
		for (DraetonPhysicsPart part : this.physicsParts) {
			buf.writeByte(part.type.ordinal());
			buf.writeVarInt(part.id);
			buf.writeByte(part.slot);
			buf.writeDouble(part.x - this.getX());
			buf.writeDouble(part.y - this.getY());
			buf.writeDouble(part.z - this.getZ());
			buf.writeFloat((float) part.motionX);
			buf.writeFloat((float) part.motionY);
			buf.writeFloat((float) part.motionZ);
		}
	}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf buf) {
		this.leakages.clear();
		int numLeakages = buf.readInt();
		for (int i = 0; i < numLeakages; i++) {
			Vec3 pos = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
			Vec3 dir = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
			this.leakages.add(new DraetonLeakage(pos, dir, buf.readVarInt()));
		}

		this.physicsParts.clear();
		this.anchorPhysicsPart = null;

		int numParts = buf.readInt();
		for (int i = 0; i < numParts; i++) {
			DraetonPhysicsPart.Type type = DraetonPhysicsPart.Type.values()[buf.readByte()];
			int id = buf.readVarInt();
			int slot = buf.readByte();
			double dx = buf.readDouble();
			double dy = buf.readDouble();
			double dz = buf.readDouble();
			float mx = buf.readFloat();
			float my = buf.readFloat();
			float mz = buf.readFloat();
			this.addPhysicsPart(type, id, slot, dx, dy, dz, mx, my, mz);
		}
	}

	/**
	 * 客户端用：按服务端发来的相对坐标加一个物理部件
	 */
	public DraetonPhysicsPart addPhysicsPart(DraetonPhysicsPart.Type type, int id, int slot, double dx, double dy, double dz, double mx, double my, double mz) {
		DraetonPhysicsPart part = new DraetonPhysicsPart(type, this, id, slot);

		part.lerpX = part.x = dx + this.getX();
		part.lerpY = part.y = dy + this.getY();
		part.lerpZ = part.z = dz + this.getZ();

		part.motionX = mx;
		part.motionY = my;
		part.motionZ = mz;

		this.physicsParts.add(part);

		if (type == DraetonPhysicsPart.Type.ANCHOR) {
			this.anchorPhysicsPart = part;
		}

		return part;
	}

	/**
	 * 客户端用：移除物理部件
	 */
	public boolean removePhysicsPartById(int id) {
		Iterator<DraetonPhysicsPart> it = this.physicsParts.iterator();
		while (it.hasNext()) {
			DraetonPhysicsPart part = it.next();
			if (part.id == id) {
				part.isActive = false;
				it.remove();
				return true;
			}
		}
		return false;
	}

	@Nullable
	public DraetonPhysicsPart getAnchorPhysicsPart() {
		return this.anchorPhysicsPart;
	}

	@Nullable
	public DraetonPhysicsPart getPhysicsPartById(int id) {
		for (DraetonPhysicsPart part : this.physicsParts) {
			if (part.id == id) {
				return part;
			}
		}
		return null;
	}

	@Nullable
	public DraetonPhysicsPart getPhysicsPartBySlot(int slot, DraetonPhysicsPart.Type type) {
		for (DraetonPhysicsPart part : this.physicsParts) {
			if (part.slot == slot && part.type == type) {
				return part;
			}
		}
		return null;
	}

	/**
	 * 服务端恒 true，客户端只有本地玩家在操控时为 true（对应 1.12 的 canPassengerSteer）
	 */
	private boolean ctrl() {
		return !this.level().isClientSide() || this.getControllingPassenger() instanceof Player player && player.isLocalPlayer();
	}

	@Override
	public void tick() {
		this.clearFire();

		if (!this.level().isClientSide()) {
			if (this.tickCount % 2 == 0 && !this.physicsParts.isEmpty()) {
				PacketDistributor.sendToPlayersTrackingEntity(this, new SyncDraetonPartsPacket(this));
			}

			if (this.tickCount % 10 == 0) {
				PacketDistributor.sendToPlayersTrackingEntity(this, new SyncDraetonLeakagesPacket(this));
			}
		}

		this.prevRotationRoll = this.rotationRoll;
		this.prevBalloonPos = this.balloonPos;

		// 下马冷却计时
		Iterator<Player> unmountIt = this.unmountTicks.keySet().iterator();
		while (unmountIt.hasNext()) {
			Player player = unmountIt.next();

			if (player.getVehicle() != this) {
				unmountIt.remove();
			} else if (!player.isShiftKeyDown() && this.notSneakingTicks.merge(player, 1, Integer::sum) > 40) {
				unmountIt.remove();
				this.notSneakingTicks.remove(player);
			}
		}

		Iterator<Player> notSneakingIt = this.notSneakingTicks.keySet().iterator();
		while (notSneakingIt.hasNext()) {
			if (notSneakingIt.next().getVehicle() != this) {
				notSneakingIt.remove();
			}
		}

		if (this.getControllingPassenger() == null) {
			this.descend = false;
		}

		if (this.getTimeSinceHit() > 0) {
			this.setTimeSinceHit(this.getTimeSinceHit() - 1);
		}

		if (this.getDamageTaken() > 0.0F) {
			this.setDamageTaken(this.getDamageTaken() - 1.0F);
		}

		if (!this.level().isClientSide()) {
			// 没有锚升级就不能保持下锚
			if (!this.upgradeAnchorPart.isEnabled()) {
				this.setAnchorDeployed(false);
			}

			if (!this.isAnchorDeployed()) {
				this.setAnchorPos(BlockPos.ZERO, false);
			}

			// TODO gui 地图升级（1.21 地图数据接口改动较大，暂不移植）
		}

		super.tick();

		this.physicsTick();

		Vec3 motion = this.getDeltaMovement();
		double dx = motion.x;
		double dy = motion.y;
		double dz = motion.z;

		float targetYaw;
		float targetPitch;
		float targetRoll;
		float adjustStrength = 0.1f;

		float speed = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

		if (speed > 0.1f) {
			targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
			float horizontal = (float) Math.sqrt(dx * dx + dz * dz);
			targetPitch = Mth.clamp(((float) -Math.toDegrees(Math.atan2(horizontal, dy)) + 90) * Mth.clamp(horizontal * 2.0f, 0, 1.0f), -30, 30);
			targetRoll = Mth.clamp(Mth.wrapDegrees(targetYaw - this.getYRot()) * 10.0f, -20, 20);
			adjustStrength = Mth.clamp(speed * 0.5f, 0.05f, 0.5f);
		} else {
			targetYaw = this.getYRot();
			targetPitch = 0.0f;
			targetRoll = 0.0f;
		}

		float yawOffset = Mth.wrapDegrees(targetYaw - this.getYRot());
		this.setYRot(this.getYRot() + yawOffset * adjustStrength);

		float pitchOffset = Mth.wrapDegrees(targetPitch - this.getXRot());
		this.setXRot(this.getXRot() + pitchOffset * adjustStrength * 0.5f);

		float rollOffset = Mth.wrapDegrees(targetRoll - this.rotationRoll);
		this.rotationRoll = this.rotationRoll + rollOffset * adjustStrength * 0.5f;

		// 转弯声
		if (Math.abs(this.rotationRoll) + Math.abs(rollOffset) > 14.0f && !this.turnSoundRoll) {
			this.playLocalSound(SoundRegistry.DRAETON_TURN.get(), 1, 1 - Math.min(Math.abs(rollOffset), 15.0f) / 15.0f * 0.2f);
			this.turnSoundRoll = true;
		} else if (Math.abs(this.rotationRoll) < 3.0f) {
			this.turnSoundRoll = false;
		}

		if (Math.abs(this.getXRot()) + Math.abs(pitchOffset) > 6.0f && !this.turnSoundPitch) {
			this.playLocalSound(SoundRegistry.DRAETON_TURN.get(), 1, 1);
			this.turnSoundPitch = true;
		} else if (Math.abs(this.getXRot()) < 1.5f) {
			this.turnSoundPitch = false;
		}

		this.tickLerp();
		this.updateParts();

		if (this.isAnchorFixated() && this.anchorPhysicsPart != null) {
			BlockPos anchorPos = this.getAnchorPos();
			this.anchorPhysicsPart.prevX = this.anchorPhysicsPart.x = anchorPos.getX() + 0.5f;
			this.anchorPhysicsPart.prevY = this.anchorPhysicsPart.y = anchorPos.getY() - this.getAnchorYOffset();
			this.anchorPhysicsPart.prevZ = this.anchorPhysicsPart.z = anchorPos.getZ() + 0.5f;
		}

		if (this.level().isClientSide()) {
			// TODO net 把锚位置同步给服务端（MessageSetDraetonAnchorPos）

			this.prevPulleyRotation = this.pulleyRotation;

			if (this.isReelingInAnchor()) {
				this.pulleyRotationTicks = -1;
			}

			if (this.pulleyRotationTicks < 0) {
				this.pulleyRotationTicks = Math.min(0, this.pulleyRotationTicks + 1);
				this.pulleyRotation += 8.0f;
			} else if (this.pulleyRotationTicks > 0) {
				this.pulleyRotationTicks = Math.max(0, this.pulleyRotationTicks - 1);
				this.pulleyRotation -= 30.0f;
			}

			if (this.prevLeakCount < this.leakages.size()) {
				Vec3 pos = this.getBalloonPos(1);
				this.level().playSound(null, pos.x, pos.y, pos.z, SoundRegistry.DRAETON_LEAK_START.get(), SoundSource.NEUTRAL, 1, 0.85f + this.random.nextFloat() * 0.35f);
			}
			this.prevLeakCount = this.leakages.size();

			// 漏气循环音效 1.21 需要自定义 SoundInstance，先只处理开始音
			this.playLeakLoop = this.isLeaking();
		}
	}

	// 车体物理，对应 1.12 的 onEntityUpdate
	protected void physicsTick() {
		if (!this.level().isClientSide()) {
			// 存档里读出来的拉索实体补生成，区块没加载就一直重试
			Iterator<Entity> entityIt = this.loadedPullers.iterator();
			while (entityIt.hasNext()) {
				Entity entity = entityIt.next();
				if (this.level().addFreshEntity(entity)) {
					entityIt.remove();
				}
			}

			// 清掉死掉的拉索部件
			Iterator<DraetonPhysicsPart> partIt = this.physicsParts.iterator();
			while (partIt.hasNext()) {
				DraetonPhysicsPart part = partIt.next();

				if (part.type == DraetonPhysicsPart.Type.PULLER) {
					Entity entity = part.getEntity();
					if (entity == null || !entity.isAlive()) {
						part.isActive = false;
						partIt.remove();
						// TODO net 通知客户端移除部件（MessageUpdateDraetonPhysicsPart REMOVE）
					}
				}
			}

			// 破洞老化
			List<DraetonLeakage> expired = null;
			for (DraetonLeakage leakage : this.leakages) {
				if (leakage.age++ > 6000) {
					if (expired == null) {
						expired = new ArrayList<>();
					}
					expired.add(leakage);
				}
			}
			if (expired != null) {
				for (DraetonLeakage leakage : expired) {
					this.removeLeakage(leakage);
				}
			}
		}

		for (DraetonPhysicsPart part : this.physicsParts) {
			part.prevX = part.x;
			part.prevY = part.y;
			part.prevZ = part.z;
		}

		float drag = 0.98f;
		for (DraetonPhysicsPart part : this.physicsParts) {
			if (part.getEntity() instanceof DraetonPuller puller) {
				drag = puller.getCarriageDrag(drag);
			}
		}

		if (this.onGround() || this.wasTouchingWater) {
			drag *= 0.8f;
		}

		Vec3 motion = this.getDeltaMovement();
		this.setDeltaMovement(motion.x * drag, motion.y * drag, motion.z * drag);

		float speed = (float) this.getDeltaMovement().length();

		this.updateWaterLevel();

		if (this.waterLevel - this.getY() > 0.2D) {
			motion = this.getDeltaMovement();
			if (motion.y < 0) {
				this.setDeltaMovement(motion.x, motion.y * 0.75F, motion.z);
			}
			this.addMotion(0, 0.01D, 0);
		}

		if (this.ctrl()) {
			motion = this.getDeltaMovement();
			this.move(MoverType.SELF, new Vec3(motion.x, motion.y - 0.0000001f, motion.z));
		}

		float newSpeed = (float) this.getDeltaMovement().length();

		if (!this.level().isClientSide()) {
			if (this.crashCooldown > 0) {
				if (!this.horizontalCollision || this.onGround()) {
					this.crashCooldown--;
				}
			} else if (this.getControllingPassenger() != null && !this.isAnchorFixated() && (this.horizontalCollision || this.onGround()) && speed > this.crashSpeedThreshold && speed - newSpeed > this.crashSpeedThreshold * 0.5f) {
				float leakageChance = Math.min((speed - this.crashSpeedThreshold) * 3.0f, 0.5f) + 0.25f;
				if (this.random.nextFloat() < leakageChance) {
					this.setDeltaMovement(Vec3.ZERO);
					this.crashCooldown = 20;
					if (this.leakages.size() < LEAKAGE_SLOTS) {
						this.addLeakage(this.generateRandomLeakage());
					}
				}
			}
		}

		if (this.ctrl()) {
			LivingEntity controller = this.getControllingPassenger();

			if (this.level().isClientSide() && controller != null) {
				controller.fallDistance = 0;
				this.handleControllerMovement(controller);
			}

			this.updateCarriage();

			if (!this.level().isClientSide()) {
				this.lerpX = this.getX();
				this.lerpY = this.getY();
				this.lerpZ = this.getZ();
				this.lerpYaw = this.getYRot();
				this.lerpPitch = this.getXRot();

				for (DraetonPhysicsPart part : this.physicsParts) {
					part.lerpX = part.x;
					part.lerpY = part.y;
					part.lerpZ = part.z;
				}
			}

			if (!this.wasTouchingWater) {
				if (this.getPassengers().isEmpty() || this.physicsParts.isEmpty()) {
					this.addMotion(0, -0.005f, 0);
				}
				if (!this.isBurnerRunning()) {
					this.addMotion(0, -0.06f, 0);
				}
			}
		} else {
			this.setDeltaMovement(Vec3.ZERO);

			for (DraetonPhysicsPart part : this.physicsParts) {
				part.tickLerp();
			}
		}

		this.updateBurner();
		this.updatePullerSlots();

		if (!this.level().isClientSide() && this.tickCount % this.movementSyncTicks == 0) {
			// TODO net 把部件状态发给非操控者（MessageUpdateDraetonPhysicsPart UPDATE）
		}
	}

	private void addMotion(double x, double y, double z) {
		Vec3 motion = this.getDeltaMovement();
		this.setDeltaMovement(motion.x + x, motion.y + y, motion.z + z);
	}

	private void playLocalSound(SoundEvent sound, float volume, float pitch) {
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, volume, pitch);
	}

	// 水面高度：取车体范围内最高的液体面
	protected boolean updateWaterLevel() {
		AABB box = this.getBoundingBox();
		int x0 = Mth.floor(box.minX);
		int x1 = Mth.ceil(box.maxX);
		int y0 = Mth.floor(box.minY - 1);
		int y1 = Mth.ceil(box.minY + 1);
		int z0 = Mth.floor(box.minZ);
		int z1 = Mth.ceil(box.maxZ);

		boolean inWater = false;
		this.waterLevel = Double.MIN_VALUE;

		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int x = x0; x < x1; x++) {
			for (int y = y0; y < y1; y++) {
				for (int z = z0; z < z1; z++) {
					pos.set(x, y, z);
					BlockState state = this.level().getBlockState(pos);
					var fluid = state.getFluidState();

					if (!fluid.isEmpty() && fluid.is(FluidTags.WATER)) {
						float height = fluid.getHeight(this.level(), pos);
						this.waterLevel = Math.max(height, this.waterLevel);
						inWater |= box.minY < height;
					}
				}
			}
		}

		if (this.getVehicle() instanceof Boat) {
			this.wasTouchingWater = false;
		} else if (this.updateFluidHeightAndDoFluidPushing(FluidTags.WATER, 0.014D)) {
			if (!this.wasTouchingWater && !this.firstTick) {
				this.doWaterSplashEffect();
			}
			this.fallDistance = 0.0F;
			this.wasTouchingWater = true;
			this.clearFire();
		} else {
			this.wasTouchingWater = false;
		}

		if (this.waterLevel - this.getY() > 0.1D) {
			this.wasTouchingWater = true;
		}

		return inWater;
	}

	protected void updateBurner() {
		if (!this.level().isClientSide()) {
			if (this.isBurnerRunning()) {
				this.setBurnerFuel(Math.max(0, this.getBurnerFuel() - 1 - this.leakages.size()));
			}

			ItemStack burnerStack = this.burner.getItem(0);

			if (!burnerStack.isEmpty()) {
				this.burner.setItem(0, this.tryFillingBurner(burnerStack));
			}
		} else {
			if (!this.wasBurnerRunning && this.isBurnerRunning()) {
				this.playBurnerSound();
			}

			this.wasBurnerRunning = this.isBurnerRunning();

			if (this.isBurnerRunning()) {
				this.spawnBurnerFlame();
			}
		}
	}

	// 用装浅呼吸的容器给燃烧室加油
	protected ItemStack tryFillingBurner(ItemStack stack) {
		IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);

		if (handler != null) {
			FluidStack drained = handler.drain(shallowbreath(1000), IFluidHandler.FluidAction.SIMULATE);

			if (!drained.isEmpty()) {
				int space = this.maxFuel - this.getBurnerFuel();
				int toDrain = Math.min(space / this.fuelConversion, drained.getAmount());

				if (toDrain > 0) {
					drained = handler.drain(shallowbreath(toDrain), IFluidHandler.FluidAction.EXECUTE);

					if (!drained.isEmpty()) {
						this.setBurnerFuel(this.getBurnerFuel() + drained.getAmount() * this.fuelConversion);
						return handler.getContainer();
					}
				}
			}
		}

		return stack;
	}

	private static FluidStack shallowbreath(int amount) {
		return new FluidStack(FluidRegistry.SHALLOWBREATH_STILL.get(), amount);
	}

	protected void playBurnerSound() {
		Vec3 pos = this.getBalloonPos(1);
		this.level().playSound(null, pos.x, pos.y, pos.z, SoundRegistry.DRAETON_BURNER.get(), SoundSource.NEUTRAL, 1, 1);
	}

	protected void playPulleySound() {
		this.playLocalSound(SoundRegistry.DRAETON_PULLEY.get(), 1, 1);
	}

	protected void spawnBurnerFlame() {
		Vec3 pos = this.getBalloonPos(1).add(this.getRotatedBalloonPoint(new Vec3(0, -0.5f, 0), 1));
		this.level().addParticle(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 0, 0.1D, 0);
	}

	// 拉索槽位里的生物物品跟着拉索实体走
	protected void updatePullerSlots() {
		if (this.level().isClientSide()) {
			return;
		}

		for (int i = 0; i < PULLER_SLOTS; i++) {
			ItemStack stack = this.pullers.getItem(i);

			if (stack.isEmpty() || !(stack.getItem() instanceof MobItem<?> mob)) {
				continue;
			}

			DraetonPhysicsPart puller = this.getPhysicsPartBySlot(i, DraetonPhysicsPart.Type.PULLER);

			if (puller == null) {
				this.pullers.setItem(i, ItemStack.EMPTY);
			} else if (puller.getEntity() instanceof DraetonPuller dp) {
				Entity released = dp.createReleasedEntity();

				if (released != null) {
					ItemStack captured = mob.capture(released);
					if (!captured.isEmpty()) {
						this.pullers.setItem(i, captured);
					}
				}
			}
		}
	}

	protected void updateParts() {
		Container upgrades = this.upgrades;

		// 升级内容同步给客户端
		if (!this.level().isClientSide()) {
			for (int i = 0; i < UPGRADE_SLOTS; i++) {
				this.entityData.set(UPGRADE_CONTENT.get(i), upgrades.getItem(i));
			}
		}

		// 没装升级的槽位不可交互
		this.upgradePart1.setEnabled(!upgrades.getItem(0).isEmpty());
		this.upgradePart2.setEnabled(!upgrades.getItem(1).isEmpty());
		this.upgradePart3.setEnabled(!upgrades.getItem(2).isEmpty());
		this.upgradePart4.setEnabled(!upgrades.getItem(3).isEmpty());
		this.upgradeAnchorPart.setEnabled(!upgrades.getItem(4).isEmpty());

		for (int i = 0; i < STORAGE_SLOTS; i++) {
			this.prevStorageOpenTicks[i] = this.storageOpenTicks[i];

			if (this.entityData.get(STORAGE_OPEN.get(i))) {
				this.storageOpenTicks[i] = Math.min(5, this.storageOpenTicks[i] + 1);
			} else {
				this.storageOpenTicks[i] = Math.max(0, this.storageOpenTicks[i] - 1);
			}
		}

		if (!this.level().isClientSide() && !this.isAnchorDeployed()) {
			this.setAnchorLength(Math.max(this.minAnchorLength, this.getAnchorLength() - 0.1f));
		}

		if (this.anchorRetractTicks > 0) {
			if (!this.level().isClientSide() && this.isAnchorDeployed()) {
				this.setAnchorLength(Math.max(this.minAnchorLength, this.getAnchorLength() - 0.05f));
			}
			this.anchorRetractTicks = Math.max(0, this.anchorRetractTicks - 1);
		}

		this.updatePartPositions();

		// 漏气粒子
		if (this.level().isClientSide() && this.isLeaking()) {
			Vec3 motion = this.getDeltaMovement();

			for (DraetonLeakage leakage : this.leakages) {
				Vec3 pos = this.getBalloonPos(1).add(this.getRotatedBalloonPoint(leakage.pos, 1));
				Vec3 dir = this.getRotatedBalloonPoint(leakage.dir, 1);
				this.level().addParticle(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, motion.x + dir.x * 0.1f, motion.y + dir.y * 0.1f, motion.z + dir.z * 0.1f);
			}
		}
	}

	protected void updatePartPositions() {
		if (this.level().isClientSide()) {
			this.balloonMotion = this.balloonMotion.add(0, 0.125f, 0).scale(0.9f);
			this.balloonPos = this.balloonPos.add(this.balloonMotion);

			for (int i = 0; i < 8; i++) {
				Vec3 balloonConnection = this.getBalloonRopeConnection(i, 1);
				Vec3 tetherPos = this.position().add(this.getCarriageRopeConnection(i, 1));

				Vec3 diff = balloonConnection.subtract(tetherPos);
				float tetherLength = 2.0f + (float) Math.sin(this.tickCount * 0.1f) * 0.05f;

				if (diff.length() > 6.0f) {
					this.balloonPos = this.position().add(0, 1, 0);
				} else if (diff.length() > tetherLength) {
					Vec3 correction = diff.normalize().scale(-(diff.length() - tetherLength));
					this.balloonPos = this.balloonPos.add(correction.scale(0.75f));
					this.balloonMotion = this.balloonMotion.add(correction.scale(1.25f));
				}
			}
		} else {
			this.balloonMotion = Vec3.ZERO;
			this.prevBalloonPos = this.balloonPos = this.position().add(0, 2.5f, 0);
		}

		for (DraetonInteractionPart part : this.leakageParts) {
			Vec3 pos = this.getBalloonPos(1).add(this.getRotatedBalloonPoint(Vec3.ZERO, 1));
			part.setPos(pos.x, pos.y, pos.z);
		}

		for (int i = 0; i < Math.min(this.leakages.size(), this.leakageParts.length); i++) {
			DraetonLeakage leakage = this.leakages.get(i);
			Vec3 pos = this.getBalloonPos(1).add(this.getRotatedBalloonPoint(leakage.pos, 1));
			this.leakageParts[i].setPos(pos.x, pos.y - this.leakageParts[i].getBbHeight() / 2.0f, pos.z);
		}

		Vec3 guiPos = this.getRotatedCarriagePoint(new Vec3(0, 0.05D, 0.25D), 1).add(this.getX(), this.getY(), this.getZ());
		this.guiPart.setPos(guiPos.x, guiPos.y, guiPos.z);

		Vec3 upgradePos1 = this.getRotatedCarriagePoint(this.getUpgradePoint(0, 0.25f), 1).add(this.getX(), this.getY() - this.upgradePart1.getBbHeight() + 0.05f, this.getZ());
		this.upgradePart1.setPos(upgradePos1.x, upgradePos1.y, upgradePos1.z);

		Vec3 upgradePos2 = this.getRotatedCarriagePoint(this.getUpgradePoint(1, 0.25f), 1).add(this.getX(), this.getY() - this.upgradePart2.getBbHeight() + 0.05f, this.getZ());
		this.upgradePart2.setPos(upgradePos2.x, upgradePos2.y, upgradePos2.z);

		Vec3 upgradePos3 = this.getRotatedCarriagePoint(this.getUpgradePoint(2, 0.25f), 1).add(this.getX(), this.getY() - this.upgradePart3.getBbHeight() + 0.05f, this.getZ());
		this.upgradePart3.setPos(upgradePos3.x, upgradePos3.y, upgradePos3.z);

		Vec3 upgradePos4 = this.getRotatedCarriagePoint(this.getUpgradePoint(3, 0.25f), 1).add(this.getX(), this.getY() - this.upgradePart4.getBbHeight() + 0.05f, this.getZ());
		this.upgradePart4.setPos(upgradePos4.x, upgradePos4.y, upgradePos4.z);

		Vec3 anchorPos = this.getRotatedCarriagePoint(new Vec3(0.0f, 0.525f, 0.975f), 1).add(this.getX(), this.getY(), this.getZ());
		this.upgradeAnchorPart.setPos(anchorPos.x, anchorPos.y - this.upgradeAnchorPart.getBbHeight() / 2, anchorPos.z);

		Vec3 burnerPos = this.getBalloonPos(1).add(this.getRotatedBalloonPoint(new Vec3(0, -0.5f, 0), 1));
		this.burnerPart.setPos(burnerPos.x, burnerPos.y - this.burnerPart.getBbHeight() / 2, burnerPos.z);

		Matrix balloonRot = new Matrix();
		balloonRot.rotate(-Math.toRadians(this.getYRot()), 0, 1, 0);

		Vec3 balloonFrontPos = balloonRot.transform(new Vec3(0, 3.15f, 1.5f)).add(this.getX(), this.getY(), this.getZ());
		this.balloonFront.setPos(balloonFrontPos.x, balloonFrontPos.y, balloonFrontPos.z);

		Vec3 balloonMiddlePos = balloonRot.transform(new Vec3(0, 3.15f, 0)).add(this.getX(), this.getY(), this.getZ());
		this.balloonMiddle.setPos(balloonMiddlePos.x, balloonMiddlePos.y, balloonMiddlePos.z);

		Vec3 balloonBackPos = balloonRot.transform(new Vec3(0, 3.15f, -1.5f)).add(this.getX(), this.getY(), this.getZ());
		this.balloonBack.setPos(balloonBackPos.x, balloonBackPos.y, balloonBackPos.z);
	}

	private void tickLerp() {
		if (this.lerpSteps > 0 && this.level().isClientSide() && !this.ctrl()) {
			double x = this.getX() + (this.lerpX - this.getX()) / this.lerpSteps;
			double y = this.getY() + (this.lerpY - this.getY()) / this.lerpSteps;
			double z = this.getZ() + (this.lerpZ - this.getZ()) / this.lerpSteps;

			// 玩家操控时部件跟着车体走，避免拖后
			if (this.getControllingPassenger() != null) {
				double dx = x - this.getX();
				double dy = y - this.getY();
				double dz = z - this.getZ();

				for (DraetonPhysicsPart part : this.physicsParts) {
					part.x += dx;
					part.y += dy;
					part.z += dz;
					part.lerpX += dx;
					part.lerpY += dy;
					part.lerpZ += dz;
				}
			}

			float yaw = Mth.wrapDegrees((float) (this.lerpYaw - this.getYRot()));
			this.setYRot(this.getYRot() + yaw / this.lerpSteps);
			this.setXRot((float) (this.getXRot() + (this.lerpPitch - this.getXRot()) / this.lerpSteps));

			--this.lerpSteps;

			this.setPos(x, y, z);
		}
	}

	/**
	 * 服务端发位置包时用，n 是插值步数
	 */
	public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
		this.lerpX = x;
		this.lerpY = y;
		this.lerpZ = z;
		this.lerpYaw = yaw;
		this.lerpPitch = pitch;
		this.lerpSteps = 10;
	}

	/**
	 * 网络包用：设置部件相对车体的位置
	 */
	public void setPacketRelativePartPosition(DraetonPhysicsPart part, float x, float y, float z, float mx, float my, float mz) {
		if (this.level().isClientSide() && this.ctrl()) {
			// 本地操控者自己算，别被服务端位置覆盖
			return;
		}

		if (this.level().isClientSide()) {
			part.lerpX = this.getX() + x;
			part.lerpY = this.getY() + y;
			part.lerpZ = this.getZ() + z;
			part.lerpSteps = 10;
		} else if (part.type == DraetonPhysicsPart.Type.PULLER) {
			part.lerpX = part.x = this.getX() + x + part.motionX * this.movementSyncTicks;
			part.lerpY = part.y = this.getY() + y + part.motionY * this.movementSyncTicks;
			part.lerpZ = part.z = this.getZ() + z + part.motionZ * this.movementSyncTicks;
		} else {
			part.lerpX = part.x = this.getX() + x;
			part.lerpY = part.y = this.getY() + y;
			part.lerpZ = part.z = this.getZ() + z;
		}

		part.motionX = mx;
		part.motionY = my;
		part.motionZ = mz;
	}

	protected void handleControllerMovement(LivingEntity controller) {
		double dx = 0;
		double dz = 0;
		boolean input = false;

		float forward = controller.zza;
		float strafe = controller.xxa;
		float yaw = controller.getYRot();

		if (forward > 0) {
			dx += Math.cos(Math.toRadians(yaw + 90));
			dz += Math.sin(Math.toRadians(yaw + 90));
			input = true;
		}
		if (forward < 0) {
			dx += Math.cos(Math.toRadians(yaw - 90));
			dz += Math.sin(Math.toRadians(yaw - 90));
			input = true;
		}
		if (strafe > 0) {
			dx += Math.cos(Math.toRadians(yaw));
			dz += Math.sin(Math.toRadians(yaw));
			input = true;
		}
		if (strafe < 0) {
			dx += Math.cos(Math.toRadians(yaw + 180));
			dz += Math.sin(Math.toRadians(yaw + 180));
			input = true;
		}

		if (input) {
			double dy = Math.sin(Math.toRadians(Mth.clamp((controller.jumping ? 45 : 0) + (this.descend ? -45 : 0), -90, 90)));
			Vec3 dir = new Vec3(dx, dy, dz).normalize();

			double moveStrength = 0.1D;

			for (DraetonPhysicsPart part : this.physicsParts) {
				if (part.type == DraetonPhysicsPart.Type.PULLER) {
					part.motionX += dir.x * moveStrength * (this.random.nextFloat() * 0.6f + 0.7f);
					part.motionZ += dir.z * moveStrength * (this.random.nextFloat() * 0.6f + 0.7f);
					part.motionY += dir.y * moveStrength * (this.random.nextFloat() * 0.6f + 0.7f);
				}
			}
		}
	}

	protected void updateCarriage() {
		if (this.isBurnerRunning()) {
			for (DraetonLeakage leakage : this.leakages) {
				float leakageStrength = 0.005f + this.random.nextFloat() * 0.0075f;

				Vec3 dir = this.getRotatedBalloonPoint(new Vec3(leakage.dir.x, leakage.dir.y, leakage.dir.z * 0.1f), 1);
				this.addMotion(-dir.x * leakageStrength, -dir.y * leakageStrength * 0.5f, -dir.z * leakageStrength);
			}
		}

		for (DraetonPhysicsPart part : this.physicsParts) {
			Entity entity = part.getEntity();

			if (part.type == DraetonPhysicsPart.Type.PULLER) {
				float pullerDrag = entity instanceof DraetonPuller dp ? dp.getDrag(0.9f) : 0.9f;

				part.motionX *= pullerDrag;
				part.motionY *= pullerDrag;
				part.motionZ *= pullerDrag;

				if (!this.isControlling(part)) {
					part.motionX = part.motionY = part.motionZ = 0;

					if (entity != null) {
						part.x = entity.getX();
						part.y = entity.getY();
						part.z = entity.getZ();
					}
				} else {
					float speed = (float) Math.sqrt(part.motionX * part.motionX + part.motionY * part.motionY + part.motionZ * part.motionZ);
					float maxSpeed = this.getMaxPullerSpeed();
					if (speed > maxSpeed) {
						part.motionX *= 1.0f / speed * maxSpeed;
						part.motionY *= 1.0f / speed * maxSpeed;
						part.motionZ *= 1.0f / speed * maxSpeed;
					}

					part.move(part.motionX, part.motionY, part.motionZ);
				}

				Vec3 pullerPos = new Vec3(part.x, part.y, part.z);

				for (DraetonPhysicsPart otherPart : this.physicsParts) {
					if (otherPart.type == DraetonPhysicsPart.Type.PULLER) {
						Vec3 otherPullerPos = new Vec3(otherPart.x, otherPart.y, otherPart.z);
						Vec3 diff = pullerPos.subtract(otherPullerPos);
						double dist = diff.length();
						float minDist = 1.5f;

						if (dist < minDist && dist > 0) {
							float pushStr = 0.75f;

							part.motionX += diff.x * (minDist - dist) / minDist * pushStr;
							part.motionY += diff.y * (minDist - dist) / minDist * pushStr;
							part.motionZ += diff.z * (minDist - dist) / minDist * pushStr;
						}
					}
				}
			} else {
				if (part.grounded) {
					part.motionX *= 0.8f;
					part.motionZ *= 0.8f;
					part.motionY = 0;
				} else {
					part.motionX *= 0.98f;
					part.motionY *= 0.98f;
					part.motionZ *= 0.98f;
				}

				if (this.isFixated(part)) {
					part.motionX = 0;
					part.motionY = 0;
					part.motionZ = 0;
				}

				part.motionY -= 0.1f;

				part.move(part.motionX, part.motionY, part.motionZ);
			}

			Vec3 tether = new Vec3(part.x, part.y, part.z);
			Vec3 pos = this.position().add(this.getPullPoint(part, 1));
			Vec3 diff = tether.subtract(pos);
			double dist = diff.length();
			float tetherLength = this.getMaxTetherLength(part);

			// 部件跑太远直接拉回车体
			if (dist > tetherLength + 6) {
				part.lerpX = part.x = this.getX();
				part.lerpY = part.y = this.getY();
				part.lerpZ = part.z = this.getZ();
				dist = 0;
			}

			if (dist > tetherLength && dist > 0) {
				if (part.type == DraetonPhysicsPart.Type.PULLER || this.isFixated(part)) {
					float pullStrength = entity instanceof DraetonPuller dp ? dp.getPull(0.01f) : 0.05f;

					Vec3 motion = diff.normalize().scale((dist - tetherLength) * pullStrength);
					this.addMotion(motion.x, motion.y, motion.z);
				}

				if (!this.isFixated(part)) {
					Vec3 dir = diff.normalize();
					Vec3 constrainedTetherPos = pos.add(dir.scale(tetherLength));

					part.move(constrainedTetherPos.x - part.x, constrainedTetherPos.y - part.y, constrainedTetherPos.z - part.z);

					if (part.type == DraetonPhysicsPart.Type.PULLER) {
						Vec3 correction = dir.scale((dist - tetherLength) * 0.01f);
						part.motionX -= correction.x;
						part.motionY -= correction.y;
						part.motionZ -= correction.z;
					} else {
						Vec3 motion = new Vec3(part.motionX, part.motionY, part.motionZ);
						motion = motion.subtract(dir.scale(motion.dot(dir)));
						part.motionX = motion.x;
						part.motionY = motion.y;
						part.motionZ = motion.z;
					}
				}
			}
		}

		if (this.level().isClientSide() && this.ctrl() && this.tickCount % this.movementSyncTicks == 0) {
			// TODO net 把客户端部件状态发回服务端（MessageUpdateDraetonPhysicsPart UPDATE）
		}
	}

	public float getMaxTetherLength(DraetonPhysicsPart part) {
		if (part.type == DraetonPhysicsPart.Type.ANCHOR) {
			return this.getAnchorLength();
		}
		return 6.0f;
	}

	public boolean isFixated(DraetonPhysicsPart part) {
		if (part.type == DraetonPhysicsPart.Type.ANCHOR) {
			return this.isAnchorDeployed() && part.grounded;
		}
		return false;
	}

	public boolean isControlling(DraetonPhysicsPart part) {
		Entity entity = part.getEntity();
		if (entity != null) {
			Vec3 tether = new Vec3(entity.getX(), entity.getY(), entity.getZ());
			Vec3 pos = this.position().add(this.getPullPoint(part, 1));
			if (tether.subtract(pos).length() > this.getMaxTetherLength(part)) {
				return true;
			}
		}
		return this.getControllingPassenger() != null && (entity == null || entity.getVehicle() == null);
	}

	public float getWidth(DraetonPhysicsPart part) {
		return 0.5f;
	}

	public float getHeight(DraetonPhysicsPart part) {
		if (part == this.anchorPhysicsPart) {
			return 0.75f;
		}
		return 0.5f;
	}

	public AABB getAabb(DraetonPhysicsPart part) {
		float width = this.getWidth(part);
		float height = this.getHeight(part);
		float yOff = part == this.anchorPhysicsPart ? this.getAnchorYOffset() : 0;
		return new AABB(part.x - width / 2, part.y + yOff, part.z - width / 2, part.x + width / 2, part.y + yOff + height, part.z + width / 2);
	}

	public void setPosToAabb(DraetonPhysicsPart part, AABB aabb) {
		float width = this.getWidth(part);
		float yOff = part == this.anchorPhysicsPart ? this.getAnchorYOffset() : 0;
		part.x = aabb.minX + width / 2;
		part.y = aabb.minY - yOff;
		part.z = aabb.minZ + width / 2;
	}

	public boolean canCollide(DraetonPhysicsPart part) {
		if (part == this.anchorPhysicsPart && !this.isAnchorDeployed() && this.getMaxTetherLength(part) < this.minAnchorLength + 0.1f) {
			return false;
		}
		return true;
	}

	protected float getAnchorYOffset() {
		return -0.3f;
	}

	public float getMaxPullerSpeed() {
		return 3.0f;
	}

	public Vec3 getPullPoint(DraetonPhysicsPart part, float partialTicks) {
		if (part.type == DraetonPhysicsPart.Type.ANCHOR) {
			return this.getRotatedCarriagePoint(new Vec3(0.0f, 0.025f, 1.25f), partialTicks);
		}

		Vec3 basePoint;
		switch (part.slot % 3) {
			default:
			case 1:
				// 中间
				basePoint = new Vec3(0, 0.875f, 1.75f);
				break;
			case 0:
				// 左
				basePoint = new Vec3(0.6f, 0.75f, 1.55f);
				break;
			case 2:
				// 右
				basePoint = new Vec3(-0.6f, 0.75f, 1.55f);
				break;
		}
		return this.getRotatedCarriagePoint(basePoint, partialTicks);
	}

	public Vec3 getRotatedCarriagePoint(Vec3 pos, float partialTicks) {
		Matrix mat = new Matrix();
		mat.translate(0, 1.5f, 0);
		mat.rotate(-Math.toRadians(this.yRotO + (this.getYRot() - this.yRotO) * partialTicks), 0, 1, 0);
		mat.rotate(-Math.toRadians(this.xRotO + (this.getXRot() - this.xRotO) * partialTicks), 1, 0, 0);
		mat.rotate(Math.toRadians(this.prevRotationRoll + (this.rotationRoll - this.prevRotationRoll) * partialTicks), 0, 0, 1);
		mat.translate(0, -1.5f, 0);
		return mat.transform(pos);
	}

	public Vec3 getRotatedBalloonPoint(Vec3 pos, float partialTicks) {
		Matrix mat = new Matrix();
		mat.rotate(-Math.toRadians(this.yRotO + (this.getYRot() - this.yRotO) * partialTicks), 0, 1, 0);
		mat.rotate(-Math.toRadians(this.xRotO + (this.getXRot() - this.xRotO) * partialTicks), 1, 0, 0);
		mat.rotate(Math.toRadians(this.prevRotationRoll + (this.rotationRoll - this.prevRotationRoll) * partialTicks), 0, 0, 1);
		return mat.transform(pos);
	}

	public Vec3 getBalloonPos(float partialTicks) {
		return this.prevBalloonPos.add(this.balloonPos.subtract(this.prevBalloonPos).scale(partialTicks));
	}

	public Vec3 getCarriageRopeConnection(int i, float partialTicks) {
		switch (i) {
			default:
			case 4:
			case 0:
				return this.getRotatedCarriagePoint(new Vec3(0.6f, 1.05f, 0.61f), partialTicks);
			case 5:
			case 1:
				return this.getRotatedCarriagePoint(new Vec3(-0.6f, 1.05f, 0.61f), partialTicks);
			case 6:
			case 2:
				return this.getRotatedCarriagePoint(new Vec3(0.6f, 1.05f, -0.63f), partialTicks);
			case 7:
			case 3:
				return this.getRotatedCarriagePoint(new Vec3(-0.6f, 1.05f, -0.63f), partialTicks);
		}
	}

	public Vec3 getBalloonRopeConnection(int i, float partialTicks) {
		Vec3 balloonPos = this.getBalloonPos(partialTicks);
		switch (i) {
			default:
			case 0:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(1.0f, -0.425f, 1.5f), partialTicks));
			case 1:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(-1.0f, -0.425f, 1.5f), partialTicks));
			case 2:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(1.0f, -0.425f, -1.5f), partialTicks));
			case 3:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(-1.0f, -0.425f, -1.5f), partialTicks));
			case 4:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(1.0f, -0.35f, 0.7f), partialTicks));
			case 5:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(-1.0f, -0.35f, 0.7f), partialTicks));
			case 6:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(1.0f, -0.35f, -0.7f), partialTicks));
			case 7:
				return balloonPos.add(this.getRotatedBalloonPoint(new Vec3(-1.0f, -0.35f, -0.7f), partialTicks));
		}
	}

	// 升级槽的挂点，i=0..3 是四个槽，i=4 是锚
	public Vec3 getUpgradePoint(int i, float offset) {
		Vec3 offsetVec = new Vec3(offset, 0, 0);

		Matrix mat = new Matrix();
		mat.rotate(Math.toRadians(this.getUpgradeRotY(i)), 0, 1, 0);
		offsetVec = mat.transform(offsetVec);

		switch (i) {
			default:
			case 0:
				return new Vec3(10 / 16.0f, 14 / 16.0f, 8 / 16.0f).add(offsetVec);
			case 1:
				return new Vec3(-10 / 16.0f, 14 / 16.0f, 8 / 16.0f).add(offsetVec);
			case 2:
				return new Vec3(10 / 16.0f, 14 / 16.0f, -8 / 16.0f).add(offsetVec);
			case 3:
				return new Vec3(-10 / 16.0f, 14 / 16.0f, -8 / 16.0f).add(offsetVec);
			case 4:
				return new Vec3(0, 22 / 16.0f, 14 / 16.0f);
		}
	}

	public float getUpgradeRotY(int i) {
		switch (i) {
			default:
			case 0:
			case 2:
				return 0.0f;
			case 1:
			case 3:
				return 180.0f;
		}
	}

	public float getUpgradeCounterRoll(int i, float partialTicks) {
		float roll = this.prevRotationRoll + (this.rotationRoll - this.prevRotationRoll) * partialTicks;
		switch (i) {
			default:
				return 0;
			case 0:
			case 2:
				return -roll;
			case 1:
			case 3:
				return roll;
		}
	}

	public float getUpgradeOpenTicks(int i, float partialTicks) {
		if (i < STORAGE_SLOTS) {
			return this.prevStorageOpenTicks[i] + (this.storageOpenTicks[i] - this.prevStorageOpenTicks[i]) * partialTicks;
		}
		return 0.0f;
	}

	@Override
	public void move(MoverType type, Vec3 movement) {
		double startX = this.getX();
		double startY = this.getY();
		double startZ = this.getZ();

		super.move(type, movement);

		for (DraetonPhysicsPart part : this.physicsParts) {
			if (part.type == DraetonPhysicsPart.Type.PULLER) {
				float drag = part.getEntity() instanceof DraetonPuller dp ? dp.getDrag(0.25f) : 0.25f;

				part.move((this.getX() - startX) * drag, (this.getY() - startY) * drag, (this.getZ() - startZ) * drag);
			}
		}

		if (this.level().isClientSide() && !this.ctrl()) {
			this.balloonPos = this.balloonPos.add(this.getX() - startX, this.getY() - startY, this.getZ() - startZ);
		}
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction move) {
		if (this.hasPassenger(passenger)) {
			int index = this.getPassengers().indexOf(passenger);

			float yOff = 0.5f;
			Vec3 mountOffset;

			if (index <= 1) {
				mountOffset = this.getRotatedCarriagePoint(new Vec3(0, yOff, 0.25f - index * 0.75f), 1);
			} else {
				mountOffset = this.getRotatedCarriagePoint(new Vec3(0, yOff, 0), 1);
			}

			move.accept(passenger, this.getX() + mountOffset.x, this.getY() + mountOffset.y - yOff + this.getMountedYOffset(), this.getZ() + mountOffset.z);
		}

		if (passenger instanceof LivingEntity living) {
			if (passenger == this.getControllingPassenger()) {
				this.descend = living.isSprinting();
			}
			living.setSprinting(false);
		}

		PlayerUtil.resetFloating(passenger);
		PlayerUtil.resetVehicleFloating(passenger);
	}

	public double getMountedYOffset() {
		return 0.3D;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengers().size() < 2;
	}

	@Override
	public boolean shouldRiderSit() {
		return true;
	}

	@Override
	@Nullable
	public LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	// 换维度重建实体时可以关掉掉落
	public void setDropContents(boolean dropContents) {
		this.dropContents = dropContents;
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public void push(Entity entity) {
		// 拉索实体别推车
		if (!(entity instanceof DraetonPuller)) {
			super.push(entity);
		}
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 4096.0D;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
		// 车和乘客都不吃摔落伤害
	}

	@Override
	public boolean isMultipartEntity() {
		return true;
	}

	@Override
	public PartEntity<?>[] getParts() {
		return this.parts;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) {
			return false;
		}
		if (this.isRemoved()) {
			return true;
		}

		Entity trueSource = source.getEntity();
		Entity directSource = source.getDirectEntity();

		if (trueSource != null && this.hasPassenger(trueSource) || directSource != null && this.hasPassenger(directSource)) {
			return false;
		}

		if (trueSource instanceof DraetonPuller puller && puller.getCarriage() == this) {
			return false;
		}

		boolean isPlayerHit = directSource instanceof Player;

		if (!this.level().isClientSide()) {
			if (isPlayerHit) {
				this.setDamageTaken(this.getDamageTaken() + amount * 10.0F);
			} else {
				this.setDamageTaken(Math.min(this.getDamageTaken() + amount * 10.0F, 25.0f));
			}

			if (isPlayerHit) {
				boolean isCreative = trueSource instanceof Player player && player.getAbilities().instabuild;

				if (isCreative || this.getDamageTaken() > 40.0F) {
					if (!isCreative && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
						this.spawnAtLocation(new ItemStack(ItemRegistry.DRAETON.get()), 0.0F);
					}
					this.discard();
				}
			} else {
				if (this.getTimeSinceHit() < 5 && this.leakages.size() < LEAKAGE_SLOTS && this.random.nextInt(3) == 0) {
					this.addLeakage(this.generateRandomLeakage());
				}
			}

			if (this.getTimeSinceHit() < 5) {
				this.playLocalSound(SoundRegistry.DRAETON_DAMAGE.get(), 1, 1);
			}

			this.setTimeSinceHit(10);
		}

		if (!isPlayerHit) {
			Vec3 bounce = source.getSourcePosition();

			if (bounce != null) {
				bounce = this.getBalloonPos(1).subtract(bounce);
				bounce = new Vec3(bounce.x, 0, bounce.z).normalize().scale(0.5f);
			} else {
				bounce = new Vec3(this.random.nextFloat() - 0.5f, 0, this.random.nextFloat() - 0.5f).scale(0.5f);
			}

			this.balloonMotion = this.balloonMotion.add(bounce);
		}

		return true;
	}

	// 从子部件打过来
	public boolean hurtFromPart(DraetonInteractionPart part, DamageSource source, float damage) {
		Entity directSource = source.getDirectEntity();

		if (part == this.upgradeAnchorPart && directSource != null && this.hasPassenger(directSource)) {
			if (this.level().isClientSide() && this.anchorRetractTicks == 0) {
				this.playPulleySound();
				this.pulleyRotationTicks = -20;
			}
			this.anchorRetractTicks = 20;
			return false;
		}

		return this.hurt(source, damage);
	}

	@Override
	public void remove(RemovalReason reason) {
		// 换维度时实体会被重建，不能吐东西
		if (reason == RemovalReason.CHANGED_DIMENSION) {
			this.dropContents = false;
		}

		super.remove(reason);

		if (this.dropContents && (reason == RemovalReason.DISCARDED || reason == RemovalReason.KILLED)) {
			this.dropContents = false;

			Iterator<DraetonPhysicsPart> partsIt = this.physicsParts.iterator();
			while (partsIt.hasNext()) {
				DraetonPhysicsPart part = partsIt.next();
				if (part.getEntity() instanceof DraetonPuller puller) {
					puller.spawnReleasedEntity();
					partsIt.remove();
				}
			}

			if (!this.level().isClientSide()) {
				for (int i = 0; i < 4; i++) {
					this.dropFurnaceContent(i);
				}
				Containers.dropContents(this.level(), this, this.upgrades);
				Containers.dropContents(this.level(), this, this.burner);
			}
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (!this.level().isClientSide() && hand == InteractionHand.MAIN_HAND) {
			if (!player.isShiftKeyDown() && !this.hasPassenger(player)) {
				player.startRiding(this);
			} else if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DraetonMenu(id, inventory, this), this.getName()), buf -> buf.writeVarInt(this.getId()));
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	public InteractionResult interactFromPart(DraetonInteractionPart part, Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);

		// 用潜伏者皮补丁补洞
		if (!held.isEmpty() && held.is(ItemRegistry.LURKER_SKIN_PATCH.get())) {
			for (int i = 0; i < Math.min(this.leakages.size(), this.leakageParts.length); i++) {
				if (this.leakageParts[i] == part) {
					held.shrink(1);
					player.swing(hand);
					this.level().playSound(null, part.getX(), part.getY(), part.getZ(), SoundRegistry.DRAETON_PLUG.get(), SoundSource.NEUTRAL, 1.2f, 1);
					if (!this.level().isClientSide()) {
						this.removeLeakage(this.leakages.get(i));
					}
					return InteractionResult.SUCCESS;
				}
			}
		}

		if (hand == InteractionHand.MAIN_HAND) {
			if (part == this.guiPart) {
				// TODO gui 打开升级 GUI
				player.swing(hand);
				return InteractionResult.SUCCESS;
			} else if (part == this.upgradePart1) {
				this.interactWithUpgrade(part, player, hand, 0);
			} else if (part == this.upgradePart2) {
				this.interactWithUpgrade(part, player, hand, 1);
			} else if (part == this.upgradePart3) {
				this.interactWithUpgrade(part, player, hand, 2);
			} else if (part == this.upgradePart4) {
				this.interactWithUpgrade(part, player, hand, 3);
			} else if (part == this.burnerPart) {
				if (!this.level().isClientSide()) {
					ItemStack input = held.copy();
					ItemStack result = this.tryFillingBurner(input);

					if (!ItemStack.matches(result, input)) {
						this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
						if (!player.getAbilities().instabuild) {
							player.setItemInHand(hand, result);
						}
					}
				}
				player.swing(hand);
				return InteractionResult.SUCCESS;
			} else if (part == this.upgradeAnchorPart) {
				if (!this.level().isClientSide()) {
					this.setAnchorDeployed(!this.isAnchorDeployed());
				}
				player.swing(hand);
				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.PASS;
	}

	protected void interactWithUpgrade(DraetonInteractionPart part, Player player, InteractionHand hand, int index) {
		ItemStack stack = this.upgrades.getItem(index);

		if (stack.isEmpty()) {
			return;
		}

		if (this.isFurnaceUpgrade(stack) || this.isStorageUpgrade(stack) || this.isCraftingUpgrade(stack)) {
			// TODO gui 打开熔炉/储物/工作台 GUI
			player.swing(hand);
		}
	}

	// 容器那边换了拉索槽才调用
	public void onPullerSlotChanged(int index) {
		if (this.level().isClientSide()) {
			return;
		}

		DraetonPhysicsPart puller = this.getPhysicsPartBySlot(index, DraetonPhysicsPart.Type.PULLER);

		if (puller != null) {
			if (puller.getEntity() != null) {
				puller.getEntity().discard();
			}

			this.physicsParts.remove(puller);
			// TODO net 通知客户端移除部件（MessageUpdateDraetonPhysicsPart REMOVE）
		}

		// TODO 生成新的拉索实体（需要 IPullerEntityProvider 等价接口）
	}

	public void openStorage(Player player, int index) {
		if (this.level().isClientSide()) {
			return;
		}

		if (this.storageUsers[index] == 0 && this.isStorageUpgrade(this.upgrades.getItem(index))) {
			Vec3 upgradePos = this.getUpgradePoint(index, 0.25f).add(this.position());
			this.level().playSound(null, upgradePos.x, upgradePos.y, upgradePos.z, SoundEvents.CHEST_OPEN, SoundSource.NEUTRAL, 0.5F, this.random.nextFloat() * 0.1F + 0.9F);
		}

		this.storageUsers[index]++;
		this.entityData.set(STORAGE_OPEN.get(index), true);
	}

	public void closeStorage(Player player, int index) {
		if (this.level().isClientSide()) {
			return;
		}

		this.storageUsers[index] = Math.max(0, this.storageUsers[index] - 1);

		if (this.storageUsers[index] == 0) {
			if (this.isStorageUpgrade(this.upgrades.getItem(index))) {
				Vec3 upgradePos = this.getUpgradePoint(index, 0.25f).add(this.position());
				this.level().playSound(null, upgradePos.x, upgradePos.y, upgradePos.z, SoundEvents.CHEST_CLOSE, SoundSource.NEUTRAL, 0.5F, this.random.nextFloat() * 0.1F + 0.9F);
			}

			this.entityData.set(STORAGE_OPEN.get(index), false);
		}
	}

	protected void dropFurnaceContent(int index) {
		Vec3 dropPos = this.getRotatedCarriagePoint(this.getUpgradePoint(index, 0.25f), 1).add(this.getX(), this.getY(), this.getZ());

		for (int i = 0; i < 4; i++) {
			int slot = index * 4 + i;
			ItemStack stack = this.furnaces.getItem(slot);

			if (!stack.isEmpty()) {
				Containers.dropItemStack(this.level(), dropPos.x, dropPos.y, dropPos.z, stack);
			}

			this.furnaces.setItem(slot, ItemStack.EMPTY);
		}
	}

	public boolean isFurnaceUpgrade(ItemStack stack) {
		return stack.is(ItemRegistry.DRAETON_FURNACE_UPGRADE.get());
	}

	public boolean isStorageUpgrade(ItemStack stack) {
		return stack.is(ItemRegistry.SMALL_LURKER_SKIN_POUCH.get())
				|| stack.is(ItemRegistry.MEDIUM_LURKER_SKIN_POUCH.get())
				|| stack.is(ItemRegistry.LARGE_LURKER_SKIN_POUCH.get())
				|| stack.is(ItemRegistry.XL_LURKER_SKIN_POUCH.get());
	}

	public boolean isCraftingUpgrade(ItemStack stack) {
		return stack.is(ItemRegistry.DRAETON_CRAFTING_UPGRADE.get());
	}

	public boolean isAnchorUpgrade(ItemStack stack) {
		return stack.is(ItemRegistry.DRAETON_ANCHOR_UPGRADE.get());
	}

	protected DraetonLeakage generateRandomLeakage() {
		Vec3 pos;
		Vec3 dir;

		float radius = 9.5f;
		float y;

		switch (this.random.nextInt(6)) {
			default:
			case 0:
				pos = new Vec3(1.185f, this.random.nextFloat() * 0.5f + 0.1f, (this.random.nextFloat() - 0.5f) * 3);
				dir = new Vec3(1, 0, 0);
				break;
			case 1:
				pos = new Vec3(-1.185f, this.random.nextFloat() * 0.5f + 0.1f, (this.random.nextFloat() - 0.5f) * 3);
				dir = new Vec3(-1, 0, 0);
				break;
			case 2:
				dir = new Vec3((this.random.nextFloat() - 0.5f) * 1.5f, 0, (this.random.nextFloat() - 0.5f) * 4).subtract(0, -radius, 0).normalize();
				pos = dir.scale(radius).add(0, 1.06f - radius, 0);
				break;
			case 3:
				dir = new Vec3((this.random.nextFloat() - 0.5f) * 1.5f, 0, (this.random.nextFloat() - 0.5f) * 2.5f).subtract(0, -radius, 0).normalize();
				pos = dir.scale(radius).add(0, -0.05f - radius, 0);
				dir = new Vec3(-dir.x, -dir.y, -dir.z);
				break;
			case 4:
				y = this.random.nextFloat() * 0.6f - 0.1f;
				pos = new Vec3((this.random.nextFloat() - 0.5f) * 0.95f, y, 2.25f + y * 0.35f);
				dir = new Vec3(0, -0.35f, 1.0f).normalize();
				break;
			case 5:
				y = this.random.nextFloat() * 0.6f - 0.1f;
				pos = new Vec3((this.random.nextFloat() - 0.5f) * 0.95f, y, -2.25f - y * 0.35f);
				dir = new Vec3(0, -0.35f, -1.0f).normalize();
				break;
		}

		return new DraetonLeakage(pos, dir, 0);
	}

	// 服务端调用，客户端那侧由网络包同步
	public void addLeakage(DraetonLeakage leakage) {
		this.leakages.add(leakage);
		// TODO net 同步破洞（MessageSyncDraetonLeakages）
	}

	public void removeLeakage(DraetonLeakage leakage) {
		this.leakages.remove(leakage);
		// TODO net 同步破洞（MessageSyncDraetonLeakages）
	}

	public List<DraetonLeakage> getLeakages() {
		return this.leakages;
	}

	// 网络包用：整体覆盖客户端的破洞列表
	public void setLeakages(List<DraetonLeakage> leakages) {
		this.leakages = leakages;
	}

	public boolean isLeaking() {
		return this.isBurnerRunning() && !this.leakages.isEmpty();
	}

	public boolean isBurnerRunning() {
		if (this.getBurnerFuel() <= 0) {
			return false;
		}

		if (!this.onGround() && !this.wasTouchingWater) {
			return true;
		}

		LivingEntity controller = this.getControllingPassenger();
		return this.level().isClientSide() && controller != null && controller.jumping;
	}

	public int getBurnerFuel() {
		return this.entityData.get(BURNER_FUEL);
	}

	public int getMaxBurnerFuel() {
		return this.maxFuel;
	}

	public void setBurnerFuel(int fuel) {
		this.entityData.set(BURNER_FUEL, fuel);
	}

	public boolean isAnchorDeployed() {
		return this.entityData.get(ANCHOR_DEPLOYED);
	}

	public void setAnchorDeployed(boolean deployed) {
		this.entityData.set(ANCHOR_DEPLOYED, deployed);
	}

	public boolean isAnchorFixated() {
		return this.entityData.get(ANCHOR_FIXATED);
	}

	public float getAnchorLength() {
		return this.entityData.get(ANCHOR_LENGTH);
	}

	public void setAnchorLength(float length) {
		this.entityData.set(ANCHOR_LENGTH, length);
	}

	public BlockPos getAnchorPos() {
		return this.entityData.get(ANCHOR_POS);
	}

	public void setAnchorPos(BlockPos pos, boolean fixated) {
		this.entityData.set(ANCHOR_POS, pos);
		this.entityData.set(ANCHOR_FIXATED, fixated);
	}

	public boolean isReelingInAnchor() {
		return !this.isAnchorDeployed() && this.getAnchorLength() > this.minAnchorLength + 0.1 || this.anchorRetractTicks > 0;
	}

	public void setDamageTaken(float damageTaken) {
		this.entityData.set(DAMAGE_TAKEN, damageTaken);
	}

	public float getDamageTaken() {
		return this.entityData.get(DAMAGE_TAKEN);
	}

	public void setTimeSinceHit(int timeSinceHit) {
		this.entityData.set(TIME_SINCE_HIT, timeSinceHit);
	}

	public int getTimeSinceHit() {
		return this.entityData.get(TIME_SINCE_HIT);
	}

	public Container getUpgrades() {
		return this.upgrades;
	}

	public Container getPullers() {
		return this.pullers;
	}

	public Container getBurner() {
		return this.burner;
	}

	// 四个熔炉升级，每个 4 格，共 16 格
	public Container getFurnaces() {
		return this.furnaces;
	}

	public ItemStack getUpgradeItem(int index) {
		return this.upgrades.getItem(index);
	}

	@Override
	public boolean isUnmountBlocked(Player rider) {
		return !this.level().isClientSide() && this.unmountTicks.getOrDefault(rider, 0) < 40;
	}

	@Override
	public void onUnmountBlocked(Player rider) {
		if (this.level().isClientSide()) {
			return;
		}

		int ticks = this.unmountTicks.merge(rider, 1, Integer::sum);

		if (rider instanceof ServerPlayer serverPlayer) {
			serverPlayer.displayClientMessage(Component.translatable("chat.draeton_dismount_timer", String.valueOf(ticks == 40 ? 0 : ((40 - ticks) / 14 + 1))), true);
		}
	}

	@Override
	public boolean shouldPreventStatusBarText(Player rider) {
		return false;
	}
}
