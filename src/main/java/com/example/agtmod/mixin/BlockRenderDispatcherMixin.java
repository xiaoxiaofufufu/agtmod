package com.example.agtmod.mixin;

import com.example.agtmod.world.dimension.ModDimensions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 星空平坦维度：区块编译走 {@code renderBatched}，此处跳过方块网格输出（碰撞仍在）。
 */
@Mixin(BlockRenderDispatcher.class)
public abstract class BlockRenderDispatcherMixin {

    @Inject(
            method = "renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$hideStarFlatTerrain(
            BlockState state,
            BlockPos pos,
            BlockAndTintGetter getter,
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean cull,
            RandomSource random,
            CallbackInfo ci
    ) {
        if (getter instanceof ClientLevel level && ModDimensions.isStarFlat(level.dimension())) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderLiquid(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$hideStarFlatLiquids(
            BlockPos pos,
            BlockAndTintGetter getter,
            VertexConsumer consumer,
            BlockState blockState,
            FluidState fluidState,
            CallbackInfo ci
    ) {
        if (getter instanceof ClientLevel level && ModDimensions.isStarFlat(level.dimension())) {
            ci.cancel();
        }
    }
}
