package com.example.agtmod.damage;

import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class TrueHealthManager {

    public static final float UNINITIALIZED = -1.0F;

    public static EntityDataAccessor<Float> MATH_REAL_HEALTH_DATA;

    public static boolean isUninitialized(LivingEntity entity) {
        return entity.getEntityData().get(MATH_REAL_HEALTH_DATA) == UNINITIALIZED;
    }

    public static float getEffectiveHealth(LivingEntity entity) {
        if (isUninitialized(entity)) {
            return rawVanillaHealth(entity);
        }
        return getStoredTrueHealth(entity);
    }

    public static float getStoredTrueHealth(LivingEntity entity) {
        return entity.getEntityData().get(MATH_REAL_HEALTH_DATA);
    }

    public static float rawVanillaHealth(LivingEntity entity) {
        return entity.getEntityData().get(((LivingEntityAccessor) entity).getHealthKey());
    }

    public static void ensureInitialized(LivingEntity entity) {
        if (!isUninitialized(entity)) {
            return;
        }
        float v = rawVanillaHealth(entity);
        float max = entity.getMaxHealth();
        float clamped = Mth.clamp(v, 0.0F, max);
        entity.getEntityData().set(MATH_REAL_HEALTH_DATA, clamped);
        ReflectiveSyncedHealthMirror.applyMirrorsForInit(entity, clamped);
    }

    public static void setTrueHealth(LivingEntity entity, float health, @Nullable DamageSource deathSource) {
        ensureInitialized(entity);
        float max = entity.getMaxHealth();
        float clamped = Mth.clamp(health, 0.0F, max);
        EntityDataAccessor<Float> healthKey = ((LivingEntityAccessor) entity).getHealthKey();
        entity.getEntityData().set(MATH_REAL_HEALTH_DATA, clamped);
        entity.getEntityData().set(healthKey, clamped);
        ReflectiveSyncedHealthMirror.applyMirrors(entity, clamped, healthKey, MATH_REAL_HEALTH_DATA);

        if (clamped <= 0.0F) {
            TrueDamageDeath.tryFinish(entity, deathSource);
        }
    }

    public static void agtmod$setHealth(LivingEntity entity, float health, @Nullable DamageSource deathSource) {
        ensureInitialized(entity);
        float max = entity.getMaxHealth();
        float clamped = Mth.clamp(health, 0.0F, max);
        EntityDataAccessor<Float> healthKey = ((LivingEntityAccessor) entity).getHealthKey();
        entity.getEntityData().set(MATH_REAL_HEALTH_DATA, clamped);
        entity.getEntityData().set(healthKey, clamped);
        ReflectiveSyncedHealthMirror.applyMirrors(entity, clamped, healthKey, MATH_REAL_HEALTH_DATA);

    }

    /** @return 是否实际扣除了生命值（用于触发受击动画/音效） */
    public static boolean applyTrueDamage(LivingEntity entity, float damage, @Nullable DamageSource damageSource) {
        if (damage <= 0.0F || entity == null || ((LivingEntityAccessor) entity).agtmod$getDead()) {
            return false;
        }
        if (entity instanceof MathematicianMob mob) {
            damage = mob.applyNonRealDamageCap(damage, damageSource);
            if (damage <= 0.0F) {
                return false;
            }
        }
        DamageSource src = damageSource != null ? damageSource : entity.damageSources().generic();
        TrueDamageKillCredit.recordIncomingDamage(entity, src, damage);
        ensureInitialized(entity);
        float cur = getStoredTrueHealth(entity);
        setTrueHealth(entity, cur - damage, src);
        return true;
    }

    public static void applyLoadedNbt(LivingEntity living, CompoundTag tag) {
        float max = living.getMaxHealth();
        EntityDataAccessor<Float> healthKey = ((LivingEntityAccessor) living).getHealthKey();
        if (tag.contains("Math_Real_Health")) {
            float h = Mth.clamp(tag.getFloat("Math_Real_Health"), 0.0F, max);
            living.getEntityData().set(MATH_REAL_HEALTH_DATA, h);
            living.getEntityData().set(healthKey, h);
            ReflectiveSyncedHealthMirror.applyMirrors(living, h, healthKey, MATH_REAL_HEALTH_DATA);
        } else {
            float v = Mth.clamp(rawVanillaHealth(living), 0.0F, max);
            living.getEntityData().set(MATH_REAL_HEALTH_DATA, v);
            ReflectiveSyncedHealthMirror.applyMirrors(living, v, healthKey, MATH_REAL_HEALTH_DATA);
        }
    }
}
