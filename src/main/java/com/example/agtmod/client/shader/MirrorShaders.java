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
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL43;

public final class MirrorShaders {

    public static CCShaderInstance shader;
    public static CCUniform screenSizeUniform;

    private static final float[] screenSize = new float[]{1920, 1080};

    private static int prevFrameTexId = -1;
    private static int prevFrameWidth = -1;
    private static int prevFrameHeight = -1;

    public static final RenderType FROSTED_GLASS = RenderType.create(
            ExampleMod.MODID + ":frosted_glass",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
                    .setTextureState(ShardAccess.MIRROR_TEXTURE)
                    .setTransparencyState(new RenderStateShard.TransparencyStateShard(
                            "frosted_glass_blend",
                            RenderSystem::enableBlend,
                            RenderSystem::disableBlend))
                    .setCullState(AccessUtils.NO_CULL)
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    private MirrorShaders() {}

    public static boolean isReady() {
        return shader != null;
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
                }
        );
    }

    public static void captureFrame() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return;
        var target = mc.getMainRenderTarget();
        int w = target.width;
        int h = target.height;
        if (w <= 0 || h <= 0) return;

        if (prevFrameTexId == -1 || prevFrameWidth != w || prevFrameHeight != h) {
            resizePrevFrameTexture(w, h);
        }

        int srcTex = target.getColorTextureId();
        GL43.glCopyImageSubData(
                srcTex, GL11.GL_TEXTURE_2D, 0, 0, 0, 0,
                prevFrameTexId, GL11.GL_TEXTURE_2D, 0, 0, 0, 0,
                w, h, 1
        );

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevFrameTexId);
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
    }

    public static void applyUniforms() {
        if (!isReady()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return;

        var target = mc.getMainRenderTarget();
        if (prevFrameTexId != -1) {
            RenderSystem.setShaderTexture(0, prevFrameTexId);
        } else {
            RenderSystem.setShaderTexture(0, target.getColorTextureId());
        }

        int w = mc.getWindow().getWidth();
        int h = mc.getWindow().getHeight();
        screenSize[0] = w;
        screenSize[1] = h;
        screenSizeUniform.set(screenSize[0], screenSize[1]);
    }

    public static void cleanup() {
        if (prevFrameTexId != -1) {
            GL11.glDeleteTextures(prevFrameTexId);
            prevFrameTexId = -1;
        }
    }

    private static void resizePrevFrameTexture(int w, int h) {
        if (prevFrameTexId != -1) {
            GL11.glDeleteTextures(prevFrameTexId);
        }
        prevFrameTexId = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevFrameTexId);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_SRGB8_ALPHA8, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        prevFrameWidth = w;
        prevFrameHeight = h;
    }

    private static final class ShardAccess extends RenderStateShard {
        static final EmptyTextureStateShard MIRROR_TEXTURE = new EmptyTextureStateShard(() -> {
            var target = Minecraft.getInstance().getMainRenderTarget();
            RenderSystem.setShaderTexture(0, target.getColorTextureId());
        }, () -> {
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        });

        private ShardAccess(String name, Runnable setup, Runnable clear) {
            super(name, setup, clear);
            throw new AssertionError();
        }
    }
}
