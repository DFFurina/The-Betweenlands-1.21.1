package thebetweenlands.client.renderer.entity;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.entity.EntityRopeNode;

public class RopeNodeRenderer extends EntityRenderer<EntityRopeNode> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

	private static final RenderType ROPE = RenderType.create("thebetweenlands:caving_rope",
		DefaultVertexFormat.POSITION_COLOR,
		VertexFormat.Mode.QUADS,
		512,
		false,
		true,
		RenderType.CompositeState.builder()
			.setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
			.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
			.setCullState(RenderStateShard.NO_CULL)
			.setLightmapState(RenderStateShard.NO_LIGHTMAP)
			.createCompositeState(false)
	);

	public RopeNodeRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void render(EntityRopeNode entity, float entityYaw, float partialTick, PoseStack stack, MultiBufferSource bufferSource, int packedLight) {
		Entity nextNode = entity.getNextNode();

		if (nextNode != null) {
			this.renderConnection(entity, nextNode, stack, bufferSource, partialTick);
		}
	}

	private void renderConnection(EntityRopeNode entity, Entity other, PoseStack stack, MultiBufferSource bufferSource, float partialTick) {
		Vec3 end = getRelativePos(entity, other, partialTick);

		if (!(other instanceof EntityRopeNode)) {
			end = end.add(0, other.getEyeHeight() / 2.0D, 0);
		}

		VertexConsumer consumer = bufferSource.getBuffer(ROPE);
		PoseStack.Pose pose = stack.last();

		int steps = 24;

		for (int i = 0; i < steps; i++) {
			float p0 = i / (float) steps;
			float p1 = (i + 1) / (float) steps;

			float r = i % 2 == 0 ? 29.0F / 255.0F : 21.0F / 255.0F;
			float g = i % 2 == 0 ? 72.0F / 255.0F : 52.0F / 255.0F;
			float b = i % 2 == 0 ? 29.0F / 255.0F : 21.0F / 255.0F;

			Vec3 start = curve(Vec3.ZERO, end, p0);
			Vec3 stop = curve(Vec3.ZERO, end, p1);

			// X 方向的一条面
			vertex(consumer, pose, start, r, g, b);
			vertex(consumer, pose, start.add(0.025D, 0, 0), r, g, b);
			vertex(consumer, pose, stop.add(0.025D, 0, 0), r, g, b);
			vertex(consumer, pose, stop, r, g, b);

			// Z 方向的一条面
			vertex(consumer, pose, start.add(0, 0.025D, 0), r, g, b);
			vertex(consumer, pose, start.add(0, 0.025D, 0.025D), r, g, b);
			vertex(consumer, pose, stop.add(0, 0.025D, 0.025D), r, g, b);
			vertex(consumer, pose, stop.add(0, 0.025D, 0), r, g, b);
		}
	}

	private static Vec3 curve(Vec3 start, Vec3 end, float percentage) {
		double yMult = end.y < 0 ? percentage * Math.sqrt(percentage) : percentage * percentage;

		return new Vec3(
			start.x + end.x * percentage,
			start.y + end.y * (yMult + percentage) * 0.5D,
			start.z + end.z * percentage
		);
	}

	private static Vec3 getRelativePos(Entity from, Entity to, float partialTick) {
		return new Vec3(
			Mth.lerp(partialTick, to.xOld, to.getX()) - Mth.lerp(partialTick, from.xOld, from.getX()),
			Mth.lerp(partialTick, to.yOld, to.getY()) - Mth.lerp(partialTick, from.yOld, from.getY()),
			Mth.lerp(partialTick, to.zOld, to.getZ()) - Mth.lerp(partialTick, from.zOld, from.getZ())
		);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float r, float g, float b) {
		consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(r, g, b, 1.0F);
	}

	@Override
	public ResourceLocation getTextureLocation(EntityRopeNode entity) {
		return TEXTURE;
	}
}
