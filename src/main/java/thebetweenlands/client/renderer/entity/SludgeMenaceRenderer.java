package thebetweenlands.client.renderer.entity;

import java.util.List;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.monster.wall.SludgeMenace;

/**
 * Sludge Menace：墙体的隆起会撑开根部外壳
 */
public class SludgeMenaceRenderer extends WallRootRenderer<SludgeMenace> {
	public static final ResourceLocation HULL_TEXTURE = TheBetweenlands.prefix("textures/entity/sludge_menace_hull.png");

	public SludgeMenaceRenderer(EntityRendererProvider.Context context) {
		super(context, HULL_TEXTURE);
	}

	@Override
	protected float getUvScale(SludgeMenace entity, float partialTicks) {
		return 1.0F;
	}

	@Override
	protected float calculateHullContraction(SludgeMenace entity, int i, float armSize, float partialTicks) {
		List<SludgeMenace.Bulge> bulges = entity.getBulges(partialTicks);
		float bulgeSize = 0.0F;

		if (bulges != null) {
			for (SludgeMenace.Bulge bulge : bulges) {
				float bulgePos = bulge.renderPosition * entity.armSegments.size();
				bulgeSize += (float) Math.cos(Math.min(Math.abs(bulgePos - i) / bulge.type.length, Math.PI / 2)) * bulge.renderSize;
			}
		}

		float baseSize = (1 - i / (float) (entity.armSegments.size() - 1) + 0.2F) * armSize;
		float animation = ((float) Math.sin(-(entity.tickCount + partialTicks) * 0.2F + i) + 0.5F) * 0.5F * 0.2F + 0.8F;

		return Math.max(Math.min(bulgeSize, 1.2F), baseSize * animation);
	}
}
