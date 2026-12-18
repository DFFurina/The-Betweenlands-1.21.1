package thebetweenlands.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.client.BLModelLayers;
import thebetweenlands.client.model.entity.ShamblerModel;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.EntityGrapplingHookNode;
import thebetweenlands.common.registries.ItemRegistry;

public class GrapplingHookNodeRenderer extends EntityRenderer<EntityGrapplingHookNode> {
	protected static final ResourceLocation TEXTURE_ROPE = TheBetweenlands.prefix("textures/entity/grappling_hook_rope.png");
	protected static final ResourceLocation TEXTURE_SHAMBLER = TheBetweenlands.prefix("textures/entity/shambler.png");

	private final ShamblerModel shamblerModel;
	private final ItemStack anglerTooth = new ItemStack(ItemRegistry.ANGLER_TOOTH.get());

	public GrapplingHookNodeRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shamblerModel = new ShamblerModel(context.bakeLayer(BLModelLayers.SHAMBLER));
	}

	@Override
	public void render(EntityGrapplingHookNode entity, float entityYaw, float partialTick, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		Entity prevNode = entity.getPreviousNode();
		Entity nextNode = entity.getNextNode();

		if (nextNode != null) {
			Vec3 end = nextNode instanceof LivingEntity rider && entity.isMountNode() ? this.getRiderHandPos(entity, rider, partialTick) : getRelativePos(entity, nextNode, partialTick);

			this.renderRope(stack, bufferSource, Vec3.ZERO, end, packedLight);

			stack.pushPose();

			double dx = -end.x;
			double dy = -end.y;
			double dz = -end.z;

			stack.mulPose(Axis.YP.rotationDegrees(-(float) Math.toDegrees(Math.atan2(dz, dx))));
			stack.mulPose(Axis.ZP.rotationDegrees((float) Math.toDegrees(Math.atan2(Math.sqrt(dx * dx + dz * dz), -dy)) + 180.0F));

			if (prevNode == null) {
				// 绳索末端：蛇怪舌头
				VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_SHAMBLER));

				stack.pushPose();
				stack.scale(1.1F, 1.1F, 1.1F);
				stack.mulPose(Axis.XN.rotationDegrees(90.0F));
				stack.translate(0, -1, 0.1D);
				this.shamblerModel.renderTongueEnd(stack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
				stack.popPose();
			} else {
				// 中间节点：四颗鱼牙做挂钩
				stack.scale(0.25F, 0.25F, 0.25F);

				this.renderHook(stack, bufferSource, entity, packedLight, 0.4D, 0.0F, false);
				this.renderHook(stack, bufferSource, entity, packedLight, -0.4D, 0.0F, true);

				stack.pushPose();
				stack.mulPose(Axis.YP.rotationDegrees(90.0F));

				this.renderHook(stack, bufferSource, entity, packedLight, 0.4D, 0.0F, false);
				this.renderHook(stack, bufferSource, entity, packedLight, -0.4D, 0.0F, true);

				stack.popPose();
			}

			stack.popPose();
		}
	}

	private void renderHook(PoseStack stack, MultiBufferSource bufferSource, EntityGrapplingHookNode entity, int packedLight, double x, float y, boolean flip) {
		stack.pushPose();
		stack.translate(x, y, 0);
		stack.mulPose(Axis.ZP.rotationDegrees(180.0F));

		if (flip) {
			stack.mulPose(Axis.YP.rotationDegrees(180.0F));
		}

		Minecraft.getInstance().getItemRenderer().renderStatic(this.anglerTooth, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, stack, bufferSource, entity.level(), entity.getId());

		stack.popPose();
	}

	private Vec3 getRiderHandPos(EntityGrapplingHookNode node, LivingEntity rider, float partialTick) {
		Vec3 riderPos = getRelativePos(node, rider, partialTick);
		float yaw = Mth.lerp(partialTick, rider.yBodyRotO, rider.yBodyRot);

		ItemStack offHand = rider.getItemInHand(net.minecraft.world.InteractionHand.OFF_HAND);
		boolean hasOffHand = !offHand.isEmpty() && offHand.getItem() instanceof thebetweenlands.common.item.misc.GrapplingHookItem;
		double sideOffset = hasOffHand ? -0.4D : 0.4D;

		Vec3 side = new Vec3(Math.cos(Math.toRadians(yaw)), 0, Math.sin(Math.toRadians(yaw))).scale(sideOffset);
		double y = rider.getBbHeight() * 0.75D + (hasOffHand ? 0.2D : 0.1D);

		return riderPos.add(side).add(0, y, 0);
	}

	private static Vec3 getRelativePos(Entity from, Entity to, float partialTick) {
		return new Vec3(
			Mth.lerp(partialTick, to.xOld, to.getX()) - Mth.lerp(partialTick, from.xOld, from.getX()),
			Mth.lerp(partialTick, to.yOld, to.getY()) - Mth.lerp(partialTick, from.yOld, from.getY()),
			Mth.lerp(partialTick, to.zOld, to.getZ()) - Mth.lerp(partialTick, from.zOld, from.getZ())
		);
	}

	private void renderRope(PoseStack stack, MultiBufferSource bufferSource, Vec3 start, Vec3 end, int packedLight) {
		Vec3 dir = end.subtract(start);
		double length = dir.length();

		if (length < 1.0E-4D) {
			return;
		}

		Vec3 look = this.getCameraLook();
		Vec3 side = dir.normalize().cross(look);

		if (side.lengthSqr() < 1.0E-6D) {
			side = dir.normalize().cross(new Vec3(0, 1, 0));
		}

		if (side.lengthSqr() < 1.0E-6D) {
			return;
		}

		side = side.normalize().scale(0.05D);

		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_ROPE));
		PoseStack.Pose pose = stack.last();
		float u = (float) (length / 0.4D);

		vertex(consumer, pose, start.add(side), 0.0F, 0.0F, packedLight);
		vertex(consumer, pose, start.subtract(side), 0.0F, 1.0F, packedLight);
		vertex(consumer, pose, end.subtract(side), u, 1.0F, packedLight);
		vertex(consumer, pose, end.add(side), u, 0.0F, packedLight);
	}

	private Vec3 getCameraLook() {
		float yaw = -Minecraft.getInstance().gameRenderer.getMainCamera().getYRot() * Mth.DEG_TO_RAD;
		float pitch = -Minecraft.getInstance().gameRenderer.getMainCamera().getXRot() * Mth.DEG_TO_RAD;

		return new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch));
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v, int packedLight) {
		consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z)
			.setColor(255, 255, 255, 255)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(packedLight)
			.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	@Override
	public ResourceLocation getTextureLocation(EntityGrapplingHookNode entity) {
		return TEXTURE_ROPE;
	}
}
