package com.example.agtmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 服务端在 AoM {@code animationConsumer} 时机广播；客户端按 {@link #animId()} 播放对应施法姿态。
 */
public record SkillCastAnimPacket(UUID casterId, ResourceLocation animId, int durationTicks) {

    private static Consumer<SkillCastAnimPacket> clientHandler;

    public static void bindClientHandler(Consumer<SkillCastAnimPacket> handler) {
        clientHandler = handler;
    }

    public static void encode(SkillCastAnimPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.casterId());
        buf.writeResourceLocation(msg.animId());
        buf.writeVarInt(msg.durationTicks());
    }

    public static SkillCastAnimPacket decode(FriendlyByteBuf buf) {
        return new SkillCastAnimPacket(buf.readUUID(), buf.readResourceLocation(), buf.readVarInt());
    }

    public static void handle(SkillCastAnimPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (clientHandler != null) {
                clientHandler.accept(msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
