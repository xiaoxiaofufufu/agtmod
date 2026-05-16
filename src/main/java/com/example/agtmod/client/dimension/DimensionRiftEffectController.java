package com.example.agtmod.client.dimension;

import com.example.agtmod.item.dimension.ImaginaryCoreItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 虚数原核长按：维度裂隙后处理进度（0~1），与物品 {@link ImaginaryCoreItem#getUseDuration} 对齐。
 */
@OnlyIn(Dist.CLIENT)
public final class DimensionRiftEffectController {
    public static final DimensionRiftEffectController INSTANCE = new DimensionRiftEffectController();

    private boolean active;
    private boolean finishing;
    private long startNanos;
    private long finishHoldUntilNanos;
    private float progress;
    private float timeSeconds;

    private DimensionRiftEffectController() {}

    public void beginCharge() {
        active = true;
        finishing = false;
        finishHoldUntilNanos = 0L;
        startNanos = System.nanoTime();
        progress = 0.0F;
        timeSeconds = 0.0F;
    }

    public void cancel() {
        active = false;
        finishing = false;
        finishHoldUntilNanos = 0L;
        progress = 0.0F;
    }

    /** 蓄力完成：保持满进度穿梭画面直至维度切换（不在收尾阶段把像素拉回）。 */
    public void completeHold() {
        progress = 1.0F;
        finishing = true;
        finishHoldUntilNanos = System.nanoTime() + 400_000_000L;
    }

    public boolean shouldRender() {
        return active;
    }

    public float getProgress() {
        return progress;
    }

    public float getTimeSeconds() {
        return timeSeconds;
    }

    /** 每客户端 tick 根据是否仍在使用虚数原核更新进度。 */
    public void clientTick() {
        if (!active) {
            return;
        }
        timeSeconds = (System.nanoTime() - startNanos) / 1_000_000_000.0F;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            cancel();
            return;
        }
        if (finishing) {
            if (System.nanoTime() >= finishHoldUntilNanos) {
                active = false;
                finishing = false;
            }
            return;
        }
        if (!player.isUsingItem()) {
            cancel();
            return;
        }

        ItemStack use = player.getUseItem();
        if (!(use.getItem() instanceof ImaginaryCoreItem)) {
            cancel();
            return;
        }

        int total = use.getUseDuration();
        int remain = player.getUseItemRemainingTicks();
        if (total <= 0) {
            cancel();
            return;
        }
        progress = Mth.clamp(1.0F - remain / (float) total, 0.0F, 1.0F);
    }
}
