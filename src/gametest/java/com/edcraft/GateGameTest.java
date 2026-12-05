package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import com.edcraft.blocks.gates.AbstractTwoInputGateBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DirectionalBlock;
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

    @GameTest
    public void pistonPopsAndGate(GameTestHelper context) {
        checkPistonPush(context, ModBlocks.GATE_AND);
    }

    @GameTest
    public void pistonPopsOrGate(GameTestHelper context) {
        checkPistonPush(context, ModBlocks.GATE_OR);
    }

    @GameTest
    public void pistonPopsXorGate(GameTestHelper context) {
        checkPistonPush(context, ModBlocks.GATE_XOR);
    }

    @GameTest
    public void pistonPopsNotGate(GameTestHelper context) {
        checkPistonPush(context, ModBlocks.GATE_NOT);
    }

    // The tests below place gates without a player, so setPlacedBy is never called.

    @GameTest
    public void notGateWithoutInputTurnsOnWhenPlaced(GameTestHelper context) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE, ModBlocks.GATE_NOT);
        checkPowered(context, true);
    }

    @GameTest
    public void notGateWithInputStaysOffWhenPlaced(GameTestHelper context) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE.relative(Direction.NORTH), Blocks.REDSTONE_BLOCK);
        context.setBlock(GATE, ModBlocks.GATE_NOT);
        checkPowered(context, false);
    }

    @GameTest
    public void andGateWithExistingInputsTurnsOnWhenPlaced(GameTestHelper context) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE.relative(Direction.EAST), Blocks.REDSTONE_BLOCK);
        context.setBlock(GATE.relative(Direction.WEST), Blocks.REDSTONE_BLOCK);
        context.setBlock(GATE, ModBlocks.GATE_AND);
        checkPowered(context, true);
    }

    @GameTest
    public void notGateTurnsOffWhenInputArrivesRightAfterPlacing(GameTestHelper context) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE, ModBlocks.GATE_NOT);
        // Same game tick: the gate's first scheduled tick is still pending.
        context.setBlock(GATE.relative(Direction.NORTH), Blocks.REDSTONE_BLOCK);
        checkPowered(context, false);
    }

    @GameTest
    public void notGateTurnsOffWhenInputArrivesOneTickLater(GameTestHelper context) {
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE, ModBlocks.GATE_NOT);
        context.startSequence().thenIdle(1)
                .thenExecute(() -> context.setBlock(GATE.relative(Direction.NORTH), Blocks.REDSTONE_BLOCK))
                .thenIdle(4)
                .thenExecute(() -> context.assertBlockProperty(GATE, DiodeBlock.POWERED, false))
                .thenSucceed();
    }

    @GameTest
    public void notGateTurnsOffWhenWireInputArrivesAfterPlacing(GameTestHelper context) {
        BlockPos wire = GATE.north();
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(wire.below(), Blocks.STONE);
        context.setBlock(GATE, ModBlocks.GATE_NOT);
        context.setBlock(wire, Blocks.REDSTONE_WIRE);
        context.setBlock(wire.north(), Blocks.REDSTONE_BLOCK);
        checkPowered(context, false);
    }

    @GameTest
    public void inputTorchesFollowRedstoneWire(GameTestHelper context) {
        BlockPos wire = GATE.east();
        BlockPos source = wire.east();
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(wire.below(), Blocks.STONE);
        context.setBlock(GATE, ModBlocks.GATE_OR);
        context.setBlock(wire, Blocks.REDSTONE_WIRE);
        context.setBlock(source, Blocks.REDSTONE_BLOCK);
        // A gate facing north has its left input to the east.
        context.startSequence().thenIdle(4).thenExecute(() -> {
            context.assertBlockProperty(GATE, AbstractTwoInputGateBlock.LEFT_INPUT, true);
            context.assertBlockProperty(GATE, AbstractTwoInputGateBlock.RIGHT_INPUT, false);
            context.setBlock(source, Blocks.AIR);
        }).thenIdle(4).thenExecute(() -> {
            context.assertBlockProperty(GATE, AbstractTwoInputGateBlock.LEFT_INPUT, false);
            context.assertBlockProperty(GATE, DiodeBlock.POWERED, false);
        }).thenSucceed();
    }

    private void checkPowered(GameTestHelper context, boolean expected) {
        context.startSequence().thenIdle(4)
                .thenExecute(() -> context.assertBlockProperty(GATE, DiodeBlock.POWERED, expected))
                .thenSucceed();
    }

    private void checkPistonPush(GameTestHelper context, Block gate) {
        BlockPos piston = GATE.west();
        context.setBlock(GATE.below(), Blocks.STONE);
        context.setBlock(GATE.east().below(), Blocks.STONE);
        context.setBlock(GATE, gate);
        context.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.EAST));
        context.setBlock(piston.west(), Blocks.REDSTONE_BLOCK);
        // Like a repeater, the gate must break into its item instead of being carried.
        context.startSequence().thenIdle(10).thenExecute(() -> {
            context.assertBlockPresent(Blocks.PISTON_HEAD, GATE);
            context.assertBlockNotPresent(gate, GATE.east());
            context.assertItemEntityCountIs(gate.asItem(), GATE, 3.0, 1);
        }).thenSucceed();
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
                    if (!unary) {
                        // The input torches must follow each side, even while the output stays the same.
                        context.assertBlockProperty(GATE, AbstractTwoInputGateBlock.LEFT_INPUT, (combination & 1) != 0);
                        context.assertBlockProperty(GATE, AbstractTwoInputGateBlock.RIGHT_INPUT, (combination & 2) != 0);
                    }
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
