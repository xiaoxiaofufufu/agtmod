package com.example.agtmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 服务端广播几何射线端点；客户端通过 {@link #bindClientHandler} 注入处理，避免服务端加载客户端类。
 */
public record MathRayPacket(
        UUID casterId,
        ResourceLocation dimension,
        double startX,
        double startY,
        double startZ,
        double endX,
        double endY,
        double endZ
) {
    private static Consumer<MathRayPacket> clientHandler;

    public static void bindClientHandler(Consumer<MathRayPacket> handler) {
        clientHandler = handler;
    }

    public static void encode(MathRayPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.casterId());
        buf.writeResourceLocation(msg.dimension());
        buf.writeDouble(msg.startX());
        buf.writeDouble(msg.startY());
        buf.writeDouble(msg.startZ());
        buf.writeDouble(msg.endX());
        buf.writeDouble(msg.endY());
        buf.writeDouble(msg.endZ());
    }

    public static MathRayPacket decode(FriendlyByteBuf buf) {
        return new MathRayPacket(
                buf.readUUID(),
                buf.readResourceLocation(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    public static void handle(MathRayPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (clientHandler != null) {
                clientHandler.accept(msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
