package thebetweenlands.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import thebetweenlands.common.entity.EntityGrapplingHookNode;
import thebetweenlands.common.item.misc.GrapplingHookItem;

/**
 * 挂在抓钩上时让玩家顺着绳子倾斜
 */
public class GrapplingHookHandler {
	private static boolean renderingRider = false;

	public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
		Player player = event.getEntity();

		if (!(player.getVehicle() instanceof EntityGrapplingHookNode node)) {
			return;
		}

		if (node.getPreviousNode() == null) {
			return;
		}

		float partialTick = event.getPartialTick();
		Vec3 weightPos = node.getWeightPos(partialTick);

		double dx = Mth.lerp(partialTick, node.xOld, node.getX()) - weightPos.x;
		double dy = Mth.lerp(partialTick, node.yOld, node.getY()) + node.getBbHeight() - weightPos.y;
		double dz = Mth.lerp(partialTick, node.zOld, node.getZ()) - weightPos.z;

		float yaw = -(float) Math.toDegrees(Math.atan2(dz, dx));
		float pitch = (float) Math.toDegrees(Math.atan2(Math.sqrt(dx * dx + dz * dz), -dy)) - 180.0F;

		float pitchMin = -30.0F;
		float pitchMax = 30.0F;
		float t = (pitch - pitchMin) / (pitchMax - pitchMin);
		pitch = pitchMin + (pitchMax - pitchMin) * (1.0F / (1.0F + (float) Math.pow(200.0F, 0.5F - t)));

		PoseStack stack = event.getPoseStack();
		stack.pushPose();
		renderingRider = true;

		// 旋转中心放在腰部以上
		stack.translate(0, 1.4D, 0);
		stack.mulPose(Axis.YP.rotationDegrees(yaw));
		stack.mulPose(Axis.ZP.rotationDegrees(pitch));
		stack.mulPose(Axis.YP.rotationDegrees(-yaw));

		float bodyYaw = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot);
		ItemStack offHand = player.getOffhandItem();
		boolean offHandHook = !offHand.isEmpty() && offHand.getItem() instanceof GrapplingHookItem;

		stack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
		stack.translate(offHandHook ? -0.6D : 0.6D, -1.4D, -0.4D);
		stack.mulPose(Axis.YP.rotationDegrees(bodyYaw));
	}

	public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
		if (renderingRider) {
			renderingRider = false;
			event.getPoseStack().popPose();
		}
	}
}
