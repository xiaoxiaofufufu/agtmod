package com.example.agtmod.particle;

import com.example.agtmod.client.ray.MathRayEffect;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 滞留阶段缓慢旋转，随后下落触地消失；生命周期与几何图元阶段对齐。
 */
@OnlyIn(Dist.CLIENT)
public class RayMathParticle extends TextureSheetParticle {

    /** 与 {@link MathRayEffect#LINGER_ROTATE_TICKS} 几何滞留一致 */
    public static final int LINGER_TICKS = MathRayEffect.LINGER_ROTATE_TICKS;
    public static final int FALL_TICKS = 18;

    private boolean fallPrepared;

    protected RayMathParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = false;
        this.lifetime = LINGER_TICKS + FALL_TICKS + 8;
        this.quadSize = 0.12F + this.random.nextFloat() * 0.07F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        if (this.age <= LINGER_TICKS) {
            // 极慢自旋（约需一分钟量级转一整圈，需细看才能察觉）
            this.roll += 0.0018F;
            this.xd *= 0.91D;
            this.yd *= 0.91D;
            this.zd *= 0.91D;
            this.x += this.xd;
            this.y += this.yd;
            this.z += this.zd;
        } else if (this.age <= LINGER_TICKS + FALL_TICKS) {
            if (!this.fallPrepared) {
                this.fallPrepared = true;
                this.gravity = 0.14F;
                this.yd = -0.06D - this.random.nextDouble() * 0.06D;
                this.xd *= 0.25D;
                this.zd *= 0.25D;
            }
            this.yd -= 0.04D;
            this.x += this.xd;
            this.y += this.yd;
            this.z += this.zd;

            BlockPos below = BlockPos.containing(this.x, this.y - 0.12D, this.z);
            if (!this.level.getBlockState(below).isAir() || this.y < this.level.getMinBuildHeight() + 1) {
                this.remove();
            }
        } else {
            this.remove();
        }
    }
}
