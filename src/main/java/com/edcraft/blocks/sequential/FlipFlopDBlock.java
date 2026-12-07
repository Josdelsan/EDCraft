package com.edcraft.blocks.sequential;

import net.minecraft.world.level.block.state.BlockState;

/** Copies D to the output on each rising edge of the clock. */
public class FlipFlopDBlock extends AbstractFlipFlopBlock {

    public FlipFlopDBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean nextValue(BlockState state) {
        return state.getValue(INPUT);
    }
}
