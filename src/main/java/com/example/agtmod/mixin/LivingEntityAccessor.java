package com.example.agtmod.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("DATA_HEALTH_ID")
    EntityDataAccessor<Float> getHealthKey();

    @Accessor("dead")
    boolean agtmod$getDead();

    @Accessor("dead")
    @Mutable
    void agtmod$setDead(boolean dead);

    @Accessor("deathScore")
    int agtmod$getDeathScore();

    @Invoker("dropAllDeathLoot")
    void agtmod$dropAllDeathLoot(DamageSource source);

    @Invoker("createWitherRose")
    void agtmod$createWitherRose(LivingEntity livingEntity);

    @Accessor("lastDamageSource")
    DamageSource agtmod$getLastDamageSource();

    @Accessor("lastDamageSource")
    @Mutable
    void agtmod$setLastDamageSource(DamageSource source);

    @Accessor("lastHurtByPlayer")
    @Mutable
    void agtmod$setLastHurtByPlayer(Player player);

    @Accessor("lastHurtByPlayerTime")
    @Mutable
    void agtmod$setLastHurtByPlayerTime(int ticks);

    @Accessor("lastHurtByMob")
    @Mutable
    void agtmod$setLastHurtByMob(LivingEntity mob);

    @Accessor("combatTracker")
    CombatTracker agtmod$getCombatTracker();

    /** 绕过 protected，供真实伤害等非原版 hurt 链扣血后播放受击音效 */
    @Invoker("playHurtSound")
    void agtmod$invokePlayHurtSound(DamageSource damageSource);
}
