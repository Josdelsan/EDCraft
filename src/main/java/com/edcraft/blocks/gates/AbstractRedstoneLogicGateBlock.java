package com.edcraft.blocks.gates;

import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public abstract class AbstractRedstoneLogicGateBlock extends DiodeBlock {

    protected AbstractRedstoneLogicGateBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected int getDelay(BlockState state) {
        return 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }
}
