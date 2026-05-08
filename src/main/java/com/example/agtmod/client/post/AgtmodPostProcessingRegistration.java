package com.example.agtmod.client.post;

import com.example.agtmod.ExampleMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AgtmodPostProcessingRegistration {
    private AgtmodPostProcessingRegistration() {}

    @SubscribeEvent
    public static void onRegisterResourceReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(PostProcessingShaders.INSTANCE);
    }
}
