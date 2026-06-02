package com.example.agtmod.client.mathgame;

import com.example.agtmod.mathgame.MathGameType;
import com.example.agtmod.network.MathGameResultPacket;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.OpenMathGamePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.UUID;

public final class MathGameScreen extends Screen {

    private final UUID sessionId;
    private final MathGameType gameType;
    private final int durationTicks;
    private final CompoundTag spec;

    private int tickInScreen;
    private boolean submitted;

    private int originX;
    private int originY;
    private int cell;

    private int gridW;
    private int gridH;

    @Nullable
    private boolean[] nurikabeWall;
    private int[] nurikabeClue;

    @Nullable
    private byte[] akariBlack;
    private int[] akariClue;
    @Nullable
    private byte[] akariLamp;

    private int slitherCw;
    private int slitherCh;
    @Nullable
    private int[] slitherCellClues;
    @Nullable
    private byte[] slitherHorizEdges;
    @Nullable
    private byte[] slitherVertEdges;

    @Nullable
    private byte[] nonoFill;
    private int[][] nonoRows;
    private int[][] nonoCols;

    private int threshN;
    @Nullable
    private int[] threshMask;
    @Nullable
    private int[] threshT;
    @Nullable
    private byte[] threshBits;

    public MathGameScreen(OpenMathGamePacket packet) {
        super(Component.translatable("agtmod.mathgame.title"));
        this.sessionId = packet.sessionId();
        this.gameType = MathGameType.values()[Mth.clamp(packet.gameTypeOrdinal(), 0, MathGameType.values().length - 1)];
        this.durationTicks = packet.durationTicks();
        this.spec = packet.clientSpec();
        unpackSpec();
    }

    private void unpackSpec() {
        String game = spec.getString("game");
        switch (game) {
            case "nurikabe" -> {
                gridW = spec.getInt("W");
                gridH = spec.getInt("H");
                nurikabeClue = spec.getIntArray("clue");
                nurikabeWall = new boolean[gridW * gridH];
            }
            case "akari" -> {
                gridW = spec.getInt("W");
                gridH = spec.getInt("H");
                akariBlack = spec.getByteArray("black");
                akariClue = spec.getIntArray("clue");
                akariLamp = new byte[gridW * gridH];
            }
            case "slitherlink" -> {
                slitherCw = spec.getInt("cellW");
                slitherCh = spec.getInt("cellH");
                slitherCellClues = spec.getIntArray("clue");
                int hLen = (slitherCh + 1) * slitherCw;
                int vLen = slitherCh * (slitherCw + 1);
                slitherHorizEdges = new byte[hLen];
                slitherVertEdges = new byte[vLen];
                gridW = slitherCw;
                gridH = slitherCh;
            }
            case "nonogram" -> {
                gridW = spec.getInt("W");
                gridH = spec.getInt("H");
                nonoFill = new byte[gridW * gridH];
                nonoRows = parseHintList(spec.getList("rows", 9), gridH);
                nonoCols = parseHintList(spec.getList("cols", 9), gridW);
            }
            case "threshold" -> {
                threshN = spec.getInt("N");
                gridW = threshN;
                gridH = threshN;
                threshMask = spec.getIntArray("clueMask");
                threshT = spec.getIntArray("clueT");
                threshBits = new byte[threshN * threshN];
            }
            default -> {
                gridW = 5;
                gridH = 5;
            }
        }
    }

    private static int[][] parseHintList(ListTag list, int expected) {
        int[][] result = new int[expected][];
        for (int i = 0; i < Math.min(expected, list.size()); i++) {
            ListTag inner = (ListTag) list.get(i);
            result[i] = new int[inner.size()];
            for (int j = 0; j < inner.size(); j++) {
                result[i][j] = inner.getInt(j);
            }
        }
        return result;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        cell = switch (gameType) {
            case SLITHERLINK -> 16;
            case NONOGRAM -> Math.min(18, Math.max(10, (this.width - 120) / Math.max(gridW, 1)));
            default -> Math.min(28, Math.max(16, (this.width - 80) / Math.max(gridW, 1)));
        };
        if (gameType == MathGameType.SLITHERLINK) {
            originX = cx - (slitherCw * cell) / 2 - cell / 2;
            originY = this.height / 2 - (slitherCh * cell) / 2;
        } else {
            originX = cx - (gridW * cell) / 2;
            originY = 60;
        }
        if (gameType == MathGameType.NONOGRAM) {
            int maxRowW = 0;
            for (int y = 0; y < gridH; y++) {
                int[] h = nonoRows[y];
                if (h == null || h.length == 0) continue;
                int w = 0;
                for (int v : h) w += this.font.width(String.valueOf(v));
                w += (h.length - 1) * 3;
                if (w > maxRowW) maxRowW = w;
            }
            int maxColH = 0;
            for (int x = 0; x < gridW; x++) {
                int[] h = nonoCols[x];
                if (h == null) continue;
                int hh = h.length * this.font.lineHeight + Math.max(0, h.length - 1) * 2;
                if (hh > maxColH) maxColH = hh;
            }
            int leftPad = maxRowW + 8;
            int topPad = maxColH + 6;
            originX += leftPad;
            originY += topPad;
        }

        this.addRenderableWidget(Button.builder(Component.translatable("agtmod.mathgame.submit"), b -> submit(MathGameResultPacket.REASON_SUBMIT))
                .bounds(cx - 60, this.height - 36, 120, 20).build());
        super.init();
    }

    @Override
    public void tick() {
        super.tick();
        tickInScreen++;
        if (!submitted && tickInScreen >= durationTicks) {
            submit(MathGameResultPacket.REASON_TIMEOUT);
        }
    }

    private void submit(byte reason) {
        if (submitted) {
            return;
        }
        submitted = true;
        CompoundTag payload = reason == MathGameResultPacket.REASON_ABORT ? new CompoundTag() : buildPayload();
        ModNetwork.sendMathGameResultToServer(new MathGameResultPacket(sessionId, reason, payload));
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public void onClose() {
        if (!submitted) {
            submitted = true;
            ModNetwork.sendMathGameResultToServer(
                    new MathGameResultPacket(sessionId, MathGameResultPacket.REASON_ABORT, new CompoundTag()));
        }
        super.onClose();
    }

    private CompoundTag buildPayload() {
        CompoundTag p = new CompoundTag();
        switch (gameType) {
            case NURIKABE -> {
                byte[] b = new byte[nurikabeWall.length];
                for (int i = 0; i < b.length; i++) {
                    b[i] = (byte) (nurikabeWall[i] ? 1 : 0);
                }
                p.putByteArray("wall", b);
            }
            case AKARI -> p.putByteArray("lamp", akariLamp.clone());
            case SLITHERLINK -> {
                p.putByteArray("hEdge", slitherHorizEdges.clone());
                p.putByteArray("vEdge", slitherVertEdges.clone());
            }
            case NONOGRAM -> p.putByteArray("fill", nonoFill.clone());
            case THRESHOLD -> p.putByteArray("bits", threshBits.clone());
        }
        return p;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xE0101010);
        int remain = Math.max(0, durationTicks - tickInScreen);
        g.drawString(this.font, Component.translatable("agtmod.mathgame.timer", remain / 20), 8, 8, 0xFFFFFF, false);
        g.drawString(this.font, Component.translatable("agtmod.mathgame.mode." + spec.getString("game")), 8, 22, 0xA0A0FF, false);

        switch (gameType) {
            case NURIKABE -> renderNurikabe(g);
            case AKARI -> renderAkari(g);
            case SLITHERLINK -> renderSlither(g);
            case NONOGRAM -> renderNono(g);
            case THRESHOLD -> renderThreshold(g);
        }
        super.render(g, mx, my, pt);
    }

    private void renderNurikabe(GuiGraphics g) {
        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                int i = y * gridW + x;
                int px = originX + x * cell;
                int py = originY + y * cell;
                int rgb = nurikabeWall[i] ? 0xFF404040 : 0xFFE0E0E0;
                if (nurikabeClue[i] > 0) {
                    rgb = 0xFFFFFFAA;
                }
                g.fill(px, py, px + cell - 1, py + cell - 1, 0xFF000000 | rgb);
                if (nurikabeClue[i] > 0) {
                    g.drawString(this.font, String.valueOf(nurikabeClue[i]), px + 4, py + 6, 0x202020, false);
                }
            }
        }
    }

    private void renderAkari(GuiGraphics g) {
        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                int i = y * gridW + x;
                int px = originX + x * cell;
                int py = originY + y * cell;
                boolean blk = akariBlack[i] != 0;
                int col = blk ? 0xFF303030 : 0xFFFFFFFF;
                g.fill(px, py, px + cell - 1, py + cell - 1, col);
                if (blk) {
                    int c = akariClue[i];
                    if (c >= 0 && c <= 4) {
                        g.drawString(this.font, String.valueOf(c), px + 6, py + 8, 0xFFFFAA, false);
                    }
                } else if (akariLamp[i] != 0) {
                    g.drawString(this.font, "*", px + 8, py + 6, 0xFFFF00, false);
                }
            }
        }
    }

    private void renderSlither(GuiGraphics g) {
        int w = slitherCw;
        int h = slitherCh;
        for (int y = 0; y <= h; y++) {
            for (int x = 0; x <= w; x++) {
                int px = originX + x * cell;
                int py = originY + y * cell;
                g.fill(px - 1, py - 1, px + 2, py + 2, 0xFF000000);
            }
        }
        for (int y = 0; y <= h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                if (slitherHorizEdges != null && idx < slitherHorizEdges.length && slitherHorizEdges[idx] != 0) {
                    int x0 = originX + x * cell;
                    int y0 = originY + y * cell;
                    g.fill(x0 + 2, y0 - 1, x0 + cell - 2, y0 + 3, 0xFF000000);
                }
            }
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x <= w; x++) {
                int idx = y * (w + 1) + x;
                if (slitherVertEdges != null && idx < slitherVertEdges.length && slitherVertEdges[idx] != 0) {
                    int x0 = originX + x * cell;
                    int y0 = originY + y * cell;
                    g.fill(x0 - 1, y0 + 2, x0 + 3, y0 + cell - 2, 0xFF000000);
                }
            }
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int px = originX + x * cell + cell / 2 - 4;
                int py = originY + y * cell + cell / 2 - 4;
                int[] cl = slitherCellClues;
                if (cl != null && y * w + x < cl.length) {
                    int clue = cl[y * w + x];
                    if (clue >= 0) {
                        g.drawString(this.font, String.valueOf(clue), px, py, 0x303030, false);
                    }
                }
            }
        }
    }

    private void renderNono(GuiGraphics g) {
        int gridRight = originX + gridW * cell;
        int gridBottom = originY + gridH * cell;

        for (int y = 0; y < gridH; y++) {
            int[] hints = nonoRows[y];
            if (hints != null && hints.length > 0) {
                StringBuilder sb = new StringBuilder();
                for (int v : hints) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(v);
                }
                String text = sb.toString();
                int tw = this.font.width(text);
                int tx = originX - 4 - tw;
                int ty = originY + y * cell + (cell - this.font.lineHeight) / 2 + this.font.lineHeight;
                g.drawString(this.font, text, tx, ty, 0xFF404040, false);
            }
        }

        for (int x = 0; x < gridW; x++) {
            int[] hints = nonoCols[x];
            if (hints == null || hints.length == 0) continue;
            int cx = originX + x * cell + cell / 2;
            for (int hi = hints.length - 1; hi >= 0; hi--) {
                String s = String.valueOf(hints[hi]);
                int tw = this.font.width(s);
                int ty = originY - 6 - (hints.length - hi) * (this.font.lineHeight + 1);
                g.drawString(this.font, s, cx - tw / 2, ty, 0xFF404040, false);
            }
        }

        for (int y = 0; y < gridH; y++) {
            for (int x = 0; x < gridW; x++) {
                int i = y * gridW + x;
                int px = originX + x * cell;
                int py = originY + y * cell;
                int inner = nonoFill[i] != 0 ? 0xFF202020 : 0xFFF8F8F8;
                g.fill(px, py, px + cell - 1, py + cell - 1, inner);
            }
        }

        for (int y = 0; y <= gridH; y++) {
            int ly = originY + y * cell;
            g.fill(originX, ly, gridRight, ly + 1, 0xFF808080);
        }
        for (int x = 0; x <= gridW; x++) {
            int lx = originX + x * cell;
            g.fill(lx, originY, lx + 1, gridBottom, 0xFF808080);
        }
    }

    private void renderThreshold(GuiGraphics g) {
        for (int y = 0; y < threshN; y++) {
            for (int x = 0; x < threshN; x++) {
                int i = y * threshN + x;
                int px = originX + x * cell;
                int py = originY + y * cell;
                int rgb = threshBits[i] != 0 ? 0xFF4488FF : 0xFFFFEEAA;
                g.fill(px, py, px + cell - 1, py + cell - 1, 0xFF000000 | rgb);
                if (threshMask != null && threshMask[i] != 0 && threshT != null) {
                    g.drawString(this.font, String.valueOf(threshT[i]), px + 4, py + 8, 0x202020, false);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || submitted) {
            return super.mouseClicked(mx, my, button);
        }
        int ix = (int) ((mx - originX) / cell);
        int iy = (int) ((my - originY) / cell);
        switch (gameType) {
            case NURIKABE -> {
                if (ix >= 0 && iy >= 0 && ix < gridW && iy < gridH) {
                    int i = iy * gridW + ix;
                    if (nurikabeClue[i] <= 0) {
                        nurikabeWall[i] = !nurikabeWall[i];
                    }
                }
            }
            case AKARI -> {
                if (ix >= 0 && iy >= 0 && ix < gridW && iy < gridH) {
                    int i = iy * gridW + ix;
                    if (akariBlack[i] == 0) {
                        akariLamp[i] = (byte) (akariLamp[i] != 0 ? 0 : 1);
                    }
                }
            }
            case SLITHERLINK -> toggleSlitherEdge(mx, my);
            case NONOGRAM -> {
                if (ix >= 0 && iy >= 0 && ix < gridW && iy < gridH) {
                    int i = iy * gridW + ix;
                    nonoFill[i] = (byte) (nonoFill[i] != 0 ? 0 : 1);
                }
            }
            case THRESHOLD -> {
                if (ix >= 0 && iy >= 0 && ix < threshN && iy < threshN) {
                    int i = iy * threshN + ix;
                    threshBits[i] = (byte) (threshBits[i] != 0 ? 0 : 1);
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void toggleSlitherEdge(double mx, double my) {
        int w = slitherCw;
        int h = slitherCh;
        // 横边：接近格子顶边
        for (int y = 0; y <= h; y++) {
            for (int x = 0; x < w; x++) {
                double x0 = originX + x * cell;
                double y0 = originY + y * cell - 4;
                if (mx >= x0 && mx <= x0 + cell && my >= y0 && my <= y0 + 8) {
                    int idx = y * w + x;
                    if (slitherHorizEdges != null && idx < slitherHorizEdges.length) {
                        slitherHorizEdges[idx] = (byte) (slitherHorizEdges[idx] != 0 ? 0 : 1);
                    }
                    return;
                }
            }
        }
        // 竖边
        for (int y = 0; y < h; y++) {
            for (int x = 0; x <= w; x++) {
                double x0 = originX + x * cell - 4;
                double y0 = originY + y * cell;
                if (mx >= x0 && mx <= x0 + 8 && my >= y0 && my <= y0 + cell) {
                    int idx = y * (w + 1) + x;
                    if (slitherVertEdges != null && idx < slitherVertEdges.length) {
                        slitherVertEdges[idx] = (byte) (slitherVertEdges[idx] != 0 ? 0 : 1);
                    }
                    return;
                }
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
