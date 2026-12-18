package thebetweenlands.client.gui.overlay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.item.equipment.RingOfRecruitmentItem;
import thebetweenlands.common.registries.ItemRegistry;

/**
 * 穿墙之戒的相位遮罩和进度指示，贴图来自 1.12
 */
public class DispersionOverlay {
	private static final int MAX_DURATION = 300;

	private static final ResourceLocation OVERLAY_TEXTURE = TheBetweenlands.prefix("textures/gui/overlay/ring_of_dispersion_overlay.png");
	private static final ResourceLocation INDICATOR_TEXTURE = TheBetweenlands.prefix("textures/gui/overlay/ring_of_dispersion_indicator_overlay.png");

	private static float indicator;
	private static float obstruction;

	public static void render(GuiGraphics graphics, DeltaTracker tracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		if (player == null || minecraft.options.hideGui) {
			return;
		}

		ItemStack ring = RingOfRecruitmentItem.getEquipment(player, ItemRegistry.RING_OF_DISPERSION.get());

		if (ring.isEmpty()) {
			indicator = 0;
			obstruction = 0;
			return;
		}

		CompoundTag data = ring.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

		float delta = Math.min(tracker.getGameTimeDeltaTicks(), 4.0F);
		float targetIndicator = data.getBoolean("phasing") ? Mth.clamp(data.getInt("timer") / (float) MAX_DURATION, 0.0F, 1.0F) : 0.0F;

		if (indicator < targetIndicator) {
			indicator = Math.min(targetIndicator, indicator + 0.3F * delta);
		} else if (indicator > targetIndicator) {
			indicator = Math.max(targetIndicator, indicator - 1.5F * delta);
		}

		float targetObstruction = isViewObstructed(player) ? 1.0F : 0.0F;

		if (obstruction < targetObstruction) {
			obstruction = Math.min(targetObstruction, obstruction + 0.04F * delta);
		} else if (obstruction > targetObstruction) {
			obstruction = Math.max(targetObstruction, obstruction - 0.1F * delta);
		}

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();

		if (obstruction > 0.01F) {
			float alpha = obstruction;

			graphics.fill(0, 0, width, height, ((int) (alpha * 255.0F) & 0xFF) << 24);

			int centerWidth = height / 2;
			int centerStart = width / 2 - centerWidth / 2;
			int centerEnd = width / 2 + centerWidth / 2;

			int topShift = (int) (-(height / 2.0F) + (height / 2.0F) * alpha);
			int bottomShift = (int) ((height / 2.0F) - (height / 2.0F) * alpha);

			float brightness = 0.5F + (1.0F - alpha) * 0.5F;
			graphics.setColor(brightness, brightness, brightness, alpha);

			// 上半部分的百叶，从上方滑入
			graphics.blit(OVERLAY_TEXTURE, 0, topShift, centerStart, height / 2, 0, 0, 256, 256, 768, 512);
			graphics.blit(OVERLAY_TEXTURE, centerStart, topShift, centerWidth, height / 2, 256, 0, 256, 256, 768, 512);
			graphics.blit(OVERLAY_TEXTURE, centerEnd, topShift, width - centerEnd, height / 2, 512, 0, 256, 256, 768, 512);

			// 下半部分的百叶，从下方滑入
			graphics.blit(OVERLAY_TEXTURE, 0, height / 2 + bottomShift, centerStart, height / 2, 0, 256, 256, 256, 768, 512);
			graphics.blit(OVERLAY_TEXTURE, centerStart, height / 2 + bottomShift, centerWidth, height / 2, 256, 256, 256, 256, 768, 512);
			graphics.blit(OVERLAY_TEXTURE, centerEnd, height / 2 + bottomShift, width - centerEnd, height / 2, 512, 256, 256, 256, 768, 512);
		}

		if (indicator > 0.01F) {
			graphics.setColor(indicator, indicator, indicator, indicator);
			graphics.blit(INDICATOR_TEXTURE, 0, 0, width, height, 0, 0, 256, 256, 256, 256);
		}

		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
	}

	private static boolean isViewObstructed(Player player) {
		Level level = player.level();
		Vec3 eye = player.getEyePosition();
		AABB box = new AABB(eye.x - 0.25D, eye.y - 0.25D, eye.z - 0.25D, eye.x + 0.25D, eye.y + 0.25D, eye.z + 0.25D);
		BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
		BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

		for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
			BlockState state = level.getBlockState(pos);

			if (state.isAir()) {
				continue;
			}

			VoxelShape shape = state.getCollisionShape(level, pos);

			if (!shape.isEmpty() && shape.bounds().move(pos).intersects(box)) {
				return true;
			}
		}

		return false;
	}
}
