package com.example.agtmod.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 客户端花屏：名义强度的三分之一撑满第 1 秒；第二段从<strong>第一段强度的一半</strong>（名义 × 1/6）起线性衰减至 0，铺满余下 14 秒。
 */
@OnlyIn(Dist.CLIENT)
public final class GlitchEffectController {
    public static final GlitchEffectController INSTANCE = new GlitchEffectController();

    /** 单次触发的总持续时间（秒）。 */
    private static final float TOTAL_DURATION_SEC = 15.0F;

    /** 第一段（名义强度的 1/3）持续的秒数。 */
    private static final float FIRST_PHASE_SEC = 1.0F;

    private boolean active;
    /**
     * 名义峰值：{@link #activate} 为初版 1.0 / 0.6；{@link #activatePeak} 与之取 max。
     * 第一段 = nominal/3；第二段起点 = 第一段 × 1/2，再线性衰减到 0。
     */
    private float nominalIntensity;

    private long effectStartNanos;

    private GlitchEffectController() {}

    public void activate(boolean initialStrong) {
        if (!this.active) {
            this.effectStartNanos = System.nanoTime();
        }
        this.active = true;
        this.nominalIntensity = initialStrong ? 1.0F : 0.6F;
    }

    public void activatePeak(float peak) {
        if (!this.active) {
            this.effectStartNanos = System.nanoTime();
        }
        this.active = true;
        float p = Math.min(1.0F, Math.max(0.0F, peak));
        this.nominalIntensity = Math.max(this.nominalIntensity, p);
    }

    public void deactivate() {
        this.active = false;
        this.nominalIntensity = 0.0F;
    }

    public void tickUpdate() {
        if (!active) {
            return;
        }
        if (getElapsedSeconds() >= TOTAL_DURATION_SEC) {
            deactivate();
        }
    }

    public boolean shouldRender() {
        return active && getElapsedSeconds() < TOTAL_DURATION_SEC && getIntensity() > 0.001F;
    }

    public float getIntensity() {
        if (!active) {
            return 0.0F;
        }
        float t = getElapsedSeconds();
        if (t >= TOTAL_DURATION_SEC) {
            return 0.0F;
        }
        float first = nominalIntensity * (1.0F / 3.0F);
        if (t < FIRST_PHASE_SEC) {
            return first;
        }
        float secondStart = first * 0.5F;
        float phase2Len = TOTAL_DURATION_SEC - FIRST_PHASE_SEC;
        float u = (t - FIRST_PHASE_SEC) / phase2Len;
        return secondStart * (1.0F - u);
    }

    public float getSpeed() {
        if (!shouldRender()) {
            return 0.4F;
        }
        return 0.35F + 0.45F * getIntensity();
    }

    public float getShaderPlaybackTimeSeconds() {
        return getElapsedSeconds();
    }

    private float getElapsedSeconds() {
        return (System.nanoTime() - effectStartNanos) / 1_000_000_000.0F;
    }
}
