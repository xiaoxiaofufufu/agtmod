package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;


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
