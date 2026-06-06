package com.example.agtmod.client.tooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;


public final class IsolatedTooltipHelper {

    public static final int DEFAULT_TITLE_COLOR = 0xFFFFFFFF;

    public static final int DEFAULT_BODY_COLOR = 0xFFAAAAAA;

    private IsolatedTooltipHelper() {
    }

    @OnlyIn(Dist.CLIENT)
    public static void defaultCollect(@NotNull ItemStack stack, @NotNull List<TooltipTextLine> out) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        TooltipFlag flag = mc.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;

        out.add(new TooltipTextLine(
                TooltipSection.TITLE,
                TooltipPlainText.toPlain(stack.getHoverName()),
                DEFAULT_TITLE_COLOR
        ));

        List<Component> hover = new ArrayList<>();
        stack.getItem().appendHoverText(stack, level, hover, flag);
        for (Component c : hover) {
            out.add(new TooltipTextLine(
                    TooltipSection.BODY,
                    TooltipPlainText.toPlain(c),
                    DEFAULT_BODY_COLOR
            ));
        }
    }
}
