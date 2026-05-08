package com.example.agtmod.client.tooltip;

import org.jetbrains.annotations.NotNull;

/**
 * 已剥离 {@link net.minecraft.network.chat.Style} 的纯文本行，由自绘保证字体与颜色。
 */
public record TooltipTextLine(@NotNull TooltipSection section, @NotNull String text, int colorArgb) {
}
