package com.example.agtmod.mathgame.trade;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.mathgame.MathGameGrading;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MathematicianTradeRewards {
    private MathematicianTradeRewards() {}

    public static void applyRewards(ServerPlayer player, MathematicianTier tier, MathGameGrading.Grade grade) {
        int p = grade.percent();
        ItemStack stack = switch (tier) {
            case HOBBYIST -> new ItemStack(Items.PAPER, Math.max(1, 1 + p / 40));
            case STUDENT -> new ItemStack(Items.LAPIS_LAZULI, Math.max(1, 1 + p / 35));
            case SCHOLAR -> new ItemStack(Items.EXPERIENCE_BOTTLE, Math.max(1, 1 + p / 30));
            case LAUREATE -> new ItemStack(Items.EMERALD, Math.max(1, 1 + p / 25));
            case PARAGON -> AgtModItems.MATHMETICAL.isPresent()
                    ? new ItemStack(AgtModItems.MATHMETICAL.get(), p >= 75 ? 2 : 1)
                    : new ItemStack(Items.NETHER_STAR, 1);
        };
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
        int bonusXp = (p * (tier.ordinal() + 1)) / 5;
        if (bonusXp > 0) {
            player.giveExperiencePoints(bonusXp);
        }
    }
}
