package com.example.agtmod.network;

import com.example.agtmod.client.sphere.StarSphereEffectManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 服务端广播：施法者 UUID + 回退坐标；客户端按 UUID 每帧跟随玩家为球心。
 */
public record ExpandingStarSpherePacket(
        ResourceLocation dimension,
        UUID casterUuid,
        double fallbackX,
        double fallbackY,
        double fallbackZ,
        float maxRadius,
        int expandTicks,
        int holdTicks
) {
    public static void encode(ExpandingStarSpherePacket msg, FriendlyByteBuf buf) {
        buf.writeResourceLocation(msg.dimension());
        buf.writeUUID(msg.casterUuid());
        buf.writeDouble(msg.fallbackX());
        buf.writeDouble(msg.fallbackY());
        buf.writeDouble(msg.fallbackZ());
        buf.writeFloat(msg.maxRadius());
        buf.writeVarInt(msg.expandTicks());
        buf.writeVarInt(msg.holdTicks());
    }

    public static ExpandingStarSpherePacket decode(FriendlyByteBuf buf) {
        return new ExpandingStarSpherePacket(
                buf.readResourceLocation(),
                buf.readUUID(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }

    public static void handle(ExpandingStarSpherePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> StarSphereEffectManager.INSTANCE.add(msg));
        ctx.get().setPacketHandled(true);
    }
}
