package com.example.agtmod.client.sphere;



import com.example.agtmod.client.dimension.StarFlatDimensionRendering;

import com.example.agtmod.client.ray.GeometricRayRenderer;

import com.example.agtmod.client.ray.MathRayEffect;
import com.example.agtmod.client.ray.MathRayEffectManager;
import com.example.agtmod.client.shader.StarSphereShaders;

import net.minecraft.client.Camera;

import net.minecraft.client.Minecraft;

import net.minecraft.client.multiplayer.ClientLevel;

import net.minecraft.client.renderer.MultiBufferSource;

import net.minecraftforge.client.event.RenderLevelStageEvent;





public final class StarSphereDeferredPass {

    private static boolean pending;

    private static boolean pendingStarEffects;

    private static boolean pendingMathRay;

    private static Camera capturedCamera;

    private static ClientLevel capturedLevel;



    private StarSphereDeferredPass() {}





    public static void onRenderLevelHead() {

        pending = false;

        pendingStarEffects = false;

        pendingMathRay = false;

        capturedCamera = null;

        capturedLevel = null;

    }





    public static boolean captureForDeferredEnd(RenderLevelStageEvent event) {

        if (!ShaderPackCompat.isShaderPackInUse()) {

            return false;

        }

        Minecraft mc = Minecraft.getInstance();

        if (!(mc.level instanceof ClientLevel)) {

            return false;

        }

        ClientLevel level = (ClientLevel) mc.level;



        boolean hasMathRay = hasActiveMathRay();

        boolean hasStar = StarSphereShaders.starSphereShader != null

                && (StarSphereWorldRenderer.hasVisibleStarSphere(level, event.getPartialTick())

                || StarFlatDimensionRendering.shouldRenderSky(level));



        if (!hasMathRay && !hasStar) {

            return false;

        }



        pending = true;

        pendingStarEffects = hasStar;

        pendingMathRay = hasMathRay;

        capturedCamera = event.getCamera();

        capturedLevel = level;

        return true;

    }



    private static boolean hasActiveMathRay() {

        for (MathRayEffect ignored : MathRayEffectManager.INSTANCE.effects()) {

            return true;

        }

        return false;

    }



    /** 在 {@code GameRenderer#renderLevel} RETURN 处调用。 */

    public static void flushAfterRenderLevel(float partialTick) {

        if (!pending || capturedCamera == null || capturedLevel == null) {

            onRenderLevelHead();

            return;

        }



        boolean drawStar = pendingStarEffects;

        boolean drawRay = pendingMathRay;

        Camera cam = capturedCamera;

        ClientLevel level = capturedLevel;

        onRenderLevelHead();



        Minecraft mc = Minecraft.getInstance();

        if (mc.level != level) {

            return;

        }



        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();

        if (drawStar) {

            StarSphereWorldRenderer.renderLevelEffects(buffer, partialTick, cam, level);

            StarFlatDimensionRendering.render(buffer, partialTick, cam, level);

        }

        if (drawRay) {
            GeometricRayRenderer.render(buffer, partialTick, cam, level);
        }

    }

}


