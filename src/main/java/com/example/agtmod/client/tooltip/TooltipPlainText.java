package com.example.agtmod.client.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;


public final class TooltipPlainText {
    private TooltipPlainText() {
    }

    public static @NotNull String toPlain(@NotNull Component component) {
        StringBuilder sb = new StringBuilder();
        component.visit((style, text) -> {
            sb.append(text);
            return Optional.empty();
        }, Style.EMPTY);
        return sb.toString();
    }

    public static @NotNull String flatten(@NotNull FormattedCharSequence sequence) {
        StringBuilder sb = new StringBuilder();
        sequence.accept((index, style, codePoint) -> {
            sb.appendCodePoint(codePoint);
            return true;
        });
        return sb.toString();
    }
}
