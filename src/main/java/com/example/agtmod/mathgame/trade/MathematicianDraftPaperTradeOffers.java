package com.example.agtmod.mathgame.trade;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Collections;
import java.util.List;

/** 各档位用「草稿纸」数量兑换的报价列表（原版商人界面从背包扣除草稿纸）。 */
public final class MathematicianDraftPaperTradeOffers {

    public record TradeOffer(int costPaper, ItemStack result) {}

    private MathematicianDraftPaperTradeOffers() {}

    public static List<TradeOffer> forTier(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> List.of(
                    new TradeOffer(8, new ItemStack(Items.PAPER, 16)),
                    new TradeOffer(22, new ItemStack(Items.BOOK, 2)),
                    new TradeOffer(38, new ItemStack(Items.GLOW_INK_SAC, 4)));
            case STUDENT -> List.of(
                    new TradeOffer(14, new ItemStack(Items.LAPIS_LAZULI, 16)),
                    new TradeOffer(42, new ItemStack(Items.EXPERIENCE_BOTTLE, 4)),
                    new TradeOffer(72, new ItemStack(Items.IRON_INGOT, 8)),
                    new TradeOffer(12,new ItemStack(AgtModItems.MATHEMATICAL_LOGIC.get())));
            case SCHOLAR -> List.of(
                    new TradeOffer(26, new ItemStack(Items.EXPERIENCE_BOTTLE, 8)),
                    new TradeOffer(56, new ItemStack(Items.GOLD_INGOT, 8)),
                    new TradeOffer(92, new ItemStack(Items.DIAMOND, 2)),
                    new TradeOffer(30,new ItemStack(AgtModItems.MATHNOTE.get()))
            );
            case LAUREATE -> List.of(
                    new TradeOffer(44, new ItemStack(Items.EMERALD, 8)),
                    new TradeOffer(84, new ItemStack(Items.EMERALD, 16)),
                    new TradeOffer(125, new ItemStack(Items.ENCHANTED_BOOK)),
                    new TradeOffer(60,new ItemStack(AgtModItems.DIFFERENTIAL_GEOMETRY.get()))
            );
            case PARAGON -> List.of(
                    new TradeOffer(58, paragonMathBook()),
                    new TradeOffer(105, new ItemStack(AgtModItems.RULER.get(), 1)),
                    new TradeOffer(120, new ItemStack(AgtModItems.GEOMETRY_LOCKET.get(), 1)));
        };
    }

    private static ItemStack paragonMathBook() {
        if (AgtModItems.MATHMETICAL.isPresent()) {
            return new ItemStack(AgtModItems.MATHMETICAL.get(), 1);
        }
        return new ItemStack(Items.NETHER_STAR, 1);
    }

    public static List<TradeOffer> immutableForTier(MathematicianTier tier) {
        return Collections.unmodifiableList(forTier(tier));
    }
}
