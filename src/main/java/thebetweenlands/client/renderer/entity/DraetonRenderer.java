package thebetweenlands.client.renderer.entity;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.client.BLModelLayers;
import thebetweenlands.client.model.entity.DraetonModel;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.entity.draeton.DraetonLeakage;

/**
 * 飞艇：车身、气球、八根吊索和升级部件；泄漏孔和拉手模型还没做
 */
public class DraetonRenderer extends EntityRenderer<Draeton> {
	public static final ResourceLocation TEXTURE = TheBetweenlands.prefix("textures/entity/draeton_carriage.png");
	private static final ResourceLocation TEXTURE_BALLOON = TheBetweenlands.prefix("textures/entity/draeton_balloon.png");
	public static final ResourceLocation TEXTURE_ANCHOR = TheBetweenlands.prefix("textures/entity/draeton_upgrade_anchor.png");
	private static final ResourceLocation TEXTURE_PULLEY = TheBetweenlands.prefix("textures/entity/draeton_upgrade_pulley.png");
	public static final ResourceLocation TEXTURE_CRAFTING = TheBetweenlands.prefix("textures/entity/draeton_upgrade_crafting.png");
	private static final ResourceLocation TEXTURE_STORAGE = TheBetweenlands.prefix("textures/entity/draeton_upgrade_storage.png");
	public static final ResourceLocation TEXTURE_FURNACE = TheBetweenlands.prefix("textures/entity/draeton_upgrade_furnace.png");
	private static final ResourceLocation TEXTURE_LEAKAGE_HOLE = TheBetweenlands.prefix("textures/entity/leakage_hole.png");

	private static final int ROPE_COLOUR = 0x5C4A38;

	private final DraetonModel carriageModel;
	private final DraetonModel balloonModel;
	private final DraetonModel anchorModel;
	private final DraetonModel craftingModel;
	private final DraetonModel furnaceModel;
	private final DraetonModel storageModel;

	public DraetonRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.carriageModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_CARRIAGE));
		this.balloonModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_BALLOON));
		this.anchorModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_ANCHOR));
		this.craftingModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_CRAFTING));
		this.furnaceModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_FURNACE));
		this.storageModel = new DraetonModel(context.bakeLayer(BLModelLayers.DRAETON_STORAGE));
	}

	@Override
	public void render(Draeton entity, float entityYaw, float partialTick, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		Vec3 entityPos = entity.getPosition(partialTick);

		this.renderPart(this.carriageModel, TEXTURE, 0, 0, 0, entityYaw, stack, bufferSource, packedLight);
		Vec3 balloon = entity.getBalloonPos(partialTick).subtract(entityPos);
		this.renderPart(this.balloonModel, TEXTURE_BALLOON, balloon.x, balloon.y, balloon.z, entityYaw, stack, bufferSource, packedLight);
		this.renderUpgrades(entity, partialTick, stack, bufferSource, packedLight);
		this.renderLeakages(entity, balloon, partialTick, stack, bufferSource, packedLight);
		this.renderRopes(entity, partialTick, entityPos, stack, bufferSource);
	}

	private void renderLeakages(Draeton entity, Vec3 balloon, float partialTick, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		List<DraetonLeakage> leakages = entity.getLeakages();

		if (leakages.isEmpty()) {
			return;
		}

		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_LEAKAGE_HOLE));
		PoseStack.Pose pose = stack.last();

		for (DraetonLeakage leakage : leakages) {
			Vec3 center = balloon.add(entity.getRotatedBalloonPoint(leakage.pos, partialTick));
			Vec3 dir = entity.getRotatedBalloonPoint(leakage.dir, partialTick).normalize();

			Vec3 right = dir.cross(new Vec3(0, 1, 0));

			if (right.lengthSqr() < 1.0E-6D) {
				right = dir.cross(new Vec3(1, 0, 0));
			}

			right = right.normalize().scale(0.25D);
			Vec3 up = dir.cross(right).normalize().scale(0.25D);

			center = center.add(dir.scale(0.01D));

			quad(consumer, pose, center.add(right.scale(-1)).add(up.scale(-1)), center.add(right).add(up.scale(-1)), center.add(right).add(up), center.add(right.scale(-1)).add(up), packedLight);
		}
	}

	private static void quad(VertexConsumer consumer, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int packedLight) {
		vertex(consumer, pose, a, 0.0F, 0.0F, packedLight);
		vertex(consumer, pose, b, 1.0F, 0.0F, packedLight);
		vertex(consumer, pose, c, 1.0F, 1.0F, packedLight);
		vertex(consumer, pose, d, 0.0F, 1.0F, packedLight);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v, int packedLight) {
		consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z)
			.setColor(255, 255, 255, 255)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(packedLight)
			.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	private void renderPart(DraetonModel model, ResourceLocation texture, double x, double y, double z, float entityYaw, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		stack.pushPose();
		stack.translate(x, y, z);
		stack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		stack.scale(-1.0F, -1.0F, 1.0F);
		stack.translate(0.0F, -1.5F, 0.0F);

		model.renderToBuffer(stack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

		stack.popPose();
	}

	private void renderUpgrades(Draeton entity, float partialTick, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		for (int i = 0; i < 4; i++) {
			ItemStack upgrade = entity.getUpgradeItem(i);

			if (upgrade.isEmpty()) {
				continue;
			}

			DraetonModel model = this.getUpgradeModel(entity, upgrade);
			ResourceLocation texture = this.getUpgradeTexture(entity, upgrade);

			if (model == null || texture == null) {
				continue;
			}

			float offset = entity.getUpgradeOpenTicks(i, partialTick) * 0.25F;
			Vec3 pos = entity.getUpgradePoint(i, offset);

			stack.pushPose();
			stack.translate(pos.x, pos.y, pos.z);
			stack.mulPose(Axis.YP.rotationDegrees(entity.getUpgradeRotY(i)));
			stack.mulPose(Axis.ZP.rotationDegrees(entity.getUpgradeCounterRoll(i, partialTick)));
			stack.scale(-1.0F, -1.0F, 1.0F);

			model.renderToBuffer(stack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

			stack.popPose();
		}
	}

	private DraetonModel getUpgradeModel(Draeton entity, ItemStack stack) {
		if (entity.isAnchorUpgrade(stack)) {
			return this.anchorModel;
		}

		if (entity.isCraftingUpgrade(stack)) {
			return this.craftingModel;
		}

		if (entity.isFurnaceUpgrade(stack)) {
			return this.furnaceModel;
		}

		if (entity.isStorageUpgrade(stack)) {
			return this.storageModel;
		}

		return null;
	}

	private ResourceLocation getUpgradeTexture(Draeton entity, ItemStack stack) {
		if (entity.isAnchorUpgrade(stack)) {
			return TEXTURE_ANCHOR;
		}

		if (entity.isCraftingUpgrade(stack)) {
			return TEXTURE_CRAFTING;
		}

		if (entity.isFurnaceUpgrade(stack)) {
			return TEXTURE_FURNACE;
		}

		if (entity.isStorageUpgrade(stack)) {
			return TEXTURE_STORAGE;
		}

		return null;
	}

	private void renderRopes(Draeton entity, float partialTick, Vec3 entityPos, PoseStack stack, MultiBufferSource bufferSource) {
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
		PoseStack.Pose pose = stack.last();

		for (int i = 0; i < 8; i++) {
			Vec3 from = entity.getCarriageRopeConnection(i, partialTick);
			Vec3 to = entity.getBalloonRopeConnection(i, partialTick).subtract(entityPos);

			line(consumer, pose, from, to);
		}
	}

	private static void line(VertexConsumer consumer, PoseStack.Pose pose, Vec3 from, Vec3 to) {
		float r = ((ROPE_COLOUR >> 16) & 0xFF) / 255.0F;
		float g = ((ROPE_COLOUR >> 8) & 0xFF) / 255.0F;
		float b = (ROPE_COLOUR & 0xFF) / 255.0F;

		consumer.addVertex(pose, (float) from.x, (float) from.y, (float) from.z).setColor(r, g, b, 1.0F).setNormal(pose, 0.0F, 1.0F, 0.0F);
		consumer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z).setColor(r, g, b, 1.0F).setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	@Override
	public ResourceLocation getTextureLocation(Draeton entity) {
		return TEXTURE;
	}
}
