package com.example.agtmod.world.dimension;

import com.example.agtmod.ExampleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;


public final class ModDimensions {
    public static final ResourceLocation STAR_FLAT_DIMENSION_TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "star_flat");

    public static final ResourceKey<Level> STAR_FLAT_LEVEL =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "star_flat"));

    public static final ResourceKey<DimensionType> STAR_FLAT_DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, STAR_FLAT_DIMENSION_TYPE_ID);


    public static final double STAR_FLAT_SURFACE_Y = 64.0;

    private ModDimensions() {}

    public static boolean isStarFlat(ResourceKey<Level> dimension) {
        return STAR_FLAT_LEVEL.equals(dimension);
    }
}
