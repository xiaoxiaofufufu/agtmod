package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.dimension.StarFlatDimensionEffects;
import com.example.agtmod.client.model.ColoredRaysLoader;
import com.example.agtmod.client.model.CosmicModelLoader;
import com.example.agtmod.client.shader.CosmicBeamShader;
import com.example.agtmod.client.shader.CosmicShaders;
import com.example.agtmod.client.shader.MirrorShaders;
import com.example.agtmod.client.shader.StarSphereShaders;
import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModClientListener {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        CosmicShaders.onRegisterShaders(event);
        CosmicBeamShader.onRegisterShaders(event);
        StarSphereShaders.onRegisterShaders(event);
        MirrorShaders.onRegisterShaders(event);
    }

    @SubscribeEvent
    public static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ModDimensions.STAR_FLAT_DIMENSION_TYPE_ID, new StarFlatDimensionEffects());
    }

    @SubscribeEvent
    public static void registerLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("cosmic", CosmicModelLoader.INSTANCE);
        event.register("colored_rays", ColoredRaysLoader.INSTANCE);
    }
}
