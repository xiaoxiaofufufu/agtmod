package com.example.agtmod.client.sphere;

import com.example.agtmod.client.shader.StarSphereShaders;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class StarSphereWorldRenderer {

    private StarSphereWorldRenderer() {}

    /** 是否有当前维度下半径大于 0 的可视星穹（用于光影延后绘制判定）。 */
    public static boolean hasVisibleStarSphere(ClientLevel level, float partialTick) {
        for (StarSphereEffect effect : StarSphereEffectManager.INSTANCE.getEffects()) {
            if (!level.dimension().location().equals(effect.dimension())) {
                continue;
            }
            double elapsed = level.getGameTime() - effect.startGameTime() + partialTick;
            double radius = computeRadius(effect, elapsed);
            if (radius > 1.0e-4) {
                return true;
            }
        }
        return false;
    }

    public static void renderLevelEffects(MultiBufferSource.BufferSource bufferSource, float partialTick, Camera camera, ClientLevel level) {
        if (StarSphereShaders.starSphereShader == null) {
            return;
        }

        StarSphereShaders.updateAnimationTime(level.getGameTime() + partialTick);

        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        for (StarSphereEffect effect : StarSphereEffectManager.INSTANCE.getEffects()) {
            if (!level.dimension().location().equals(effect.dimension())) {
                continue;
            }

            double elapsed = level.getGameTime() - effect.startGameTime() + partialTick;
            double radius = computeRadius(effect, elapsed);
            if (radius <= 1.0e-4) {
                continue;
            }

            Vec3 center = resolveCenter(effect, level, partialTick);

            StarSphereSurfaceRenderer.renderSphereSurface(
                    poseStack,
                    bufferSource,
                    center,
                    radius,
                    partialTick,
                    camera,
                    level
            );

            bufferSource.endBatch(StarSphereShaders.STAR_SPHERE_RENDER_TYPE);
        }
    }

    private static double computeRadius(StarSphereEffect effect, double elapsed) {
        int expand = effect.expandTicks();
        if (expand <= 0) {
            return effect.maxRadius();
        }
        if (elapsed <= expand) {
            return effect.maxRadius() * (elapsed / expand);
        }
        return effect.maxRadius();
    }

    /** 球心跟随施法玩家（碰撞箱中心）；找不到实体时用发包时的坐标。 */
    private static Vec3 resolveCenter(StarSphereEffect effect, ClientLevel level, float partialTick) {
        Player p = level.getPlayerByUUID(effect.casterUuid());
        if (p != null) {
            var feet = p.getPosition(partialTick);
            return new Vec3(feet.x, feet.y + p.getBbHeight() * 0.5, feet.z);
        }
        return new Vec3(effect.fallbackX(), effect.fallbackY(), effect.fallbackZ());
    }
}
