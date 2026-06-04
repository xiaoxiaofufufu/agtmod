package com.example.agtmod.client.event;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.renderer.ToolTipRenderer;
import com.example.agtmod.client.tooltip.ColdRainbowNamed;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import com.example.agtmod.client.tooltip.TooltipPlainText;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IsolatedTooltipHandler {
    private static final Map<Integer, ToolTipRenderer.CustomLineSpec> CUSTOM_LINE_SPECS = new ConcurrentHashMap<>();


    private IsolatedTooltipHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTooltipPre(RenderTooltipEvent.Pre event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof IsolatedTooltipTarget)) {
            return;
        }
        event.setCanceled(true);
        List<ClientTooltipComponent> components = event.getComponents();
        ToolTipRenderer.renderIsolatedTooltipComponents(
                event.getGraphics(),
                CustomDynamicFont.customDynamicFont,
                stack,
                event.getX(),
                event.getY(),
                event.getScreenWidth(),
                event.getScreenHeight(),
                event.getTooltipPositioner(),
                components,
                CUSTOM_LINE_SPECS
        );
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof IsolatedTooltipTarget)) {
            return;
        }

        List<Either<net.minecraft.network.chat.FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        CUSTOM_LINE_SPECS.clear();

        boolean checkTitle = stack.getItem() instanceof ColdRainbowNamed;
        String titlePlain = "";

        for (int i = 0; i < elements.size(); i++) {
            Either<net.minecraft.network.chat.FormattedText, TooltipComponent> entry = elements.get(i);
            if (entry.left().isEmpty()) {
                // 右值组件（如 Curios 注入的 TooltipComponent）不需要文本渲染，
                // 加 sentinel 防止文本轮走默认 renderText() 产生重复白色文本。
                CUSTOM_LINE_SPECS.put(i, new ToolTipRenderer.CustomLineSpec(null, ToolTipRenderer.CustomEffect.COLD_RAINBOW_ONLY));
                continue;
            }

            FormattedText ft = entry.left().get();
            String plain = flattenFormattedText(ft);

            if (i == 0 && checkTitle) {
                titlePlain = plain;
                continue;
            }

            String translationKey = extractTranslationKey(ft);
            if (translationKey == null) {
                continue;
            }

            ToolTipRenderer.CustomEffect effect;
            if (translationKey.startsWith("agtmod.tooltip.math.desc")) {
                effect = ToolTipRenderer.CustomEffect.COMMON_TYPEWRITER;
            } else if (translationKey.startsWith("agtmod.tooltip.math.constructofgeometry") || translationKey.startsWith("agtmod.tooltip.math.knowledgepoint") || translationKey.startsWith("agtmod.tooltip.math.knowledgecomprehension")) {
                effect = ToolTipRenderer.CustomEffect.MATH_GLITCH;
            } else {
                continue;
            }

            CUSTOM_LINE_SPECS.put(i, new ToolTipRenderer.CustomLineSpec(plain, effect));
        }

        if (checkTitle && !titlePlain.isEmpty()) {
            CUSTOM_LINE_SPECS.put(0, new ToolTipRenderer.CustomLineSpec(titlePlain, ToolTipRenderer.CustomEffect.COLD_RAINBOW_ONLY));
        }
    }

    private static String extractTranslationKey(FormattedText text) {
        if (text instanceof Component c && c.getContents() instanceof TranslatableContents tc) {
            return tc.getKey();
        }
        return null;
    }

    private static String flattenFormattedText(FormattedText text) {
        if (text instanceof Component c) {
            return TooltipPlainText.toPlain(c);
        }
        StringBuilder sb = new StringBuilder();
        text.visit((content) -> {
            sb.append(content);
            return java.util.Optional.empty();
        });
        return sb.toString();
    }
}
