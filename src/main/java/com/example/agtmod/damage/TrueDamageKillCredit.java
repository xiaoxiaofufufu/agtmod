package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;


public final class TrueDamageKillCredit {


    private static final int LAST_HURT_BY_PLAYER_WINDOW = 100;

    private TrueDamageKillCredit() {}

    public static void recordIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (victim.level().isClientSide() || amount <= 0.0F) {
            return;
        }
        LivingEntityAccessor accessor = (LivingEntityAccessor) victim;
        accessor.agtmod$setLastDamageSource(source);
        accessor.agtmod$getCombatTracker().recordDamage(source, amount);

        Entity attacker = source.getEntity();
        if (attacker instanceof Player player) {
            accessor.agtmod$setLastHurtByPlayer(player);
            accessor.agtmod$setLastHurtByPlayerTime(LAST_HURT_BY_PLAYER_WINDOW);
        } else if (attacker instanceof LivingEntity living) {
            accessor.agtmod$setLastHurtByMob(living);
        }
    }


    public static DamageSource resolveDeathSource(LivingEntity victim, @Nullable DamageSource preferred) {
        if (preferred != null) {
            return preferred;
        }
        DamageSource last = ((LivingEntityAccessor) victim).agtmod$getLastDamageSource();
        return last != null ? last : victim.damageSources().generic();
    }
}
