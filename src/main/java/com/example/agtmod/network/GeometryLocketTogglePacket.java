package com.example.agtmod.network;

import com.example.agtmod.ExampleMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class GeometryLocketTogglePacket {

    private final String toggleType;

    public GeometryLocketTogglePacket(String toggleType) {
        this.toggleType = toggleType;
    }

    public static void encode(GeometryLocketTogglePacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.toggleType);
    }

    public static GeometryLocketTogglePacket decode(FriendlyByteBuf buf) {
        return new GeometryLocketTogglePacket(buf.readUtf());
    }

    public static void handle(GeometryLocketTogglePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            if ("quantum".equals(packet.toggleType)) {
                boolean current = player.getPersistentData().getBoolean("agtmod_quantum_toggle");
                boolean newState = !current;
                player.getPersistentData().putBoolean("agtmod_quantum_toggle", newState);
                player.sendSystemMessage(
                        Component.translatable(newState
                                ? "agtmod.geometry_locket.quantum.enabled"
                                : "agtmod.geometry_locket.quantum.disabled"));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
