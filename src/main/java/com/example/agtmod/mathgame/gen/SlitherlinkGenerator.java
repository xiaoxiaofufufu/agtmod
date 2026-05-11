package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;

import java.util.Arrays;
import java.util.Random;

/** Slitherlink：在格子边画单一闭合回路；格内数字表示周围有几条边属于回路。 */
public final class SlitherlinkGenerator {
    private SlitherlinkGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int cells = Math.min(Math.max(MathGameDifficulty.slitherCellSide(tier), 3), 7);
        Template t = cells <= 4 ? SMALL : MEDIUM;
        CompoundTag client = new CompoundTag();
        client.putString("game", "slitherlink");
        client.putInt("cellW", t.w);
        client.putInt("cellH", t.h);
        client.putIntArray("clue", t.clues.clone());

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("hEdge", t.solHEdge.clone());
        sol.putByteArray("vEdge", t.solVEdge.clone());

        int max = t.solHEdge.length + t.solVEdge.length;
        return new PuzzleResult(client, sol, Math.max(1, max));
    }

    private record Template(int w, int h, int[] clues, byte[] solHEdge, byte[] solVEdge) {}

    /** 4×4 单元格：横边 (h+1)*w，竖边 h*(w+1) */
    private static final Template SMALL = build4x4();
    private static final Template MEDIUM = build5x5();

    private static Template build4x4() {
        int w = 4;
        int h = 4;
        int[] clues = new int[]{
                0, 2, 3, 1,
                2, 2, 2, 2,
                2, 2, 2, 2,
                1, 3, 2, 0
        };
        int hLen = (h + 1) * w;
        int vLen = h * (w + 1);
        byte[] hE = new byte[hLen];
        byte[] vE = new byte[vLen];
        // 简化：手工回路——沿外框 + 内小框（仅示意连通边集合）
        setH(hE, w, h, 0, 0, 3, 1);
        setH(hE, w, h, 4, 0, 3, 1);
        setV(vE, w, h, 0, 0, 3, 1);
        setV(vE, w, h, 3, 0, 3, 1);
        setH(hE, w, h, 2, 1, 1, 1);
        setH(hE, w, h, 2, 2, 1, 1);
        setV(vE, w, h, 1, 2, 1, 1);
        setV(vE, w, h, 2, 2, 1, 1);
        return new Template(w, h, clues, hE, vE);
    }

    private static Template build5x5() {
        int w = 5;
        int h = 5;
        int[] clues = new int[w * h];
        Arrays.fill(clues, -1);
        clues[6] = 3;
        clues[8] = 3;
        clues[16] = 3;
        clues[18] = 3;
        int hLen = (h + 1) * w;
        int vLen = h * (w + 1);
        byte[] hE = new byte[hLen];
        byte[] vE = new byte[vLen];
        // 外框
        for (int x = 0; x < w; x++) {
            setH(hE, w, h, 0, x, 1, 1);
            setH(hE, w, h, h, x, 1, 1);
        }
        for (int y = 0; y < h; y++) {
            setV(vE, w, h, 0, y, 1, 1);
            setV(vE, w, h, w, y, 1, 1);
        }
        return new Template(w, h, clues, hE, vE);
    }

    private static void setH(byte[] hE, int w, int h, int row, int x0, int len, int val) {
        for (int i = 0; i < len; i++) {
            int x = x0 + i;
            int idx = row * w + x;
            if (idx >= 0 && idx < hE.length) {
                hE[idx] = (byte) val;
            }
        }
    }

    private static void setV(byte[] vE, int w, int h, int col, int y0, int len, int val) {
        for (int i = 0; i < len; i++) {
            int y = y0 + i;
            int idx = y * (w + 1) + col;
            if (idx >= 0 && idx < vE.length) {
                vE[idx] = (byte) val;
            }
        }
    }
}
