package com.example.agtmod.world.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 虚数原核完成蓄力后的维度传送。
 */
public final class StarFlatDimensionTravel {
    /** 传送落点：站在地表顶面之上，实体 Y 至少为该值（草顶 Y=64 → 站立 Y=65） */
    private static final double MIN_TELEPORT_ENTITY_Y = 65.0;

    private StarFlatDimensionTravel() {}

    public static void teleportAfterRift(ServerPlayer player) {
        if (ModDimensions.isStarFlat(player.level().dimension())) {
            teleportToOverworld(player);
        } else {
            teleportToStarFlat(player);
        }
    }

    private static void teleportToStarFlat(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel dest = server.getLevel(ModDimensions.STAR_FLAT_LEVEL);
        if (dest == null) {
            return;
        }
        BlockPos spawn = dest.getSharedSpawnPos();
        double x = spawn.getX() + 0.5;
        double z = spawn.getZ() + 0.5;
        double y = surfaceStandY(dest, spawn.getX(), spawn.getZ());
        player.teleportTo(dest, x, y, z, player.getYRot(), player.getXRot());
    }

    private static void teleportToOverworld(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel dest = server.getLevel(Level.OVERWORLD);
        if (dest == null) {
            return;
        }
        BlockPos spawn = dest.getSharedSpawnPos();
        double x = spawn.getX() + 0.5;
        double z = spawn.getZ() + 0.5;
        double y = surfaceStandY(dest, spawn.getX(), spawn.getZ());
        player.teleportTo(dest, x, y, z, player.getYRot(), player.getXRot());
    }

    /** 地表顶面 +1（站立高度），且不低于 {@link #MIN_TELEPORT_ENTITY_Y}。 */
    private static double surfaceStandY(ServerLevel level, int blockX, int blockZ) {
        int groundTop = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
        return Math.max(groundTop + 1.0, MIN_TELEPORT_ENTITY_Y);
    }
}
