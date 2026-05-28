package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.block.entity.ModBlockEntities;
import com.example.agtmod.client.renderer.MathematicianRenderer;
import com.example.agtmod.client.renderer.TheoremPedestalRenderer;
import com.example.agtmod.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityClientEvents {
    private ModEntityClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MATHEMATICIAN.get(), MathematicianRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.THEOREM_PEDESTAL.get(), TheoremPedestalRenderer::new);
    }
}
