package com.example.agtmod.client.dimension;

import com.example.agtmod.client.shader.StarSphereShaders;
import com.example.agtmod.client.sphere.StarSphereSurfaceRenderer;
import com.example.agtmod.world.dimension.ModDimensions;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** 星空平坦维度：天穹星球（球心钉在世界固定点，随走动不会整块平移）。 */
public final class StarFlatDimensionRendering {
    private static final double SKY_RADIUS = 720.0;

    private StarFlatDimensionRendering() {}

    public static boolean shouldRenderSky(ClientLevel level) {
        return ModDimensions.isStarFlat(level.dimension());
    }

    /** 与 {@link com.example.agtmod.client.sphere.StarSphereWorldRenderer} 一致：共享出生点附近、球心略低于地表，使星向近似「世界固定」。 */
    private static Vec3 starSphereCenterWorld(ClientLevel level) {
        BlockPos sp = level.getSharedSpawnPos();
        double cx = sp.getX() + 0.5;
        double cz = sp.getZ() + 0.5;
        double cy = ModDimensions.STAR_FLAT_SURFACE_Y - 400.0;
        return new Vec3(cx, cy, cz);
    }

    public static void render(MultiBufferSource.BufferSource buffer, float partialTick, Camera camera, ClientLevel level) {
        if (!ModDimensions.isStarFlat(level.dimension())) {
            return;
        }
        if (StarSphereShaders.starSphereShader == null) {
            return;
        }

        Vec3 camPos = camera.getPosition();
        Vec3 centerWorld = starSphereCenterWorld(level);
        StarSphereShaders.updateAnimationTime(level.getGameTime() + partialTick);

        PoseStack pose = new PoseStack();
        pose.translate(-camPos.x, -camPos.y, -camPos.z);

        StarSphereSurfaceRenderer.renderSphereSurface(pose, buffer, centerWorld, SKY_RADIUS, partialTick, camera, level);
        buffer.endBatch(StarSphereShaders.STAR_SPHERE_RENDER_TYPE);
    }
}
