package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 星空平坦维度内禁止任何生物进入世界（玩家除外）。覆盖自然生成、刷怪笼、刷怪蛋等经加入关卡的途径。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StarFlatSpawnBan {
    private StarFlatSpawnBan() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!ModDimensions.isStarFlat(event.getLevel().dimension())) {
            return;
        }
        if (event.getEntity() instanceof Player) {
            return;
        }
        if (event.getEntity() instanceof LivingEntity && !(event.getEntity() instanceof MathematicianMob)) {
            event.setCanceled(true);
        }
    }
}
