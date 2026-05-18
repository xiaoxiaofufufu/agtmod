package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 权威血池归零时触发原版 {@link LivingEntity#die}（战利品、经验、死亡音效与姿态等）。
 */
public final class TrueDamageDeath {

    private TrueDamageDeath() {}

    public static void tryFinish(LivingEntity entity, @Nullable DamageSource preferredSource) {
        if (entity.level().isClientSide()) {
            return;
        }
        LivingEntityAccessor accessor = (LivingEntityAccessor) entity;
        if (accessor.agtmod$getDead() || entity.isRemoved()) {
            return;
        }
        if (TrueHealthManager.getEffectiveHealth(entity) > 0.0F) {
            return;
        }
        DamageSource source = TrueDamageKillCredit.resolveDeathSource(entity, preferredSource);
        entity.die(source);
    }
}
