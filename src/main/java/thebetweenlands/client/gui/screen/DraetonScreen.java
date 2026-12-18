package thebetweenlands.client.gui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.inventory.DraetonMenu;

/**
 * 飞艇 GUI：按泄漏数量切换 1.12 的四页贴图
 */
public class DraetonScreen extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<DraetonMenu> {
	private static final ResourceLocation[] TEXTURES = {
		ResourceLocation.fromNamespaceAndPath("thebetweenlands", "textures/gui/draeton_upgrades_0.png"),
		ResourceLocation.fromNamespaceAndPath("thebetweenlands", "textures/gui/draeton_upgrades_1.png"),
		ResourceLocation.fromNamespaceAndPath("thebetweenlands", "textures/gui/draeton_upgrades_2.png"),
		ResourceLocation.fromNamespaceAndPath("thebetweenlands", "textures/gui/draeton_upgrades_3.png")
	};

	public DraetonScreen(DraetonMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 182;
		this.imageHeight = 256;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		Draeton draeton = this.menu.getDraeton();

		if (draeton == null) {
			graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, 0xC0101010);
			return;
		}

		int damageStage = (draeton.getLeakages().size() + 1) / 2;

		graphics.blit(TEXTURES[Math.min(damageStage, TEXTURES.length - 1)], this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.playerInventoryTitle, this.imageWidth - 170, this.imageHeight - 93, 4210752, false);
	}
}
