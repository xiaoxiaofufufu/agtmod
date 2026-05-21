package com.example.agtmod.client.animation;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.network.SkillCastAnimPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;

public final class SkillCastAnimClient {

    private static final ResourceLocation GEOMETRIC_RAY =
            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "geometric_ray");

    private SkillCastAnimClient() {}

    public static void handle(SkillCastAnimPacket packet) {
        if (GEOMETRIC_RAY.equals(packet.animId())) {
            GeometricRayCastAnimation.play(packet.casterId(), packet.durationTicks());
            Minecraft mc = Minecraft.getInstance();
//            if (mc.player != null && mc.player.getUUID().equals(packet.casterId())) {
//                mc.player.swing(InteractionHand.MAIN_HAND);
//            }
        }
    }
}
