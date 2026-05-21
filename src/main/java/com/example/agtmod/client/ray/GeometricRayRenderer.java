package com.example.agtmod.client.ray;

import com.example.agtmod.client.shader.CosmicBeamShader;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.inventory.InventoryMenu;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 几何射线：先画可见的黑色半透明圆柱，再在相同几何上叠 {@link CosmicBeamShader} 星空（无光照图，兼容光影延后绘制）。
 */
public final class GeometricRayRenderer {

    private static final double CYL_RADIUS = 0.024D * 4;
    private static final int CYL_SEGMENTS = 12;
    private static final int BEAM_ALPHA = 175;
    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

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

        PoseStack viewPose = levelRenderViewPose(camera);
        Matrix4f mat = viewPose.last().pose();

        var modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushPose();
        modelViewStack.setIdentity();

        try {
//            VertexConsumer solid = bufferSource.getBuffer(MathRayRenderTypes.MATH_RAY_BEAM_SOLID);
//            for (MathRayEffect fx : MathRayEffectManager.INSTANCE.effects()) {
//                renderBeamCylinderSolid(mat, solid, camera, fx);
//            }
//            bufferSource.endBatch(MathRayRenderTypes.MATH_RAY_BEAM_SOLID);

            if (CosmicBeamShader.isReady()) {
                CosmicBeamShader.applyUniforms();
                VertexConsumer cosmic = bufferSource.getBuffer(MathRayRenderTypes.MATH_RAY_COSMIC);
                for (MathRayEffect fx : MathRayEffectManager.INSTANCE.effects()) {
                    renderBeamCylinderCosmic(mat, cosmic, fx,partialTick);
                }
                CosmicBeamShader.applyUniforms();
                RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
                bufferSource.endBatch(MathRayRenderTypes.MATH_RAY_COSMIC);
            }
        } finally {
            modelViewStack.popPose();
        }
    }

    private static PoseStack levelRenderViewPose(Camera camera) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        poseStack.translate(-eye.x, -eye.y, -eye.z);
        return poseStack;
    }

//    private static void renderBeamCylinderSolid(Matrix4f mat, VertexConsumer buf, Camera camera, MathRayEffect fx) {
//        if (!fx.showBeam()) {
//            return;
//        }
//        emitCylinderQuads(mat, buf, fx, camera, false);
//    }

    private static void renderBeamCylinderCosmic(Matrix4f mat, VertexConsumer buf, MathRayEffect fx,float partialTick) {
        if (!fx.showBeam()) {
            return;
        }
        emitCylinderQuads(mat, buf, fx, null, true,partialTick);
    }

    private static void emitCylinderQuads(Matrix4f mat, VertexConsumer buf, MathRayEffect fx, Camera camera, boolean cosmic,float partialTick) {
        Vec3 s = fx.displayStart();
        Vec3 e = fx.displayEnd();
        Vec3 ray = e.subtract(s);
        double len = ray.length();
        if (len < 1.0e-4D) {
            return;
        }
        Vec3 dir = ray.scale(1.0D / len);
        Vec3 view = camera != null ? viewFromCamera(camera) : new Vec3(0.0D, 0.0D, 1.0D);
        Vec3 perp = dir.cross(view);
        if (perp.lengthSqr() < 1.0e-8D) {
            perp = dir.cross(new Vec3(0.0D, 1.0D, 0.0D));
        }
        perp = perp.normalize();
        Vec3 u = perp;
        Vec3 v = dir.cross(u).normalize();

        final int n = CYL_SEGMENTS;
        final double r = CYL_RADIUS * modifiRadius(fx,partialTick);
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2.0D / n;
            double a1 = (i + 1) * Math.PI * 2.0D / n;
            float tu0 = (float) (a0 / (Math.PI * 2.0D));
            float tu1 = (float) (a1 / (Math.PI * 2.0D));

            Vec3 sb0 = offsetCircle(s, u, v, r, a0);
            Vec3 sb1 = offsetCircle(s, u, v, r, a1);
            Vec3 eb0 = offsetCircle(e, u, v, r, a0);
            Vec3 eb1 = offsetCircle(e, u, v, r, a1);

            if (cosmic) {
                Vec3 n0 = radialNormal(u, v, a0);
                Vec3 n1 = radialNormal(u, v, a1);
                quadCosmic(mat, buf, sb0, eb0, eb1, sb1, n0, n1, tu0, tu1);
            } else {
                quadSolid(mat, buf, sb0, eb0, eb1, sb1, 0, 0, 0, BEAM_ALPHA);
            }
        }
    }

    private static Vec3 radialNormal(Vec3 u, Vec3 v, double angle) {
        return u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle))).normalize();
    }

    private static Vec3 offsetCircle(Vec3 axisPoint, Vec3 u, Vec3 v, double radius, double angle) {
        return axisPoint.add(u.scale(Math.cos(angle) * radius)).add(v.scale(Math.sin(angle) * radius));
    }

    private static void quadCosmic(
            Matrix4f mat,
            VertexConsumer c,
            Vec3 p0,
            Vec3 p1,
            Vec3 p2,
            Vec3 p3,
            Vec3 n0,
            Vec3 n1,
            float u0,
            float u1
    ) {
        vertexCosmic(c, mat, p0, n0);
        vertexCosmic(c, mat, p1, n0);
        vertexCosmic(c, mat, p2, n1);
        vertexCosmic(c, mat, p3, n1);
    }

    private static void vertexCosmic(VertexConsumer c, Matrix4f mat, Vec3 p, Vec3 n) {
        c.vertex(mat, (float) p.x, (float) p.y, (float) p.z)
                .color(255, 255, 255, 255)
                .uv(CosmicBeamShader.maskTexU, CosmicBeamShader.maskTexV)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal((float) n.x, (float) n.y, (float) n.z)
                .endVertex();
    }

    private static void quadSolid(Matrix4f mat, VertexConsumer c, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, int r, int g, int b, int a) {
        c.vertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a).endVertex();
        c.vertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a).endVertex();
    }

    private static Vec3 viewFromCamera(Camera camera) {
        float pitch = camera.getXRot();
        float yaw = camera.getYRot();
        float f = pitch * 0.017453292F;
        float g = -yaw * 0.017453292F;
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3((double) (i * j), (double) (-k), (double) (h * j));
    }
    private static double modifiRadius(MathRayEffect fx,float partialTick){
        return Math.pow(1.0D - (fx.age() + partialTick) / 20.0D,3.0D);
    }
}
