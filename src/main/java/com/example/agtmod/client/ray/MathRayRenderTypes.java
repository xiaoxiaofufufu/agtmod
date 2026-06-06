package com.example.agtmod.client.ray;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.CosmicBeamShader;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;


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


    public static final RenderType MATH_RAY_COSMIC = RenderType.create(
            ExampleMod.MODID + ":math_ray_cosmic",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> {
                        var shader = CosmicBeamShader.getShader();
                        return shader != null ? shader : GameRenderer.getPositionColorShader();
                    }))
                    .setDepthTestState(AccessUtils.LEQUAL_DEPTH_TEST)
                    .setTransparencyState(AccessUtils.TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(AccessUtils.BLOCK_SHEET_MIPPED)
                    .setCullState(AccessUtils.NO_CULL)
                    .createCompositeState(true)
    );

    private MathRayRenderTypes() {}
}
