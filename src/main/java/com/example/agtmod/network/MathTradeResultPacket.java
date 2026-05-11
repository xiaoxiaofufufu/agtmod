package com.example.agtmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Consumer;
import java.util.function.Supplier;

public record MathTradeResultPacket(String message) {
    private static Consumer<MathTradeResultPacket> clientHandler;

    public static void bindClientHandler(Consumer<MathTradeResultPacket> handler) {
        clientHandler = handler;
    }

    public static void encode(MathTradeResultPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.message(), 32767);
    }

    public static MathTradeResultPacket decode(FriendlyByteBuf buf) {
        return new MathTradeResultPacket(buf.readUtf(32767));
    }

    public static void handle(MathTradeResultPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (clientHandler != null) {
                clientHandler.accept(msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
