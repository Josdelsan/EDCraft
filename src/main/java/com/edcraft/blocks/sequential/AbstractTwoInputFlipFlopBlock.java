package com.edcraft.blocks.sequential;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A flip-flop with a second data input on its right, besides the left one shared by all of them. */
public abstract class AbstractTwoInputFlipFlopBlock extends AbstractFlipFlopBlock {

    public static final BooleanProperty RIGHT_INPUT = BooleanProperty.create("right_input");

    protected AbstractTwoInputFlipFlopBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(RIGHT_INPUT, false));
    }

    @Override
    protected BlockState readInputs(Level level, BlockPos pos, BlockState state) {
        Direction right = state.getValue(FACING).getCounterClockWise();
        return super.readInputs(level, pos, state).setValue(RIGHT_INPUT, hasSignal(level, pos, right));
    }

    @Override
    protected boolean shouldRedstoneWireConnectTo(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return super.shouldRedstoneWireConnectTo(state, level, pos, direction)
                || direction == state.getValue(FACING).getClockWise();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RIGHT_INPUT);
    }
}
