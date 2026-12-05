package com.edcraft.blocks.gates;

public class GateANDBlock extends AbstractTwoInputGateBlock {

    public GateANDBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean evaluate(boolean left, boolean right) {
        return left && right;
    }
}
