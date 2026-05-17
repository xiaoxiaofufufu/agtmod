package com.example.agtmod.mathgame.trade;

import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.mathgame.MathGameSessionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.List;
import java.util.UUID;

/**
 * 数学家商店：报价以 {@link AgtModItems#DRAFT_PAPER} 为收购物，走原版 {@link net.minecraft.world.inventory.MerchantMenu}
 * 逻辑（从玩家背包扣除草稿纸）。
 */
public final class DraftPaperMerchant implements Merchant {

    /** 与村民类似：单笔报价可重复次数（勿用 6 参构造把该值误传成 merchantExperience） */
    private static final int OFFER_MAX_USES = 9_999;

    private final UUID mathematicianId;
    private final MathematicianTier tier;
    private final MerchantOffers offers;
    private Player tradingPlayer;

    public DraftPaperMerchant(MathematicianMob mob) {
        this.mathematicianId = mob.getUUID();
        this.tier = mob.getMathematicianTier();
        Item paper = AgtModItems.DRAFT_PAPER.get();
        List<MathematicianDraftPaperTradeOffers.TradeOffer> src = MathematicianDraftPaperTradeOffers.forTier(tier);
        this.offers = new MerchantOffers();
        for (MathematicianDraftPaperTradeOffers.TradeOffer t : src) {
            int c = Math.min(t.costPaper(), 128);
            int costA = Math.min(c, 64);
            int costB = Math.max(0, Math.min(c - 64, 64));
            ItemStack buyB = costB > 0 ? new ItemStack(paper, costB) : ItemStack.EMPTY;
            this.offers.add(
                    new MerchantOffer(
                            new ItemStack(paper, costA),
                            buyB,
                            t.result().copy(),
                            0,
                            OFFER_MAX_USES,
                            0,
                            0.05f));
        }
    }

    public UUID getMathematicianId() {
        return mathematicianId;
    }

    public MathematicianTier getTier() {
        return tier;
    }

    public boolean isTradingStillValid(Player player) {
        if (!(player instanceof ServerPlayer sp)) {
            return false;
        }
        if (!(sp.level() instanceof ServerLevel sl)) {
            return false;
        }
        Entity e = sl.getEntity(mathematicianId);
        if (!(e instanceof MathematicianMob mob) || !mob.isAlive()) {
            return false;
        }
        return player.distanceToSqr(mob) <= MathGameSessionManager.INTERACT_RADIUS_SQ;
    }

    @Override
    public void setTradingPlayer(Player player) {
        this.tradingPlayer = player;
    }

    @Override
    public Player getTradingPlayer() {
        return tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        return offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        // 不允许客户端覆盖
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        // noop
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
        // noop
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return false;
    }
}
