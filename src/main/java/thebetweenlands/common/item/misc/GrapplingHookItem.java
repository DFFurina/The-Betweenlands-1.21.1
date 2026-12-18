package thebetweenlands.common.item.misc;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.entity.EntityGrapplingHookNode;
import thebetweenlands.common.registries.EntityRegistry;
import thebetweenlands.common.registries.SoundRegistry;

public class GrapplingHookItem extends Item {
	public static final int MIN_GRAPPLING_HOOK_LENGTH = 16;
	public static final int MAX_GRAPPLING_HOOK_LENGTH = 32;

	public GrapplingHookItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!level.isClientSide() && !player.isPassenger()) {
			Vec3 dir = player.getLookAngle();

			int maxNodes = MIN_GRAPPLING_HOOK_LENGTH + stack.getDamageValue();
			int thrownNodes = maxNodes / 2;

			EntityGrapplingHookNode mountNode = new EntityGrapplingHookNode(EntityRegistry.GRAPPLING_HOOK_NODE.get(), level, thrownNodes + 1, maxNodes);
			mountNode.moveTo(player.getX() - player.getBbWidth() / 2, player.getY(), player.getZ() - player.getBbWidth() / 2, 0, 0);
			mountNode.setDeltaMovement(player.getDeltaMovement());
			level.addFreshEntity(mountNode);
			player.startRiding(mountNode, true);

			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.connection.send(new ClientboundSetPassengersPacket(mountNode));
			}

			EntityGrapplingHookNode prevNode = null;

			for (int i = 0; i < thrownNodes; i++) {
				EntityGrapplingHookNode node = new EntityGrapplingHookNode(EntityRegistry.GRAPPLING_HOOK_NODE.get(), level);
				node.moveTo(player.getX(), player.getY() + player.getEyeHeight(), player.getZ(), 0, 0);

				float velocity = 1.5F * (0.4F + 1F * i / (float) thrownNodes) / (float) MAX_GRAPPLING_HOOK_LENGTH * maxNodes;
				float upwardsVelocity = 1.0F * (0.4F + 0.6F * (float) Math.sin(Math.PI / 2 / thrownNodes * i)) / (float) MAX_GRAPPLING_HOOK_LENGTH * maxNodes;

				node.setDeltaMovement(player.getDeltaMovement().add(dir.x * velocity, dir.y * velocity + upwardsVelocity + 0.5D, dir.z * velocity));

				if (prevNode == null) {
					node.setNextNode(mountNode);
					mountNode.setPreviousNode(node);
				} else {
					prevNode.setPreviousNode(node);
					node.setNextNode(prevNode);
				}

				level.addFreshEntity(node);

				prevNode = node;
			}

			mountNode.setNextNode(player);

			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundRegistry.ROPE_THROW.get(), SoundSource.PLAYERS, 1.5F, 0.8F + level.getRandom().nextFloat() * 0.3F);
		}

		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		int maxNodes = MIN_GRAPPLING_HOOK_LENGTH + stack.getDamageValue();
		tooltip.add(Component.translatable("item.thebetweenlands.grappling_hook.length", maxNodes, maxNodes * 2).withStyle(ChatFormatting.GRAY));

		if (stack.getDamageValue() < stack.getMaxDamage()) {
			tooltip.add(Component.translatable("item.thebetweenlands.grappling_hook.upgrade").withStyle(ChatFormatting.GRAY));
		}

		tooltip.add(Component.translatable("item.thebetweenlands.grappling_hook.more_info").withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
		return false;
	}

	public void onGrapplingHookRipped(ItemStack stack, Entity user) {
		if (stack.getDamageValue() > 0) {
			stack.setDamageValue(stack.getDamageValue() - 1);
		}
	}

	public boolean canRideGrapplingHook(ItemStack stack, Entity user) {
		return true;
	}
}
