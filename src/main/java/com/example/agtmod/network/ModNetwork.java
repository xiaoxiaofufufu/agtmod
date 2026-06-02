package com.example.agtmod.network;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.ability.SkillCastPresentation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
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
        CHANNEL.registerMessage(
                nextPacketId++,
                MathRayPacket.class,
                MathRayPacket::encode,
                MathRayPacket::decode,
                MathRayPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                SkillCastAnimPacket.class,
                SkillCastAnimPacket::encode,
                SkillCastAnimPacket::decode,
                SkillCastAnimPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                OpenMathGamePacket.class,
                OpenMathGamePacket::encode,
                OpenMathGamePacket::decode,
                OpenMathGamePacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                MathGameBeginPacket.class,
                MathGameBeginPacket::encode,
                MathGameBeginPacket::decode,
                MathGameBeginPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                MathGameResultPacket.class,
                MathGameResultPacket::encode,
                MathGameResultPacket::decode,
                MathGameResultPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                MathTradeResultPacket.class,
                MathTradeResultPacket::encode,
                MathTradeResultPacket::decode,
                MathTradeResultPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                OpenMathematicianHubPacket.class,
                OpenMathematicianHubPacket::encode,
                OpenMathematicianHubPacket::decode,
                OpenMathematicianHubPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                MathematicianHubActionPacket.class,
                MathematicianHubActionPacket::encode,
                MathematicianHubActionPacket::decode,
                MathematicianHubActionPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                PedestalRayPacket.class,
                PedestalRayPacket::encode,
                PedestalRayPacket::decode,
                PedestalRayPacket::handle
        );
        CHANNEL.registerMessage(
                nextPacketId++,
                GeometryLocketTogglePacket.class,
                GeometryLocketTogglePacket::encode,
                GeometryLocketTogglePacket::decode,
                GeometryLocketTogglePacket::handle
        );
    }

    public static void sendCyberGlitch(ServerPlayer player, float peakIntensity) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CyberGlitchPacket(peakIntensity));
    }

    /** AoM animationConsumer 时机：向跟踪范围广播施法姿态（时长见 {@link SkillCastPresentation}）。 */
    public static void broadcastSkillCastAnim(ServerPlayer caster, SkillCastPresentation presentation) {
        CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> caster),
                new SkillCastAnimPacket(
                        caster.getUUID(),
                        presentation.animId(),
                        presentation.animationDurationTicks()
                )
        );
    }

    /** 几何射线：在 effectDelay 后同步线段端点（不含施法动画，动画走 {@link #broadcastSkillCastAnim}）。 */
    public static void broadcastMathRay(LivingEntity caster, Vec3 start, Vec3 end) {
        CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> caster),
                new MathRayPacket(
                        caster.getUUID(),
                        caster.level().dimension().location(),
                        start.x,
                        start.y,
                        start.z,
                        end.x,
                        end.y,
                        end.z
                )
        );
    }

    public static void broadcastExpandingStarSphere(LivingEntity caster, double fallbackX, double fallbackY, double fallbackZ, float maxRadius, int expandTicks, int holdTicks) {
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

    public static void sendOpenMathGame(ServerPlayer player, OpenMathGamePacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendMathTradeResult(ServerPlayer player, MathTradeResultPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /** 客户端提交小游戏结果 */
    public static void sendMathGameResultToServer(MathGameResultPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    /** 客户端在准备界面点击「开始答题」 */
    public static void sendMathGameBeginToServer(MathGameBeginPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendOpenMathematicianHub(ServerPlayer player, OpenMathematicianHubPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendMathematicianHubActionToServer(MathematicianHubActionPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void broadcastPedestalRay(ServerPlayer caster, double[] xs, double[] ys, double[] zs) {
        CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> caster),
                new PedestalRayPacket(xs, ys, zs)
        );
    }
}
