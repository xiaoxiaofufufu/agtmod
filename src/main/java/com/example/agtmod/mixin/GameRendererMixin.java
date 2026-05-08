package com.example.agtmod.mixin;

import com.example.agtmod.client.post.PostProcessingShaders;
import com.example.agtmod.client.sphere.StarSphereDeferredPass;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@link GameRenderer#renderLevel} 完成<strong>之后</strong>执行 PostChain，与关卡绘制同一帧、同一 partialTick，
 * 避免仅靠 {@link com.mojang.blaze3d.pipeline.RenderTarget#blitToScreen} 时出现的视角/画面不同步。
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(
            method = "renderLevel(FJLcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("HEAD"))
    private void agtmod$beginRenderLevel(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        StarSphereDeferredPass.onRenderLevelHead();
    }

    @Inject(
            method = "renderLevel(FJLcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("RETURN"))
    private void agtmod$afterRenderLevel(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        StarSphereDeferredPass.flushAfterRenderLevel(partialTick);
        PostProcessingShaders.INSTANCE.dispatchPostEffects(partialTick);
    }
}
