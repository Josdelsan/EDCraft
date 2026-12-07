package com.edcraft.blocks.sequential;

import net.minecraft.world.level.block.state.BlockState;

/** On each rising edge of the clock, J (left) sets the output, K (right) resets it and both toggle it. */
public class FlipFlopJKBlock extends AbstractTwoInputFlipFlopBlock {

    public FlipFlopJKBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean nextValue(BlockState state) {
        return state.getValue(STORED) ? !state.getValue(RIGHT_INPUT) : state.getValue(INPUT);
    }
}
