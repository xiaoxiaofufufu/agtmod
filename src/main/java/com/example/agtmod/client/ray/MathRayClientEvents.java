package com.example.agtmod.client.ray;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.animation.GeometricRayCastAnimation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MathRayClientEvents {
    private MathRayClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            GeometricRayCastAnimation.clientTick();
            MathRayEffectManager.INSTANCE.tick();
        }
    }
}
