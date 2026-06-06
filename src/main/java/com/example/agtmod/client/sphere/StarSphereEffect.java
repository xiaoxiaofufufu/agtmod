package com.example.agtmod.client.sphere;

import net.minecraft.resources.ResourceLocation;

import java.util.UUID;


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
