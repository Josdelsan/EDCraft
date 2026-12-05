package com.edcraft.blocks.gates;

public class GateXORBlock extends AbstractTwoInputGateBlock {

    public GateXORBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean evaluate(boolean left, boolean right) {
        return left ^ right;
    }
}
