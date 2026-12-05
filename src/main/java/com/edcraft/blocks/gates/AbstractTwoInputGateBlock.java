package com.edcraft.blocks.gates;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A gate fed by its two sides. Subclasses only define the boolean operation. */
public abstract class AbstractTwoInputGateBlock extends AbstractRedstoneLogicGateBlock {

    // Left and right as seen by a player looking from the inputs towards the output.
    // Stored in the block state so each input torch can be rendered on its own.
    public static final BooleanProperty LEFT_INPUT = BooleanProperty.create("left_input");
    public static final BooleanProperty RIGHT_INPUT = BooleanProperty.create("right_input");

    protected AbstractTwoInputGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LEFT_INPUT, false).setValue(RIGHT_INPUT, false));
    }

    protected abstract boolean evaluate(boolean left, boolean right);

    @Override
    protected int getInputSignal(Level level, BlockPos pos, BlockState state) {
        BlockState current = readInputs(level, pos, state);
        return evaluate(current.getValue(LEFT_INPUT), current.getValue(RIGHT_INPUT)) ? 15 : 0;
    }

    // An input can change without changing the output, so the inputs are refreshed on every check.
    @Override
    protected void checkTickOnNeighbor(Level level, BlockPos pos, BlockState state) {
        BlockState current = readInputs(level, pos, state);
        if (current != state) {
            level.setBlock(pos, current, Block.UPDATE_CLIENTS);
        }
        super.checkTickOnNeighbor(level, pos, current);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LEFT_INPUT, RIGHT_INPUT);
    }

    private static BlockState readInputs(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(LEFT_INPUT, hasSignal(level, pos, facing.getClockWise()))
                .setValue(RIGHT_INPUT, hasSignal(level, pos, facing.getCounterClockWise()));
    }

    private static boolean hasSignal(Level level, BlockPos pos, Direction side) {
        return level.getSignal(pos.relative(side), side) > 0;
    }
}
