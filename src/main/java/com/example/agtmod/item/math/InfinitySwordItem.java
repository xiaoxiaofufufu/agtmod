package com.example.agtmod.item.math;

import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

public final class InfinitySwordItem extends SwordItem {
    public InfinitySwordItem() {
        super(Tiers.DIAMOND, 3, -2.4F, new Properties());
    }

    @Override
    public boolean isFoil(@NotNull ItemStack pStack) {
        return false;
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 0;
    }
}