package com.example.agtmod.network;

import com.example.agtmod.mathgame.MathGameSessionManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** C→S 提交答案 */
public record MathGameResultPacket(UUID sessionId, byte reason, CompoundTag payload) {
    public static final byte REASON_SUBMIT = 0;
    public static final byte REASON_TIMEOUT = 1;
    /** 玩家主动关闭界面（ESC 等），放弃本题并释放会话 */
    public static final byte REASON_ABORT = 2;

    public static void encode(MathGameResultPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.sessionId());
        buf.writeByte(msg.reason());
        buf.writeNbt(Objects.requireNonNullElse(msg.payload(), new CompoundTag()));
    }

    public static MathGameResultPacket decode(FriendlyByteBuf buf) {
        UUID sessionId = buf.readUUID();
        byte reason = buf.readByte();
        CompoundTag tag = buf.readNbt();
        return new MathGameResultPacket(sessionId, reason, tag != null ? tag : new CompoundTag());
    }

    public static void handle(MathGameResultPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) ctx.get().getSender();
                MathGameSessionManager.handleResult(sp, msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
