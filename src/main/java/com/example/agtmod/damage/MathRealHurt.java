package com.example.agtmod.damage;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class MathRealHurt {

    public static void mathrealattack(LivingEntity attack, Entity hurt, double damage) {
        if (hurt instanceof LivingEntity living) {
            TrueDamageService.applyDirectFromAttacker(living, damage, attack);
            attack.sendSystemMessage(Component.literal("真实伤害" + damage));
        }
    }

}
