package com.example.agtmod.client.sphere;

import com.example.agtmod.client.dimension.StarFlatDimensionRendering;
import com.example.agtmod.client.ray.GeometricRayRenderer;
import com.example.agtmod.ExampleMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class StarSphereClientEvents {
    private StarSphereClientEvents() {}

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level instanceof ClientLevel)) {
            return;
        }
        ClientLevel level = (ClientLevel) mc.level;
        // 光影包启用时：此处仅记录上下文，在 GameRenderer#renderLevel 返回后再画（见 StarSphereDeferredPass + GameRendererMixin）
        if (StarSphereDeferredPass.captureForDeferredEnd(event)) {
            return;
        }
        var buffer = mc.renderBuffers().bufferSource();
        // 自建模型矩阵（仅 -camera）；每个星穹单独 endBatch 并设置球心 uniform（见 StarSphereWorldRenderer）
        StarSphereWorldRenderer.renderLevelEffects(buffer, event.getPartialTick(), event.getCamera(), level);
        StarFlatDimensionRendering.render(buffer, event.getPartialTick(), event.getCamera(), level);
        GeometricRayRenderer.render(buffer, event.getPartialTick(), event.getCamera(), level);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            StarSphereEffectManager.INSTANCE.tickCleanup();
        }
    }
}
