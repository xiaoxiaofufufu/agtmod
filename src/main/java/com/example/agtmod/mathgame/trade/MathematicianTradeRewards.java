package com.example.agtmod.mathgame.trade;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.mathgame.MathGameGrading;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class MathematicianTradeRewards {
    private MathematicianTradeRewards() {}

    public static void applyRewards(ServerPlayer player, MathematicianTier tier, MathGameGrading.Grade grade) {
        int p = grade.percent();
        int base = 1 + tier.ordinal();
        int amount = Math.min(64, Math.max(1, base + p / 12));
        ItemStack stack = new ItemStack(AgtModItems.DRAFT_PAPER.get(), amount);
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
    }
}
