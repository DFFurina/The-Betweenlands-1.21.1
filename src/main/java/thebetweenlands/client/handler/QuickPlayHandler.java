package thebetweenlands.client.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 启动参数 thebetweenlands.quickPlayWorld=<存档名> 时自动进入单人世界，用于 CI
 */
public class QuickPlayHandler {
	private static boolean handled;

	public static void init() {
		NeoForge.EVENT_BUS.addListener(QuickPlayHandler::onClientTick);
	}

	private static void onClientTick(ClientTickEvent.Post event) {
		if (handled) {
			return;
		}

		String world = System.getProperty("thebetweenlands.quickPlayWorld");

		if (world == null || world.isEmpty()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();

		if (!(minecraft.screen instanceof TitleScreen)) {
			return;
		}

		handled = true;
		minecraft.createWorldOpenFlows().openWorld(world, () -> handled = false);
	}
}
