package thebetweenlands.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import thebetweenlands.client.BLModelLayers;
import thebetweenlands.client.model.entity.GiantToadModel;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.creature.GiantToad;

public class GiantToadRenderer extends MobRenderer<GiantToad, GiantToadModel> {

	private static final ResourceLocation TEXTURE = TheBetweenlands.prefix("textures/entity/giant_toad.png");

	public GiantToadRenderer(EntityRendererProvider.Context context) {
		super(context, new GiantToadModel(context.bakeLayer(BLModelLayers.GIANT_TOAD)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(GiantToad entity) {
		return TEXTURE;
	}
}
