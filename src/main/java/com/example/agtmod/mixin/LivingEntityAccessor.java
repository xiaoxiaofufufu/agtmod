package com.example.agtmod.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("DATA_HEALTH_ID")
    EntityDataAccessor<Float> getHealthKey();

    /** 绕过 protected，供真实伤害等非原版 hurt 链扣血后播放受击音效 */
    @Invoker("playHurtSound")
    void agtmod$invokePlayHurtSound(DamageSource damageSource);
}
