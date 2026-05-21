package com.example.agtmod.client.shader;

import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.example.agtmod.client.shader.cc.CCUniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 几何射线圆柱用的星空着色器（{@code assets/agtmod/shaders/core/cosmic_beam.json}）。
 */
@Mod.EventBusSubscriber(modid = com.example.agtmod.ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CosmicBeamShader {

    public static final float[] COSMIC_UVS = new float[40];
    /** 圆柱顶点共用的 mask 采样点（取 cosmic_0 精灵中心，避免随机 UV 采到空白导致 alpha=0）。 */
    public static float maskTexU = 0.5F;
    public static float maskTexV = 0.5F;

    public static int renderTime;
    public static float renderFrame;

    public static CCShaderInstance cosmicShader;
    public static CCUniform cosmicTime;
    public static CCUniform cosmicYaw;
    public static CCUniform cosmicPitch;
    public static CCUniform cosmicExternalScale;
    public static CCUniform cosmicOpacity;
    public static CCUniform cosmicUVs;

    private CosmicBeamShader() {}

    public static boolean isReady() {
        return cosmicShader != null
                && cosmicTime != null
                && cosmicYaw != null
                && cosmicPitch != null
                && cosmicExternalScale != null
                && cosmicOpacity != null
                && cosmicUVs != null;
    }

    public static ShaderInstance getShader() {
        return cosmicShader;
    }

    /** 须在 MOD 总线的 {@link RegisterShadersEvent} 中调用（见 {@link com.example.agtmod.event.listener.ModClientListener}）。 */
    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    CCShaderInstance.create(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(com.example.agtmod.ExampleMod.MODID, "cosmic_beam"),
                            DefaultVertexFormat.BLOCK
                    ),
                    shader -> {
                        cosmicShader = (CCShaderInstance) shader;
                        cosmicTime = cosmicShader.getUniform("time");
                        cosmicYaw = cosmicShader.getUniform("yaw");
                        cosmicPitch = cosmicShader.getUniform("pitch");
                        cosmicExternalScale = cosmicShader.getUniform("externalScale");
                        cosmicOpacity = cosmicShader.getUniform("opacity");
                        cosmicUVs = cosmicShader.getUniform("cosmicuvs");
                        cosmicShader.onApply(CosmicBeamShader::applyUniforms);
                    }
            );
        } catch (Throwable t) {
            cosmicShader = null;
            cosmicTime = null;
            cosmicYaw = null;
            cosmicPitch = null;
            cosmicExternalScale = null;
            cosmicOpacity = null;
            cosmicUVs = null;
            // 注册失败时 GeometricRayRenderer 回退到 POSITION_COLOR 管线
        }
    }

    public static void applyUniforms() {
        if (!isReady()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        cosmicTime.set((System.currentTimeMillis() % 800_000L) / 2000.0F);
        cosmicExternalScale.set(1.0F);
        cosmicOpacity.set(1.0F);

        float yaw = 0.0F;
        float pitch = 0.0F;
        Camera camera = mc.gameRenderer != null ? mc.gameRenderer.getMainCamera() : null;
        if (camera != null) {
            yaw = (float) (camera.getYRot() * 2.0F * Math.PI / 360.0F);
            pitch = -(float) (camera.getXRot() * 2.0F * Math.PI / 360.0F);
        }
        cosmicYaw.set(yaw);
        cosmicPitch.set(pitch);

        if (mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS) != null) {
            for (int i = 0; i < 10; ++i) {
                TextureAtlasSprite sprite = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(ResourceLocation.fromNamespaceAndPath(com.example.agtmod.ExampleMod.MODID, "item/misc/cosmic_" + i));
                CosmicBeamShader.COSMIC_UVS[i * 4] = sprite.getU0();
                CosmicBeamShader.COSMIC_UVS[i * 4 + 1] = sprite.getV0();
                CosmicBeamShader.COSMIC_UVS[i * 4 + 2] = sprite.getU1();
                CosmicBeamShader.COSMIC_UVS[i * 4 + 3] = sprite.getV1();
            }
            cosmicUVs.set(CosmicBeamShader.COSMIC_UVS);
        }
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (!Minecraft.getInstance().isPaused() && event.phase == TickEvent.Phase.END) {
            ++renderTime;
        }
    }

    @SubscribeEvent
    public static void renderTick(TickEvent.RenderTickEvent event) {
        if (!Minecraft.getInstance().isPaused() && event.phase == TickEvent.Phase.START) {
            renderFrame = event.renderTickTime;
        }
    }
}
