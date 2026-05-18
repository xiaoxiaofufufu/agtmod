package com.example.agtmod.client.renderer;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianTier;
import net.minecraft.resources.ResourceLocation;

/**
 * 数学家专用玩家皮肤，按 {@link MathematicianTier} 固定映射。
 * 资源路径：assets/agtmod/textures/entity/mathematician/tier_0.png … tier_4.png（Steve 粗手臂 UV）。
 */
public final class MathematicianSkins {

    private static final String TEXTURE_PREFIX = "textures/entity/mathematician/tier_";

    private MathematicianSkins() {}

    public static ResourceLocation textureFor(MathematicianTier tier) {
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, TEXTURE_PREFIX + tier.getIndex() + ".png");
    }
}
