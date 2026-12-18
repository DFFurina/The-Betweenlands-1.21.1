package thebetweenlands.common.block.structure;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import thebetweenlands.api.client.ConnectedTextureBlock;
import thebetweenlands.api.client.ConnectedTextureHelper;
import thebetweenlands.api.client.ConnectionRules;

public class DiagonalEnergyBarrierBlock extends Block implements ConnectedTextureBlock {
	public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");

	// 斜向平面上的四段碰撞柱
	private static final VoxelShape SHAPE_FLIPPED = Shapes.or(
		Block.box(0, 0, 0, 4, 16, 4),
		Block.box(4, 0, 4, 8, 16, 8),
		Block.box(8, 0, 8, 12, 16, 12),
		Block.box(12, 0, 12, 16, 16, 16)
	);

	private static final VoxelShape SHAPE_NORMAL = Shapes.or(
		Block.box(12, 0, 0, 16, 16, 4),
		Block.box(8, 0, 4, 12, 16, 8),
		Block.box(4, 0, 8, 8, 16, 12),
		Block.box(0, 0, 12, 4, 16, 16)
	);

	public DiagonalEnergyBarrierBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.getStateDefinition().any().setValue(FLIPPED, false));
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FLIPPED, context.getHorizontalDirection().getAxis() == Direction.Axis.X);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FLIPPED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.block();
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(FLIPPED) ? SHAPE_FLIPPED : SHAPE_NORMAL;
	}

	@Override
	public ConnectionRules createConnectionRules(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		final boolean flipped = state.getValue(FLIPPED);

		return ConnectedTextureHelper.createDefaultConnectionRules(level, pos, state, targetPos -> {
			int xzSteps = Math.abs(targetPos.getX() - pos.getX()) + Math.abs(targetPos.getZ() - pos.getZ());
			BlockState otherState = level.getBlockState(targetPos);

			// 只连接正上/正下和斜对角
			if ((targetPos.getY() != pos.getY() && xzSteps == 0) || xzSteps > 1) {
				return otherState.getBlock() instanceof DiagonalEnergyBarrierBlock && otherState.getValue(FLIPPED) == flipped;
			}

			return false;
		}, false);
	}
}
