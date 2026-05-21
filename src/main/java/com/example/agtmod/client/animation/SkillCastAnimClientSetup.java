package com.example.agtmod.client.animation;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.network.SkillCastAnimPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SkillCastAnimClientSetup {

    private SkillCastAnimClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        SkillCastAnimPacket.bindClientHandler(SkillCastAnimClient::handle);
    }
}
