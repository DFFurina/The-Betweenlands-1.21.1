package thebetweenlands.common.item.equipment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import thebetweenlands.common.registries.SoundRegistry;

/**
 * 穿墙之戒：潜行时进入相位状态，松开或时间到就传送回最后的安全位置
 */
public class RingOfDispersionItem extends RingItem {
	private static final int MAX_PHASING_DURATION = 300;

	public RingOfDispersionItem(Properties properties) {
		super(properties);
	}

	@Override
	MutableComponent getUsageTooltip() {
		return Component.translatable("item.thebetweenlands.ring_of_dispersion.usage");
	}

	@Override
	public void onKeybindState(Player player, ItemStack stack, Container inventory, boolean active) {
		// 相位靠潜行触发，不需要单独按键
	}

	@Override
	public void onEquipmentTick(ItemStack stack, Entity entity, Container inventory) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}

		CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		boolean phasing = data.getBoolean("phasing");
		int timer = data.getInt("timer");

		boolean wantsPhase = player.isShiftKeyDown() && this.canPhase(player, stack);

		if (wantsPhase && !phasing) {
			phasing = true;
			timer = 0;
			data.putLong("last_pos", player.blockPosition().asLong());
		} else if (!wantsPhase && phasing) {
			phasing = false;
			timer = 0;
		}

		if (phasing) {
			player.noPhysics = true;

			if (player.tickCount % 20 == 0) {
				this.drainPower(stack, entity);
			}

			if (timer >= MAX_PHASING_DURATION) {
				phasing = false;
				player.getCooldowns().addCooldown(this, 300);
			} else {
				timer++;
			}
		} else {
			player.noPhysics = false;
		}

		if (!phasing && data.contains("last_pos") && !wantsPhase) {
			BlockPos lastPos = BlockPos.of(data.getLong("last_pos"));
			data.remove("last_pos");
			player.teleportTo(lastPos.getX() + 0.5D, lastPos.getY(), lastPos.getZ() + 0.5D);
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundRegistry.RING_OF_DISPERSION_TELEPORT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}

		data.putBoolean("phasing", phasing);
		data.putInt("timer", timer);
		CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
	}

	public boolean canPhase(Player player, ItemStack stack) {
		return stack.getDamageValue() < stack.getMaxDamage() && !player.isSpectator() && player.getCooldowns().isOnCooldown(this) == false;
	}

	@Override
	public void onUnequip(ItemStack stack, Entity entity, Container inventory) {
		playerCleanup(entity);
	}

	private void playerCleanup(Entity entity) {
		if (entity instanceof Player player) {
			player.noPhysics = false;
		}
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("phasing");
	}
}
