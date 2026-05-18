package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * 真实伤害绕过 {@link LivingEntity#hurt} 时，补齐击杀归因（战利品表、经验球、统计与凋灵玫瑰等依赖的字段）。
 */
public final class TrueDamageKillCredit {

    /** 与原版 {@link LivingEntity} 在玩家造成伤害时写入的窗口一致。 */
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

    /** 死亡兜底：优先用最后一次伤害来源，否则 generic。 */
    public static DamageSource resolveDeathSource(LivingEntity victim, @Nullable DamageSource preferred) {
        if (preferred != null) {
            return preferred;
        }
        DamageSource last = ((LivingEntityAccessor) victim).agtmod$getLastDamageSource();
        return last != null ? last : victim.damageSources().generic();
    }
}
