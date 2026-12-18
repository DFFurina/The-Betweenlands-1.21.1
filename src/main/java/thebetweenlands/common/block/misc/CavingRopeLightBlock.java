package thebetweenlands.common.block.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thebetweenlands.common.entity.EntityRopeNode;

public class CavingRopeLightBlock extends AirBlock {

	public CavingRopeLightBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getEntitiesOfClass(EntityRopeNode.class, new AABB(pos)).isEmpty()) {
			level.removeBlock(pos, false);
		}
	}
}
