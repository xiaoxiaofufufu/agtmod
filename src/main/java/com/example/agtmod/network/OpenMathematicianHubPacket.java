package com.example.agtmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** S→C：打开数学家枢纽（小游戏 / 草稿纸商店） */
public record OpenMathematicianHubPacket(UUID mathematicianId, byte tierIndex) {

    private static Consumer<OpenMathematicianHubPacket> clientHandler;

    public static void bindClientHandler(Consumer<OpenMathematicianHubPacket> handler) {
        clientHandler = handler;
    }

    public static void encode(OpenMathematicianHubPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.mathematicianId());
        buf.writeByte(msg.tierIndex());
    }

    public static OpenMathematicianHubPacket decode(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        byte tier = buf.readByte();
        return new OpenMathematicianHubPacket(id, tier);
    }

    public static void handle(OpenMathematicianHubPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (clientHandler != null) {
                clientHandler.accept(msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
