package com.example.agtmod.client.renderer;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import com.example.agtmod.item.math.Mathmetical;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderTooltipEvent;
import org.joml.Vector2ic;

import java.util.Map;
import java.util.List;

public final class ToolTipRenderer {
    public enum CustomEffect {
        MATH_GLITCH,
        COMMON_TYPEWRITER,
        COLD_RAINBOW_ONLY
    }

    public record CustomLineSpec(String plainText, CustomEffect effect) {
    }

    private static int lastTooltipSignature = 0;
    private static long tooltipStartMs = 0L;

    private ToolTipRenderer() {
    }

    public static void removeColor(RenderTooltipEvent.Color event) {
        // 隔离 tooltip 物品在 Pre 阶段已取消渲染，不会触发 Color；保留给其他物品的兼容性逻辑
        if (event.getItemStack().getItem() instanceof IsolatedTooltipTarget) {
            event.setBackgroundStart(0);
            event.setBackgroundEnd(0);
            event.setBorderStart(0);
            event.setBorderEnd(0);
        }
    }

    private static ResourceLocation getPath(String part) {
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "textures/tooltip/" + part + ".png");
    }

    private static void innerBlit(GuiGraphics guiGraphics, ResourceLocation atlasLocation, int x, int y, int width, int height) {
        guiGraphics.blit(atlasLocation, x, y, 0, 0, width, height, width, height);
    }




    /**
     * 自绘 tooltip 背景，但文本/图像内容来自 Forge 最终组件（包含其他 mod 注入字段与样式）。
     */
    public static void renderIsolatedTooltipComponents(
            GuiGraphics graphics,
            Font font,
            ItemStack stack,
            int mouseX,
            int mouseY,
            int screenWidth,
            int screenHeight,
            ClientTooltipPositioner positioner,
            List<ClientTooltipComponent> components,
            Map<Integer, CustomLineSpec> customLineSpecs
    ) {
        int width = 0;
        int height = components.size() == 1 ? -2 : 0;
        for (ClientTooltipComponent component : components) {
            width = Math.max(width, component.getWidth(font));
            height += component.getHeight();
        }
        if (width <= 0 || height <= 0) {
            return;
        }

        Vector2ic origin = positioner.positionTooltip(screenWidth, screenHeight, mouseX, mouseY, width, height);
        int x = origin.x();
        int y = origin.y();
        updateTooltipSession(stack, components, width, height);

//        if (stack.getItem() instanceof Mathmetical) {
//
//        } else {
//            graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF100010);
//            graphics.fill(x, y, x + width, y + height, 0xF0100010);
//        }
        renderBackGround(graphics, x, y, width, height);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        long now = System.currentTimeMillis();
        int lineY = y;
        for (int i = 0; i < components.size(); ++i) {
            ClientTooltipComponent component = components.get(i);
            int drawX = (i == 0) ? x + (width - component.getWidth(font)) / 2 : x;
            CustomLineSpec spec = customLineSpecs.get(i);
            if (spec != null) {
                renderCustomLine(graphics, font, drawX, lineY, i, spec, now);
            } else {
                int drawY = lineY;
                int finalDrawX = drawX;
                CustomDynamicFont.runWithExplicitColors(() ->
                        component.renderText(font, finalDrawX, drawY, graphics.pose().last().pose(), graphics.bufferSource())
                );
            }
            lineY += component.getHeight();
        }
        lineY = y;
        for (int i = 0; i < components.size(); ++i) {
            ClientTooltipComponent component = components.get(i);
            component.renderImage(font, x, lineY, graphics);
            lineY += component.getHeight() + (i == 0 ? 2 : 0);
        }
        graphics.pose().popPose();
        graphics.bufferSource().endBatch();
    }

    /**
     * 花屏式闪烁：直接跳位并短暂停留，无过渡，然后瞬间回位。
     */
    private static int[] computeLineFlashOffset(long nowMs, int lineIndex) {
        final long periodMs = 3200L;
        final long holdMs = 75L;
        long shifted = nowMs + (lineIndex * 257L);
        long phase = Math.floorMod(shifted, periodMs);
        if (phase >= holdMs) {
            return new int[]{0, 0};
        }
        long burst = Math.floorDiv(shifted, periodMs);
        long seed = burst * 1103515245L + lineIndex * 12345L + 0x9E3779B97F4A7C15L;
        int dx = (int) (Math.floorMod(seed, 9) - 4);      // [-4, 4]
        int dy = (int) (Math.floorMod(seed >> 7, 7) - 3); // [-3, 3]
        if (dx == 0 && dy == 0) {
            dx = 2;
        }
        return new int[]{dx, dy};
    }

    private static void renderCustomLine(GuiGraphics graphics, Font font, int baseX, int baseY, int lineIndex, CustomLineSpec spec, long now) {
        String text = spec.plainText();
        if (text == null || text.isEmpty()) {
            return;
        }
        if (spec.effect() == CustomEffect.MATH_GLITCH) {
            int[] offset = computeLineFlashOffset(now, lineIndex);
            int drawX = baseX + offset[0];
            int drawY = baseY + offset[1];
            drawColdRainbowString(graphics, font, text, drawX, drawY, now, lineIndex, false);
            if (offset[0] != 0 || offset[1] != 0) {
                // 闪烁停留期间增加重影。
                drawColdRainbowString(graphics, font, text, drawX + 1, drawY, now + 45L, lineIndex, true);
                drawColdRainbowString(graphics, font, text, drawX - 1, drawY + 1, now + 90L, lineIndex, true);
            }
        } else if (spec.effect() == CustomEffect.COMMON_TYPEWRITER) {
            int visibleCodePoints = Math.min(
                    text.codePointCount(0, text.length()),
                    (int) (((now - tooltipStartMs) / 1000.0F) * 15.0F)
            );
            String visible = substringByCodePoint(text, visibleCodePoints);
            drawColdRainbowString(graphics, font, visible, baseX, baseY, now, lineIndex, false);
        } else if (spec.effect() == CustomEffect.COLD_RAINBOW_ONLY) {
            drawColdRainbowString(graphics, font, text, baseX, baseY, now, lineIndex, false);
        }
    }

    private static void drawColdRainbowString(
            GuiGraphics graphics,
            Font font,
            String text,
            int x,
            int y,
            long nowMs,
            int lineIndex,
            boolean ghost
    ) {
        int cursorX = x;
        int charPos = 0;
        for (int offset = 0; offset < text.length(); ) {
            int cp = text.codePointAt(offset);
            String ch = new String(Character.toChars(cp));
            int color = coldRainbowColor(nowMs, lineIndex, charPos, ghost);
            int drawX = cursorX;
            CustomDynamicFont.runWithExplicitColors(() -> graphics.drawString(font, ch, drawX, y, color, false));
            cursorX += font.width(ch);
            offset += Character.charCount(cp);
            charPos++;
        }
    }

    private static int coldRainbowColor(long nowMs, int lineIndex, int charPos, boolean ghost) {
        // 黑白炫彩：用亮度波在字符间流动，过渡连续且速度更快。
        double t = (nowMs % 120000L) / 1000.0D;
        double phase = t * 6.2D + lineIndex * 0.9D + charPos * 0.42D;
        double waveA = Math.sin(phase);
        double waveB = Math.sin(phase * 0.58D + 1.7D);
        double wave = waveA * 0.72D + waveB * 0.28D;
        float brightness = 0.68F + (float) (wave * 0.22D); // 约 [0.46, 0.90]
        brightness = clamp01(brightness);
        int gray = Math.round(brightness * 255.0F);
        int alpha = ghost ? 0x88 : 0xFF;
        return (alpha << 24) | (gray << 16) | (gray << 8) | gray;
    }

    private static void updateTooltipSession(ItemStack stack, List<ClientTooltipComponent> components, int width, int height) {
        int signature = 17;
        signature = 31 * signature + stack.getItem().hashCode();
        signature = 31 * signature + stack.getHoverName().getString().hashCode();
        signature = 31 * signature + components.size();
        signature = 31 * signature + width;
        signature = 31 * signature + height;
        if (signature != lastTooltipSignature) {
            lastTooltipSignature = signature;
            tooltipStartMs = System.currentTimeMillis();
        }
    }

    private static String substringByCodePoint(String text, int cpCount) {
        if (cpCount <= 0) {
            return "";
        }
        int total = text.codePointCount(0, text.length());
        if (cpCount >= total) {
            return text;
        }
        int end = text.offsetByCodePoints(0, cpCount);
        return text.substring(0, end);
    }

    private static float clamp01(float v) {
        if (v < 0.0F) return 0.0F;
        return Math.min(v, 1.0F);
    }

    public static void renderSwordCharacter(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 400);
        RenderSystem.enableBlend();
        innerBlit(guiGraphics, getPath("sword_character"), x - 85, y - 8, 80, 80);
        RenderSystem.disableBlend();
        guiGraphics.pose().popPose();
    }

    public static void renderBackGround(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 400);
        RenderSystem.enableBlend();
        int horizanstart = x - 9;
        int verticalstart = y - 6;
        int verticalend = verticalstart + height - 8;
        int horizanend = horizanstart + width - 6;

        innerBlit(guiGraphics, getPath("back_ground2_left_up"), horizanstart, verticalstart, 20, 20);
        innerBlit(guiGraphics, getPath("back_ground2_right_up"), horizanend, verticalstart, 20, 20);
        innerBlit(guiGraphics, getPath("back_ground2_left_down"), horizanstart, verticalend, 20, 20);
        innerBlit(guiGraphics, getPath("back_ground2_right_down"), horizanend, verticalend, 20, 20);
        innerBlit(guiGraphics, getPath("back_ground2_up"), horizanstart + 20, verticalstart, width - 26, 3);
        innerBlit(guiGraphics, getPath("back_ground2_down"), horizanstart + 20, verticalend + 17, width - 26, 3);
        innerBlit(guiGraphics, getPath("back_ground2_right"), horizanend + 17, verticalstart + 20, 3,height - 28 );
        innerBlit(guiGraphics, getPath("back_ground2_left"), horizanstart, verticalstart + 20, 3, height - 28);
        guiGraphics.pose().translate(0, 0, -1);
        innerBlit(guiGraphics, getPath("back_ground2_center"), x - 6, y - 3, width + 8, height + 6);
        RenderSystem.disableBlend();
        guiGraphics.pose().popPose();
    }
}
