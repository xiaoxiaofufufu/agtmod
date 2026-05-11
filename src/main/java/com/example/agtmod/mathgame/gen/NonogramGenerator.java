package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.Random;


/** Nonogram：行列连续块提示；玩家填黑格。 */
public final class NonogramGenerator {
    private NonogramGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int side = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 10);
        boolean[][] pic = HEART;
        if (side != 8) {
            pic = cropOrPad(HEART, side);
        }
        int h = pic.length;
        int w = pic[0].length;
        byte[] sol = new byte[w * h];
        int filled = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (pic[y][x]) {
                    sol[y * w + x] = 1;
                    filled++;
                }
            }
        }
        ListTag rows = buildHints(pic, true);
        ListTag cols = buildHints(pic, false);

        CompoundTag client = new CompoundTag();
        client.putString("game", "nonogram");
        client.putInt("W", w);
        client.putInt("H", h);
        client.put("rows", rows);
        client.put("cols", cols);

        CompoundTag solution = new CompoundTag();
        solution.putByteArray("fill", sol);

        return new PuzzleResult(client, solution, Math.max(1, w * h));
    }

    private static boolean[][] cropOrPad(boolean[][] src, int side) {
        boolean[][] out = new boolean[side][side];
        int sm = Math.min(src.length, side);
        for (int y = 0; y < sm; y++) {
            System.arraycopy(src[y], 0, out[y], 0, Math.min(src[y].length, side));
        }
        return out;
    }

    private static ListTag buildHints(boolean[][] pic, boolean rows) {
        ListTag root = new ListTag();
        int h = pic.length;
        int w = pic[0].length;
        if (rows) {
            for (int y = 0; y < h; y++) {
                root.add(lineHints(pic, y, true));
            }
        } else {
            for (int x = 0; x < w; x++) {
                root.add(lineHints(pic, x, false));
            }
        }
        return root;
    }

    private static ListTag lineHints(boolean[][] pic, int idx, boolean row) {
        ListTag line = new ListTag();
        int run = 0;
        int len = row ? pic[idx].length : pic.length;
        for (int i = 0; i < len; i++) {
            boolean on = row ? pic[idx][i] : pic[i][idx];
            if (on) {
                run++;
            } else if (run > 0) {
                line.add(net.minecraft.nbt.IntTag.valueOf(run));
                run = 0;
            }
        }
        if (run > 0) {
            line.add(net.minecraft.nbt.IntTag.valueOf(run));
        }
        return line;
    }

    /** 8×8 心形示意（bool） */
    private static final boolean[][] HEART = new boolean[][]{
            {false, false, false, false, false, false, false, false},
            {false, true, true, false, false, true, true, false},
            {false, true, true, true, true, true, true, false},
            {false, true, true, true, true, true, true, false},
            {false, false, true, true, true, true, false, false},
            {false, false, false, true, true, false, false, false},
            {false, false, false, false, false, false, false, false},
            {false, false, false, false, false, false, false, false}
    };
}
