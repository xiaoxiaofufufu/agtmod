package com.example.agtmod.network;

import com.example.agtmod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    private static int nextPacketId;

    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "main"),
                    () -> PROTOCOL,
                    PROTOCOL::equals,
                    PROTOCOL::equals
            );

    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(
                nextPacketId++,
                CyberGlitchPacket.class,
                CyberGlitchPacket::encode,
                CyberGlitchPacket::decode,
                CyberGlitchPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                ExpandingStarSpherePacket.class,
                ExpandingStarSpherePacket::encode,
                ExpandingStarSpherePacket::decode,
                ExpandingStarSpherePacket::handle
        );
    }

    public static void sendCyberGlitch(ServerPlayer player, float peakIntensity) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CyberGlitchPacket(peakIntensity));
    }

    /** 广播给所有在线客户端；{@code expandTicks} 内半径长到 {@code maxRadius}，再维持 {@code holdTicks}，球心跟随 {@code caster}。 */
    public static void broadcastExpandingStarSphere(ServerPlayer caster, double fallbackX, double fallbackY, double fallbackZ, float maxRadius, int expandTicks, int holdTicks) {
        CHANNEL.send(
                PacketDistributor.ALL.noArg(),
                new ExpandingStarSpherePacket(
                        caster.level().dimension().location(),
                        caster.getUUID(),
                        fallbackX,
                        fallbackY,
                        fallbackZ,
                        maxRadius,
                        expandTicks,
                        holdTicks
                )
        );
    }
}
