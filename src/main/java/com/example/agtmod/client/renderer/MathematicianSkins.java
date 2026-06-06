package com.example.agtmod.client.renderer;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianTier;
import net.minecraft.resources.ResourceLocation;


public final class MathematicianSkins {

    private static final String TEXTURE_PREFIX = "textures/entity/mathematician/tier_";

    private MathematicianSkins() {}

    public static ResourceLocation textureFor(MathematicianTier tier) {
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, TEXTURE_PREFIX + tier.getIndex() + ".png");
    }
}
