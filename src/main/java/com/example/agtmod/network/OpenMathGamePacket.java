package com.example.agtmod.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record OpenMathGamePacket(
        UUID sessionId,
        UUID mathematicianId,
        byte tierIndex,
        int gameTypeOrdinal,
        long seed,
        int durationTicks,
        CompoundTag clientSpec
) {
    private static Consumer<OpenMathGamePacket> clientHandler;

    public static void bindClientHandler(Consumer<OpenMathGamePacket> handler) {
        clientHandler = handler;
    }

    public static void encode(OpenMathGamePacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.sessionId());
        buf.writeUUID(msg.mathematicianId());
        buf.writeByte(msg.tierIndex());
        buf.writeVarInt(msg.gameTypeOrdinal());
        buf.writeLong(msg.seed());
        buf.writeVarInt(msg.durationTicks());
        buf.writeNbt(Objects.requireNonNullElse(msg.clientSpec(), new CompoundTag()));
    }

    public static OpenMathGamePacket decode(FriendlyByteBuf buf) {
        UUID sessionId = buf.readUUID();
        UUID mathematicianId = buf.readUUID();
        byte tierIndex = buf.readByte();
        int gameOrdinal = buf.readVarInt();
        long seed = buf.readLong();
        int durationTicks = buf.readVarInt();
        CompoundTag tag = buf.readNbt();
        return new OpenMathGamePacket(
                sessionId,
                mathematicianId,
                tierIndex,
                gameOrdinal,
                seed,
                durationTicks,
                tag != null ? tag : new CompoundTag()
        );
    }

    public static void handle(OpenMathGamePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (clientHandler != null) {
                clientHandler.accept(msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
