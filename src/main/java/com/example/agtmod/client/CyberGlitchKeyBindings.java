package com.example.agtmod.client;

import com.example.agtmod.ExampleMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Debug / fallback: press {@code F6} to trigger the glitch locally without server packet (same rendering path).
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CyberGlitchKeyBindings {
    public static final KeyMapping TRIGGER_CYBER_GLITCH =
            new KeyMapping(
                    "key.agtmod.cyber_glitch",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_F6,
                    KeyMapping.CATEGORY_MISC
            );

    private CyberGlitchKeyBindings() {}

//    @SubscribeEvent
//    public static void registerKeys(RegisterKeyMappingsEvent event) {
//        event.register(TRIGGER_CYBER_GLITCH);
//    }
}
