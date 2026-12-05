package com.edcraft.blocks.gates;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class GateANDBlock extends AbstractRedstoneLogicGateBlock  {

    public GateANDBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected int getInputSignal(Level world, BlockPos pos, BlockState state) {
        Direction direction = state.getValue(FACING);
        Direction right = direction.getClockWise();
        Direction left = direction.getCounterClockWise();

        boolean inputRight = world.getSignal(pos.relative(right), right) > 0;
        boolean inputLeft = world.getSignal(pos.relative(left), left) > 0;

        return inputRight && inputLeft ? 15 : 0;
    }


}
