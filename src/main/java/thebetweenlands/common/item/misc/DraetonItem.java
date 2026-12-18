package thebetweenlands.common.item.misc;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.registries.EntityRegistry;

/**
 * 飞艇：右键地面放出
 */
public class DraetonItem extends Item {
	public DraetonItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getLevel().isClientSide() || context.getPlayer() == null) {
			return InteractionResult.SUCCESS;
		}

		Vec3 loc = context.getClickLocation();
		Draeton draeton = new Draeton(EntityRegistry.DRAETON.get(), context.getLevel());
		draeton.moveTo(loc.x, loc.y, loc.z, context.getPlayer().getYRot(), 0.0F);
		context.getLevel().addFreshEntity(draeton);
		context.getPlayer().startRiding(draeton);
		context.getItemInHand().shrink(1);

		return InteractionResult.SUCCESS;
	}
}
