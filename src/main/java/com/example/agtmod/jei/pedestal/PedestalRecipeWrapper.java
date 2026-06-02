package com.example.agtmod.jei.pedestal;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record PedestalRecipeWrapper(
        List<ItemStack> inputs,
        ItemStack output,
        int pedestalCount
) {}
