package com.example.agtmod.client.sphere;

import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** 客户端一侧的一次球体特效：展开 {@link #expandTicks()} 后保持半径 {@link #holdTicks()}，球心跟随 {@link #casterUuid()}。 */
public record StarSphereEffect(
        ResourceLocation dimension,
        UUID casterUuid,
        double fallbackX,
        double fallbackY,
        double fallbackZ,
        double maxRadius,
        int expandTicks,
        int holdTicks,
        long startGameTime
) {
    public int totalTicks() {
        return expandTicks + holdTicks;
    }
}
