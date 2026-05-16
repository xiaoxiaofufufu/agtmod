package com.example.agtmod.client.post;

import com.example.agtmod.mixin.GameRendererMixin;
import com.example.agtmod.ExampleMod;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.slf4j.Logger;

/**
 * 使用原版 {@link PostChain} 跑注册的后处理（参考第三方 PostProcessingShaders）。
 */
public final class PostProcessingShaders implements ResourceManagerReloadListener {
    public static final PostProcessingShaders INSTANCE = new PostProcessingShaders();

    private static final Logger LOGGER = LogUtils.getLogger();

    static {
        PostEffectHandler.registerEffect(CyberGlitchPostEffect.INSTANCE);
        PostEffectHandler.registerEffect(DimensionRiftPostEffect.INSTANCE);
    }

    private final Map<CustomScreenEffect, PostChain> postChains = new HashMap<>();
    private int prevWidth;
    private int prevHeight;

    /** 每帧客户端 RenderTick START 清零；同一帧多次派发只跑第一次 PostChain。 */
    private boolean postDispatchedThisFrame;

    private boolean warnedChainMissing;
    private boolean warnedReloadSkipped;

    private PostProcessingShaders() {}

    /** 由客户端 {@link net.minecraftforge.event.TickEvent.RenderTickEvent} Phase.START 调用。 */
    public void beginPostFrame() {
        postDispatchedThisFrame = false;
    }

    /**
     * 由 {@link GameRendererMixin} 在 {@code GameRenderer#render} 返回时调用（世界 + HUD + 当前 Screen 均已画入主帧缓冲）。
     */
    public void dispatchPostEffects(float partialTicks) {
        if (postDispatchedThisFrame) {
            return;
        }
        renderShadersInternal(partialTicks);
        postDispatchedThisFrame = true;
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            if (!warnedReloadSkipped) {
                warnedReloadSkipped = true;
                LOGGER.debug("agtmod: skipped post chain reload (Minecraft not ready yet).");
            }
            return;
        }
        warnedReloadSkipped = false;
        reloadChains(mc, resourceManager);
    }

    private void reloadChains(Minecraft mc, ResourceManager resourceManager) {
        postChains.values().forEach(PostChain::close);
        postChains.clear();
        for (CustomScreenEffect effect : PostEffectHandler.getEffects()) {
            effect.setChain(null);
        }
        for (CustomScreenEffect effect : PostEffectHandler.getEffects()) {
            try {
                PostChain chain =
                        new PostChain(
                                mc.getTextureManager(), resourceManager, mc.getMainRenderTarget(), effect.getShaderLocation());
                chain.resize(mc.getWindow().getWidth(), mc.getWindow().getHeight());
                postChains.put(effect, chain);
                effect.setChain(chain);
                LOGGER.debug("agtmod: loaded post chain for {}", effect.getName());
            } catch (IOException | JsonSyntaxException e) {
                LOGGER.warn("Failed to load post chain for {}", effect.getName(), e);
            }
        }
    }

    private void renderShadersInternal(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getMainRenderTarget() == null) {
            return;
        }
        mc.getProfiler().push("agtmod_post_effects");
        try {
            for (CustomScreenEffect effect : PostEffectHandler.getEffects()) {
                if (!effect.canUse()) {
                    continue;
                }
                PostChain postChain = postChains.get(effect);
                if (postChain == null) {
                    if (!warnedChainMissing) {
                        warnedChainMissing = true;
                        LOGGER.warn(
                                "agtmod: post chain null while canUse (wait for resource reload or check {})",
                                CyberGlitchPostEffect.INSTANCE.getShaderLocation());
                    }
                    continue;
                }
                warnedChainMissing = false;

                int w = mc.getWindow().getWidth();
                int h = mc.getWindow().getHeight();
                if (prevWidth != w || prevHeight != h) {
                    postChain.resize(w, h);
                }

                effect.onRenderTick(partialTicks);
                postChain.process(partialTicks);
                mc.getMainRenderTarget().bindWrite(false);
                prevWidth = w;
                prevHeight = h;
            }
        } finally {
            mc.getProfiler().pop();
        }
    }

    @Override
    public String getName() {
        return ExampleMod.MODID + ":post_processing_shaders";
    }
}
