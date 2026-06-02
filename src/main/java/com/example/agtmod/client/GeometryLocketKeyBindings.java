package com.example.agtmod.client;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.network.GeometryLocketTogglePacket;
import com.example.agtmod.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class GeometryLocketKeyBindings {

    public static final KeyMapping QUANTUM_TOGGLE =
            new KeyMapping(
                    "key.agtmod.quantum_toggle",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_G,
                    "key.categories.agtmod.geometry_locket"
            );

    private GeometryLocketKeyBindings() {}

    @Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registry {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(QUANTUM_TOGGLE);
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (QUANTUM_TOGGLE.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(
                    new GeometryLocketTogglePacket("quantum"));
        }
    }
}
