package com.edcraft.blocks.gates;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GateNOTBlock extends AbstractRedstoneLogicGateBlock {

    public GateNOTBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected int getInputSignal(Level level, BlockPos pos, BlockState state) {
        return super.getInputSignal(level, pos, state) == 0 ? 15 : 0;
    }
}
