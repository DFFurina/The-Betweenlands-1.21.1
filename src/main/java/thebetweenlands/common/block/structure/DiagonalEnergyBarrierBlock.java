package thebetweenlands.common.block.structure;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DiagonalEnergyBarrierBlock extends Block {
	public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");

	// 斜向屏障用阶梯状的两段盒子近似
	private static final VoxelShape SHAPE_X = Shapes.or(
		Block.box(0, 0, 0, 8, 8, 16),
		Block.box(8, 8, 0, 16, 16, 16)
	);

	private static final VoxelShape SHAPE_Z = Shapes.or(
		Block.box(0, 0, 0, 16, 8, 8),
		Block.box(0, 8, 8, 16, 16, 16)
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
		return state.getValue(FLIPPED) ? SHAPE_X : SHAPE_Z;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(FLIPPED) ? SHAPE_X : SHAPE_Z;
	}
}
