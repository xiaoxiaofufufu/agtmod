package com.example.agtmod.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;


public class MathAttackEvent extends Event {

    private final LivingEntity attacker;
    private final LivingEntity hurtEntity;

    /** @param attacker 发起攻击者（通常为 {@link net.minecraft.world.entity.player.Player}） @param hurtEntity 被击打者 */
    public MathAttackEvent(LivingEntity attacker, LivingEntity hurtEntity) {
        this.attacker = attacker;
        this.hurtEntity = hurtEntity;
    }


    public LivingEntity getHurtEntity(){
        return hurtEntity;

    }
    public LivingEntity getAttacker(){
        return attacker;
    }




}
