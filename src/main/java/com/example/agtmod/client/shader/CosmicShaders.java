package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.example.agtmod.client.shader.cc.CCUniform;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CosmicShaders {
    public static final float[] COSMIC_UVS = new float[40];
    public static boolean inventoryRender = false;
    public static int renderTime;
    public static float tick;
    public static float renderFrame;
    public static CCShaderInstance cosmicShader;
    public static CCUniform cosmicTime;
    public static CCUniform cosmicYaw;
    public static CCUniform cosmicPitch;
    public static CCUniform cosmicExternalScale;
    public static CCUniform cosmicOpacity;
    public static CCUniform cosmicUVs;

    public static final RenderType COSMIC_RENDER_TYPE = RenderType.create(
            ExampleMod.MODID + ":cosmic",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            2097152,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> cosmicShader))
                    .setDepthTestState(AccessUtils.EQUAL_DEPTH_TEST)
                    .setLightmapState(AccessUtils.LIGHT_MAP)
                    .setTransparencyState(AccessUtils.TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(AccessUtils.BLOCK_SHEET_MIPPED)
                    .createCompositeState(true)
    );

    private CosmicShaders() {
    }

    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    CCShaderInstance.create(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "cosmic"),
                            DefaultVertexFormat.BLOCK
                    ),
                    e -> {
                        cosmicShader = (CCShaderInstance) e;
                        cosmicTime = cosmicShader.getUniform("time");
                        cosmicYaw = cosmicShader.getUniform("yaw");
                        cosmicPitch = cosmicShader.getUniform("pitch");
                        cosmicExternalScale = cosmicShader.getUniform("externalScale");
                        cosmicOpacity = cosmicShader.getUniform("opacity");
                        cosmicUVs = cosmicShader.getUniform("cosmicuvs");
                        if (cosmicTime != null) {
                            cosmicTime.set((float) renderTime + renderFrame);
                        }
                        cosmicShader.onApply(() -> {
                            if (cosmicTime != null) cosmicTime.set((float) renderTime + renderFrame);
                        });
                        // #region agent log
                        debugLog("run-7", "H7", "cosmic-shader-register-success", "{\"ok\":true}");
                        // #endregion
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
            // #region agent log
            debugLog(
                    "run-7",
                    "H7",
                    "cosmic-shader-register-failed",
                    "{\"type\":\"" + t.getClass().getName() + "\",\"msg\":\"" + String.valueOf(t.getMessage()).replace("\"", "\\\"")
                            + "\",\"causeType\":\"" + (t.getCause() == null ? "" : t.getCause().getClass().getName())
                            + "\",\"causeMsg\":\"" + (t.getCause() == null ? "" : String.valueOf(t.getCause().getMessage()).replace("\"", "\\\"")) + "\"}"
            );
            // #endregion
        }
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (!Minecraft.getInstance().isPaused() && event.phase == TickEvent.Phase.END) {
            ++renderTime;
            tick += 1F;
            if (tick >= 720.0f) tick = 0.0F;
        }
    }

    @SubscribeEvent
    public static void renderTick(TickEvent.RenderTickEvent event) {
        if (!Minecraft.getInstance().isPaused() && event.phase == TickEvent.Phase.START) {
            renderFrame = event.renderTickTime;
        }
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void drawScreenPre(ScreenEvent.Render.Pre e) {
        inventoryRender = true;
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void drawScreenPost(ScreenEvent.Render.Post e) {
        inventoryRender = false;
    }

    private static void debugLog(String runId, String hypothesisId, String message, String dataJson) {
        try {
            String line = "{\"sessionId\":\"e1e40a\",\"runId\":\"" + runId + "\",\"hypothesisId\":\"" + hypothesisId
                    + "\",\"location\":\"CosmicShaders\",\"message\":\"" + message + "\",\"data\":" + dataJson
                    + ",\"timestamp\":" + System.currentTimeMillis() + "}\n";
            Files.writeString(Path.of("e:/mcforgeenv/agtmod/debug-e1e40a.log"), line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }
}
