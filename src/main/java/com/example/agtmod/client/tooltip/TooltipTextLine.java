package com.example.agtmod.client.tooltip;

import org.jetbrains.annotations.NotNull;


public record TooltipTextLine(@NotNull TooltipSection section, @NotNull String text, int colorArgb) {
}
