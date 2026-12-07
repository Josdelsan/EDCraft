package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DiodeBlock;

/** Starts an actual client, loads EDCraft in a disposable world, and renders its blocks. */
@SuppressWarnings("UnstableApiUsage")
public class EDCraftClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getServer().runCommand("gamemode spectator @a");
            singleplayer.getServer().runCommand("time set noon");
            singleplayer.getServer().runCommand("fill -8 3 -4 8 3 9 minecraft:smooth_quartz");

            // All gates face north: inputs at the north/sides, output towards the south.
            // Front row: NOT without input, AND with the left input, AND with both inputs.
            singleplayer.getServer().runCommand("setblock 5 4 0 edcraft:gate_not");
            singleplayer.getServer().runCommand("setblock 0 4 0 edcraft:gate_and");
            singleplayer.getServer().runCommand("setblock 1 4 0 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock 2 4 0 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock -5 4 0 edcraft:gate_and");
            singleplayer.getServer().runCommand("setblock -4 4 0 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock -3 4 0 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock -6 4 0 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock -7 4 0 minecraft:redstone_block");
            // Back row: NOT with input, OR with the right input, XOR with both inputs.
            singleplayer.getServer().runCommand("setblock 5 4 5 edcraft:gate_not");
            singleplayer.getServer().runCommand("setblock 5 4 4 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock 5 4 3 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock 0 4 5 edcraft:gate_or");
            singleplayer.getServer().runCommand("setblock -1 4 5 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock -2 4 5 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock -5 4 5 edcraft:gate_xor");
            singleplayer.getServer().runCommand("setblock -4 4 5 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock -3 4 5 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock -6 4 5 minecraft:redstone_wire");
            singleplayer.getServer().runCommand("setblock -7 4 5 minecraft:redstone_block");

            // Look from the input side, as a player does right after placing a gate.
            takeScreenshot(context, singleplayer, "tp @a 0.5 10 -4.5 0 56", 10, "edcraft-gates");
            // Straight down, to review the top textures.
            takeScreenshot(context, singleplayer, "tp @a 0.5 9 3 0 90", 9, "edcraft-gate-tops");
            assertOutputOff(context, singleplayer, new BlockPos(5, 4, 5));
            assertOutputOff(context, singleplayer, new BlockPos(-5, 4, 5));

            singleplayer.getServer().runCommand("gamemode creative @a");
            for (String gate : new String[] {"not", "and", "or", "xor"}) {
                singleplayer.getServer().runCommand("give @a edcraft:gate_" + gate);
            }
            takeScreenshot(context, singleplayer, "tp @a 0.5 4 -2.5 0 35", 4, "edcraft-gate-items");

            // Clock, D flip-flop storing a 1, T, JK (J on) and RS flip-flops, seen from the inputs and from the outputs.
            singleplayer.getServer().runCommand("gamemode spectator @a");
            singleplayer.getServer().runCommand("fill 19 3 -4 30 3 5 minecraft:smooth_quartz");
            singleplayer.getServer().runCommand("setblock 21 4 0 edcraft:clock");
            singleplayer.getServer().runCommand("setblock 24 4 0 edcraft:flipflop_d");
            singleplayer.getServer().runCommand("setblock 25 4 0 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock 24 4 -1 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock 27 4 0 edcraft:flipflop_t");
            singleplayer.getServer().runCommand("setblock 24 4 2 edcraft:flipflop_jk");
            singleplayer.getServer().runCommand("setblock 25 4 2 minecraft:redstone_block");
            singleplayer.getServer().runCommand("setblock 27 4 2 edcraft:flipflop_rs");
            takeScreenshot(context, singleplayer, "tp @a 28 5.5 -4 41 24", 5.5, "edcraft-sequential-inputs");
            takeScreenshot(context, singleplayer, "tp @a 21 5.5 4.5 -139 24", 5.5, "edcraft-sequential-outputs");
            takeScreenshot(context, singleplayer, "tp @a 24.5 7 0.5 0 90", 7, "edcraft-sequential-tops");
        }
    }

    // These gates pulse on and off right after being placed. Screenshots have occasionally shown
    // the output still lit while both block states were off, so check the states, not the image.
    private void assertOutputOff(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos pos) {
        boolean server = singleplayer.getServer()
                .computeOnServer(s -> s.overworld().getBlockState(pos).getValue(DiodeBlock.POWERED));
        boolean client = context.computeOnClient(c -> c.level.getBlockState(pos).getValue(DiodeBlock.POWERED));
        if (server || client) {
            throw new AssertionError("Gate at " + pos.toShortString() + " should be off: server powered="
                    + server + ", client powered=" + client);
        }
    }

    private void takeScreenshot(ClientGameTestContext context, TestSingleplayerContext singleplayer,
            String teleport, double playerY, String name) {
        singleplayer.getServer().runCommand(teleport);
        // Server commands finish before their packets and chunk meshes reach the client.
        context.waitFor(client -> client.player != null && Math.abs(client.player.getY() - playerY) < 0.01
                && client.level != null && client.level.getBlockState(new BlockPos(-5, 4, 5)).is(ModBlocks.GATE_XOR));
        singleplayer.getConnection().waitForClientboundPackets();
        context.waitTicks(20);
        singleplayer.getConnection().waitForChunksRender();
        context.takeScreenshot(name);
    }
}
