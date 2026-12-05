package com.edcraft.blocks;

import com.edcraft.EDCraft;
import com.edcraft.blocks.gates.GateNOTBlock;
import com.edcraft.blocks.gates.GateANDBlock;
import com.edcraft.blocks.gates.GateORBlock;
import com.edcraft.blocks.gates.GateXORBlock;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {

    public static void initialize() {
        ModItemsGroup.initialize();
    }

    public static Block register(Function<BlockBehaviour.Properties, Block> factory, String name, boolean shouldRegisterItem) {
        Identifier id = Identifier.fromNamespaceAndPath(EDCraft.MOD_ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        Block block = factory.apply(gateProperties().setId(blockKey));

        if (shouldRegisterItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
            BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    // Same physical behaviour as the vanilla repeater: pistons break it instead of moving it.
    private static BlockBehaviour.Properties gateProperties() {
        return BlockBehaviour.Properties.of()
                .instabreak()
                .sound(SoundType.STONE)
                .pushReaction(PushReaction.POPPED);
    }

    /*
    Blocks
     */

    public static final Block GATE_NOT = register(GateNOTBlock::new,
            "gate_not",
            true);

    public static final Block GATE_AND = register(GateANDBlock::new,
            "gate_and",
            true);

    public static final Block GATE_OR = register(GateORBlock::new,
            "gate_or",
            true);

    public static final Block GATE_XOR = register(GateXORBlock::new,
            "gate_xor",
            true);
}
