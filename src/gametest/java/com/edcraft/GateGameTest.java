package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class GateGameTest {
    private static final BlockPos GATE = new BlockPos(3, 2, 3);

    @GameTest(maxTicks = 200)
    public void andTruthTable(GameTestHelper context) {
        checkGate(context, ModBlocks.GATE_AND, new boolean[] {false, false, false, true}, false);
    }

    @GameTest(maxTicks = 200)
    public void orTruthTable(GameTestHelper context) {
        checkGate(context, ModBlocks.GATE_OR, new boolean[] {false, true, true, true}, false);
    }

    @GameTest(maxTicks = 200)
    public void xorTruthTable(GameTestHelper context) {
        checkGate(context, ModBlocks.GATE_XOR, new boolean[] {false, true, true, false}, false);
    }

    @GameTest(maxTicks = 200)
    public void notTruthTable(GameTestHelper context) {
        checkGate(context, ModBlocks.GATE_NOT, new boolean[] {true, false}, true);
    }

    @GameTest
    public void andDropsItself(GameTestHelper context) {
        checkDrop(context, ModBlocks.GATE_AND);
    }

    @GameTest
    public void orDropsItself(GameTestHelper context) {
        checkDrop(context, ModBlocks.GATE_OR);
    }

    @GameTest
    public void xorDropsItself(GameTestHelper context) {
        checkDrop(context, ModBlocks.GATE_XOR);
    }

    @GameTest
    public void notDropsItself(GameTestHelper context) {
        checkDrop(context, ModBlocks.GATE_NOT);
    }

    private void checkDrop(GameTestHelper context, Block gate) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE, gate);
        // GameTestHelper.destroyBlock skips drops, so break it through the level.
        context.getLevel().destroyBlock(context.absolutePos(GATE), true);
        context.startSequence().thenIdle(1).thenExecute(() -> {
            context.assertBlockPresent(Blocks.AIR, GATE);
            context.assertItemEntityCountIs(gate.asItem(), GATE, 2.0, 1);
        }).thenSucceed();
    }

    private void checkGate(GameTestHelper context, Block gate, boolean[] expected, boolean unary) {
        GameTestSequence sequence = context.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            sequence.thenExecute(() -> {
                context.setBlock(GATE, Blocks.AIR);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    context.setBlock(GATE.relative(side), Blocks.AIR);
                }
                context.setBlock(GATE.below(), Blocks.STONE);
                BlockState state = gate.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
                context.setBlock(GATE, state);
                gate.setPlacedBy(context.getLevel(), context.absolutePos(GATE), state, null, ItemStack.EMPTY);
            });

            // Keep the same gate placed while changing inputs, including falling edges.
            for (int input : new int[] {0, 1, 3, 2, 0}) {
                int combination = unary ? input & 1 : input;
                sequence.thenExecute(() -> {
                    if (unary) {
                        context.setBlock(GATE.relative(facing), (combination & 1) != 0 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
                    } else {
                        context.setBlock(GATE.relative(facing.getClockWise()), (combination & 1) != 0 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
                        context.setBlock(GATE.relative(facing.getCounterClockWise()), (combination & 2) != 0 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
                    }
                }).thenIdle(4).thenExecute(() -> {
                    context.assertBlockPresent(gate, GATE);
                    context.assertBlockProperty(GATE, DiodeBlock.POWERED, expected[combination]);
                    BlockPos absolute = context.absolutePos(GATE);
                    BlockState state = context.getBlockState(GATE);
                    for (Direction direction : Direction.values()) {
                        int signal = expected[combination] && direction == facing ? 15 : 0;
                        context.assertValueEqual(state.getSignal(context.getLevel(), absolute, direction), signal,
                                gate + " input=" + combination + " facing=" + facing + " signal=" + direction);
                    }
                });
            }
        }
        sequence.thenSucceed();
    }
}
