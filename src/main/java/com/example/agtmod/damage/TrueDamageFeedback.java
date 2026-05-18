package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 真实伤害绕过 {@link LivingEntity#hurt} 时补上服务端一侧的原版受击反馈：
 * 红闪与击退朝向同步（{@link ServerLevel#broadcastDamageEvent}）、受击音效（{@link LivingEntity#playHurtSound}）。
 */
public final class TrueDamageFeedback {

    private TrueDamageFeedback() {}

    public static void applyServer(LivingEntity victim, @Nullable DamageSource source) {
        if (victim.level().isClientSide()) {
            return;
        }
        DamageSource src = source != null ? source : victim.damageSources().generic();

        victim.hurtDuration = 10;
        victim.hurtTime = victim.hurtDuration;

        Entity direct = src.getDirectEntity();
        Entity causing = src.getEntity();
        Entity ref = direct != null ? direct : causing;
        float damageYaw;
        if (ref != null) {
            double dx = ref.getX() - victim.getX();
            double dz = ref.getZ() - victim.getZ();
            damageYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI) - (double) victim.getYRot());
            if (victim.isAlive()) {
                double kx = dx;
                double kz = dz;
                while (kx * kx + kz * kz < 1.0E-4) {
                    kx = (victim.getRandom().nextDouble() - victim.getRandom().nextDouble()) * 0.01;
                    kz = (victim.getRandom().nextDouble() - victim.getRandom().nextDouble()) * 0.01;
                }
                victim.knockback(0.4D, kx, kz);
                victim.hurtMarked = true;
            }
        } else {
            damageYaw = 0.0F;
        }
        victim.animateHurt(damageYaw);

        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastDamageEvent(victim, src);
        }

        ((LivingEntityAccessor) (Object) victim).agtmod$invokePlayHurtSound(src);
    }
}
