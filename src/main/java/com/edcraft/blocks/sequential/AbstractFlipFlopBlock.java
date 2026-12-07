package com.edcraft.blocks.sequential;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

/**
 * A full cube holding one bit, with its output on the face opposite to FACING, as in the gates.
 * It is clocked from its back (the FACING side), triggered by rising edges, with its data input
 * on the left, as seen by a player looking from the clock towards the output.
 * The new value is stored as soon as the edge arrives, but the output changes on a later tick.
 * This way, chained flip-flops sharing a clock all read their inputs before any output changes.
 */
public abstract class AbstractFlipFlopBlock extends HorizontalDirectionalBlock {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty CLOCK = BooleanProperty.create("clock");
    public static final BooleanProperty INPUT = BooleanProperty.create("input");
    public static final BooleanProperty STORED = BooleanProperty.create("stored");

    protected AbstractFlipFlopBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false).setValue(CLOCK, false).setValue(INPUT, false).setValue(STORED, false));
    }

    /** The value to store on a rising edge, given the inputs read at that moment. */
    protected abstract boolean nextValue(BlockState state);

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    protected BlockState readInputs(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(CLOCK, hasSignal(level, pos, facing))
                .setValue(INPUT, hasSignal(level, pos, facing.getClockWise()));
    }

    protected static boolean hasSignal(Level level, BlockPos pos, Direction side) {
        return level.getSignal(pos.relative(side), side) > 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation,
            boolean movedByPiston) {
        BlockState current = readInputs(level, pos, state);
        boolean risingEdge = current.getValue(CLOCK) && !state.getValue(CLOCK);
        if (risingEdge) {
            current = current.setValue(STORED, nextValue(current));
        }
        if (current != state) {
            level.setBlock(pos, current, Block.UPDATE_CLIENTS);
        }
        // Only on edges: other updates can arrive while the output tick is due but has not run yet,
        // and the extra tick they would schedule applies the next edge too early.
        if (risingEdge) {
            scheduleOutput(level, pos, current);
        }
    }

    // A clock that is already on when the block appears is not an edge.
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (oldState.is(this)) {
            return;
        }
        BlockState current = readInputs(level, pos, state);
        if (current != state) {
            level.setBlock(pos, current, Block.UPDATE_CLIENTS);
        }
        if (current.getValue(POWERED)) {
            updateNeighborsInFront(level, pos, current);
        }
        scheduleOutput(level, pos, current);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED) != state.getValue(STORED)) {
            level.setBlock(pos, state.setValue(POWERED, state.getValue(STORED)), Block.UPDATE_CLIENTS);
            updateNeighborsInFront(level, pos, state);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int ownSignal(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(FACING) == direction ? ownSignal(state, level, pos) : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getSignal(level, pos, direction);
    }

    // The direction points from the wire to this block, so FACING means a wire at the output.
    @Override
    protected boolean shouldRedstoneWireConnectTo(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        Direction facing = state.getValue(FACING);
        return direction == facing
                || direction == facing.getOpposite()
                || direction == facing.getCounterClockWise();
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        updateNeighborsInFront(level, pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, CLOCK, INPUT, STORED);
    }

    private void updateNeighborsInFront(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        BlockPos front = pos.relative(facing.getOpposite());
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, facing.getOpposite(), Direction.UP);
        level.neighborChanged(front, this, orientation);
        level.updateNeighborsAtExceptFromFacing(front, this, facing, orientation);
    }

    private void scheduleOutput(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(POWERED) != state.getValue(STORED)) {
            level.scheduleTick(pos, this, 0);
        }
    }
}
