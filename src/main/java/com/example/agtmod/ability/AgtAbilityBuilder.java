package com.example.agtmod.ability;

import com.example.agtmod.network.ModNetwork;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.MorphData;
import com.kurome.ageofmythology.model.TriConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 用 {@link SkillCastPresentation} 组装 AoM {@link Ability}，对齐动画与效果触发时机。
 */
public final class AgtAbilityBuilder {

    public static final TriConsumer<Level, LivingEntity, Player> NOOP = (level, living, player) -> {};

    private AgtAbilityBuilder() {}

    /**
     * @param onEffect   {@code abilityConsumer}：在 {@link SkillCastPresentation#effectDelayTicks()} 后于服务端执行
     * @param onAnimate  {@code animationConsumer}：在 {@link SkillCastPresentation#animationDelayTicks()} 后执行；默认仅发包播动画
     */
    public static Ability create(
            MorphData morphData,
            SkillCastPresentation presentation,
            TriConsumer<Level, LivingEntity, Player> onEffect,
            TriConsumer<Level, LivingEntity, Player> onAnimate
    ) {
        return new Ability(
                morphData,
                onEffect,
                presentation.effectDelayTicks() - 1,
                onAnimate,
                0,
                NOOP,
                0
        );
    }

    public static Ability create(
            MorphData morphData,
            SkillCastPresentation presentation,
            TriConsumer<Level, LivingEntity, Player> onEffect
    ) {
        return create(
                morphData,
                presentation,
                onEffect,
                (level, living, player) -> broadcastCastAnimation(level, player, presentation)
        );
    }

    public static void broadcastCastAnimation(Level level, Player player, SkillCastPresentation presentation) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ModNetwork.broadcastSkillCastAnim(serverPlayer, presentation);
    }
}
