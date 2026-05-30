package com.example.agtmod.client.renderer;

import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.example.agtmod.client.shader.MirrorShaders;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class TheoremPedestalRenderer implements BlockEntityRenderer<TheoremPedestalBlockEntity> {

    private static final float EXT = 0.002F;

    public TheoremPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TheoremPedestalBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
//        renderFrostedGlass(be, buffer, poseStack);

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

    private static void renderFrostedGlass(TheoremPedestalBlockEntity be, MultiBufferSource buffer,
                                           PoseStack poseStack) {
        if (!MirrorShaders.isReady()) return;

        poseStack.pushPose();

        VertexConsumer vc = buffer.getBuffer(MirrorShaders.FROSTED_GLASS);
        Matrix4f mat = poseStack.last().pose();

        float bx = -EXT, by = -EXT, bz = -EXT;
        float sx = 1 + EXT, sy = 1 + EXT, sz = 1 + EXT;

        emitQuad(vc, mat, bx, by, bz, sx, by, bz, sx, sy, bz, bx, sy, bz, 0, 0, -1);
        emitQuad(vc, mat, bx, by, sz, sx, by, sz, sx, sy, sz, bx, sy, sz, 0, 0, 1);
        emitQuad(vc, mat, sx, by, bz, sx, by, sz, sx, sy, sz, sx, sy, bz, 1, 0, 0);
        emitQuad(vc, mat, bx, by, bz, bx, by, sz, bx, sy, sz, bx, sy, bz, -1, 0, 0);
        emitQuad(vc, mat, bx, sy, sz, sx, sy, sz, sx, sy, bz, bx, sy, bz, 0, 1, 0);
        emitQuad(vc, mat, sx, by, bz, bx, by, bz, bx, by, sz, sx, by, sz, 0, -1, 0);

        poseStack.popPose();

        if (buffer instanceof MultiBufferSource.BufferSource bs) {
            MirrorShaders.captureFrame();
            MirrorShaders.applyUniforms();
            bs.endBatch(MirrorShaders.FROSTED_GLASS);
        }
    }

    private static void emitQuad(VertexConsumer vc, Matrix4f mat,
                                  float x0, float y0, float z0,
                                  float x1, float y1, float z1,
                                  float x2, float y2, float z2,
                                  float x3, float y3, float z3,
                                  float nx, float ny, float nz) {
        int r = (int) ((nx * 0.5F + 0.5F) * 255.0F);
        int g = (int) ((ny * 0.5F + 0.5F) * 255.0F);
        int b = (int) ((nz * 0.5F + 0.5F) * 255.0F);
        int color = (255 << 24) | (b << 16) | (g << 8) | r;
        vc.vertex(mat, x0, y0, z0).color(color).endVertex();
        vc.vertex(mat, x1, y1, z1).color(color).endVertex();
        vc.vertex(mat, x2, y2, z2).color(color).endVertex();
        vc.vertex(mat, x3, y3, z3).color(color).endVertex();
    }
}
