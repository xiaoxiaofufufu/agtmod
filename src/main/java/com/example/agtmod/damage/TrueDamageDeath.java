package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;


public final class TrueDamageDeath {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(TrueDamageDeath.class);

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

        if(entity.getType().getDescriptionId().startsWith("entity.dummmmmmy")){
            entity.remove(Entity.RemovalReason.DISCARDED);
        }
    }
}
