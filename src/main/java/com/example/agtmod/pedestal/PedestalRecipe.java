package com.example.agtmod.pedestal;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record PedestalRecipe(List<Item> inputs, ItemStack output, int pedestalCount) {

    public boolean matches(List<ItemStack> inputStacks) {
        if (inputStacks.size() != inputs.size()) return false;
        List<Item> inputItems = inputStacks.stream().map(ItemStack::getItem).toList();
        for (Item required : inputs) {
            if (!inputItems.contains(required)) return false;
        }
        return true;
    }
}
