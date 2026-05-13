package com.example.agtmod.network;

import com.example.agtmod.mathgame.MathGameSessionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** C→S：玩家在准备界面点击「开始」，服务端从此刻起计入限时 */
public record MathGameBeginPacket(UUID sessionId) {

    public static void encode(MathGameBeginPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.sessionId());
    }

    public static MathGameBeginPacket decode(FriendlyByteBuf buf) {
        return new MathGameBeginPacket(buf.readUUID());
    }

    public static void handle(MathGameBeginPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) ctx.get().getSender();
                MathGameSessionManager.handleBegin(sp, msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
