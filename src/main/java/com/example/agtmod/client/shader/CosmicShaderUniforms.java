package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.Nullable;

/**
 * 与 {@link com.example.agtmod.client.model.CosmicBakeModel} 相同的 uniform / UV 上传逻辑。
 */
public final class CosmicShaderUniforms {

    private CosmicShaderUniforms() {}

    public static boolean isReady() {
        return CosmicShaders.cosmicShader != null
                && CosmicShaders.cosmicTime != null
                && CosmicShaders.cosmicYaw != null
                && CosmicShaders.cosmicPitch != null
                && CosmicShaders.cosmicExternalScale != null
                && CosmicShaders.cosmicOpacity != null
                && CosmicShaders.cosmicUVs != null;
    }

    /** 世界/手持：与 CosmicBakeModel 非 GUI 分支一致。 */
    public static boolean applyForWorld(@Nullable Camera camera, float externalScale) {
        if (!isReady()) {
            return false;
        }
        float yaw = 0.0F;
        float pitch = 0.0F;
        if (camera != null) {
            yaw = (float) (camera.getYRot() * 2.0F * Math.PI / 360.0F);
            pitch = -(float) (camera.getXRot() * 2.0F * Math.PI / 360.0F);
        }
        return applyCommon(yaw, pitch, externalScale);
    }

    /** 物品 GUI：与 CosmicBakeModel GUI 分支一致。 */
    public static boolean applyForGui() {
        if (!isReady()) {
            return false;
        }
        return applyCommon(0.0F, 0.0F, 100.0F);
    }

    private static boolean applyCommon(float yaw, float pitch, float externalScale) {
        CosmicShaders.cosmicTime.set((System.currentTimeMillis() - CosmicShaders.renderTime) / 2000.0F);
        CosmicShaders.cosmicYaw.set(yaw);
        CosmicShaders.cosmicPitch.set(pitch);
        CosmicShaders.cosmicExternalScale.set(externalScale);
        CosmicShaders.cosmicOpacity.set(1.0F);

        Minecraft mc = Minecraft.getInstance();
        var atlas = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        if (atlas == null) {
            return false;
        }
        for (int i = 0; i < 10; ++i) {
            TextureAtlasSprite sprite = atlas.apply(
                    ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "item/misc/cosmic_" + i));
            CosmicShaders.COSMIC_UVS[i * 4] = sprite.getU0();
            CosmicShaders.COSMIC_UVS[i * 4 + 1] = sprite.getV0();
            CosmicShaders.COSMIC_UVS[i * 4 + 2] = sprite.getU1();
            CosmicShaders.COSMIC_UVS[i * 4 + 3] = sprite.getV1();
        }
        CosmicShaders.cosmicUVs.set(CosmicShaders.COSMIC_UVS);
        return true;
    }
}
