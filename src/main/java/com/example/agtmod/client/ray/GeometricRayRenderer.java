package com.example.agtmod.client.ray;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 主射线：半透明黑色圆柱壳（{@link MathRayRenderTypes#MATH_RAY_BEAM_SOLID}）。
 * <p>
 * 视图矩阵与 {@link net.minecraft.client.renderer.LevelRenderer} 一致（XP→YP→translate(-eye)）。
 */
public final class GeometricRayRenderer {

    private static final double CYL_RADIUS = 0.024D;
    private static final int CYL_SEGMENTS = 12;

    /** 主射线圆柱顶点 Alpha（0～255），略透明减轻遮挡感 */
    private static final int BEAM_ALPHA = 175;

    private GeometricRayRenderer() {}

    public static void render(MultiBufferSource.BufferSource bufferSource, float partialTick, Camera camera, ClientLevel level) {
        boolean any = false;
        for (MathRayEffect ignored : MathRayEffectManager.INSTANCE.effects()) {
            any = true;
            break;
        }
        if (!any) {
            return;
        }

        PoseStack poseStack = levelRenderViewPose(camera);
        Matrix4f mat = poseStack.last().pose();

        VertexConsumer solid = bufferSource.getBuffer(MathRayRenderTypes.MATH_RAY_BEAM_SOLID);
        for (MathRayEffect fx : MathRayEffectManager.INSTANCE.effects()) {
            renderBeamCylinder(mat, solid, camera, fx);
        }
        bufferSource.endBatch(MathRayRenderTypes.MATH_RAY_BEAM_SOLID);
    }

    private static PoseStack levelRenderViewPose(Camera camera) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        poseStack.translate(-eye.x, -eye.y, -eye.z);
        return poseStack;
    }

    /** 实心圆柱壳：仅侧面四边形，黑色半透明。 */
    private static void renderBeamCylinder(Matrix4f mat, VertexConsumer buf, Camera camera, MathRayEffect fx) {
        if (!fx.showBeam()) {
            return;
        }
        Vec3 s = fx.displayStart();
        Vec3 e = fx.displayEnd();
        Vec3 ray = e.subtract(s);
        double len = ray.length();
        if (len < 1.0e-4D) {
            return;
        }
        Vec3 dir = ray.scale(1.0D / len);
        Vec3 view = viewFromCamera(camera);
        Vec3 perp = dir.cross(view);
        if (perp.lengthSqr() < 1.0e-8D) {
            perp = dir.cross(new Vec3(0.0D, 1.0D, 0.0D));
        }
        perp = perp.normalize();
        Vec3 u = perp;
        Vec3 v = dir.cross(u).normalize();

        final int n = CYL_SEGMENTS;
        final double r = CYL_RADIUS;
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2.0D / n;
            double a1 = (i + 1) * Math.PI * 2.0D / n;
            Vec3 sb0 = offsetCircle(s, u, v, r, a0);
            Vec3 sb1 = offsetCircle(s, u, v, r, a1);
            Vec3 eb0 = offsetCircle(e, u, v, r, a0);
            Vec3 eb1 = offsetCircle(e, u, v, r, a1);
            quadColor(mat, buf, sb0, eb0, eb1, sb1, 0, 0, 0, BEAM_ALPHA);
        }
    }

    private static Vec3 offsetCircle(Vec3 axisPoint, Vec3 u, Vec3 v, double radius, double angle) {
        return axisPoint.add(u.scale(Math.cos(angle) * radius)).add(v.scale(Math.sin(angle) * radius));
    }

    private static void quadColor(Matrix4f mat, VertexConsumer c, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, int r, int g, int b, int a) {
        c.vertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a).endVertex();
    }

    private static Vec3 viewFromCamera(Camera camera) {
        float pitch = camera.getXRot();
        float yaw = camera.getYRot();
        return getViewVector(pitch, yaw);
    }

    private static Vec3 getViewVector(float pitch, float yaw) {
        float f = pitch * 0.017453292F;
        float g = -yaw * 0.017453292F;
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3((double) (i * j), (double) (-k), (double) (h * j));
    }
}
