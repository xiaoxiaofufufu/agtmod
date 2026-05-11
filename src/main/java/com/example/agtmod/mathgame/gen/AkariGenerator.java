package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;

import java.util.Random;

/** Akari：黑格 + 数字提示；玩家在空格放置灯泡（服务端比对参考灯阵）。 */
public final class AkariGenerator {
    private AkariGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        Template t = TEMPLATES[rnd.nextInt(TEMPLATES.length)];
        boolean mx = rnd.nextBoolean();
        boolean my = rnd.nextBoolean();
        int w = t.w;
        int h = t.h;
        byte[] black = transformByte(t.black, w, h, mx, my);
        int[] clue = transformInt(t.clue, w, h, mx, my, -2);
        byte[] lamps = transformByte(t.lamps, w, h, mx, my);

        CompoundTag client = new CompoundTag();
        client.putString("game", "akari");
        client.putInt("W", w);
        client.putInt("H", h);
        client.putByteArray("black", black);
        client.put("clue", new IntArrayTag(clue));

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("lamp", lamps);

        int max = 0;
        for (int i = 0; i < w * h; i++) {
            if (black[i] == 0) {
                max++;
            }
        }
        return new PuzzleResult(client, sol, Math.max(1, max));
    }

    private static byte[] transformByte(byte[] src, int w, int h, boolean mx, boolean my) {
        byte[] out = new byte[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = mx ? (w - 1 - x) : x;
                int sy = my ? (h - 1 - y) : y;
                out[y * w + x] = src[sy * w + sx];
            }
        }
        return out;
    }

    private static int[] transformInt(int[] src, int w, int h, boolean mx, boolean my, int pad) {
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = mx ? (w - 1 - x) : x;
                int sy = my ? (h - 1 - y) : y;
                out[y * w + x] = src[sy * w + sx];
            }
        }
        return out;
    }

    private record Template(int w, int h, byte[] black, int[] clue, byte[] lamps) {}

    /** clue：黑格上 -2 表示无数字；0～4 为提示数；白格为 -1 */
    private static final Template[] TEMPLATES = new Template[]{buildA()};

    private static Template buildA() {
        int w = 7;
        int h = 7;
        byte[] black = new byte[w * h];
        int[] clue = new int[w * h];
        for (int i = 0; i < w * h; i++) {
            clue[i] = -1;
        }
        String[] rows = new String[]{
                ".#.#.#.",
                ".......",
                ".#...#.",
                "..#.#..",
                ".#...#.",
                ".......",
                ".#.#.#."
        };
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (rows[y].charAt(x) == '#') {
                    black[i] = 1;
                    clue[i] = -2;
                }
            }
        }
        // 黑格数字提示（简化手工）
        clue[1 * w + 1] = 2;
        clue[1 * w + 5] = 2;
        clue[5 * w + 1] = 2;
        clue[5 * w + 5] = 2;
        clue[3 * w + 3] = 4;

        byte[] lamps = new byte[w * h];
        // 参考灯位（需满足规则；此处简化为一组固定灯）
        int[] lampPos = new int[]{8, 12, 16, 32, 36, 40};
        for (int p : lampPos) {
            if (p >= 0 && p < w * h && black[p] == 0) {
                lamps[p] = 1;
            }
        }
        return new Template(w, h, black, clue, lamps);
    }
}
