package com.example.agtmod.agent;

import com.example.agtmod.damage.TrueHealthManager;
import com.example.agtmod.entity.MathematicianMob;
import net.minecraft.world.entity.LivingEntity;

public final class AgentBridge {

    private static final float UNINITIALIZED = -1.0F;

    private AgentBridge() {}

    public static float getLivingEntityHealth(Object entity) {
        if (!(entity instanceof LivingEntity livingEntity)) return UNINITIALIZED;
        return TrueHealthManager.getEffectiveHealth(livingEntity);
    }

    public static void setLivingEntityHealth(Object entity, float health) {
        if (!(entity instanceof LivingEntity livingEntity)) return;

        if (livingEntity.getType().getDescriptionId().startsWith("entity.dummmmmmy")
                || livingEntity.getType().getDescriptionId().startsWith("entity.tester")) {
            return;
        }

        float cur = TrueHealthManager.getEffectiveHealth(livingEntity);
        float delta = health - cur;

        float finalHealth = health;
        if (delta < 0.0F && livingEntity instanceof MathematicianMob mob) {
            float rawDmg = -delta;
            float capped = mob.applyNonRealDamageCap(rawDmg, null);
            finalHealth = cur - capped;
        }

        TrueHealthManager.agtmod$setHealth(livingEntity, finalHealth, null);
    }
}