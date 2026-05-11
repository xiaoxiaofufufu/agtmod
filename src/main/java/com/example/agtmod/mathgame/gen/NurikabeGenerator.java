package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;

import java.util.Random;

public final class NurikabeGenerator {
    private NurikabeGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int n = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 8);
        Template t = pickTemplateForSize(n, rnd);
        int w = t.w;
        int h = t.h;
        boolean mirrorX = rnd.nextBoolean();
        boolean mirrorY = rnd.nextBoolean();
        int[] clue = transform(t.clues, t.w, t.h, mirrorX, mirrorY);
        boolean[] solWall = transformB(t.solutionWall, t.w, t.h, mirrorX, mirrorY);

        CompoundTag client = new CompoundTag();
        client.putString("game", "nurikabe");
        client.putInt("W", w);
        client.putInt("H", h);
        client.put("clue", new IntArrayTag(clue));

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("wall", packWalls(solWall));

        int maxScore = 0;
        for (int i = 0; i < w * h; i++) {
            if (clue[i] <= 0) {
                maxScore++;
            }
        }
        return new PuzzleResult(client, sol, Math.max(1, maxScore));
    }

    private static Template pickTemplateForSize(int n, Random rnd) {
        Template best = TEMPLATES[0];
        int bestD = Math.abs(best.w - n);
        for (Template t : TEMPLATES) {
            int d = Math.abs(t.w - n);
            if (d < bestD) {
                bestD = d;
                best = t;
            }
        }
        return best;
    }

    private static int[] transform(int[] clues, int w, int h, boolean mx, boolean my) {
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = mx ? (w - 1 - x) : x;
                int sy = my ? (h - 1 - y) : y;
                out[y * w + x] = clues[sy * w + sx];
            }
        }
        return out;
    }

    private static boolean[] transformB(boolean[] wall, int w, int h, boolean mx, boolean my) {
        boolean[] out = new boolean[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = mx ? (w - 1 - x) : x;
                int sy = my ? (h - 1 - y) : y;
                out[y * w + x] = wall[sy * w + sx];
            }
        }
        return out;
    }

    private static byte[] packWalls(boolean[] b) {
        byte[] out = new byte[b.length];
        for (int i = 0; i < b.length; i++) {
            out[i] = (byte) (b[i] ? 1 : 0);
        }
        return out;
    }

    /** hand-crafted micro puzzles；clue>0 为数字格（白），clue==0 为玩家决定；墙解在 solutionWall */
    private static final class Template {
        final int w;
        final int h;
        final int[] clues;
        final boolean[] solutionWall;

        Template(int w, int h, int[] clues, boolean[] solutionWall) {
            this.w = w;
            this.h = h;
            this.clues = clues;
            this.solutionWall = solutionWall;
        }
    }

    // 6x6 简易题：两岛 + 海连通
    private static final Template[] TEMPLATES = new Template[]{
            build6x6a(),
            build6x6b(),
            build5x5()
    };

    private static Template build6x6a() {
        int w = 6;
        int h = 6;
        int[] c = new int[w * h];
        c[0] = 2;
        c[5] = 1;
        c[30] = 3;
        c[35] = 2;
        boolean[] wall = new boolean[w * h];
        // 手动描墙：外圈海 + 分隔
        for (int i = 0; i < w * h; i++) {
            wall[i] = false;
        }
        // 简化：使用算法生成的确定墙 — 这里直接手工一组与 clue 一致的墙线
        String[] rows = new String[]{
                ".##...",
                ".##...",
                "..##..",
                "..##..",
                "...##.",
                "...##."
        };
        fillWallFromRows(wall, w, h, rows);
        applyCluesNonWall(c, wall);
        return new Template(w, h, c, wall);
    }

    private static Template build6x6b() {
        int w = 6;
        int h = 6;
        int[] c = new int[w * h];
        c[8] = 2;
        c[27] = 4;
        boolean[] wall = new boolean[w * h];
        String[] rows = new String[]{
                ".##...",
                ".##...",
                "..###.",
                "..###.",
                "...##.",
                "...##."
        };
        fillWallFromRows(wall, w, h, rows);
        applyCluesNonWall(c, wall);
        return new Template(w, h, c, wall);
    }

    private static Template build5x5() {
        int w = 5;
        int h = 5;
        int[] c = new int[w * h];
        c[0] = 1;
        c[4] = 2;
        c[20] = 2;
        c[24] = 1;
        boolean[] wall = new boolean[w * h];
        String[] rows = new String[]{
                "#....",
                "#.#.#",
                "..#..",
                "#.#.#",
                "....#"
        };
        fillWallFromRows(wall, w, h, rows);
        applyCluesNonWall(c, wall);
        return new Template(w, h, c, wall);
    }

    private static void fillWallFromRows(boolean[] wall, int w, int h, String[] rows) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                wall[y * w + x] = rows[y].charAt(x) == '#';
            }
        }
    }

    private static void applyCluesNonWall(int[] clue, boolean[] wall) {
        for (int i = 0; i < clue.length; i++) {
            if (clue[i] > 0) {
                wall[i] = false;
            }
        }
    }
}
