package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

/** Starts an actual client, loads EDCraft in a disposable world, and renders its blocks. */
@SuppressWarnings("UnstableApiUsage")
public class EDCraftClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getServer().runCommand("gamemode creative @a");
            singleplayer.getServer().runCommand("fill -3 3 -3 3 3 7 minecraft:stone");
            singleplayer.getServer().runCommand("setblock -2 4 0 edcraft:gate_not");
            singleplayer.getServer().runCommand("setblock -1 4 0 edcraft:gate_and");
            singleplayer.getServer().runCommand("setblock 0 4 0 edcraft:gate_or");
            singleplayer.getServer().runCommand("setblock 1 4 0 edcraft:gate_xor");
            singleplayer.getServer().runCommand("give @a edcraft:gate_and");
            singleplayer.getServer().runCommand("tp @a 0 4 4 180 20");
            // Server commands finish before their packets and chunk meshes reach the client.
            context.waitFor(client -> client.player != null && Math.abs(client.player.getY() - 4) < 0.01
                    && client.level != null && client.level.getBlockState(new BlockPos(1, 4, 0)).is(ModBlocks.GATE_XOR));
            singleplayer.getConnection().waitForClientboundPackets();
            context.waitTicks(10);
            singleplayer.getConnection().waitForChunksRender();
            context.takeScreenshot("edcraft-gates");
        }
    }
}
