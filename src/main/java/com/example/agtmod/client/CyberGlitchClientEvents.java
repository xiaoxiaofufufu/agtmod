package com.example.agtmod.client;

import com.example.agtmod.client.post.PostProcessingShaders;
import com.example.agtmod.ExampleMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CyberGlitchClientEvents {
    private CyberGlitchClientEvents() {}

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            PostProcessingShaders.INSTANCE.beginPostFrame();
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            GlitchEffectController.INSTANCE.tickUpdate();
        }
//        if (event.phase == TickEvent.Phase.END) {
//            if (CyberGlitchKeyBindings.TRIGGER_CYBER_GLITCH.consumeClick()) {
//                GlitchEffectController.INSTANCE.activate(true);
//            }
//        }
    }
}
