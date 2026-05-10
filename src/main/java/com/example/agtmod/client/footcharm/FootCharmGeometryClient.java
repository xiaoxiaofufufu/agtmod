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
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 仅在客户端：装备足部饰品时，在玩家周围<strong>世界坐标固定</strong>点生成小几何体；
 * 可同时存在多个形体；各自透明度按 sin(π·t) 周期；初次装备时错开出现时间；
 * 周期结束后缺几个补几个；绕随机轴自转，周期固定为约 20 秒一圈（20 TPS 下）。
 */
public final class FootCharmGeometryClient {

    /** 单形体生命周期（tick），越小则出现/消失越快 */
    private static final int LIFE_TICKS = 34;
    /** 同时存在的形体数量 */
    private static final int CONCURRENT_SHAPES = 5;
    /** 初次补齐池子时，相邻两次生成间隔（tick），避免同时冒出 */
    private static final int INITIAL_STAGGER_INTERVAL_TICKS = 12;
    /**
     * 整圈旋转耗时（秒）。角速度 = 2π / (秒 × 20 tick/s)。默认 20 秒一圈。
     */
    private static final float ROTATION_PERIOD_SECONDS = 20.0F;
    private static final float ROTATION_RAD_PER_TICK = Mth.TWO_PI / (ROTATION_PERIOD_SECONDS * 20.0F);
    /** 形体尺度（方块），整体偏小 */
    private static final float SCALE_MIN = 0.055F;
    private static final float SCALE_MAX = 0.095F;

    private static final ArrayList<ActiveShape> ACTIVES = new ArrayList<>();
    /** 为 true 表示仍在「初次错开补满」阶段；满额或中途被打断后关闭 */
    private static boolean initialWaveActive;
    /** 初次波：距离下一次允许生成还剩的 tick（含首个形体前的等待） */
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

    /** Curios 5.14 仍标旧查询为 forRemoval；待上游提供稳定替代后再换。 */
    @SuppressWarnings("removal")
    private static boolean isFootCharmEquipped(Player player) {
        return CuriosApi.getCuriosHelper()
                .findEquippedCurio(AgtModItems.GEOMETRY_FOOT_CHARM.get(), player)
                .isPresent();
    }

    public static void render(net.minecraft.client.Camera camera, float partialTick,
                              com.mojang.blaze3d.vertex.VertexConsumer buffer) {
        if (ACTIVES.isEmpty()) {
            return;
        }

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
        Vec3 eye = camera.getPosition();
        poseStack.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f mat = poseStack.last().pose();

        Vector3f scratch = new Vector3f();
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
            int[][] faces = active.faces;
            float[][] rgb = active.vertexRgb;
            Vec3 a = active.anchor;
            for (int[] face : faces) {
                for (int idx : face) {
                    scratch.set(v[idx][0], v[idx][1], v[idx][2]);
                    rotScratch.transform(scratch);
                    float wx = (float) a.x + scratch.x;
                    float wy = (float) a.y + scratch.y;
                    float wz = (float) a.z + scratch.z;
                    int cr = Mth.clamp((int) (rgb[idx][0] * 255.0F), 0, 255);
                    int cg = Mth.clamp((int) (rgb[idx][1] * 255.0F), 0, 255);
                    int cb = Mth.clamp((int) (rgb[idx][2] * 255.0F), 0, 255);
                    buffer.vertex(mat, wx, wy, wz).color(cr, cg, cb, ai).endVertex();
                }
            }
        }
    }

    private static final class ActiveShape {
        final Vec3 anchor;
        final float[][] vertices;
        final int[][] faces;
        final float[][] vertexRgb;
        /** 归一化旋转轴 */
        final float axisX;
        final float axisY;
        final float axisZ;
        int age;

        private ActiveShape(Vec3 anchor, float[][] vertices, int[][] faces, float[][] vertexRgb,
                            float axisX, float axisY, float axisZ) {
            this.anchor = anchor;
            this.vertices = vertices;
            this.faces = faces;
            this.vertexRgb = vertexRgb;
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
                    faces = new int[][]{{0, 1, 2}, {0, 1, 3}, {0, 2, 3}, {1, 2, 3}};
                }
                case 1 -> {
                    verts = buildPyramid(scale);
                    faces = new int[][]{
                            {0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1},
                            {1, 2, 3}, {1, 3, 4}
                    };
                }
                default -> {
                    verts = buildOctahedron(scale);
                    faces = new int[][]{
                            {0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1},
                            {5, 1, 2}, {5, 2, 3}, {5, 3, 4}, {5, 4, 1}
                    };
                }
            }
            int n = verts.length;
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
            return new ActiveShape(anchor, verts, faces, rgb, (float) ax, (float) ay, (float) az);
        }

        /** 正四面体外接球半径约等于 s */
        private static float[][] buildTetrahedron(float s) {
            float[][] v = new float[4][3];
            v[0] = new float[]{1, 1, 1};
            v[1] = new float[]{1, -1, -1};
            v[2] = new float[]{-1, 1, -1};
            v[3] = new float[]{-1, -1, 1};
            float inv = s / Mth.sqrt(3.0F);
            for (int i = 0; i < 4; i++) {
                v[i][0] *= inv;
                v[i][1] *= inv;
                v[i][2] *= inv;
            }
            return v;
        }

        /** 正方锥：底四点 + 顶点 */
        private static float[][] buildPyramid(float s) {
            float h = s * 1.15F;
            float r = s * 0.85F;
            return new float[][]{
                    {0, h, 0},
                    {-r, 0, -r}, {r, 0, -r}, {r, 0, r}, {-r, 0, r}
            };
        }

        private static float[][] buildOctahedron(float s) {
            return new float[][]{
                    {0, s, 0}, {s, 0, 0}, {0, 0, s}, {-s, 0, 0}, {0, 0, -s}, {0, -s, 0}
            };
        }
    }
}
