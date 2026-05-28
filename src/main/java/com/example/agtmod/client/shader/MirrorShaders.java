package com.example.agtmod.client.shader;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.cc.CCShaderInstance;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;

public class MirrorShaders {

    public static CCShaderInstance mirrorShaderInstance;



    public static final RenderType MIRROR_SSR = RenderType.create(
            ExampleMod.MODID + ":mirror",
            DefaultVertexFormat.POSITION, // 仅位置
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> mirrorShaderInstance))
                    .setTextureState(new RenderStateShard.TextureStateShard(
                            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png"), false, false)) // 占位纹理
                    .createCompositeState(false)
    );

    public static void onRegisterShaders(RegisterShadersEvent event) {
            event.registerShader(
                    CCShaderInstance.create(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "mirror"),
                            DefaultVertexFormat.POSITION
                    ),
                    e -> {
                        mirrorShaderInstance = (CCShaderInstance) e;

                    }
            );

    }





}
