package com.example.agtmod.client.sphere;

import com.example.agtmod.client.shader.StarSphereShaders;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 星穹球面网格：仅负责深度/雾用的几何；星光颜色在片段着色器里按像素反投影（{@code InverseProjMat}+{@code InvViewRot}），俯仰与偏航均与世界钉死。
 */
public final class StarSphereSurfaceRenderer {
    private static final int STACKS = 28;
    private static final int SLICES = 56;

    private StarSphereSurfaceRenderer() {}

    public static void renderSphereSurface(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 centerWorld,
            double radius,
            float partialTick,
            Camera camera,
            ClientLevel level
    ) {
        if (StarSphereShaders.starSphereShader == null) {
            return;
        }

        float drawRadius = (float) (radius * 0.996);
        Matrix3f worldFromCamera = new Matrix3f().rotation(camera.rotation());
        StarSphereShaders.setInvViewRot(worldFromCamera);

        poseStack.pushPose();
        poseStack.translate(centerWorld.x, centerWorld.y, centerWorld.z);
        poseStack.scale(drawRadius, drawRadius, drawRadius);

        VertexConsumer buf = bufferSource.getBuffer(StarSphereShaders.STAR_SPHERE_RENDER_TYPE);
        Matrix4f mat = poseStack.last().pose();
        tessellateSphere(buf, mat);

        poseStack.popPose();
    }

    private static void tessellateSphere(VertexConsumer consumer, Matrix4f mat) {
        final double pi = Math.PI;
        for (int i = 0; i < STACKS; i++) {
            double phi0 = pi * i / STACKS;
            double phi1 = pi * (i + 1) / STACKS;
            for (int j = 0; j < SLICES; j++) {
                double theta0 = 2.0 * pi * j / SLICES;
                double theta1 = 2.0 * pi * (j + 1) / SLICES;

                double x00 = sinCos(phi0, theta0);
                double y00 = Math.cos(phi0);
                double z00 = sinSin(phi0, theta0);

                double x01 = sinCos(phi0, theta1);
                double y01 = Math.cos(phi0);
                double z01 = sinSin(phi0, theta1);

                double x11 = sinCos(phi1, theta1);
                double y11 = Math.cos(phi1);
                double z11 = sinSin(phi1, theta1);

                double x10 = sinCos(phi1, theta0);
                double y10 = Math.cos(phi1);
                double z10 = sinSin(phi1, theta0);

                quad(consumer, mat,
                        x00, y00, z00,
                        x01, y01, z01,
                        x11, y11, z11,
                        x10, y10, z10);
            }
        }
    }

    private static double sinCos(double phi, double theta) {
        return Math.sin(phi) * Math.cos(theta);
    }

    private static double sinSin(double phi, double theta) {
        return Math.sin(phi) * Math.sin(theta);
    }

    /** 外侧可见：四边形顶点顺序为 CCW（从球外看向球心时的逆时针）。 */
    private static void quad(
            VertexConsumer c,
            Matrix4f mat,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double x3, double y3, double z3
    ) {
        vertex(c, mat, x0, y0, z0);
        vertex(c, mat, x1, y1, z1);
        vertex(c, mat, x2, y2, z2);
        vertex(c, mat, x3, y3, z3);
    }

    private static void vertex(VertexConsumer c, Matrix4f mat, double x, double y, double z) {
        c.vertex(mat, (float) x, (float) y, (float) z).color(255, 255, 255, 255).endVertex();
    }
}
