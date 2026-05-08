package com.example.agtmod.client.post;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.GlitchEffectController;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class CyberGlitchPostEffect implements CustomScreenEffect {
    public static final CyberGlitchPostEffect INSTANCE = new CyberGlitchPostEffect();

    private PostChain chain;

    private CyberGlitchPostEffect() {}

    @Override
    public String getName() {
        return "cyber_glitch";
    }

    @Override
    public ResourceLocation getShaderLocation() {
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "shaders/post/cyber_glitch.json");
    }

    @Override
    public void onRenderTick(float partialTicks) {
        float t = GlitchEffectController.INSTANCE.getShaderPlaybackTimeSeconds();
        PostEffectHandler.updateUniform_post(this, "Time", t);
        PostEffectHandler.updateUniform_post(this, "Intensity", GlitchEffectController.INSTANCE.getIntensity());
        PostEffectHandler.updateUniform_post(this, "Speed", GlitchEffectController.INSTANCE.getSpeed());
    }

    @Override
    public boolean canUse() {
        return GlitchEffectController.INSTANCE.shouldRender();
    }

    @Override
    public PostChain current() {
        return chain;
    }

    @Override
    public void setChain(PostChain chain) {
        this.chain = chain;
    }
}
