package com.example.agtmod.pedestal;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record PedestalRecipe(List<ItemStack> inputs, ItemStack output, int pedestalCount) {

    public boolean matches(List<ItemStack> inputStacks) {
        if (inputStacks.size() != inputs.size()) return false;
        for (ItemStack required : inputs) {
            boolean found = false;
            for (ItemStack actual : inputStacks) {
                if (required.hasTag()) {
                    if (ItemStack.isSameItem(actual, required) && actual.getTag() != null && actual.getTag().equals(required.getTag())) {
                        found = true;
                        break;
                    }
                } else {
                    if (ItemStack.isSameItem(actual, required)) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) return false;
        }
        return true;
    }
}
