package com.example.agtmod.client.post;

import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;


@OnlyIn(Dist.CLIENT)
public interface CustomScreenEffect {

    String getName();

    ResourceLocation getShaderLocation();

    void onRenderTick(float partialTicks);

    boolean canUse();

    PostChain current();

    void setChain(PostChain chain);
}
