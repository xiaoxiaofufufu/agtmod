package com.example.agtmod.mixin;

import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Embeddium/Sodium 等往往直接走 {@link ModelBlockRenderer}，不经 {@link net.minecraft.client.renderer.block.BlockRenderDispatcher#renderBatched}。
 */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {

    private static boolean agtmod$hideStarFlatTerrain(BlockAndTintGetter getter) {
        return getter instanceof ClientLevel level && ModDimensions.isStarFlat(level.dimension());
    }

    @Inject(
            method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$skipTesselateBlock(
            BlockAndTintGetter getter,
            BakedModel model,
            BlockState state,
            BlockPos pos,
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean cull,
            RandomSource random,
            long seed,
            int overlay,
            CallbackInfo ci
    ) {
        if (agtmod$hideStarFlatTerrain(getter)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "tesselateWithAO(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$skipTesselateWithAO(
            BlockAndTintGetter getter,
            BakedModel model,
            BlockState state,
            BlockPos pos,
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean cull,
            RandomSource random,
            long seed,
            int overlay,
            CallbackInfo ci
    ) {
        if (agtmod$hideStarFlatTerrain(getter)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "tesselateWithoutAO(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$skipTesselateWithoutAO(
            BlockAndTintGetter getter,
            BakedModel model,
            BlockState state,
            BlockPos pos,
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean cull,
            RandomSource random,
            long seed,
            int overlay,
            CallbackInfo ci
    ) {
        if (agtmod$hideStarFlatTerrain(getter)) {
            ci.cancel();
        }
    }
}
