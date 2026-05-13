package com.example.agtmod.client.footcharm;

import com.example.agtmod.item.AgtModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 装备几何足饰时：周围小线框几何体 + 脚底「校准盘」特效。
 * <p>棱边用 {@link com.mojang.blaze3d.vertex.VertexFormat.Mode#TRIANGLES} 绘制；闭合折线在顶点做斜接，使相邻段宽边共线贴紧。</p>
 */
public final class FootCharmGeometryClient {

    /** 脚底主环基准半径 */
    private static final float GROUND_RING_INNER = 0.34F;
    private static final float GROUND_RING_OUTER = 0.56F;
    private static final float GROUND_RING_GHOST = 0.74F;
    private static final float GROUND_Y_EPS = 0.055F;
    /** XZ 平面条带半宽（世界米），视觉上的「线粗」 */
    private static final float RIBBON_HALF_WIDTH_GROUND = 0.014F;
    /** 空间棱边条带半宽 */
    private static final float RIBBON_HALF_WIDTH_3D = 0.0095F;

    private static final int LIFE_TICKS = 34;
    private static final int CONCURRENT_SHAPES = 5;
    private static final int INITIAL_STAGGER_INTERVAL_TICKS = 12;
    private static final float ROTATION_PERIOD_SECONDS = 20.0F;
    private static final float ROTATION_RAD_PER_TICK = Mth.TWO_PI / (ROTATION_PERIOD_SECONDS * 20.0F);
    private static final float SCALE_MIN = 0.055F;
    private static final float SCALE_MAX = 0.095F;

    private static final ArrayList<ActiveShape> ACTIVES = new ArrayList<>();
    private static boolean initialWaveActive;
    private static int initialStaggerCooldown;

    private FootCharmGeometryClient() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            clearCharmState();
            return;
        }
        if (!isFootCharmEquipped(player)) {
            clearCharmState();
            return;
        }
        RandomSource random = mc.level.random;

        if (ACTIVES.isEmpty() && !initialWaveActive) {
            initialWaveActive = true;
            initialStaggerCooldown = INITIAL_STAGGER_INTERVAL_TICKS;
        }

        for (ActiveShape s : ACTIVES) {
            s.age++;
        }
        long expired = ACTIVES.stream().filter(s -> s.age >= LIFE_TICKS).count();
        ACTIVES.removeIf(s -> s.age >= LIFE_TICKS);
        for (int i = 0; i < expired; i++) {
            ACTIVES.add(ActiveShape.spawn(player, random));
        }

        if (ACTIVES.size() < CONCURRENT_SHAPES && initialWaveActive) {
            if (initialStaggerCooldown > 0) {
                initialStaggerCooldown--;
            } else {
                ACTIVES.add(ActiveShape.spawn(player, random));
                initialStaggerCooldown = INITIAL_STAGGER_INTERVAL_TICKS;
                if (ACTIVES.size() >= CONCURRENT_SHAPES) {
                    initialWaveActive = false;
                }
            }
        }

        if (ACTIVES.size() < CONCURRENT_SHAPES && !initialWaveActive) {
            while (ACTIVES.size() < CONCURRENT_SHAPES) {
                ACTIVES.add(ActiveShape.spawn(player, random));
            }
        }
    }

    private static void clearCharmState() {
        ACTIVES.clear();
        initialWaveActive = false;
        initialStaggerCooldown = 0;
    }

    @SuppressWarnings("removal")
    private static boolean isFootCharmEquipped(Player player) {
        return CuriosApi.getCuriosHelper()
                .findEquippedCurio(AgtModItems.GEOMETRY_FOOT_CHARM.get(), player)
                .isPresent();
    }

    public static void render(net.minecraft.client.Camera camera, float partialTick,
                              com.mojang.blaze3d.vertex.VertexConsumer buffer) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (!isFootCharmEquipped(player)) {
            return;
        }

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        poseStack.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f mat = poseStack.last().pose();

        renderFootGroundAura(mat, player, mc.level.getGameTime() + partialTick, partialTick, buffer);

        if (ACTIVES.isEmpty()) {
            return;
        }

        Vector3f scratch = new Vector3f();
        Vector3f scratchB = new Vector3f();
        Vector3f scratchC = new Vector3f();
        Vector3f scratchD = new Vector3f();
        Vector3f scratchE = new Vector3f();
        Vector3f scratchF = new Vector3f();
        Vector3f scratchG = new Vector3f();
        Vector3f scratchH = new Vector3f();
        Quaternionf rotScratch = new Quaternionf();

        for (ActiveShape active : ACTIVES) {
            float life = (active.age + partialTick) / (float) LIFE_TICKS;
            life = Mth.clamp(life, 0.0F, 1.0F);
            float alpha = Mth.sin(life * Mth.PI);
            if (alpha <= 0.004F) {
                continue;
            }
            int ai = Mth.clamp((int) (alpha * 255.0F), 4, 255);

            float angle = (active.age + partialTick) * ROTATION_RAD_PER_TICK;
            rotScratch.rotationAxis(angle, active.axisX, active.axisY, active.axisZ);

            float[][] v = active.vertices;
            int[][] edges = active.edges;
            float[][] rgb = active.vertexRgb;
            Vec3 a = active.anchor;
            for (int[] edge : edges) {
                emitRibbonEdge3D(
                        buffer,
                        mat,
                        rotScratch,
                        scratch,
                        scratchB,
                        scratchC,
                        scratchD,
                        scratchE,
                        scratchF,
                        scratchG,
                        scratchH,
                        a,
                        v,
                        rgb,
                        active.neighborOrderByAngle,
                        edge[0],
                        edge[1],
                        ai);
            }
        }
    }

    /** 将平面四边形 v0→v1→v2→v3 拆成两枚三角形（与 MC 四边形默认三角化顺序一致：0-1-2、0-2-3）。 */
    private static void emitQuadAsTriangles(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            float x0,
            float y0,
            float z0,
            int r0,
            int g0,
            int b0,
            int a0,
            float x1,
            float y1,
            float z1,
            int r1,
            int g1,
            int b1,
            int a1,
            float x2,
            float y2,
            float z2,
            int r2,
            int g2,
            int b2,
            int a2,
            float x3,
            float y3,
            float z3,
            int r3,
            int g3,
            int b3,
            int a3) {
        buffer.vertex(mat, x0, y0, z0).color(r0, g0, b0, a0).endVertex();
        buffer.vertex(mat, x1, y1, z1).color(r1, g1, b1, a1).endVertex();
        buffer.vertex(mat, x2, y2, z2).color(r2, g2, b2, a2).endVertex();
        buffer.vertex(mat, x0, y0, z0).color(r0, g0, b0, a0).endVertex();
        buffer.vertex(mat, x2, y2, z2).color(r2, g2, b2, a2).endVertex();
        buffer.vertex(mat, x3, y3, z3).color(r3, g3, b3, a3).endVertex();
    }

    /** XZ 平面 2D 叉积标量（绕 Y 的定向）。 */
    private static float cross2dXZ(float ax, float az, float bx, float bz) {
        return ax * bz - az * bx;
    }

    /**
     * 闭合折线顶点处的斜接：左/右轮廓点（XZ），使相邻段宽边在顶点共线。
     */
    private static void computeMiterCornersXZ(
            float vx,
            float vz,
            float tix,
            float tiz,
            float tox,
            float toz,
            float halfW,
            float[] lx,
            float[] lz,
            float[] rx,
            float[] rz,
            int j) {
        float nix = -tiz * halfW;
        float niz = tix * halfW;
        float nox = -toz * halfW;
        float noz = tox * halfW;
        float det = cross2dXZ(tix, tiz, tox, toz);
        float sx;
        float srx;
        if (Mth.abs(det) < 1e-8f) {
            sx = 0.0F;
            srx = 0.0F;
        } else {
            float dlx = nox - nix;
            float dlz = noz - niz;
            sx = cross2dXZ(dlx, dlz, tox, toz) / det;
            float drx = nix - nox;
            float drz = niz - noz;
            srx = cross2dXZ(drx, drz, tox, toz) / det;
        }
        lx[j] = vx + nix + sx * tix;
        lz[j] = vz + niz + sx * tiz;
        rx[j] = vx - nix + srx * tix;
        rz[j] = vz - niz + srx * tiz;
    }

    /** XZ 上闭合折线粗描边（顶点斜接），顶点坐标为相对环心的局部 xz。 */
    private static void emitRibbonLoopXZMiter(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            double cx,
            double cy,
            double cz,
            int n,
            float[] vx,
            float[] vz,
            int[] cr,
            int[] cg,
            int[] cb,
            int alpha,
            float halfWidth) {
        float[] lx = new float[n];
        float[] lz = new float[n];
        float[] rx = new float[n];
        float[] rz = new float[n];
        float y = (float) cy;
        for (int j = 0; j < n; j++) {
            int jp = (j + n - 1) % n;
            int jn = (j + 1) % n;
            float dix = vx[j] - vx[jp];
            float diz = vz[j] - vz[jp];
            float dil = Mth.sqrt(dix * dix + diz * diz);
            float dox = vx[jn] - vx[j];
            float doz = vz[jn] - vz[j];
            float dol = Mth.sqrt(dox * dox + doz * doz);
            if (dil < 1e-6f && dol < 1e-6f) {
                lx[j] = vx[j];
                lz[j] = vz[j];
                rx[j] = vx[j];
                rz[j] = vz[j];
                continue;
            }
            if (dil < 1e-6f) {
                dix = dox;
                diz = doz;
            } else {
                dix /= dil;
                diz /= dil;
            }
            if (dol < 1e-6f) {
                dox = dix;
                doz = diz;
            } else {
                dox /= dol;
                doz /= dol;
            }
            computeMiterCornersXZ(vx[j], vz[j], dix, diz, dox, doz, halfWidth, lx, lz, rx, rz, j);
        }
        for (int j = 0; j < n; j++) {
            int jn = (j + 1) % n;
            emitQuadAsTriangles(
                    buffer,
                    mat,
                    (float) (cx + lx[j]),
                    y,
                    (float) (cz + lz[j]),
                    cr[j],
                    cg[j],
                    cb[j],
                    alpha,
                    (float) (cx + rx[j]),
                    y,
                    (float) (cz + rz[j]),
                    cr[j],
                    cg[j],
                    cb[j],
                    alpha,
                    (float) (cx + rx[jn]),
                    y,
                    (float) (cz + rz[jn]),
                    cr[jn],
                    cg[jn],
                    cb[jn],
                    alpha,
                    (float) (cx + lx[jn]),
                    y,
                    (float) (cz + lz[jn]),
                    cr[jn],
                    cg[jn],
                    cb[jn],
                    alpha);
        }
    }

    /** 水平面 XZ 上的粗线段（独立一段，无端点斜接） */
    private static void emitRibbonEdgeXZ(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            double cx,
            double cy,
            double cz,
            float x0,
            float z0,
            float x1,
            float z1,
            float halfWidth,
            int r0,
            int g0,
            int b0,
            int a0,
            int r1,
            int g1,
            int b1,
            int a1) {
        float dx = x1 - x0;
        float dz = z1 - z0;
        float px = -dz;
        float pz = dx;
        float len = Mth.sqrt(px * px + pz * pz);
        if (len < 1e-5f) {
            return;
        }
        px = px / len * halfWidth;
        pz = pz / len * halfWidth;
        float y = (float) cy;
        float wxa = (float) (cx + x0 - px);
        float wza = (float) (cz + z0 - pz);
        float wxb = (float) (cx + x0 + px);
        float wzb = (float) (cz + z0 + pz);
        float wxc = (float) (cx + x1 + px);
        float wzc = (float) (cz + z1 + pz);
        float wxd = (float) (cx + x1 - px);
        float wzd = (float) (cz + z1 - pz);
        emitQuadAsTriangles(buffer, mat, wxa, y, wza, r0, g0, b0, a0, wxb, y, wzb, r0, g0, b0, a0, wxc, y, wzc, r1, g1, b1, a1, wxd, y, wzd, r1, g1, b1, a1);
    }

    private static void transformFootCharmVertex(
            float[][] v, int idx, Quaternionf rot, Vec3 anchor, Vector3f out) {
        out.set(v[idx][0], v[idx][1], v[idx][2]);
        rot.transform(out);
        out.add((float) anchor.x, (float) anchor.y, (float) anchor.z);
    }

    private static void unitRibbonNormalCrossUp(Vector3f tUnit, Vector3f out) {
        out.set(-tUnit.z, 0.0F, tUnit.x);
        float pl = out.length();
        if (pl < 1e-4f) {
            out.set(0.0F, -tUnit.z, tUnit.y);
            pl = out.length();
            if (pl < 1e-4f) {
                out.set(1.0F, 0.0F, 0.0F);
                pl = 1.0F;
            }
        }
        out.div(pl);
    }

    private static void ribbonOffsetScaled(Vector3f tUnit, float halfW, Vector3f out) {
        unitRibbonNormalCrossUp(tUnit, out);
        out.mul(halfW);
    }

    private static final Vector3f MITER_N = new Vector3f();
    private static final Vector3f MITER_M1 = new Vector3f();
    private static final Vector3f MITER_M2 = new Vector3f();
    private static final Vector3f MITER_E2 = new Vector3f();
    private static final Vector3f MITER_TMP = new Vector3f();

    /** 折角两条切向张成的平面内，求两条偏移线的交点（斜接）。 */
    private static boolean miterPoint3dInBendPlane(
            Vector3f corner,
            Vector3f tIn,
            Vector3f tOut,
            Vector3f m1w,
            Vector3f m2w,
            Vector3f outPoint) {
        float tix = tIn.x;
        float tiy = tIn.y;
        float tiz = tIn.z;
        float tox = tOut.x;
        float toy = tOut.y;
        float toz = tOut.z;
        float dotInOut = tix * tox + tiy * toy + tiz * toz;
        MITER_E2.set(tox, toy, toz).sub(MITER_TMP.set(tix, tiy, tiz).mul(dotInOut));
        if (MITER_E2.lengthSquared() < 1e-10f) {
            return false;
        }
        MITER_E2.normalize();
        float a = m1w.dot(tIn);
        float b = m1w.dot(MITER_E2);
        float c = m2w.dot(tIn);
        float d = m2w.dot(MITER_E2);
        float f = dotInOut;
        float g = tox * MITER_E2.x + toy * MITER_E2.y + toz * MITER_E2.z;
        float s;
        float t;
        if (Mth.abs(g) > 1e-5f) {
            t = (b - d) / g;
            s = c + t * f - a;
        } else if (Mth.abs(f) > 1e-5f) {
            t = (a - c) / f;
            s = c + t * f - a;
        } else {
            outPoint.set(corner).add(m1w);
            return true;
        }
        outPoint.set(corner).add(m1w).add(MITER_TMP.set(tix, tiy, tiz).mul(s));
        return true;
    }

    private static boolean computeMiterSide3d(
            Vector3f corner,
            Vector3f tIn,
            Vector3f tOut,
            float halfW,
            float sideSign,
            Vector3f out) {
        MITER_N.cross(tIn, tOut);
        float nl2 = MITER_N.lengthSquared();
        if (nl2 < 1e-10f) {
            return false;
        }
        MITER_N.mul(1.0F / Mth.sqrt(nl2));
        MITER_M1.cross(MITER_N, tIn);
        if (MITER_M1.lengthSquared() < 1e-12f) {
            return false;
        }
        MITER_M1.normalize().mul(halfW * sideSign);
        MITER_M2.cross(MITER_N, tOut);
        if (MITER_M2.lengthSquared() < 1e-12f) {
            return false;
        }
        MITER_M2.normalize().mul(halfW * sideSign);
        if (MITER_M1.dot(MITER_M2) < 0.0F) {
            MITER_M2.negate();
        }
        return miterPoint3dInBendPlane(corner, tIn, tOut, MITER_M1, MITER_M2, out);
    }

    private static int indexInNeighborRing(int[] ring, int v) {
        for (int i = 0; i < ring.length; i++) {
            if (ring[i] == v) {
                return i;
            }
        }
        return 0;
    }

    /**
     * w0..w3：p0、p1、pPrev、pNext；w4..w7：先存切向，斜接后覆写为四角 L0、R0、L1、R1。
     */
    private static void emitRibbonEdge3D(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            Quaternionf rot,
            Vector3f w0,
            Vector3f w1,
            Vector3f w2,
            Vector3f w3,
            Vector3f w4,
            Vector3f w5,
            Vector3f w6,
            Vector3f w7,
            Vec3 anchor,
            float[][] v,
            float[][] rgb,
            int[][] neighborOrderByAngle,
            int i0,
            int i1,
            int alpha) {
        float hw = RIBBON_HALF_WIDTH_3D;
        transformFootCharmVertex(v, i0, rot, anchor, w0);
        transformFootCharmVertex(v, i1, rot, anchor, w1);

        int[] ord0 = neighborOrderByAngle[i0];
        int prev0 = ord0[(indexInNeighborRing(ord0, i1) - 1 + ord0.length) % ord0.length];
        transformFootCharmVertex(v, prev0, rot, anchor, w2);
        w4.set(w0).sub(w2).normalize();
        w5.set(w1).sub(w0).normalize();
        float ti0x = w4.x;
        float ti0y = w4.y;
        float ti0z = w4.z;
        float to0x = w5.x;
        float to0y = w5.y;
        float to0z = w5.z;

        MITER_TMP.set(ti0x, ti0y, ti0z);
        MITER_E2.set(to0x, to0y, to0z);
        if (!computeMiterSide3d(w0, MITER_TMP, MITER_E2, hw, 1.0F, w4)) {
            ribbonOffsetScaled(MITER_E2, hw, MITER_N);
            w4.set(w0).sub(MITER_N);
        }
        MITER_TMP.set(ti0x, ti0y, ti0z);
        MITER_E2.set(to0x, to0y, to0z);
        if (!computeMiterSide3d(w0, MITER_TMP, MITER_E2, hw, -1.0F, w5)) {
            ribbonOffsetScaled(MITER_E2, hw, MITER_N);
            w5.set(w0).add(MITER_N);
        }

        int[] ord1 = neighborOrderByAngle[i1];
        int next1 = ord1[(indexInNeighborRing(ord1, i0) + 1) % ord1.length];
        transformFootCharmVertex(v, next1, rot, anchor, w3);
        w6.set(w1).sub(w0).normalize();
        w7.set(w3).sub(w1).normalize();
        float ti1x = w6.x;
        float ti1y = w6.y;
        float ti1z = w6.z;
        float to1x = w7.x;
        float to1y = w7.y;
        float to1z = w7.z;

        MITER_TMP.set(ti1x, ti1y, ti1z);
        MITER_E2.set(to1x, to1y, to1z);
        if (!computeMiterSide3d(w1, MITER_TMP, MITER_E2, hw, 1.0F, w6)) {
            ribbonOffsetScaled(MITER_TMP, hw, MITER_N);
            w6.set(w1).sub(MITER_N);
        }
        MITER_TMP.set(ti1x, ti1y, ti1z);
        MITER_E2.set(to1x, to1y, to1z);
        if (!computeMiterSide3d(w1, MITER_TMP, MITER_E2, hw, -1.0F, w7)) {
            ribbonOffsetScaled(MITER_TMP, hw, MITER_N);
            w7.set(w1).add(MITER_N);
        }

        int cr0 = Mth.clamp((int) (rgb[i0][0] * 255.0F), 0, 255);
        int cg0 = Mth.clamp((int) (rgb[i0][1] * 255.0F), 0, 255);
        int cb0 = Mth.clamp((int) (rgb[i0][2] * 255.0F), 0, 255);
        int cr1 = Mth.clamp((int) (rgb[i1][0] * 255.0F), 0, 255);
        int cg1 = Mth.clamp((int) (rgb[i1][1] * 255.0F), 0, 255);
        int cb1 = Mth.clamp((int) (rgb[i1][2] * 255.0F), 0, 255);

        emitQuadAsTriangles(
                buffer,
                mat,
                w4.x,
                w4.y,
                w4.z,
                cr0,
                cg0,
                cb0,
                alpha,
                w5.x,
                w5.y,
                w5.z,
                cr0,
                cg0,
                cb0,
                alpha,
                w7.x,
                w7.y,
                w7.z,
                cr1,
                cg1,
                cb1,
                alpha,
                w6.x,
                w6.y,
                w6.z,
                cr1,
                cg1,
                cb1,
                alpha);
    }

    private static void renderFootGroundAura(
            Matrix4f mat,
            LocalPlayer player,
            float gameTimeF,
            float partialTick,
            com.mojang.blaze3d.vertex.VertexConsumer buffer) {
        double px = Mth.lerp(partialTick, player.xo, player.getX());
        double pz = Mth.lerp(partialTick, player.zo, player.getZ());
        double py = player.getBoundingBox().minY + GROUND_Y_EPS;

        float breath = 0.28F + 0.11F * Mth.sin(gameTimeF * 0.065F);
        int alphaMain = Mth.clamp((int) (breath * 255.0F), 40, 130);
        int alphaGhost = Mth.clamp((int) ((breath * 0.48F) * 255.0F), 16, 58);
        int alphaTri = Mth.clamp((int) (alphaMain * 0.55F), 20, 72);
        int alphaEcho = Mth.clamp((int) (alphaMain * 0.42F), 14, 55);
        int alphaTick = Mth.clamp((int) (alphaMain * 0.75F), 28, 100);

        float pulse = 1.0F + 0.06F * Mth.sin(gameTimeF * 0.048F);
        float rIn = GROUND_RING_INNER * pulse;
        float rOut = GROUND_RING_OUTER * pulse;
        float rGh = GROUND_RING_GHOST * (1.0F + 0.035F * Mth.sin(gameTimeF * 0.038F));

        float innerRot = gameTimeF * 0.011F;
        float outerRot = -gameTimeF * 0.0085F;
        float ghostRot = gameTimeF * 0.0045F;
        float triRot = innerRot + gameTimeF * 0.0022F;

        emitHexRibbonRing(buffer, mat, px, py, pz, rIn, innerRot, alphaMain, 0.32F, 0.52F, 0.82F, 0.55F, 0.42F, 0.92F, RIBBON_HALF_WIDTH_GROUND);
        emitHexRibbonRing(buffer, mat, px, py, pz, rOut, outerRot, alphaMain, 0.48F, 0.38F, 0.88F, 0.62F, 0.48F, 0.95F, RIBBON_HALF_WIDTH_GROUND);
        emitHexRibbonRing(buffer, mat, px, py, pz, rGh, ghostRot, alphaGhost, 0.40F, 0.45F, 0.75F, 0.50F, 0.50F, 0.85F, RIBBON_HALF_WIDTH_GROUND * 0.85F);

        // 轻微抬升的「回声」内环
        emitHexRibbonRing(
                buffer,
                mat,
                px,
                py + 0.012,
                pz,
                rIn * 0.97F,
                innerRot * 0.97F,
                alphaEcho,
                0.55F,
                0.48F,
                0.90F,
                0.62F,
                0.52F,
                0.95F,
                RIBBON_HALF_WIDTH_GROUND * 0.65F);

        // 内接等边三角（隔顶点连接），略慢于内环
        emitInscribedTriangle(buffer, mat, px, py + 0.004, pz, rIn * 0.91F, triRot, alphaTri);

        // 外环六个顶点方向的径向刻度
        emitHexRadialTicks(buffer, mat, px, py + 0.002, pz, rOut, outerRot, alphaTick);
    }

    private static void emitHexRibbonRing(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            double cx,
            double cy,
            double cz,
            float radius,
            float rotationRad,
            int alpha,
            float rStart,
            float gStart,
            float bStart,
            float rEnd,
            float gEnd,
            float bEnd,
            float halfWidth) {
        float[] vx = new float[6];
        float[] vz = new float[6];
        int[] cr = new int[6];
        int[] cg = new int[6];
        int[] cb = new int[6];
        for (int k = 0; k < 6; k++) {
            float tj = k / 6.0F;
            float ang = rotationRad + k * Mth.TWO_PI / 6.0F;
            vx[k] = radius * Mth.cos(ang);
            vz[k] = radius * Mth.sin(ang);
            cr[k] = Mth.clamp((int) (Mth.lerp(tj, rStart, rEnd) * 255.0F), 0, 255);
            cg[k] = Mth.clamp((int) (Mth.lerp(tj, gStart, gEnd) * 255.0F), 0, 255);
            cb[k] = Mth.clamp((int) (Mth.lerp(tj, bStart, bEnd) * 255.0F), 0, 255);
        }
        emitRibbonLoopXZMiter(buffer, mat, cx, cy, cz, 6, vx, vz, cr, cg, cb, alpha, halfWidth);
    }

    private static void emitInscribedTriangle(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            double cx,
            double cy,
            double cz,
            float radius,
            float rotationRad,
            int alpha) {
        float hw = RIBBON_HALF_WIDTH_GROUND * 0.75F;
        float[] vx = new float[3];
        float[] vz = new float[3];
        int[] cr = new int[3];
        int[] cg = new int[3];
        int[] cb = new int[3];
        for (int s = 0; s < 3; s++) {
            float ang = rotationRad + s * Mth.TWO_PI / 3.0F;
            vx[s] = radius * Mth.cos(ang);
            vz[s] = radius * Mth.sin(ang);
            cr[s] = 150 + s * 18;
            cg[s] = 120 + s * 12;
            cb[s] = 220 - s * 15;
        }
        emitRibbonLoopXZMiter(buffer, mat, cx, cy, cz, 3, vx, vz, cr, cg, cb, alpha, hw);
    }

    private static void emitHexRadialTicks(
            com.mojang.blaze3d.vertex.VertexConsumer buffer,
            Matrix4f mat,
            double cx,
            double cy,
            double cz,
            float ringRadius,
            float rotationRad,
            int alpha) {
        float len = 0.095F;
        float hw = RIBBON_HALF_WIDTH_GROUND * 0.55F;
        for (int k = 0; k < 6; k++) {
            float ang = rotationRad + k * Mth.TWO_PI / 6.0F;
            float ca = Mth.cos(ang);
            float sa = Mth.sin(ang);
            float x0 = ringRadius * ca;
            float z0 = ringRadius * sa;
            float x1 = (ringRadius + len) * ca;
            float z1 = (ringRadius + len) * sa;
            int cr = 200;
            int cg = 210;
            int cb = 255;
            emitRibbonEdgeXZ(buffer, mat, cx, cy, cz, x0, z0, x1, z1, hw, cr, cg, cb, alpha, cr, cg, cb, alpha);
        }
    }

    private static int[][] uniqueEdgesFromTriangles(int[][] faces) {
        HashSet<Long> seen = new HashSet<>();
        List<int[]> out = new ArrayList<>();
        for (int[] tri : faces) {
            if (tri == null || tri.length < 3) {
                continue;
            }
            addUndirectedEdge(seen, out, tri[0], tri[1]);
            addUndirectedEdge(seen, out, tri[1], tri[2]);
            addUndirectedEdge(seen, out, tri[2], tri[0]);
        }
        return out.toArray(int[][]::new);
    }

    private static void addUndirectedEdge(HashSet<Long> seen, List<int[]> out, int a, int b) {
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        long key = ((long) lo << 16) | (hi & 0xFFFFL);
        if (seen.add(key)) {
            out.add(new int[] {lo, hi});
        }
    }

    /**
     * 每个顶点周围邻接边按方位角排序，供 3D 棱边斜接时确定「入边 / 出边」。
     */
    private static int[][] buildOrderedNeighbors(float[][] verts, int[][] edges, int vertCount) {
        @SuppressWarnings("unchecked")
        ArrayList<Integer>[] adj = new ArrayList[vertCount];
        for (int i = 0; i < vertCount; i++) {
            adj[i] = new ArrayList<>();
        }
        for (int[] e : edges) {
            adj[e[0]].add(e[1]);
            adj[e[1]].add(e[0]);
        }
        Vector3f axis = new Vector3f();
        Vector3f dir = new Vector3f();
        Vector3f refAxis = new Vector3f();
        Vector3f basis1 = new Vector3f();
        Vector3f basis2 = new Vector3f();
        int[][] result = new int[vertCount][];
        for (int i = 0; i < vertCount; i++) {
            final int vi = i;
            ArrayList<Integer> neigh = adj[i];
            int m = neigh.size();
            result[i] = new int[m];
            if (m <= 1) {
                for (int k = 0; k < m; k++) {
                    result[i][k] = neigh.get(k);
                }
                continue;
            }
            axis.zero();
            for (int j : neigh) {
                dir.set(verts[j][0] - verts[vi][0], verts[j][1] - verts[vi][1], verts[j][2] - verts[vi][2]);
                float dl = dir.length();
                if (dl > 1e-8f) {
                    dir.mul(1.0F / dl);
                    axis.add(dir);
                }
            }
            if (axis.lengthSquared() < 1e-10f) {
                axis.set(0.0F, 1.0F, 0.0F);
            } else {
                axis.normalize();
            }
            refAxis.set(1.0F, 0.0F, 0.0F);
            if (Mth.abs(axis.dot(refAxis)) > 0.92f) {
                refAxis.set(0.0F, 1.0F, 0.0F);
            }
            axis.cross(refAxis, basis1).normalize();
            axis.cross(basis1, basis2).normalize();
            Integer[] ord = neigh.toArray(new Integer[0]);
            Arrays.sort(
                    ord,
                    Comparator.comparingDouble(
                            j -> {
                                dir.set(
                                        verts[j][0] - verts[vi][0],
                                        verts[j][1] - verts[vi][1],
                                        verts[j][2] - verts[vi][2]);
                        float dl = dir.length();
                        if (dl < 1e-8f) {
                            return 0.0;
                        }
                        dir.mul(1.0F / dl);
                        return Mth.atan2(dir.dot(basis2), dir.dot(basis1));
                    }));
            for (int k = 0; k < m; k++) {
                result[i][k] = ord[k];
            }
        }
        return result;
    }

    private static final class ActiveShape {
        final Vec3 anchor;
        final float[][] vertices;
        final int[][] edges;
        final float[][] vertexRgb;
        final int[][] neighborOrderByAngle;
        final float axisX;
        final float axisY;
        final float axisZ;
        int age;

        private ActiveShape(
                Vec3 anchor,
                float[][] vertices,
                int[][] edges,
                float[][] vertexRgb,
                int[][] neighborOrderByAngle,
                float axisX,
                float axisY,
                float axisZ) {
            this.anchor = anchor;
            this.vertices = vertices;
            this.edges = edges;
            this.vertexRgb = vertexRgb;
            this.neighborOrderByAngle = neighborOrderByAngle;
            this.axisX = axisX;
            this.axisY = axisY;
            this.axisZ = axisZ;
            this.age = 0;
        }

        static ActiveShape spawn(Player player, RandomSource random) {
            double ox = (random.nextDouble() - 0.5) * 3.6;
            double oy = random.nextDouble() * 1.4 + 0.15;
            double oz = (random.nextDouble() - 0.5) * 3.6;
            Vec3 anchor = player.position().add(ox, oy, oz);
            float scale = Mth.lerp(random.nextFloat(), SCALE_MIN, SCALE_MAX);
            int kind = random.nextInt(3);
            float[][] verts;
            int[][] faces;
            switch (kind) {
                case 0 -> {
                    verts = buildTetrahedron(scale);
                    faces = new int[][] {{0, 1, 2}, {0, 1, 3}, {0, 2, 3}, {1, 2, 3}};
                }
                case 1 -> {
                    verts = buildPyramid(scale);
                    faces = new int[][] {
                        {0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1},
                        {1, 2, 3}, {1, 3, 4}
                    };
                }
                default -> {
                    verts = buildOctahedron(scale);
                    faces = new int[][] {
                        {0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1},
                        {5, 1, 2}, {5, 2, 3}, {5, 3, 4}, {5, 4, 1}
                    };
                }
            }
            int[][] edges = uniqueEdgesFromTriangles(faces);
            int n = verts.length;
            int[][] neighborOrder = buildOrderedNeighbors(verts, edges, n);
            float[][] rgb = new float[n][3];
            for (int i = 0; i < n; i++) {
                rgb[i][0] = Mth.lerp(random.nextFloat(), 0.35F, 1.0F);
                rgb[i][1] = Mth.lerp(random.nextFloat(), 0.35F, 1.0F);
                rgb[i][2] = Mth.lerp(random.nextFloat(), 0.35F, 1.0F);
            }
            double ax = random.nextGaussian();
            double ay = random.nextGaussian();
            double az = random.nextGaussian();
            double len = Math.sqrt(ax * ax + ay * ay + az * az);
            if (len < 1.0E-6) {
                ax = 0;
                ay = 1;
                az = 0;
                len = 1;
            }
            ax /= len;
            ay /= len;
            az /= len;
            return new ActiveShape(anchor, verts, edges, rgb, neighborOrder, (float) ax, (float) ay, (float) az);
        }

        private static float[][] buildTetrahedron(float s) {
            float[][] v = new float[4][3];
            v[0] = new float[] {1, 1, 1};
            v[1] = new float[] {1, -1, -1};
            v[2] = new float[] {-1, 1, -1};
            v[3] = new float[] {-1, -1, 1};
            float inv = s / Mth.sqrt(3.0F);
            for (int i = 0; i < 4; i++) {
                v[i][0] *= inv;
                v[i][1] *= inv;
                v[i][2] *= inv;
            }
            return v;
        }

        private static float[][] buildPyramid(float s) {
            float h = s * 1.15F;
            float r = s * 0.85F;
            return new float[][] {
                    {0, h, 0},
                    {-r, 0, -r}, {r, 0, -r}, {r, 0, r}, {-r, 0, r}
            };
        }

        private static float[][] buildOctahedron(float s) {
            return new float[][] {
                    {0, s, 0}, {s, 0, 0}, {0, 0, s}, {-s, 0, 0}, {0, 0, -s}, {0, -s, 0}
            };
        }
    }
}
