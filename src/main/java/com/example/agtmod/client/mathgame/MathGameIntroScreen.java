package com.example.agtmod.client.mathgame;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameType;
import com.example.agtmod.network.MathGameBeginPacket;
import com.example.agtmod.network.MathGameResultPacket;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.OpenMathGamePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

/** 做题前的准备界面；点击开始后才打开 {@link MathGameScreen} 并开始计时 */
public final class MathGameIntroScreen extends Screen {

    private static final int FOOTER = 36;
    private static final int MARGIN = 12;

    private final OpenMathGamePacket packet;
    private boolean navigatingToGame;
    private int scroll;
    private int maxScroll;

    public MathGameIntroScreen(OpenMathGamePacket packet) {
        super(Component.translatable("agtmod.mathgame.intro.title"));
        this.packet = packet;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        this.addRenderableWidget(
                Button.builder(Component.translatable("agtmod.mathgame.intro.start"), b -> startGame())
                        .bounds(cx - 80, this.height - 28, 160, 20)
                        .build());
        super.init();
    }

    private void startGame() {
        if (navigatingToGame || this.minecraft == null) {
            return;
        }
        navigatingToGame = true;
        ModNetwork.sendMathGameBeginToServer(new MathGameBeginPacket(packet.sessionId()));
        this.minecraft.setScreen(new MathGameScreen(packet));
    }

    @Override
    public void onClose() {
        if (!navigatingToGame) {
            ModNetwork.sendMathGameResultToServer(
                    new MathGameResultPacket(packet.sessionId(), MathGameResultPacket.REASON_ABORT, new CompoundTag()));
        }
        super.onClose();
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scroll -= (int) (delta * 11);
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xE0101010);

        int clipTop = MARGIN;
        int clipBottom = this.height - FOOTER;
        int viewport = clipBottom - clipTop;
        int maxW = this.width - 2 * MARGIN;

        int totalHeight = measureContentHeight(maxW);
        maxScroll = Math.max(0, totalHeight - viewport);
        scroll = Mth.clamp(scroll, 0, maxScroll);

        int y = clipTop - scroll;

        int titleX = this.width / 2 - this.font.width(this.title) / 2;
        if (y + this.font.lineHeight > clipTop && y < clipBottom) {
            g.drawString(this.font, this.title, titleX, y, 0xFFFFFF, false);
        }
        y += this.font.lineHeight + 6;

        MathematicianTier tier = MathematicianTier.fromIndex(packet.tierIndex());
        Component tierLine = Component.translatable(
                "agtmod.mathgame.intro.line_tier",
                Component.translatable("entity.agtmod.mathematician.tier." + tier.getIndex()));
        y = drawWrapped(g, tierLine, MARGIN, y, maxW, 0xCCCCCC, clipTop, clipBottom) + 4;

        Component modeLine = Component.translatable("agtmod.mathgame.intro.line_mode", modeName());
        y = drawWrapped(g, modeLine, MARGIN, y, maxW, 0xAACCF0, clipTop, clipBottom) + 8;

        Component rulesHeader = Component.translatable("agtmod.mathgame.intro.section.rules");
        y = drawRulesBlock(g, rulesHeader, MARGIN, y, maxW, clipTop, clipBottom);

        int sec = packet.durationTicks() / 20;
        Component timerBody = Component.translatable("agtmod.mathgame.intro.timer", sec, packet.durationTicks());
        y = drawSection(
                g,
                Component.translatable("agtmod.mathgame.intro.section.timer"),
                timerBody,
                MARGIN,
                y,
                maxW,
                clipTop,
                clipBottom);

        Component scoreBody = Component.translatable("agtmod.mathgame.intro.score");
        drawSection(
                g,
                Component.translatable("agtmod.mathgame.intro.section.score"),
                scoreBody,
                MARGIN,
                y,
                maxW,
                clipTop,
                clipBottom);

        if (maxScroll > 0) {
            Component scrollHint = Component.translatable("agtmod.mathgame.intro.scroll_hint");
            g.drawString(this.font, scrollHint, MARGIN, clipBottom + 2, 0x808080, false);
        }

        super.render(g, mx, my, pt);
    }

    private int measureContentHeight(int maxW) {
        int h = 0;
        h += this.font.lineHeight + 6;

        h += wrappedLineCount(Component.translatable(
                "agtmod.mathgame.intro.line_tier",
                Component.translatable(
                        "entity.agtmod.mathematician.tier." + MathematicianTier.fromIndex(packet.tierIndex()).getIndex())),
                maxW)
                * this.font.lineHeight
                + 4;
        h += wrappedLineCount(Component.translatable("agtmod.mathgame.intro.line_mode", modeName()), maxW)
                * this.font.lineHeight
                + 8;

        h += rulesBlockHeight(maxW);
        h += sectionLineCount(
                Component.translatable("agtmod.mathgame.intro.section.timer"),
                Component.translatable(
                        "agtmod.mathgame.intro.timer", packet.durationTicks() / 20, packet.durationTicks()),
                maxW);
        h += sectionLineCount(
                Component.translatable("agtmod.mathgame.intro.section.score"),
                Component.translatable("agtmod.mathgame.intro.score"),
                maxW);
        return h;
    }

    private int sectionLineCount(Component header, Component body, int maxW) {
        int lines = 1 + wrappedLineCount(body, maxW);
        return lines * this.font.lineHeight + 2 + 4;
    }

    private int rulesBlockHeight(int maxW) {
        String base = ruleKey(gameType());
        int lh = this.font.lineHeight;
        int h = lh;
        h += wrappedLineCount(Component.translatable(base), maxW) * lh + 2;
        h += wrappedLineCount(Component.translatable(base + ".detail"), maxW) * lh + 2;
        h += wrappedLineCount(Component.translatable(base + ".example"), maxW) * lh + 4;
        return h;
    }

    private int drawRulesBlock(
            GuiGraphics g, Component rulesHeader, int x, int y, int maxW, int clipTop, int clipBottom) {
        String base = ruleKey(gameType());
        if (y + this.font.lineHeight > clipTop && y < clipBottom) {
            g.drawString(this.font, rulesHeader, x, y, 0xFFFFFF, false);
        }
        y += this.font.lineHeight + 2;
        y = drawWrapped(g, Component.translatable(base), x, y, maxW, 0xD0D0D0, clipTop, clipBottom) + 2;
        y = drawWrapped(g, Component.translatable(base + ".detail"), x, y, maxW, 0xC6C6C6, clipTop, clipBottom) + 2;
        y = drawWrapped(g, Component.translatable(base + ".example"), x, y, maxW, 0xB8D4A8, clipTop, clipBottom);
        return y + 4;
    }

    private int wrappedLineCount(Component text, int maxW) {
        return this.font.split(text, maxW).size();
    }

    private int drawWrapped(
            GuiGraphics g, Component text, int x, int y, int maxW, int color, int clipTop, int clipBottom) {
        List<FormattedCharSequence> lines = this.font.split(text, maxW);
        for (FormattedCharSequence line : lines) {
            if (y + this.font.lineHeight > clipTop && y < clipBottom) {
                g.drawString(this.font, line, x, y, color, false);
            }
            y += this.font.lineHeight;
        }
        return y;
    }

    private int drawSection(
            GuiGraphics g,
            Component header,
            Component body,
            int x,
            int y,
            int maxW,
            int clipTop,
            int clipBottom) {
        if (y + this.font.lineHeight > clipTop && y < clipBottom) {
            g.drawString(this.font, header, x, y, 0xFFFFFF, false);
        }
        y += this.font.lineHeight + 2;
        y = drawWrapped(g, body, x, y, maxW, 0xC6C6C6, clipTop, clipBottom);
        return y + 4;
    }

    private MathGameType gameType() {
        MathGameType[] vals = MathGameType.values();
        return vals[Mth.clamp(packet.gameTypeOrdinal(), 0, vals.length - 1)];
    }

    private Component modeName() {
        String game = packet.clientSpec().getString("game");
        if (game.isEmpty()) {
            game = switch (gameType()) {
                case NURIKABE -> "nurikabe";
                case AKARI -> "akari";
                case SLITHERLINK -> "slitherlink";
                case NONOGRAM -> "nonogram";
                case THRESHOLD -> "threshold";
            };
        }
        return Component.translatable("agtmod.mathgame.mode." + game);
    }

    private static String ruleKey(MathGameType t) {
        return switch (t) {
            case NURIKABE -> "agtmod.mathgame.intro.rule.nurikabe";
            case AKARI -> "agtmod.mathgame.intro.rule.akari";
            case SLITHERLINK -> "agtmod.mathgame.intro.rule.slitherlink";
            case NONOGRAM -> "agtmod.mathgame.intro.rule.nonogram";
            case THRESHOLD -> "agtmod.mathgame.intro.rule.threshold";
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
