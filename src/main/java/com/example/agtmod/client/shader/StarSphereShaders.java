package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.example.agtmod.client.shader.cc.CCUniform;
import com.example.agtmod.util.AccessUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 球面星空：片段按 inverse(Proj×View) 反投影得到世界视线（左右/上下转头均钉在世界）。
 */
public final class StarSphereShaders {
    public static CCShaderInstance starSphereShader;
    public static CCUniform starTimeUniform;
    public static CCUniform starResolutionUniform;
    public static CCUniform invViewProjUniform;
    public static CCUniform cameraPosUniform;
    public static CCUniform screenSizeUniform;

    private static float lastStarTime;
    private static final Matrix4f invViewProjScratch = new Matrix4f();
    private static final Matrix4f viewScratch = new Matrix4f();
    private static final Matrix4f projScratch = new Matrix4f();
    private static final Vector3f cameraPosScratch = new Vector3f();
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
                        invViewProjUniform = starSphereShader.getUniform("InvViewProjMat");
                        cameraPosUniform = starSphereShader.getUniform("CameraPos");
                        screenSizeUniform = starSphereShader.getUniform("ScreenSize");
                        if (starResolutionUniform != null) {
                            starResolutionUniform.set(STAR_RESOLUTION);
                        }
                        starSphereShader.onApply(() -> {
                            Minecraft mc = Minecraft.getInstance();
                            if (mc != null && mc.gameRenderer != null) {
                                setCameraState(mc.gameRenderer.getMainCamera());
                            }
                            if (starTimeUniform != null) {
                                starTimeUniform.set(lastStarTime);
                            }
                            if (starResolutionUniform != null) {
                                starResolutionUniform.set(STAR_RESOLUTION);
                            }
                            if (invViewProjUniform != null) {
                                invViewProjUniform.set(invViewProjScratch);
                            }
                            if (cameraPosUniform != null) {
                                cameraPosUniform.set(cameraPosScratch);
                            }
                            if (screenSizeUniform != null) {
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
            invViewProjUniform = null;
            cameraPosUniform = null;
            screenSizeUniform = null;
        }
    }

    /** 每帧在绘制球面前调用，驱动 Stars 微动效果 */
    public static void updateAnimationTime(float gameTimeTicks) {
        lastStarTime = gameTimeTicks;
    }

    /**
     * 与当前帧相机、投影一致地更新 inverse(Proj×View) 与相机位置（含偏航与俯仰）。
     */
    public static void setCameraState(Camera camera) {
        var pos = camera.getPosition();
        cameraPosScratch.set((float) pos.x, (float) pos.y, (float) pos.z);

        projScratch.set(RenderSystem.getProjectionMatrix());
        viewScratch.identity();
        viewScratch.rotate(camera.rotation().conjugate(new Quaternionf()));
        viewScratch.translate(-cameraPosScratch.x, -cameraPosScratch.y, -cameraPosScratch.z);

        invViewProjScratch.set(projScratch).mul(viewScratch).invert();
    }
}
