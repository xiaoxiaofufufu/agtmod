package com.example.agtmod.client.ray;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/**
 * 主射线圆柱：勿用 {@link RenderType#lightning()}（闪电管线带加法混合，黑色也会显得发灰）。
 * 使用 {@link GameRenderer#getPositionColorShader} + 半透明混合，顶点 alpha 由 {@link GeometricRayRenderer} 控制。
 */
public final class MathRayRenderTypes {

    public static final RenderType MATH_RAY_BEAM_SOLID = RenderType.create(
            ExampleMod.MODID + ":math_ray_beam",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(AccessUtils.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(AccessUtils.LEQUAL_DEPTH_TEST)
                    .setCullState(AccessUtils.NO_CULL)
                    .createCompositeState(false)
    );

    private MathRayRenderTypes() {}
}
