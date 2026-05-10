package com.example.agtmod.client.footcharm;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/** 足部饰品周边多彩小几何体：POSITION_COLOR 三角形 + 半透明排序 */
public final class FootCharmRenderTypes {

    public static final RenderType FOOT_CHARM_GEOMETRY = RenderType.create(
            ExampleMod.MODID + ":foot_charm_geometry",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLES,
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

    private FootCharmRenderTypes() {}
}
