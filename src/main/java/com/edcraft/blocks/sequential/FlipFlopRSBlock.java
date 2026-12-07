package com.edcraft.blocks.sequential;

import net.minecraft.world.level.block.state.BlockState;

/**
 * On each rising edge of the clock, S (left) sets the output and R (right) resets it.
 * S and R together are not a valid order, so the output is held.
 */
public class FlipFlopRSBlock extends AbstractTwoInputFlipFlopBlock {

    public FlipFlopRSBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean nextValue(BlockState state) {
        boolean set = state.getValue(INPUT);
        return set != state.getValue(RIGHT_INPUT) ? set : state.getValue(STORED);
    }
}
