package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import com.edcraft.blocks.sequential.AbstractFlipFlopBlock;
import com.edcraft.blocks.sequential.ClockBlock;
import com.edcraft.blocks.sequential.AbstractTwoInputFlipFlopBlock;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class SequentialGameTest {
    private static final BlockPos POS = new BlockPos(3, 2, 3);

    @GameTest(maxTicks = 200)
    public void flipFlopDSamplesOnlyOnRisingEdges(GameTestHelper context) {
        GameTestSequence sequence = context.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos clock = POS.relative(facing);
            BlockPos data = POS.relative(facing.getClockWise());
            sequence.thenExecute(() -> reset(context, ModBlocks.FLIPFLOP_D, facing));
            step(sequence, context, facing, data, true, false);   // D alone does nothing
            step(sequence, context, facing, clock, true, true);   // rising edge stores 1
            step(sequence, context, facing, data, false, true);   // D changes while the clock stays high
            step(sequence, context, facing, clock, false, true);  // falling edge
            step(sequence, context, facing, clock, true, false);  // rising edge stores 0
        }
        sequence.thenSucceed();
    }

    @GameTest(maxTicks = 200)
    public void flipFlopTTogglesOnRisingEdgesWhileTIsOn(GameTestHelper context) {
        GameTestSequence sequence = context.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos clock = POS.relative(facing);
            BlockPos toggle = POS.relative(facing.getClockWise());
            sequence.thenExecute(() -> reset(context, ModBlocks.FLIPFLOP_T, facing));
            step(sequence, context, facing, clock, true, false);   // T off: the edge changes nothing
            step(sequence, context, facing, clock, false, false);
            step(sequence, context, facing, toggle, true, false);  // T alone does nothing
            step(sequence, context, facing, clock, true, true);    // rising edge toggles
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, clock, true, false);   // and toggles back
            step(sequence, context, facing, clock, false, false);
        }
        sequence.thenSucceed();
    }

    @GameTest(maxTicks = 400)
    public void flipFlopJKSetsResetsHoldsAndToggles(GameTestHelper context) {
        GameTestSequence sequence = context.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos clock = POS.relative(facing);
            BlockPos j = POS.relative(facing.getClockWise());
            BlockPos k = POS.relative(facing.getCounterClockWise());
            sequence.thenExecute(() -> reset(context, ModBlocks.FLIPFLOP_JK, facing));
            step(sequence, context, facing, j, true, false);       // inputs alone do nothing
            step(sequence, context, facing, clock, true, true);    // J sets
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, j, false, true);
            step(sequence, context, facing, clock, true, true);    // neither: holds 1
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, k, true, true);
            step(sequence, context, facing, clock, true, false);   // K resets
            step(sequence, context, facing, clock, false, false);
            step(sequence, context, facing, j, true, false);
            step(sequence, context, facing, clock, true, true);    // both: toggles to 1
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, clock, true, false);   // and back to 0
            step(sequence, context, facing, clock, false, false);
        }
        sequence.thenSucceed();
    }

    @GameTest(maxTicks = 400)
    public void flipFlopRSSetsResetsAndHolds(GameTestHelper context) {
        GameTestSequence sequence = context.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos clock = POS.relative(facing);
            BlockPos s = POS.relative(facing.getClockWise());
            BlockPos r = POS.relative(facing.getCounterClockWise());
            sequence.thenExecute(() -> reset(context, ModBlocks.FLIPFLOP_RS, facing));
            step(sequence, context, facing, s, true, false);       // inputs alone do nothing
            step(sequence, context, facing, clock, true, true);    // S sets
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, s, false, true);
            step(sequence, context, facing, clock, true, true);    // neither: holds 1
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, r, true, true);
            step(sequence, context, facing, clock, true, false);   // R resets
            step(sequence, context, facing, clock, false, false);
            step(sequence, context, facing, s, true, false);
            step(sequence, context, facing, clock, true, false);   // both while at 0: holds
            step(sequence, context, facing, clock, false, false);
            step(sequence, context, facing, r, false, false);
            step(sequence, context, facing, clock, true, true);
            step(sequence, context, facing, clock, false, true);
            step(sequence, context, facing, r, true, true);
            step(sequence, context, facing, clock, true, true);    // both while at 1: holds
        }
        sequence.thenSucceed();
    }

    @GameTest
    public void flipFlopJKReadsRedstoneWireOnTheRight(GameTestHelper context) {
        BlockPos kWire = POS.west();
        context.setBlock(kWire.below(), Blocks.STONE);
        context.setBlock(POS, ModBlocks.FLIPFLOP_JK);
        context.setBlock(kWire, Blocks.REDSTONE_WIRE);
        context.setBlock(kWire.west(), Blocks.REDSTONE_BLOCK);
        context.startSequence().thenIdle(4).thenExecute(() -> {
            context.assertBlockProperty(POS, AbstractTwoInputFlipFlopBlock.RIGHT_INPUT, true);
            context.assertBlockProperty(POS, AbstractFlipFlopBlock.INPUT, false);
        }).thenSucceed();
    }

    @GameTest
    public void clockAlreadyOnWhenPlacedIsNotAnEdge(GameTestHelper context) {
        context.setBlock(POS.north(), Blocks.REDSTONE_BLOCK);
        context.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        context.setBlock(POS, ModBlocks.FLIPFLOP_T);
        context.startSequence().thenIdle(4).thenExecute(() -> {
            context.assertBlockProperty(POS, AbstractFlipFlopBlock.CLOCK, true);
            context.assertBlockProperty(POS, BlockStateProperties.POWERED, false);
        }).thenSucceed();
    }

    @GameTest
    public void chainedFlipFlopsShiftOneStagePerEdge(GameTestHelper context) {
        // The first one faces north, so its output goes into the left (D) side of the second.
        BlockPos second = POS.south();
        context.setBlock(POS, ModBlocks.FLIPFLOP_D);
        context.setBlock(second, ModBlocks.FLIPFLOP_D.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        context.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);

        GameTestSequence sequence = context.startSequence().thenIdle(4);
        for (boolean[] expected : new boolean[][] {{true, false}, {true, true}}) {
            sequence.thenExecute(() -> {
                // Same game tick, first stage first: the worst order for a value to race through.
                context.setBlock(POS.north(), Blocks.REDSTONE_BLOCK);
                context.setBlock(second.west(), Blocks.REDSTONE_BLOCK);
            }).thenIdle(4).thenExecute(() -> {
                context.assertBlockProperty(POS, BlockStateProperties.POWERED, expected[0]);
                context.assertBlockProperty(second, BlockStateProperties.POWERED, expected[1]);
                context.setBlock(POS.north(), Blocks.AIR);
                context.setBlock(second.west(), Blocks.AIR);
            }).thenIdle(4);
        }
        sequence.thenSucceed();
    }

    @GameTest
    public void flipFlopDReadsRedstoneWires(GameTestHelper context) {
        BlockPos clockWire = POS.north();
        BlockPos dataWire = POS.east();
        context.setBlock(clockWire.below(), Blocks.STONE);
        context.setBlock(dataWire.below(), Blocks.STONE);
        context.setBlock(POS, ModBlocks.FLIPFLOP_D);
        context.setBlock(clockWire, Blocks.REDSTONE_WIRE);
        context.setBlock(dataWire, Blocks.REDSTONE_WIRE);
        context.setBlock(dataWire.east(), Blocks.REDSTONE_BLOCK);
        context.startSequence().thenIdle(2)
                .thenExecute(() -> context.setBlock(clockWire.north(), Blocks.REDSTONE_BLOCK))
                .thenIdle(4).thenExecute(() -> {
                    context.assertBlockProperty(POS, AbstractFlipFlopBlock.INPUT, true);
                    context.assertBlockProperty(POS, BlockStateProperties.POWERED, true);
                }).thenSucceed();
    }

    @GameTest
    public void removingAPoweredFlipFlopTurnsOffItsOutput(GameTestHelper context) {
        // The lamp is two blocks away, powered through the stone in front of the flip-flop.
        BlockPos lamp = POS.south(2);
        context.setBlock(POS, ModBlocks.FLIPFLOP_T);
        context.setBlock(POS.south(), Blocks.STONE);
        context.setBlock(lamp, Blocks.REDSTONE_LAMP);
        context.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        context.setBlock(POS.north(), Blocks.REDSTONE_BLOCK);
        context.startSequence().thenIdle(4).thenExecute(() -> {
            context.assertBlockProperty(lamp, RedstoneLampBlock.LIT, true);
            context.setBlock(POS, Blocks.AIR);
        }).thenIdle(8).thenExecute(() -> context.assertBlockProperty(lamp, RedstoneLampBlock.LIT, false))
                .thenSucceed();
    }

    @GameTest(maxTicks = 100)
    public void clockPowersThroughBlocksOnEveryFace(GameTestHelper context) {
        BlockPos center = new BlockPos(3, 4, 3);
        for (Direction side : Direction.values()) {
            context.setBlock(center.relative(side), Blocks.STONE);
            context.setBlock(center.relative(side, 2), Blocks.REDSTONE_LAMP);
        }
        // Half period of 20 ticks: on from tick 20 to 40, off until 60, then on again.
        context.setBlock(center, ModBlocks.CLOCK);
        context.startSequence()
                .thenIdle(30).thenExecute(() -> assertLamps(context, center, true))
                .thenIdle(20).thenExecute(() -> assertLamps(context, center, false))
                .thenIdle(20).thenExecute(() -> {
                    assertLamps(context, center, true);
                    context.setBlock(center, Blocks.AIR);
                })
                .thenIdle(8).thenExecute(() -> assertLamps(context, center, false))
                .thenSucceed();
    }

    private static void assertLamps(GameTestHelper context, BlockPos center, boolean lit) {
        for (Direction side : Direction.values()) {
            context.assertBlockProperty(center.relative(side, 2), RedstoneLampBlock.LIT, lit);
        }
    }

    @GameTest(maxTicks = 100)
    public void clockKeepsEverySpeed(GameTestHelper context) {
        int speeds = ClockBlock.SPEED.getPossibleValues().size();
        List<List<Long>> changes = new ArrayList<>();
        boolean[] last = new boolean[speeds];
        for (int speed = 0; speed < speeds; speed++) {
            changes.add(new ArrayList<>());
            context.setBlock(clockPos(speed), ModBlocks.CLOCK.defaultBlockState().setValue(ClockBlock.SPEED, speed));
        }
        context.onEachTick(() -> {
            for (int speed = 0; speed < speeds; speed++) {
                boolean powered = context.getBlockState(clockPos(speed)).getValue(BlockStateProperties.POWERED);
                if (powered != last[speed]) {
                    last[speed] = powered;
                    changes.get(speed).add(context.getTick());
                }
            }
        });
        context.runAtTickTime(70, () -> {
            for (int speed = 0; speed < speeds; speed++) {
                int halfPeriod = ClockBlock.halfPeriod(context.getBlockState(clockPos(speed)));
                List<Long> ticks = changes.get(speed);
                context.assertTrue(ticks.size() >= 3, "Clock with half period " + halfPeriod + " barely changed");
                for (int i = 1; i < ticks.size(); i++) {
                    context.assertValueEqual(ticks.get(i) - ticks.get(i - 1), (long) halfPeriod, "half period");
                }
            }
            context.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void fastestClockDrivesFlipFlopT(GameTestHelper context) {
        checkFastestClock(context, POS);
    }

    // Ticks from different chunks run in another order, which once made the output change too early.
    @GameTest(maxTicks = 100)
    public void fastestClockDrivesFlipFlopTAcrossChunks(GameTestHelper context) {
        // High above the structure, moved to the first block of a chunk so the clock is in the previous one.
        BlockPos above = POS.above(20);
        BlockPos flipFlop = above.north(context.absolutePos(above).getZ() & 15);
        for (BlockPos pos : List.of(flipFlop, flipFlop.north())) {
            BlockPos absolute = context.absolutePos(pos);
            context.getLevel().setChunkForced(absolute.getX() >> 4, absolute.getZ() >> 4, true);
        }
        context.assertValueEqual(context.absolutePos(flipFlop).getZ() & 15, 0, "flip-flop at the chunk border");
        context.startSequence().thenIdle(5).thenExecute(() -> checkFastestClock(context, flipFlop));
    }

    private void checkFastestClock(GameTestHelper context, BlockPos flipFlop) {
        context.setBlock(flipFlop, ModBlocks.FLIPFLOP_T);
        context.setBlock(flipFlop.east(), Blocks.REDSTONE_BLOCK);
        context.setBlock(flipFlop.north(), ModBlocks.CLOCK.defaultBlockState().setValue(ClockBlock.SPEED, 0));
        List<Long> changes = new ArrayList<>();
        boolean[] last = {false};
        context.onEachTick(() -> {
            boolean powered = context.getBlockState(flipFlop).getValue(BlockStateProperties.POWERED);
            if (powered != last[0]) {
                last[0] = powered;
                changes.add(context.getTick());
            }
        });
        context.runAfterDelay(40, () -> {
            context.assertTrue(changes.size() >= 8, "The flip-flop missed clock edges: " + changes);
            for (int i = 1; i < changes.size(); i++) {
                context.assertValueEqual(changes.get(i) - changes.get(i - 1), 2L, "output half period " + changes);
            }
            context.succeed();
        });
    }

    @GameTest
    public void usingTheClockCyclesItsSpeed(GameTestHelper context) {
        context.setBlock(POS, ModBlocks.CLOCK);
        for (int expected : new int[] {1, 2, 4, 10, 20}) {
            context.useBlock(POS);
            context.assertValueEqual(ClockBlock.halfPeriod(context.getBlockState(POS)), expected, "half period");
        }
        context.succeed();
    }

    @GameTest
    public void sequentialBlocksDropThemselves(GameTestHelper context) {
        List<Block> blocks = List.of(ModBlocks.FLIPFLOP_D, ModBlocks.FLIPFLOP_T, ModBlocks.FLIPFLOP_JK,
                ModBlocks.FLIPFLOP_RS, ModBlocks.CLOCK);
        for (int i = 0; i < blocks.size(); i++) {
            context.setBlock(clockPos(i), blocks.get(i));
            context.getLevel().destroyBlock(context.absolutePos(clockPos(i)), true);
        }
        context.startSequence().thenIdle(1).thenExecute(() -> {
            for (int i = 0; i < blocks.size(); i++) {
                context.assertItemEntityCountIs(blocks.get(i).asItem(), clockPos(i), 1.0, 1);
            }
        }).thenSucceed();
    }

    private static BlockPos clockPos(int index) {
        return new BlockPos(1 + 2 * (index % 3), 2, 1 + 4 * (index / 3));
    }

    private void reset(GameTestHelper context, Block block, Direction facing) {
        context.setBlock(POS, Blocks.AIR);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            context.setBlock(POS.relative(side), Blocks.AIR);
        }
        context.setBlock(POS, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing));
    }

    // Changes one input and checks the output, which must only leave through the front.
    private void step(GameTestSequence sequence, GameTestHelper context, Direction facing, BlockPos input,
            boolean on, boolean expected) {
        sequence.thenExecute(() -> context.setBlock(input, on ? Blocks.REDSTONE_BLOCK : Blocks.AIR))
                .thenIdle(4).thenExecute(() -> {
                    context.assertBlockProperty(POS, BlockStateProperties.POWERED, expected);
                    BlockState state = context.getBlockState(POS);
                    BlockPos absolute = context.absolutePos(POS);
                    for (Direction direction : Direction.values()) {
                        int signal = expected && direction == facing ? 15 : 0;
                        context.assertValueEqual(state.getSignal(context.getLevel(), absolute, direction), signal,
                                "facing=" + facing + " signal=" + direction);
                    }
                });
    }
}
