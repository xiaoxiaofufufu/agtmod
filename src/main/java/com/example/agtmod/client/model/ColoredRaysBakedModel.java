package com.example.agtmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.List;

public class ColoredRaysBakedModel implements BakedModel {

    private static final RenderType RAY_RENDER_TYPE = RenderType.lightning();

    private final BakedModel wrapped;
    private final int rayCount;
    private final float rayLength;
    private final float rotationSpeed;

    public ColoredRaysBakedModel(BakedModel wrapped, int rayCount, float rayLength, float rotationSpeed) {
        this.wrapped = wrapped;
        this.rayCount = rayCount;
        this.rayLength = rayLength;
        this.rotationSpeed = rotationSpeed;
    }

    public void renderItem(ItemStack stack, ItemDisplayContext transformType, PoseStack pStack,
                           MultiBufferSource source, int light, int overlay) {


        BakedModel model = wrapped.getOverrides().resolve(wrapped, stack, null, null, 0);
        pStack.pushPose();
        pStack.translate(0.11D, 0.08D, 0.0D);
        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (BakedModel bakedModel : model.getRenderPasses(stack, true)) {
            for (RenderType rendertype : bakedModel.getRenderTypes(stack, true)) {
                itemRenderer.renderModelLists(bakedModel, stack, light, overlay, pStack, source.getBuffer(rendertype));
            }
        }
        pStack.popPose();
        if (source instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch();
        }

        if(transformType == ItemDisplayContext.GUI || transformType == ItemDisplayContext.FIXED) {
            pStack.pushPose();
            pStack.translate(0.0D, 0.0D, -0.5D);
            float angle = (System.currentTimeMillis() % 100000) * rotationSpeed / 1000.0f;
            VertexConsumer vc = source.getBuffer(RAY_RENDER_TYPE);
            Matrix4f mat = pStack.last().pose();

            float cx = 0.5f;
            float cy = 0.5f;
            float innerR = 0.08f;
            float outerR = 1.0f;
            float innerHalfW = 0.06f;
            float outerHalfW = 0.20f;
            float z = 0.0f;
            int innerAlpha = 180;
            int outerAlpha = 10;

            for (int i = 0; i < rayCount; i++) {
                float beamAngle = angle + 360.0f / rayCount * i;
                float rad = beamAngle * Mth.DEG_TO_RAD;
                float cos = Mth.cos(rad);
                float sin = Mth.sin(rad);

                float inPx = -sin * innerHalfW;
                float inPy = cos * innerHalfW;
                float outPx = -sin * outerHalfW;
                float outPy = cos * outerHalfW;

                float x0 = cx + cos * innerR + inPx;
                float y0 = cy + sin * innerR + inPy;
                float x1 = cx + cos * innerR - inPx;
                float y1 = cy + sin * innerR - inPy;
                float x2 = cx + cos * outerR - outPx;
                float y2 = cy + sin * outerR - outPy;
                float x3 = cx + cos * outerR + outPx;
                float y3 = cy + sin * outerR + outPy;


                int r = 0x56;
                int g = 0x58;
                int b = 0x84;

                vertex(vc, mat, x0, y0, z, r, g, b, innerAlpha);
                vertex(vc, mat, x1, y1, z, r, g, b, innerAlpha);
                vertex(vc, mat, x2, y2, z, r, g, b, outerAlpha);
                vertex(vc, mat, x3, y3, z, r, g, b, outerAlpha);
            }
            pStack.popPose();
        }
    }

    private static void vertex(VertexConsumer vc, Matrix4f mat, float x, float y, float z,
                               int r, int g, int b, int a) {
        vc.vertex(mat, x, y, z).color(r, g, b, a).endVertex();
    }

    private static int hsvToRgb(float h, float s, float v) {
        int hi = (int) (h * 6) % 6;
        float f = h * 6 - hi;
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);
        return switch (hi) {
            case 0 -> ((int) (v * 255) << 16) | ((int) (t * 255) << 8) | (int) (p * 255);
            case 1 -> ((int) (q * 255) << 16) | ((int) (v * 255) << 8) | (int) (p * 255);
            case 2 -> ((int) (p * 255) << 16) | ((int) (v * 255) << 8) | (int) (t * 255);
            case 3 -> ((int) (p * 255) << 16) | ((int) (q * 255) << 8) | (int) (v * 255);
            case 4 -> ((int) (t * 255) << 16) | ((int) (p * 255) << 8) | (int) (v * 255);
            case 5 -> ((int) (v * 255) << 16) | ((int) (p * 255) << 8) | (int) (q * 255);
            default -> 0xFFFFFF;
        };
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
        return wrapped.getQuads(state, side, rand);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return wrapped.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return wrapped.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return wrapped.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon() {
        return wrapped.getParticleIcon();
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon(@NotNull ModelData data) {
        return wrapped.getParticleIcon(data);
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return wrapped.getOverrides();
    }
}
