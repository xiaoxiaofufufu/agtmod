package com.example.agtmod.damage;

import com.example.agtmod.damage.damagesource.ModDamageSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 统一入口：所有「绝对真实伤害」扣血、死亡与 {@link LivingEntity#hurt} / {@link LivingEntity#actuallyHurt} 短路逻辑。
 */
public final class TrueDamageService {

    private TrueDamageService() {}

    /** 事件/物品等直接扣血（不经原版 hurt 链）。 */
    public static void applyDirectTrueDamage(LivingEntity victim, float damageAmount, @Nullable DamageSource deathSource) {
        TrueHealthManager.applyTrueDamage(victim, damageAmount, deathSource);
    }

    /**
     * {@link LivingEntity#hurt} 与 {@link LivingEntity#actuallyHurt} 共用：扣权威血池，绕过护甲/抗性/后续 ModifyArg。
     * 受击音效由 Mixin 负责（{@code playHurtSound} 为 protected）。
     */
    public static boolean applyMathRealDamagePipeline(LivingEntity victim, float amount, DamageSource source) {
        if (victim == null || !victim.isAlive()) {
            return false;
        }
        if (amount <= 0.0F) {
            return false;
        }
        TrueHealthManager.applyTrueDamage(victim, amount, source != null ? source : pickDeathSource(victim, null));
        return true;
    }

    private static DamageSource pickDeathSource(LivingEntity victim, @Nullable DamageSource preferred) {
        if (preferred != null) {
            return preferred;
        }
        return victim.damageSources().generic();
    }

    /** 攻击链：使用注册的伤害类型构造来源。 */
    public static void applyDirectFromAttacker(LivingEntity victim, double damage, LivingEntity attacker) {
        if (!(damage > 0) || victim == null || attacker == null) {
            return;
        }
        applyDirectTrueDamage(victim, (float) damage, new ModDamageSource(MathDamageSources.MATH_REAL_DAMAGE, attacker));
    }
}
