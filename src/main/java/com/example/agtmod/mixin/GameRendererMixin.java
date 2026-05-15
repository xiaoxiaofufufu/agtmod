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
 * 星穹延后绘制仍挂在 {@link GameRenderer#renderLevel}；花屏 PostChain 挂在 {@link GameRenderer#render} 末尾，
 * 以便采样已含 HUD、背包、暂停菜单等全部 GUI 的 {@code minecraft:main} 画面。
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
    }

    @Inject(method = "render(FJZ)V", at = @At("RETURN"))
    private void agtmod$afterFullFrame(float partialTick, long finishTimeNano, boolean renderLevel, CallbackInfo ci) {
        PostProcessingShaders.INSTANCE.dispatchPostEffects(partialTick);
    }
}
