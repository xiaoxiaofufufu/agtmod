package com.example.agtmod.item.dimension;

import com.example.agtmod.client.dimension.DimensionRiftEffectController;
import com.example.agtmod.world.dimension.StarFlatDimensionTravel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

/**
 * 虚数原核：长按右键蓄力 3 秒，完成后切换星空平原维度；松开则取消并进入 5 秒冷却（原版盾牌进度条）。
 */
public class ImaginaryCoreItem extends Item {
    /** 3 秒 */
    public static final int USE_DURATION_TICKS = 60;
    /** 松开蓄力后的惩罚冷却 5 秒 */
    public static final int CANCEL_COOLDOWN_TICKS = 100;

    public ImaginaryCoreItem(Properties properties) {
        super(properties.rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        if (level.isClientSide) {
            DimensionRiftEffectController.INSTANCE.beginCharge();
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (timeLeft > 0) {
            if (level.isClientSide) {
                DimensionRiftEffectController.INSTANCE.cancel();
            } else if (entity instanceof ServerPlayer serverPlayer) {
                serverPlayer.getCooldowns().addCooldown(this, CANCEL_COOLDOWN_TICKS);
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            StarFlatDimensionTravel.teleportAfterRift(serverPlayer);
        }
        if (level.isClientSide) {
            DimensionRiftEffectController.INSTANCE.completeHold();
        }
        return stack;
    }
}
