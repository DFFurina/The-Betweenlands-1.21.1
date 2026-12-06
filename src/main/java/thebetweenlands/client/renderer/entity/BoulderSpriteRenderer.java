package thebetweenlands.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import thebetweenlands.client.BLModelLayers;
import thebetweenlands.client.model.entity.BoulderSpriteModel;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.monster.BoulderSprite;

public class BoulderSpriteRenderer extends MobRenderer<BoulderSprite, BoulderSpriteModel> {

	private static final ResourceLocation TEXTURE = TheBetweenlands.prefix("textures/entity/boulder_sprite.png");

	public BoulderSpriteRenderer(EntityRendererProvider.Context context) {
		super(context, new BoulderSpriteModel(context.bakeLayer(BLModelLayers.BOULDER_SPRITE)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(BoulderSprite entity) {
		return TEXTURE;
	}
}
