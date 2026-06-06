package com.example.agtmod.damage;

import com.example.agtmod.damage.damagesource.ModDamageSource;
import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;


public final class TrueDamageService {

    private TrueDamageService() {}

    /** 事件/物品等直接扣血（不经原版 hurt 链）。 */
    public static void applyDirectTrueDamage(LivingEntity victim, float damageAmount, @Nullable DamageSource deathSource) {
        DamageSource src = deathSource != null ? deathSource : pickDeathSource(victim, null);
        if (TrueHealthManager.applyTrueDamage(victim, damageAmount, src)) {
            TrueDamageFeedback.applyServer(victim, src);
        }
    }


    public static boolean applyMathRealDamagePipeline(LivingEntity victim, float amount, DamageSource source) {
        if (victim == null || ((LivingEntityAccessor) victim).agtmod$getDead()) {
            return false;
        }
        if (TrueHealthManager.getEffectiveHealth(victim) <= 0.0F) {
            return false;
        }
        if (amount <= 0.0F) {
            return false;
        }
        DamageSource src = source != null ? source : pickDeathSource(victim, null);
        if (!TrueHealthManager.applyTrueDamage(victim, amount, src)) {
            return false;
        }
        TrueDamageFeedback.applyServer(victim, src);
        return true;
    }

    private static DamageSource pickDeathSource(LivingEntity victim, @Nullable DamageSource preferred) {
        if (preferred != null) {
            return preferred;
        }
        return victim.damageSources().generic();
    }

    public static void applyDirectFromAttacker(LivingEntity victim, double damage, LivingEntity attacker) {
        if (!(damage > 0) || victim == null || attacker == null) {
            return;
        }
        applyDirectTrueDamage(victim, (float) damage, new ModDamageSource(MathDamageSources.MATH_REAL_DAMAGE, attacker));
    }
}
