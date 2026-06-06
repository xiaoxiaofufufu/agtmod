package com.example.agtmod.mixin;

import com.example.agtmod.client.post.PostProcessingShaders;
import com.example.agtmod.client.sphere.StarSphereDeferredPass;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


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
    }

    @Inject(method = "render(FJZ)V", at = @At("RETURN"))
    private void agtmod$afterFullFrame(float partialTick, long finishTimeNano, boolean renderLevel, CallbackInfo ci) {
        PostProcessingShaders.INSTANCE.dispatchPostEffects(partialTick);
    }
}
