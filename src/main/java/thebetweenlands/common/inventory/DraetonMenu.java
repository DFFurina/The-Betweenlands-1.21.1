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
 * 飞艇：升级槽、拉手槽和燃料口
 */
public class DraetonMenu extends AbstractContainerMenu {
	private static final int UPGRADE_SLOTS = 6;
	private static final int PULLER_SLOTS = 6;
	private static final int MACHINE_SLOTS = UPGRADE_SLOTS + PULLER_SLOTS + 1;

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

		for (int i = 0; i < UPGRADE_SLOTS; i++) {
			this.addSlot(new Slot(upgrades, i, 8 + i * 18, 17));
		}

		for (int i = 0; i < PULLER_SLOTS; i++) {
			this.addSlot(new Slot(pullers, i, 8 + i * 18, 37));
		}

		this.addSlot(new Slot(burner, 0, 8, 57));

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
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
