package com.edcraft.blocks;

import com.edcraft.EDCraft;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ModItemsGroup {

    public static final ResourceKey<CreativeModeTab> CUSTOM_ITEM_GROUP_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(EDCraft.MOD_ID, "item_group"));
    public static final CreativeModeTab CUSTOM_ITEM_GROUP = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModBlocks.GATE_AND))
            .title(Component.translatable("itemGroup.edcraft"))
            .build();

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CUSTOM_ITEM_GROUP_KEY, CUSTOM_ITEM_GROUP);

        CreativeModeTabEvents.modifyOutputEvent(CUSTOM_ITEM_GROUP_KEY).register(itemGroup -> {
            itemGroup.accept(ModBlocks.GATE_NOT.asItem());
            itemGroup.accept(ModBlocks.GATE_AND.asItem());
            itemGroup.accept(ModBlocks.GATE_OR.asItem());
            itemGroup.accept(ModBlocks.GATE_XOR.asItem());
            itemGroup.accept(ModBlocks.FLIPFLOP_D.asItem());
            itemGroup.accept(ModBlocks.FLIPFLOP_T.asItem());
            itemGroup.accept(ModBlocks.FLIPFLOP_JK.asItem());
            itemGroup.accept(ModBlocks.FLIPFLOP_RS.asItem());
            itemGroup.accept(ModBlocks.CLOCK.asItem());
        });
    }

}
