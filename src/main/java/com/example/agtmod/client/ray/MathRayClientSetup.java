package com.example.agtmod.client.ray;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.network.MathRayPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MathRayClientSetup {
    private MathRayClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MathRayPacket.bindClientHandler(MathRayEffectManager::handlePacket);
    }
}
