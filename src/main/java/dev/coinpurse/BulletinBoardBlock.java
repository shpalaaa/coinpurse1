package dev.coinpurse.board;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The bulletin board: a wooden board on two posts with a small roof. Right click opens the ads. */
public class BulletinBoardBlock extends BlockWithEntity {
	public static final MapCodec<BulletinBoardBlock> CODEC = createCodec(BulletinBoardBlock::new);

	// The board is a thin slab in the middle of the block (4 px thick), turned with the block.
	private static final VoxelShape SHAPE_NORTH_SOUTH = VoxelShapes.cuboid(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
	private static final VoxelShape SHAPE_EAST_WEST = VoxelShapes.cuboid(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);

	public BulletinBoardBlock(AbstractBlock.Settings settings) {
		super(settings);
		this.setDefaultState(this.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(Properties.HORIZONTAL_FACING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext context) {
		// The front of the board faces the player who places it.
		return this.getDefaultState().with(Properties.HORIZONTAL_FACING, context.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new BulletinBoardBlockEntity(pos, state);
	}

	@Override
	protected BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		Direction facing = state.get(Properties.HORIZONTAL_FACING);
		return (facing == Direction.NORTH || facing == Direction.SOUTH) ? SHAPE_NORTH_SOUTH : SHAPE_EAST_WEST;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer
			&& world.getBlockEntity(pos) instanceof BulletinBoardBlockEntity board) {
			serverPlayer.openHandledScreen(board);
			board.sendStateTo(serverPlayer);
		}
		return ActionResult.success(world.isClient);
	}

	@Override
	protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof BulletinBoardBlockEntity board) {
			board.dropRewards();
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
