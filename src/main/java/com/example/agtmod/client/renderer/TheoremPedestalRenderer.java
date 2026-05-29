package com.example.agtmod.client.renderer;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.example.agtmod.client.shader.MirrorShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class TheoremPedestalRenderer implements BlockEntityRenderer<TheoremPedestalBlockEntity> {

    private static final float EXT = 0.002F;

    private static final RenderType GLASS_BASE = RenderType.create(
            ExampleMod.MODID + ":mirror_glass_base",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            256, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(
                            GameRenderer::getPositionColorTexLightmapShader))
                    .setTextureState(new RenderStateShard.TextureStateShard(
                            InventoryMenu.BLOCK_ATLAS, false, false))
                    .setTransparencyState(new RenderStateShard.TransparencyStateShard(
                            "translucent_transparency",
                            RenderSystem::enableBlend,
                            RenderSystem::disableBlend))
                    .setLightmapState(new RenderStateShard.LightmapStateShard(true))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    public TheoremPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TheoremPedestalBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
//        renderGlassBase(be.getBlockPos(), buffer);

        renderMirror(be, buffer, poseStack);
        ItemStack stack = be.getItem();
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 1.1, 0.5);

        long time = be.getLevel() != null ? be.getLevel().getGameTime() : 0;
        float angle = (time + partialTick) * 2.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.scale(0.5F, 0.5F, 0.5F);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack, ItemDisplayContext.GROUND,
                packedLight, packedOverlay, poseStack, buffer, be.getLevel(), 0);

        poseStack.popPose();

    }

    private static void renderMirror(TheoremPedestalBlockEntity be, MultiBufferSource buffer,PoseStack poseStack) {
        if (!MirrorShaders.isReady()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Camera camera = mc.gameRenderer.getMainCamera();

        PoseStack viewPose = new PoseStack();
        viewPose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        viewPose.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        viewPose.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f viewMat = viewPose.last().pose();
        MirrorShaders.setViewMatrix(viewMat);

        var modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushPose();
        modelViewStack.setIdentity();

        VertexConsumer vc = buffer.getBuffer(MirrorShaders.MIRROR_SSR);

        BlockPos bp = be.getBlockPos();
        float bx = bp.getX() - EXT, by = bp.getY() - EXT, bz = bp.getZ() - EXT;
        float sx = bp.getX() + 1 + EXT, sy = bp.getY() + 1 + EXT, sz = bp.getZ() + 1 + EXT;

        emitQuad(vc, viewMat, bx,by,bz,  sx,by,bz,  sx,sy,bz,  bx,sy,bz,   0,0,-1);
        emitQuad(vc, viewMat, bx,by,sz,  sx,by,sz,  sx,sy,sz,  bx,sy,sz,   0,0,1);
        emitQuad(vc, viewMat, sx,by,bz,  sx,by,sz,  sx,sy,sz,  sx,sy,bz,   1,0,0);
        emitQuad(vc, viewMat, bx,by,bz,  bx,by,sz,  bx,sy,sz,  bx,sy,bz,  -1,0,0);
        emitQuad(vc, viewMat, bx,sy,sz,  sx,sy,sz,  sx,sy,bz,  bx,sy,bz,   0,1,0);
        emitQuad(vc, viewMat, sx,by,bz,  bx,by,bz,  bx,by,sz,  sx,by,sz,   0,-1,0);

        if (buffer instanceof MultiBufferSource.BufferSource bs) {
            MirrorShaders.applyUniforms();
            bs.endBatch(MirrorShaders.MIRROR_SSR);
        }

        modelViewStack.popPose();

    }

    private static void renderGlassBase(BlockPos bp, MultiBufferSource buffer) {
        Minecraft mc = Minecraft.getInstance();
        TextureAtlasSprite sprite = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ResourceLocation.withDefaultNamespace("block/glass"));
        float u0 = sprite.getU0(), v0 = sprite.getV0();
        float u1 = sprite.getU1(), v1 = sprite.getV1();

        Camera camera = mc.gameRenderer.getMainCamera();
        PoseStack viewPose = new PoseStack();
        viewPose.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        viewPose.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        viewPose.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f mat = viewPose.last().pose();

        VertexConsumer vc = buffer.getBuffer(GLASS_BASE);

        int light = LevelRenderer.getLightColor(mc.level, bp);
        int alpha = 80;

        float bx = bp.getX(), by = bp.getY(), bz = bp.getZ();
        float sx = bx + 1, sy = by + 1, sz = bz + 1;

        vertexGlass(vc, mat, bx, by, bz, u0, v1, light, alpha,  0, 0, -1);
        vertexGlass(vc, mat, sx, by, bz, u1, v1, light, alpha,  0, 0, -1);
        vertexGlass(vc, mat, sx, sy, bz, u1, v0, light, alpha,  0, 0, -1);
        vertexGlass(vc, mat, bx, sy, bz, u0, v0, light, alpha,  0, 0, -1);

        vertexGlass(vc, mat, bx, by, sz, u1, v1, light, alpha,  0, 0, 1);
        vertexGlass(vc, mat, bx, sy, sz, u1, v0, light, alpha,  0, 0, 1);
        vertexGlass(vc, mat, sx, sy, sz, u0, v0, light, alpha,  0, 0, 1);
        vertexGlass(vc, mat, sx, by, sz, u0, v1, light, alpha,  0, 0, 1);

        vertexGlass(vc, mat, bx, by, bz, u0, v1, light, alpha, -1, 0, 0);
        vertexGlass(vc, mat, bx, sy, bz, u0, v0, light, alpha, -1, 0, 0);
        vertexGlass(vc, mat, bx, sy, sz, u1, v0, light, alpha, -1, 0, 0);
        vertexGlass(vc, mat, bx, by, sz, u1, v1, light, alpha, -1, 0, 0);

        vertexGlass(vc, mat, sx, by, bz, u1, v1, light, alpha,  1, 0, 0);
        vertexGlass(vc, mat, sx, by, sz, u0, v1, light, alpha,  1, 0, 0);
        vertexGlass(vc, mat, sx, sy, sz, u0, v0, light, alpha,  1, 0, 0);
        vertexGlass(vc, mat, sx, sy, bz, u1, v0, light, alpha,  1, 0, 0);

        vertexGlass(vc, mat, bx, by, bz, u0, v1, light, alpha,  0, -1, 0);
        vertexGlass(vc, mat, bx, by, sz, u0, v0, light, alpha,  0, -1, 0);
        vertexGlass(vc, mat, sx, by, sz, u1, v0, light, alpha,  0, -1, 0);
        vertexGlass(vc, mat, sx, by, bz, u1, v1, light, alpha,  0, -1, 0);

        vertexGlass(vc, mat, bx, sy, sz, u0, v0, light, alpha,  0, 1, 0);
        vertexGlass(vc, mat, bx, sy, bz, u0, v1, light, alpha,  0, 1, 0);
        vertexGlass(vc, mat, sx, sy, bz, u1, v1, light, alpha,  0, 1, 0);
        vertexGlass(vc, mat, sx, sy, sz, u1, v0, light, alpha,  0, 1, 0);
    }

    private static void vertexGlass(VertexConsumer vc, Matrix4f mat,
                                     float x, float y, float z,
                                     float u, float v, int light, int alpha,
                                     float nx, float ny, float nz) {
        vc.vertex(mat, x, y, z)
                .color(255, 255, 255, alpha)
                .uv(u, v)
                .uv2(light)
                .normal(nx, ny, nz)
                .endVertex();
    }

    private static void emitQuad(VertexConsumer vc, Matrix4f mat,
                                  float x0, float y0, float z0,
                                  float x1, float y1, float z1,
                                  float x2, float y2, float z2,
                                  float x3, float y3, float z3,
                                  float nx, float ny, float nz) {
        int r = (int)((nx * 0.5F + 0.5F) * 255.0F);
        int g = (int)((ny * 0.5F + 0.5F) * 255.0F);
        int b = (int)((nz * 0.5F + 0.5F) * 255.0F);
        int color = (255 << 24) | (b << 16) | (g << 8) | r;
        vc.vertex(mat, x0, y0, z0).color(color).endVertex();
        vc.vertex(mat, x1, y1, z1).color(color).endVertex();
        vc.vertex(mat, x2, y2, z2).color(color).endVertex();
        vc.vertex(mat, x3, y3, z3).color(color).endVertex();
    }
}
