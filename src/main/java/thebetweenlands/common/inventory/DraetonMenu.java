package thebetweenlands.common.inventory;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.registries.MenuRegistry;

/**
 * 飞艇：升级槽、拉手槽和燃料口，槽位坐标与 1.12 的 ContainerDraetonUpgrades 一致
 */
public class DraetonMenu extends AbstractContainerMenu {
	private static final int UPGRADE_SLOTS = 5;
	private static final int PULLER_SLOTS = 6;
	private static final int MACHINE_SLOTS = UPGRADE_SLOTS + PULLER_SLOTS + 1;

	private static final int[] PULLER_X = {8, 30, 52, 114, 136, 158};
	private static final int[] PULLER_Y = {23, 16, 12, 12, 16, 23};
	private static final int[] UPGRADE_X = {52, 114, 52, 114, 83};
	private static final int[] UPGRADE_Y = {53, 53, 110, 110, 81};

	private final Draeton draeton;

	public DraetonMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
		this(containerId, playerInventory, getDraeton(playerInventory, buf));
	}

	public DraetonMenu(int containerId, Inventory playerInventory, Draeton draeton) {
		super(MenuRegistry.DRAETON.get(), containerId);
		this.draeton = draeton;

		Container upgrades = draeton.getUpgrades();
		Container pullers = draeton.getPullers();
		Container burner = draeton.getBurner();

		for (int i = 0; i < PULLER_SLOTS; i++) {
			this.addSlot(new Slot(pullers, i, PULLER_X[i], PULLER_Y[i]));
		}

		for (int i = 0; i < UPGRADE_X.length; i++) {
			this.addSlot(new Slot(upgrades, i, UPGRADE_X[i], UPGRADE_Y[i]));
		}

		// 燃料口占 1.12 的地图槽位置（1.21 的地图功能没移植）
		this.addSlot(new Slot(burner, 0, 83, 35));

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 11 + col * 18, 175 + row * 18));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 11 + col * 18, 233));
		}
	}

	public Draeton getDraeton() {
		return this.draeton;
	}

	private static Draeton getDraeton(Inventory playerInventory, RegistryFriendlyByteBuf buf) {
		Entity entity = playerInventory.player.level().getEntity(buf.readVarInt());
		return entity instanceof Draeton draeton ? draeton : null;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);

		if (!slot.hasItem()) {
			return result;
		}

		ItemStack stack = slot.getItem();
		result = stack.copy();

		if (index < MACHINE_SLOTS) {
			if (!this.moveItemStackTo(stack, MACHINE_SLOTS, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return result;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.draeton != null && !this.draeton.isRemoved() && player.distanceToSqr(this.draeton) < 64.0D;
	}
}
