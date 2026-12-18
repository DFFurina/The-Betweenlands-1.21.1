package thebetweenlands.client.gui.overlay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.item.equipment.RingOfRecruitmentItem;
import thebetweenlands.common.registries.ItemRegistry;

/**
 * 穿墙之戒的相位进度条
 */
public class DispersionOverlay {
	private static final int MAX_DURATION = 300;

	public static void render(GuiGraphics graphics, DeltaTracker tracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		if (player == null || minecraft.options.hideGui) {
			return;
		}

		ItemStack ring = RingOfRecruitmentItem.getEquipment(player, ItemRegistry.RING_OF_DISPERSION.get());

		if (ring.isEmpty()) {
			return;
		}

		CompoundTag data = ring.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

		if (!data.getBoolean("phasing")) {
			return;
		}

		float percentage = Mth.clamp(data.getInt("timer") / (float) MAX_DURATION, 0.0F, 1.0F);

		int screenWidth = graphics.guiWidth();
		int screenHeight = graphics.guiHeight();

		// 相位时给屏幕边缘加紫色晕，替代 1.12 的玩家半透明着色器效果
		graphics.fill(0, 0, screenWidth, 3, 0x806A5ACD);
		graphics.fill(0, screenHeight - 3, screenWidth, screenHeight, 0x806A5ACD);
		graphics.fill(0, 0, 3, screenHeight, 0x806A5ACD);
		graphics.fill(screenWidth - 3, 0, screenWidth, screenHeight, 0x806A5ACD);

		int width = 80;
		int height = 4;
		int x = screenWidth / 2 - width / 2;
		int y = screenHeight / 2 + 32;

		graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xA0000000);
		graphics.fill(x, y, x + (int) (width * percentage), y + height, 0xFF6A5ACD);
	}
}
