package com.example.agtmod.client.ray;

import com.example.agtmod.particle.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

/**
 * 射线可见 → 数学粒子/图元滞留旋转 → 下落消失。
 */
public final class MathRayEffect {
    /** 射线线段仅闪现极短时间（tick） */
    public static final int RAY_VISIBLE_TICKS = 20;
    /** 客户端渲染与粒子相对逻辑轨迹下移，避免与视线重合 */
    public static final double BEAM_DISPLAY_Y_OFFSET = 0.32D;
    /** 射线结束后粒子滞留并缓慢旋转的时长（tick）。 */
    public static final int LINGER_ROTATE_TICKS = 55;
    /** 滞留结束后下落阶段 */
    public static final int FALL_TICKS = 18;

    private final Vec3 start;
    private final Vec3 end;
    private int age;
    private boolean burstSpawned;

    public MathRayEffect(Vec3 start, Vec3 end) {
        this.start = start;
        this.end = end;
        this.age = 0;
        this.burstSpawned = false;
    }

    public Vec3 start() {
        return start;
    }

    public Vec3 end() {
        return end;
    }

    /** 略低于眼部轨迹，用于主射线圆柱与粒子，观感更清晰 */
    public Vec3 displayStart() {
        return new Vec3(start.x, start.y - BEAM_DISPLAY_Y_OFFSET, start.z);
    }

    public Vec3 displayEnd() {
        return new Vec3(end.x, end.y - BEAM_DISPLAY_Y_OFFSET, end.z);
    }

    public int age() {
        return age;
    }

    public void tick(ClientLevel level) {
        age++;
        if (showBeam() && level.random.nextInt(4) == 0) {
            double t = level.random.nextDouble();
            Vec3 along = displayEnd().subtract(displayStart());
            Vec3 p = displayStart().add(along.scale(t));
            double ox = (level.random.nextDouble() - 0.5) * 0.07;
            double oy = (level.random.nextDouble() - 0.5) * 0.07;
            double oz = (level.random.nextDouble() - 0.5) * 0.07;
            Vec3 dir = along.lengthSqr() > 1.0e-8D ? along.normalize() : new Vec3(0.0D, 1.0D, 0.0D);
            level.addParticle(
                    ModParticles.RAY_MATH_PARTICLE.get(),
                    p.x + ox,
                    p.y + oy,
                    p.z + oz,
                    dir.x * 0.012,
                    dir.y * 0.012,
                    dir.z * 0.012
            );
        }
        if (!burstSpawned && age >= RAY_VISIBLE_TICKS) {
            burstSpawned = true;
            spawnRayMathParticles(level);
        }
    }

    private void spawnRayMathParticles(ClientLevel level) {
        int samples = 52;
        Vec3 ds = displayStart();
        Vec3 de = displayEnd();
        Vec3 dir = de.subtract(ds);
        double len = dir.length();
        Vec3 step = len > 1.0e-4 ? dir.scale(1.0 / len) : new Vec3(0, 1, 0);
        for (int i = 0; i <= samples; i++) {
            double t = i / (double) samples;
            Vec3 p = ds.add(dir.scale(t));
            double ox = (level.random.nextDouble() - 0.5) * 0.04;
            double oy = (level.random.nextDouble() - 0.5) * 0.04;
            double oz = (level.random.nextDouble() - 0.5) * 0.04;
            level.addParticle(
                    ModParticles.RAY_MATH_PARTICLE.get(),
                    p.x + ox,
                    p.y + oy,
                    p.z + oz,
                    step.x * 0.01,
                    step.y * 0.01,
                    step.z * 0.01
            );
        }
    }

    public int lingerAge() {
        return Math.max(0, age - RAY_VISIBLE_TICKS);
    }

    public int fallAge() {
        return Math.max(0, age - RAY_VISIBLE_TICKS - LINGER_ROTATE_TICKS);
    }

    public boolean isExpired() {
        return age >= RAY_VISIBLE_TICKS + LINGER_ROTATE_TICKS + FALL_TICKS;
    }

    public boolean showBeam() {
        return age < RAY_VISIBLE_TICKS;
    }
}
