package com.example.agtmod.network;

import com.example.agtmod.mathgame.MathGameSessionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** C→S：在枢纽界面选择「思维挑战」或「草稿纸商店」 */
public record MathematicianHubActionPacket(UUID mathematicianId, byte action) {
    public static final byte ACTION_GAME = 0;
    public static final byte ACTION_SHOP = 1;
    /** 从商店返回枢纽界面 */
    public static final byte ACTION_BACK_HUB = 2;

    public static void encode(MathematicianHubActionPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.mathematicianId());
        buf.writeByte(msg.action());
    }

    public static MathematicianHubActionPacket decode(FriendlyByteBuf buf) {
        return new MathematicianHubActionPacket(buf.readUUID(), buf.readByte());
    }

    public static void handle(MathematicianHubActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) ctx.get().getSender();
                MathGameSessionManager.handleHubAction(sp, msg);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
