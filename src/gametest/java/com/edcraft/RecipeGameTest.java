package com.edcraft;

import com.edcraft.blocks.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.Block;

public class RecipeGameTest {

    @GameTest
    public void everyBlockCanBeCrafted(GameTestHelper context) {
        Item clock = ModBlocks.CLOCK.asItem();
        check(context, ModBlocks.CLOCK, "SRS", "RAR", "SRS", clock);
        check(context, ModBlocks.FLIPFLOP_D, "SRS", "RCS", "SRS", clock);
        check(context, ModBlocks.FLIPFLOP_RS, "SRS", "RCR", "SRS", clock);
        check(context, ModBlocks.FLIPFLOP_T, "STS", "TCS", "STS", clock);
        check(context, ModBlocks.FLIPFLOP_JK, "STS", "TCT", "STS", clock);
        check(context, ModBlocks.GATE_NOT, " T ", "SSS", null, clock);
        check(context, ModBlocks.GATE_OR, "RRR", "SSS", null, clock);
        check(context, ModBlocks.GATE_AND, "TTT", "SSS", null, clock);
        check(context, ModBlocks.GATE_XOR, " T ", "TTT", "SSS", clock);
        context.succeed();
    }

    // The grid must match this recipe and no other, whether it is vanilla or from the mod.
    private void check(GameTestHelper context, Block result, String top, String middle, String bottom, Item clock) {
        List<ItemStack> grid = new ArrayList<>();
        int height = 0;
        for (String row : new String[] {top, middle, bottom}) {
            if (row == null) {
                continue;
            }
            height++;
            for (char symbol : row.toCharArray()) {
                grid.add(switch (symbol) {
                    case 'S' -> new ItemStack(Items.STONE);
                    case 'R' -> new ItemStack(Items.REDSTONE);
                    case 'T' -> new ItemStack(Items.REDSTONE_TORCH);
                    case 'A' -> new ItemStack(Items.AMETHYST_SHARD);
                    case 'C' -> new ItemStack(clock);
                    default -> ItemStack.EMPTY;
                });
            }
        }
        CraftingInput input = CraftingInput.of(3, height, grid);
        List<Item> crafted = context.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.value() instanceof CraftingRecipe recipe
                        && recipe.matches(input, context.getLevel()))
                .map(holder -> ((CraftingRecipe) holder.value()).assemble(input).getItem())
                .toList();
        context.assertValueEqual(crafted, List.of(result.asItem()), "recipes matching the grid of " + result);

        Identifier name = BuiltInRegistries.BLOCK.getKey(result);
        Identifier unlock = Identifier.fromNamespaceAndPath(name.getNamespace(), "recipes/" + name.getPath());
        context.assertTrue(context.getLevel().getServer().getAdvancements().get(unlock) != null,
                "Missing recipe unlock " + unlock);
    }
}
