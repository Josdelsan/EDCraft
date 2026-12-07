package com.edcraft.blocks.sequential;

import net.minecraft.world.level.block.state.BlockState;

/** Toggles the output on each rising edge of the clock while T is on, and holds it otherwise. */
public class FlipFlopTBlock extends AbstractFlipFlopBlock {

    public FlipFlopTBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean nextValue(BlockState state) {
        return state.getValue(INPUT) != state.getValue(STORED);
    }
}
