package com.example.agtmod.client.renderer;

import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TheoremPedestalRenderer implements BlockEntityRenderer<TheoremPedestalBlockEntity> {

    public TheoremPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TheoremPedestalBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack stack = be.getItem();
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.95, 0.5);

        long time = be.getLevel() != null ? be.getLevel().getGameTime() : 0;
        float angle = (time + partialTick) * 2.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.scale(0.5F, 0.5F, 0.5F);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack, ItemDisplayContext.GROUND,
                packedLight, packedOverlay, poseStack, buffer, be.getLevel(), 0);

        poseStack.popPose();
    }
}
