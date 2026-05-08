package com.example.agtmod.client.post;

import com.example.agtmod.mixin.PostChainAccessor;
import com.mojang.blaze3d.shaders.AbstractUniform;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * 注册效果并向 PostChain 各 Pass 的 EffectInstance 写入 uniform。
 */
@OnlyIn(Dist.CLIENT)
public final class PostEffectHandler {
    private static final List<CustomScreenEffect> EFFECTS = new ArrayList<>();

    private PostEffectHandler() {}

    public static void registerEffect(CustomScreenEffect effect) {
        if (effect == null) {
            throw new NullPointerException("post effect");
        }
        if (!EFFECTS.contains(effect)) {
            EFFECTS.add(effect);
        }
    }

    public static Iterable<CustomScreenEffect> getEffects() {
        return EFFECTS;
    }

    public static void updateUniform_post(CustomScreenEffect effect, String name, float value) {
        if (effect == null) {
            return;
        }
        PostChain chain = effect.current();
        if (chain == null) {
            return;
        }
        for (PostPass pass : ((PostChainAccessor) chain).agtmod$passes()) {
            AbstractUniform u = pass.getEffect().safeGetUniform(name);
            if (u != null) {
                u.set(value);
            }
        }
    }

    public static void updateUniform_post(CustomScreenEffect effect, String name, float[] values) {
        if (effect == null) {
            return;
        }
        PostChain chain = effect.current();
        if (chain == null) {
            return;
        }
        for (PostPass pass : ((PostChainAccessor) chain).agtmod$passes()) {
            AbstractUniform u = pass.getEffect().safeGetUniform(name);
            if (u != null) {
                u.set(values);
            }
        }
    }

}
