package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.example.agtmod.client.shader.cc.CCUniform;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 球面星空：片段着色器按屏幕像素反投影得到世界视线（与 Shadertoy 全屏 ray 一致），水平/俯仰均与世界钉死。
 */
public final class StarSphereShaders {
    public static CCShaderInstance starSphereShader;
    public static CCUniform starTimeUniform;
    public static CCUniform starResolutionUniform;
    public static CCUniform invViewRotUniform;
    public static CCUniform inverseProjUniform;
    public static CCUniform screenSizeUniform;

    private static float lastStarTime;
    private static final Matrix3f invViewRot = new Matrix3f();
    private static final Matrix4f inverseProjScratch = new Matrix4f();
    private static final float STAR_RESOLUTION = 1080f;

    public static final RenderType STAR_SPHERE_RENDER_TYPE = RenderType.create(
            ExampleMod.MODID + ":star_sphere",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            786432,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> starSphereShader))
                    .setTransparencyState(AccessUtils.NO_TRANSPARENCY)
                    .setDepthTestState(AccessUtils.LEQUAL_DEPTH_TEST)
                    .setCullState(AccessUtils.NO_CULL)
                    .createCompositeState(false)
    );

    private StarSphereShaders() {}

    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    CCShaderInstance.create(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "star_sphere"),
                            DefaultVertexFormat.POSITION_COLOR
                    ),
                    shader -> {
                        starSphereShader = (CCShaderInstance) shader;
                        starTimeUniform = starSphereShader.getUniform("StarTime");
                        starResolutionUniform = starSphereShader.getUniform("StarResolution");
                        invViewRotUniform = starSphereShader.getUniform("InvViewRot");
                        inverseProjUniform = starSphereShader.getUniform("InverseProjMat");
                        screenSizeUniform = starSphereShader.getUniform("ScreenSize");
                        if (starResolutionUniform != null) {
                            starResolutionUniform.set(STAR_RESOLUTION);
                        }
                        starSphereShader.onApply(() -> {
                            if (starTimeUniform != null) {
                                starTimeUniform.set(lastStarTime);
                            }
                            if (starResolutionUniform != null) {
                                starResolutionUniform.set(STAR_RESOLUTION);
                            }
                            if (invViewRotUniform != null) {
                                invViewRotUniform.set(invViewRot);
                            }
                            if (inverseProjUniform != null) {
                                inverseProjScratch.set(RenderSystem.getProjectionMatrix()).invert();
                                inverseProjUniform.set(inverseProjScratch);
                            }
                            if (screenSizeUniform != null) {
                                Minecraft mc = Minecraft.getInstance();
                                if (mc != null && mc.getWindow() != null) {
                                    var win = mc.getWindow();
                                    screenSizeUniform.set((float) win.getWidth(), (float) win.getHeight());
                                }
                            }
                        });
                    }
            );
        } catch (Throwable t) {
            starSphereShader = null;
            starTimeUniform = null;
            starResolutionUniform = null;
            invViewRotUniform = null;
            inverseProjUniform = null;
            screenSizeUniform = null;
        }
    }

    /** 每帧在绘制球面前调用，驱动 Stars 微动效果 */
    public static void updateAnimationTime(float gameTimeTicks) {
        lastStarTime = gameTimeTicks;
    }

    /**
     * 相机定向矩阵（世界 ← 相机局部）：片段里把反投影得到的眼睛空间射线转到世界方向。
     */
    public static void setInvViewRot(Matrix3f worldFromCameraRotation) {
        invViewRot.set(worldFromCameraRotation);
    }
}
