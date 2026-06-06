package com.example.agtmod.ability;

import com.example.agtmod.network.ModNetwork;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.MorphData;
import com.kurome.ageofmythology.model.TriConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


public final class AgtAbilityBuilder {

    public static final TriConsumer<Level, LivingEntity, Player> NOOP = (level, living, player) -> {};

    private AgtAbilityBuilder() {}


    public static Ability create(
            MorphData morphData,
            SkillCastPresentation presentation,
            TriConsumer<Level, LivingEntity, Player> onEffect,
            TriConsumer<Level, LivingEntity, Player> onAnimate
    ) {
        return new Ability(
                morphData,
                onEffect,
                0,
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
                null
        );
    }

    public static void broadcastCastAnimation(Level level, Player player, SkillCastPresentation presentation) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ModNetwork.broadcastSkillCastAnim(serverPlayer, presentation);
    }
}
