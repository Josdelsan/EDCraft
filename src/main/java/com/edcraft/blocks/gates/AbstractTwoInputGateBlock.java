package com.edcraft.blocks.gates;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A gate fed by its two sides. Subclasses only define the boolean operation. */
public abstract class AbstractTwoInputGateBlock extends AbstractRedstoneLogicGateBlock {

    protected AbstractTwoInputGateBlock(Properties properties) {
        super(properties);
    }

    protected abstract boolean evaluate(boolean left, boolean right);

    @Override
    protected int getInputSignal(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean left = hasSignal(level, pos, facing.getCounterClockWise());
        boolean right = hasSignal(level, pos, facing.getClockWise());
        return evaluate(left, right) ? 15 : 0;
    }

    private static boolean hasSignal(Level level, BlockPos pos, Direction side) {
        return level.getSignal(pos.relative(side), side) > 0;
    }
}
