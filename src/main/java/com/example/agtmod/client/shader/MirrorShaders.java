package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.example.agtmod.client.shader.cc.CCUniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

public final class MirrorShaders {

    public static CCShaderInstance shader;
    public static CCUniform screenSizeUniform;
    public static CCUniform projViewMatUniform;
    public static CCUniform invProjViewMatUniform;
    public static CCUniform cameraPosUniform;

    private static final Matrix4f viewMatrix = new Matrix4f();
    private static final Matrix4f projViewMat = new Matrix4f();
    private static final Matrix4f invProjViewMat = new Matrix4f();
    private static final float[] cameraPos = new float[]{0, 0, 0};
    private static final float[] screenSize = new float[]{1920, 1080};

    public static final RenderType MIRROR_SSR = RenderType.create(
            ExampleMod.MODID + ":mirror_ssr",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
                    .setTextureState(ShardAccess.MIRROR_TEXTURE)
                    .setTransparencyState(new RenderStateShard.TransparencyStateShard(
                            "mirror_transparency",
                            RenderSystem::enableBlend,
                            RenderSystem::disableBlend))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    private MirrorShaders() {}

    public static boolean isReady() {
        return shader != null && screenSizeUniform != null
                && projViewMatUniform != null && invProjViewMatUniform != null
                && cameraPosUniform != null;
    }

    public static void setViewMatrix(Matrix4f view) {
        viewMatrix.set(view);
    }

    public static void onRegisterShaders(RegisterShadersEvent event) {
        event.registerShader(
                CCShaderInstance.create(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "mirror"),
                        DefaultVertexFormat.POSITION_COLOR
                ),
                s -> {
                    shader = (CCShaderInstance) s;
                    screenSizeUniform = shader.getUniform("ScreenSize");
                    projViewMatUniform = shader.getUniform("ProjViewMat");
                    invProjViewMatUniform = shader.getUniform("InvProjViewMat");
                    cameraPosUniform = shader.getUniform("CameraPos");
                    shader.onApply(MirrorShaders::applyUniforms);
                }
        );
    }

    public static void applyUniforms() {
        if (!isReady()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return;

        var target = mc.getMainRenderTarget();
        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        RenderSystem.setShaderTexture(1, target.getDepthTextureId());

        int w = mc.getWindow().getWidth();
        int h = mc.getWindow().getHeight();
        screenSize[0] = w;
        screenSize[1] = h;
        screenSizeUniform.set(screenSize[0], screenSize[1]);

        Matrix4f proj = RenderSystem.getProjectionMatrix();
        proj.mul(viewMatrix, projViewMat);
        invProjViewMat.set(projViewMat).invert();
        projViewMatUniform.set(projViewMat);
        invProjViewMatUniform.set(invProjViewMat);

        var cam = mc.gameRenderer.getMainCamera();
        cameraPos[0] = (float) cam.getPosition().x;
        cameraPos[1] = (float) cam.getPosition().y;
        cameraPos[2] = (float) cam.getPosition().z;
        cameraPosUniform.set(cameraPos[0], cameraPos[1], cameraPos[2]);
    }

    private static final class ShardAccess extends RenderStateShard {
        static final EmptyTextureStateShard MIRROR_TEXTURE = new EmptyTextureStateShard(() -> {
            var target = Minecraft.getInstance().getMainRenderTarget();
            RenderSystem.setShaderTexture(0, target.getColorTextureId());
            RenderSystem.setShaderTexture(1, target.getDepthTextureId());
        }, () -> {
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        });

        private ShardAccess(String name, Runnable setup, Runnable clear) {
            super(name, setup, clear);
            throw new AssertionError();
        }
    }
}
