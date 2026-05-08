package com.example.agtmod.network;

import com.example.agtmod.client.GlitchEffectController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record CyberGlitchPacket(float peakIntensity) {
    public static void encode(CyberGlitchPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.peakIntensity());
    }

    public static CyberGlitchPacket decode(FriendlyByteBuf buf) {
        return new CyberGlitchPacket(buf.readFloat());
    }

    public static void handle(CyberGlitchPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get()
                .enqueueWork(
                        () -> DistExecutor.unsafeRunWhenOn(
                                Dist.CLIENT,
                                () -> () -> GlitchEffectController.INSTANCE.activatePeak(msg.peakIntensity())
                        )
                );
        ctx.get().setPacketHandled(true);
    }
}
