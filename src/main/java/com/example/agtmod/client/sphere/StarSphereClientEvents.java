package com.example.agtmod.client.sphere;

import com.example.agtmod.client.dimension.StarFlatDimensionRendering;
import com.example.agtmod.client.footcharm.FootCharmGeometryClient;
import com.example.agtmod.client.footcharm.FootCharmRenderTypes;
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
        var buffer = mc.renderBuffers().bufferSource();
        // 光影包启用时：星穹等延后到 GameRenderer#renderLevel 末尾（见 StarSphereDeferredPass）；足部饰品几何体每帧在此绘制
        if (!StarSphereDeferredPass.captureForDeferredEnd(event)) {
            // 自建模型矩阵（仅 -camera）；每个星穹单独 endBatch 并设置球心 uniform（见 StarSphereWorldRenderer）
            StarSphereWorldRenderer.renderLevelEffects(buffer, event.getPartialTick(), event.getCamera(), level);
            StarFlatDimensionRendering.render(buffer, event.getPartialTick(), event.getCamera(), level);
            GeometricRayRenderer.render(buffer, event.getPartialTick(), event.getCamera(), level);
        }
        var footCharmBuffer = buffer.getBuffer(FootCharmRenderTypes.FOOT_CHARM_GEOMETRY);
        FootCharmGeometryClient.render(event.getCamera(), event.getPartialTick(), footCharmBuffer);
        buffer.endBatch(FootCharmRenderTypes.FOOT_CHARM_GEOMETRY);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            StarSphereEffectManager.INSTANCE.tickCleanup();
            FootCharmGeometryClient.tick();
        }
    }
}
