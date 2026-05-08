package com.example.agtmod.world.dimension;

import com.example.agtmod.ExampleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * 自定义「星空平坦」维度。进入方式见 {@link StarFlatDimensionEntry}（占位）。
 */
public final class ModDimensions {
    public static final ResourceLocation STAR_FLAT_DIMENSION_TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "star_flat");

    public static final ResourceKey<Level> STAR_FLAT_LEVEL =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "star_flat"));

    public static final ResourceKey<DimensionType> STAR_FLAT_DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, STAR_FLAT_DIMENSION_TYPE_ID);

    /** 地表顶面大致 Y（与 data/agtmod/dimension/star_flat.json 平坦层一致：草方块顶） */
    public static final double STAR_FLAT_SURFACE_Y = 64.0;

    private ModDimensions() {}

    public static boolean isStarFlat(ResourceKey<Level> dimension) {
        return STAR_FLAT_LEVEL.equals(dimension);
    }
}
