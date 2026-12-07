package com.edcraft.blocks.sequential;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A square wave generator. Right click to change how many game ticks it stays on and off. */
public class ClockBlock extends AbstractCubeOutputBlock {

    private static final int[] HALF_PERIODS = {1, 2, 4, 10, 20};

    /** Position in the list of available half periods. */
    public static final IntegerProperty SPEED = IntegerProperty.create("speed", 0, HALF_PERIODS.length - 1);

    public ClockBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(SPEED, HALF_PERIODS.length - 1));
    }

    public static int halfPeriod(BlockState state) {
        return HALF_PERIODS[state.getValue(SPEED)];
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (oldState.is(this)) {
            return;
        }
        if (state.getValue(POWERED)) {
            updateNeighborsInFront(level, pos, state);
        }
        level.scheduleTick(pos, this, halfPeriod(state));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, halfPeriod(state));
        setOutput(level, pos, state, !state.getValue(POWERED));
    }

    // The tick already scheduled keeps its time; the new speed applies from then on.
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            BlockState next = state.cycle(SPEED);
            level.setBlock(pos, next, Block.UPDATE_CLIENTS);
            player.sendOverlayMessage(Component.translatable("message.edcraft.clock_speed", halfPeriod(next)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SPEED);
    }
}
