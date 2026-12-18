package thebetweenlands.common.item.equipment;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 飞行之戒：装备后允许低空飞行，飞行消耗耐久
 */
public class RingOfFlightItem extends RingItem {
	public RingOfFlightItem(Properties properties) {
		super(properties);
	}

	@Override
	MutableComponent getUsageTooltip() {
		return Component.translatable("item.thebetweenlands.ring_of_flight.usage");
	}

	@Override
	public void onEquipmentTick(ItemStack stack, Entity entity, Container inventory) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}

		Abilities abilities = player.getAbilities();

		if (!this.canBeUsed(stack)) {
			if (abilities.flying || abilities.mayfly) {
				abilities.flying = false;
				abilities.mayfly = false;
				player.onUpdateAbilities();
			}

			return;
		}

		if (!abilities.mayfly) {
			abilities.mayfly = true;
			player.onUpdateAbilities();
		}

		if (abilities.flying && player.tickCount % 20 == 0) {
			stack.setDamageValue(stack.getDamageValue() + 1);
		}
	}

	@Override
	public void onKeybindState(Player player, ItemStack stack, Container inventory, boolean active) {
		// 飞行靠双击跳跃切换，不需要戒指键
	}

	@Override
	public void onUnequip(ItemStack stack, Entity entity, Container inventory) {
		if (entity instanceof Player player && !player.isCreative() && !player.isSpectator()) {
			Abilities abilities = player.getAbilities();
			abilities.flying = false;
			abilities.mayfly = false;

			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.onUpdateAbilities();
			}
		}
	}
}
