package thebetweenlands.common.entity.draeton;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * 飞艇的可交互子部件（GUI、升级槽、气球、破洞……）。
 * 位置全部由 Draeton 每 tick 设置，自身不参与移动。
 */
public class DraetonInteractionPart extends PartEntity<Draeton> {
	private static final String LANG = "entity.thebetweenlands.draeton";

	private final EntityDimensions size;
	private final String partName;
	private final boolean carriagePart;
	private boolean enabled = true;

	public DraetonInteractionPart(Draeton draeton, String name, float width, float height, boolean carriagePart) {
		super(draeton);
		this.partName = name;
		this.size = EntityDimensions.scalable(width, height);
		this.carriagePart = carriagePart;
		this.refreshDimensions();
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	// 部件名，渲染/交互按它区分：gui、upgrade_1..4、upgrade_anchor、burner、balloon_*、leakage_*
	public String getPartName() {
		return this.partName;
	}

	public boolean isCarriagePart() {
		return this.carriagePart;
	}

	// 准星上显示的名字
	public Component getPartDisplayName() {
		String key = "";
		if (this.partName.matches("upgrade_([1-4])")) {
			key = this.getUpgradeName(Integer.parseInt(this.partName.substring(8)) - 1);
		} else if (this.partName.equals("upgrade_anchor")) {
			key = LANG + "_upgrade_anchor";
		} else if (this.partName.equals("burner")) {
			key = LANG + "_burner";
		} else if (this.partName.startsWith("balloon")) {
			key = LANG + "_balloon";
		} else if (this.partName.equals("gui")) {
			key = LANG;
		} else if (this.partName.startsWith("leakage")) {
			key = LANG + "_leakage";
		}
		return key.isEmpty() ? Component.empty() : Component.translatable(key);
	}

	private String getUpgradeName(int index) {
		ItemStack stack = this.getParent().getUpgrades().getItem(index);
		Draeton draeton = this.getParent();
		if (draeton.isFurnaceUpgrade(stack)) {
			return LANG + "_upgrade_furnace";
		} else if (draeton.isStorageUpgrade(stack)) {
			return stack.getHoverName().getString();
		} else if (draeton.isCraftingUpgrade(stack)) {
			return LANG + "_upgrade_crafting";
		}
		return "";
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		return this.getParent().interactFromPart(this, player, hand);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		return this.getParent().hurtFromPart(this, source, amount);
	}

	// 能不能被准星选中（对应 1.12 的 canBeCollidedWith）
	@Override
	public boolean isPickable() {
		if (!this.enabled) {
			return false;
		}
		return !this.carriagePart || this.getParent().isPickable();
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public @Nullable Entity getRootVehicle() {
		return this.carriagePart ? this.getParent() : super.getRootVehicle();
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean canUsePortal(boolean allowPassengers) {
		return false;
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return this.size;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag compound) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag compound) {
	}

	@Override
	public @Nullable ItemStack getPickResult() {
		return this.getParent().getPickResult();
	}

	@Override
	public @Nullable ItemStack getPickedResult(HitResult target) {
		return this.getParent().getPickedResult(target);
	}
}
