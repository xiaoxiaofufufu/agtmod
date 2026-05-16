package com.example.agtmod.client.footcharm;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/**
 * 足部饰品几何：{@link VertexFormat.Mode#QUADS} 直接绘制窄条带四边形，闭合折线在顶点斜接。
 */
public final class FootCharmRenderTypes {

    public static final RenderType FOOT_CHARM_GEOMETRY =
            RenderType.create(
                    ExampleMod.MODID + ":foot_charm_geometry",
                    DefaultVertexFormat.POSITION_COLOR,
                    VertexFormat.Mode.QUADS,
                    12288,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                            .setTransparencyState(AccessUtils.TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(AccessUtils.LEQUAL_DEPTH_TEST)
                            .setCullState(AccessUtils.NO_CULL)
                            .setWriteMaskState(AccessUtils.COLOR_WRITE)
                            .createCompositeState(false));

    private FootCharmRenderTypes() {}
}
