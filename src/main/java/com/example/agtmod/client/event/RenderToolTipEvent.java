package com.example.agtmod.client.event;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.renderer.ToolTipRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT,modid = ExampleMod.MODID,bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RenderToolTipEvent {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void RenderTooltip(RenderTooltipEvent.Color event) {
        ToolTipRenderer.removeColor(event);
    }

}
