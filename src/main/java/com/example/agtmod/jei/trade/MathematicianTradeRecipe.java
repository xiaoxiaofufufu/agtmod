package com.example.agtmod.jei.trade;

import com.example.agtmod.entity.MathematicianTier;
import net.minecraft.world.item.ItemStack;

public record MathematicianTradeRecipe(
        MathematicianTier tier,
        int draftPaperCost,
        ItemStack result
) {}
