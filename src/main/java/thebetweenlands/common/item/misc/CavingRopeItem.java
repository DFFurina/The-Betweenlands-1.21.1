package thebetweenlands.common.item.misc;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thebetweenlands.common.config.BetweenlandsConfig;
import thebetweenlands.common.entity.EntityRopeNode;
import thebetweenlands.common.registries.AdvancementCriteriaRegistry;
import thebetweenlands.common.registries.EntityRegistry;

public class CavingRopeItem extends Item {
	public CavingRopeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		Level level = context.getLevel();

		if (player == null || level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		ItemStack stack = context.getItemInHand();

		EntityRopeNode connectedRopeNode = null;

		for (EntityRopeNode ropeNode : level.getEntitiesOfClass(EntityRopeNode.class, player.getBoundingBox().inflate(EntityRopeNode.ROPE_LENGTH_MAX + 2.0D))) {
			if (ropeNode.getNextNodeByUUID() == player) {
				connectedRopeNode = ropeNode;
				break;
			}
		}

		double x = context.getClickLocation().x;
		double y = context.getClickLocation().y;
		double z = context.getClickLocation().z;

		if (connectedRopeNode == null) {
			EntityRopeNode ropeNode = new EntityRopeNode(EntityRegistry.ROPE_NODE.get(), level);
			ropeNode.moveTo(x, y, z, 0, 0);
			ropeNode.setNextNode(player);
			level.addFreshEntity(ropeNode);

			if (player instanceof ServerPlayer serverPlayer) {
				AdvancementCriteriaRegistry.CAVING_ROPE_PLACED.get().trigger(serverPlayer);
			}

			level.playSound(null, ropeNode.getX(), ropeNode.getY(), ropeNode.getZ(), SoundEvents.METAL_STEP, SoundSource.PLAYERS, 1.0F, 1.5F);
			stack.shrink(1);

			return InteractionResult.SUCCESS;
		}

		if (player.distanceTo(connectedRopeNode) > EntityRopeNode.ROPE_LENGTH) {
			player.displayClientMessage(Component.translatable("item.thebetweenlands.caving_rope.too_far"), true);
			return InteractionResult.FAIL;
		}

		EntityRopeNode ropeNode = connectedRopeNode.extendRope(player, x, y, z);
		level.playSound(null, ropeNode.getX(), ropeNode.getY(), ropeNode.getZ(), SoundEvents.METAL_STEP, SoundSource.PLAYERS, 1.0F, 1.5F);
		stack.shrink(1);

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.thebetweenlands.caving_rope.desc", BetweenlandsConfig.cavingRopeDespawnTime).withStyle(ChatFormatting.GRAY));
	}
}
