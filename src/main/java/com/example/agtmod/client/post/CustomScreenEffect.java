package com.example.agtmod.client.post;

import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 屏幕后处理效果描述（参考第三方 Mod 的 CustomScreenEffect）。
 */
@OnlyIn(Dist.CLIENT)
public interface CustomScreenEffect {

    String getName();

    ResourceLocation getShaderLocation();

    void onRenderTick(float partialTicks);

    boolean canUse();

    /** {@link PostProcessingShaders} 在资源重载创建 PostChain 后写入。 */
    PostChain current();

    void setChain(PostChain chain);
}
