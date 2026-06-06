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

/**
 * 权威血池归零时触发原版 {@link LivingEntity#die}（战利品、经验、死亡音效与姿态等）。
 */
public final class TrueDamageDeath {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(TrueDamageDeath.class);

    private TrueDamageDeath() {}

    /**
     * 内联 {@link LivingEntity#die} 的逻辑，同时先设 dead=true 防止 setHealth(0) 递归回 tryFinish。
     */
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
//        accessor.agtmod$setDead(true);  // Mark dead before third-party callbacks can re-enter setHealth().
        entity.die(source);


//        Entity entitySource = source.getEntity();
//        LivingEntity killCredit = entity.getKillCredit();
//
//        if (accessor.agtmod$getDeathScore() >= 0 && killCredit != null) {
//            killCredit.awardKillScore(entity, accessor.agtmod$getDeathScore(), source);
//        }
//        if (entity.isSleeping()) {
//            entity.stopSleeping();
//        }
//        if (!entity.level().isClientSide && entity.hasCustomName()) {
//            LOGGER.info("Named entity died: {}", entity.getCombatTracker().getDeathMessage().getString());
//        }
//        accessor.agtmod$setDead(true);  // 先设 dead，防止后续 setHealth(0) 递归
//        entity.getCombatTracker().recheckStatus();
//        Level level = entity.level();
//        if (level instanceof ServerLevel serverLevel) {
//            if (entitySource == null || entitySource.killedEntity(serverLevel, entity)) {
//                entity.gameEvent(GameEvent.ENTITY_DIE);
//                accessor.agtmod$dropAllDeathLoot(source);
//                accessor.agtmod$createWitherRose(killCredit);
//            }
//            entity.level().broadcastEntityEvent(entity, (byte) 3);
//        }
//        entity.setPose(Pose.DYING);
        if(entity.getType().getDescriptionId().startsWith("entity.dummmmmmy")){
            entity.remove(Entity.RemovalReason.DISCARDED);
        }
        // === 内联结束 ===
    }
}
