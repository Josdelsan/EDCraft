package com.edcraft.blocks.gates;

public class GateORBlock extends AbstractTwoInputGateBlock {

    public GateORBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean evaluate(boolean left, boolean right) {
        return left || right;
    }
}
