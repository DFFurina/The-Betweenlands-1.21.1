package thebetweenlands.client.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import thebetweenlands.common.TheBetweenlands;

/**
 * 启动参数 thebetweenlands.quickPlayWorld=<存档名> 时自动进入单人世界，用于 CI
 */
public class QuickPlayHandler {
	private static boolean handled;
	private static Class<?> lastScreen;

	public static void init() {
		String world = System.getProperty("thebetweenlands.quickPlayWorld");

		if (world != null) {
			TheBetweenlands.LOGGER.info("QuickPlayHandler enabled, world={}", world);
		}

		NeoForge.EVENT_BUS.addListener(QuickPlayHandler::onClientTick);
	}

	private static void onClientTick(ClientTickEvent.Post event) {
		String world = System.getProperty("thebetweenlands.quickPlayWorld");

		if (handled || world == null || world.isEmpty()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.screen != null && minecraft.screen.getClass() != lastScreen) {
			lastScreen = minecraft.screen.getClass();
			TheBetweenlands.LOGGER.info("QuickPlayHandler sees screen {}", lastScreen.getName());
		}

		if (!(minecraft.screen instanceof TitleScreen)) {
			return;
		}

		handled = true;
		TheBetweenlands.LOGGER.info("QuickPlayHandler opening world {}", world);
		minecraft.createWorldOpenFlows().openWorld(world, () -> {
			TheBetweenlands.LOGGER.info("QuickPlayHandler failed to open world {}", world);
			handled = false;
		});
	}
}
