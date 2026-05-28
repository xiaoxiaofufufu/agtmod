package com.example.agtmod.pedestal;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class PedestalRecipes {

    private static final List<PedestalRecipe> RECIPES = new ArrayList<>();

    private PedestalRecipes() {}

    static {
        RECIPES.add(new PedestalRecipe(
                List.of(Items.DIAMOND, Items.IRON_INGOT, Items.GOLD_INGOT),
                new ItemStack(Items.EMERALD, 1),
                3
        ));
        RECIPES.add(new PedestalRecipe(
                List.of(Items.REDSTONE, Items.GLOWSTONE_DUST, Items.LAPIS_LAZULI),
                new ItemStack(Items.DIAMOND, 1),
                3
        ));
        RECIPES.add(new PedestalRecipe(
                List.of(Items.ENDER_PEARL, Items.BLAZE_POWDER, Items.GHAST_TEAR),
                new ItemStack(Items.NETHER_STAR, 1),
                3
        ));
        RECIPES.add(new PedestalRecipe(
                List.of(Items.OAK_LOG, Items.STONE, Items.COAL),
                new ItemStack(Items.IRON_INGOT, 2),
                3
        ));
    }

    public static ItemStack getResult(List<ItemStack> inputs, int pedestalCount) {
        for (PedestalRecipe recipe : RECIPES) {
            if (recipe.pedestalCount() == pedestalCount && recipe.matches(inputs)) {
                return recipe.output().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    public static void addRecipe(PedestalRecipe recipe) {
        RECIPES.add(recipe);
    }

    public static List<PedestalRecipe> getRecipes() {
        return List.copyOf(RECIPES);
    }
}
