package com.example.agtmod.client.post;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.dimension.DimensionRiftEffectController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class DimensionRiftPostEffect implements CustomScreenEffect {
    public static final DimensionRiftPostEffect INSTANCE = new DimensionRiftPostEffect();

    private PostChain chain;

    private DimensionRiftPostEffect() {}

    @Override
    public String getName() {
        return "dimension_rift";
    }

    @Override
    public ResourceLocation getShaderLocation() {
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "shaders/post/dimension_rift.json");
    }

    @Override
    public void onRenderTick(float partialTicks) {
        DimensionRiftEffectController ctrl = DimensionRiftEffectController.INSTANCE;
        PostEffectHandler.updateUniform_post(this, "Progress", ctrl.getProgress());
        PostEffectHandler.updateUniform_post(this, "Time", ctrl.getTimeSeconds());
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float w = mc.getWindow().getWidth();
            float h = mc.getWindow().getHeight();
            PostEffectHandler.updateUniform_post(this, "OutSize", new float[] { w, h });
        }
    }

    @Override
    public boolean canUse() {
        return DimensionRiftEffectController.INSTANCE.shouldRender();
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
