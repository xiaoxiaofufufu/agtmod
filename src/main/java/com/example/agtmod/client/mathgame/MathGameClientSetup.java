package com.example.agtmod.client.mathgame;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.mathematician.MathematicianHubScreen;
import com.example.agtmod.network.MathTradeResultPacket;
import com.example.agtmod.network.OpenMathematicianHubPacket;
import com.example.agtmod.network.OpenMathGamePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MathGameClientSetup {
    private MathGameClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        OpenMathGamePacket.bindClientHandler(p -> Minecraft.getInstance().setScreen(new MathGameIntroScreen(p)));
        OpenMathematicianHubPacket.bindClientHandler(p -> Minecraft.getInstance().setScreen(new MathematicianHubScreen(p)));
        MathTradeResultPacket.bindClientHandler(m -> {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(Component.literal(m.message()), false);
            }
        });
    }
}
