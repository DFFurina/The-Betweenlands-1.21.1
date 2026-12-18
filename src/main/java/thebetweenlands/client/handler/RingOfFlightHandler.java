package thebetweenlands.client.handler;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thebetweenlands.common.item.equipment.RingOfRecruitmentItem;
import thebetweenlands.common.registries.ItemRegistry;

/**
 * 飞行之戒：把飞行高度限制在离地几格内
 */
public class RingOfFlightHandler {
	private static final double FLIGHT_HEIGHT = 3.5D;

	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof LocalPlayer player)) {
			return;
		}

		if (!player.getAbilities().flying) {
			return;
		}

		ItemStack ring = RingOfRecruitmentItem.getEquipment(player, ItemRegistry.RING_OF_ASCENT.get());

		if (ring.isEmpty()) {
			return;
		}

		double groundY = -512.0D;
		BlockHitResult hit = player.level().clip(new ClipContext(player.position(), player.position().subtract(0, 64, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));

		if (hit.getType() == HitResult.Type.BLOCK) {
			groundY = hit.getLocation().y;
		}

		double ceiling = groundY + FLIGHT_HEIGHT;

		if (player.getY() > ceiling) {
			Vec3 motion = player.getDeltaMovement();
			player.setPos(player.getX(), ceiling, player.getZ());
			player.setDeltaMovement(motion.x, Math.min(motion.y, 0), motion.z);
		}

		player.resetFallDistance();
	}
}
