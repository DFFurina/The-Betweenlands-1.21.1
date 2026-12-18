package thebetweenlands.client.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import thebetweenlands.api.entity.NonDismountable;

/**
 * 不可下马实体的 HUD 部分；放在 client 包避免服务端加载客户端类
 */
public class EntityUnmountClientHandler {

	public static void onRenderHUD(RenderGuiLayerEvent.Pre event) {
		if (event.getName() == VanillaGuiLayers.VEHICLE_HEALTH) {
			LocalPlayer player = Minecraft.getInstance().player;

			if (player != null && player.isPassenger()) {
				Entity mount = player.getVehicle();

				if (mount instanceof NonDismountable nonDismountable) {
					event.setCanceled(true);

					if (nonDismountable.shouldPreventStatusBarText(player)) {
						Minecraft.getInstance().gui.setOverlayMessage(Component.empty(), false);
					}
				}
			}
		}
	}
}
