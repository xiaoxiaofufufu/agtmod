package com.example.agtmod.client.tooltip;

import com.example.agtmod.client.renderer.ToolTipRenderer;
import net.minecraft.client.gui.Font;

/**
 * 与 {@link ToolTipRenderer} 成套的尺寸常量。
 */
public final class ToolTipRendererLayout {
    public static final int PAD_X = 4;
    public static final int PAD_Y = 4;
    /** 行距增量（在 {@link Font#lineHeight} 之上） */
    public static final int LINE_SPACING = 2;

    private ToolTipRendererLayout() {
    }

    public static int lineHeight(Font font) {
        return font.lineHeight + LINE_SPACING;
    }
}
