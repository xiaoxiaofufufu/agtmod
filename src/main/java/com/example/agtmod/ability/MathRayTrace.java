package com.example.agtmod.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class MathRayTrace {
    private MathRayTrace() {}

    public record BeamResult(Vec3 end, @Nullable Entity hitEntity, @Nullable BlockPos hitBlock) {}

    public static BeamResult trace(ServerPlayer player, double maxDistance) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 reachEnd = eye.add(look.scale(maxDistance));

        BlockHitResult blockHit = level.clip(
                new ClipContext(eye, reachEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)
        );

        double blockDistSq = blockHit.getType() == HitResult.Type.MISS
                ? maxDistance * maxDistance
                : eye.distanceToSqr(blockHit.getLocation());

        AABB box = new AABB(eye, reachEnd).inflate(1.0D);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                eye,
                reachEnd,
                box,
                e -> e != player && e.isPickable() && !e.isSpectator(),
                blockDistSq
        );

        if (entityHit != null) {
            Vec3 ep = entityHit.getLocation();
            BlockPos hitBp = blockHit.getType() != HitResult.Type.MISS ? blockHit.getBlockPos() : null;
            return new BeamResult(ep, entityHit.getEntity(), hitBp);
        }

        if (blockHit.getType() != HitResult.Type.MISS) {
            return new BeamResult(blockHit.getLocation(), null, blockHit.getBlockPos());
        }

        return new BeamResult(reachEnd, null, null);
    }

    public static BeamResult traceRefined(ServerPlayer player, double maxDistance) {
        BeamResult first = trace(player, maxDistance);
        if (!(first.hitEntity() instanceof LivingEntity living)) {
            return first;
        }

        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 toward = first.end().subtract(eye);
        double len = toward.length();
        if (len < 1.0e-4) {
            return first;
        }
        Vec3 dir = toward.scale(1.0 / len);
        Vec3 reachEnd = eye.add(dir.scale(maxDistance));

        Optional<Vec3> clip = living.getBoundingBox().clip(eye, reachEnd);
        if (clip.isPresent()) {
            return new BeamResult(clip.get(), living, first.hitBlock());
        }
        return first;
    }
}
