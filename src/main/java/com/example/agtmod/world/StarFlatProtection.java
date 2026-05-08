package com.example.agtmod.world;

import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.example.agtmod.ExampleMod;

/**
 * 星空平坦维度：阻止方块被破坏（创造模式可绕过以便调试）。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID)
public final class StarFlatProtection {
    private StarFlatProtection() {}

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Level level = event.getLevel() instanceof Level l ? l : null;
        if (level == null || !ModDimensions.isStarFlat(level.dimension())) {
            return;
        }
        if (event.getPlayer() != null && event.getPlayer().getAbilities().instabuild) {
            return;
        }
        event.setCanceled(true);
    }
}
