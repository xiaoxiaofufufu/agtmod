package com.example.agtmod.mathgame.trade;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.mathgame.MathGameGrading;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class MathematicianTradeRewards {
    private MathematicianTradeRewards() {}

    /**
     * 仅当 {@link MathGameGrading.Grade#isPerfect()} 时发放草稿纸；数量按数学家档位固定。
     *
     * @return 实际发放的草稿纸张数，未全对则为 0
     */
    public static int applyRewards(ServerPlayer player, MathematicianTier tier, MathGameGrading.Grade grade) {
        if (!grade.isPerfect()) {
            return 0;
        }
        int amount = draftPaperForPerfectTier(tier);
        if (amount <= 0) {
            return 0;
        }
        ItemStack stack = new ItemStack(AgtModItems.DRAFT_PAPER.get(), amount);
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
        return amount;
    }

    public static int draftPaperForPerfectTier(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> 4;
            case STUDENT -> 6;
            case SCHOLAR -> 10;
            case LAUREATE -> 20;
            case PARAGON -> 40;
        };
    }
}
