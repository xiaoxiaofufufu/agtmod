package com.example.agtmod.client.dimension;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** 关闭原版天空类型并抬高云层，便于自定义星穹与水面反射。 */
@OnlyIn(Dist.CLIENT)
public final class StarFlatDimensionEffects extends DimensionSpecialEffects {
    public StarFlatDimensionEffects() {
        super(512.0F, false, SkyType.NONE, false, false);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float daylight) {
        return new Vec3(fogColor.x * daylight, fogColor.y * daylight, fogColor.z * daylight);
    }
}
