package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;

import java.util.*;

public final class NonogramGenerator {
    private NonogramGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int side = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 10);
        int h = side;
        int w = side;

        boolean[][] pic = new boolean[h][w];
        int total = w * h;

        int pattern = rnd.nextInt(4);
        switch (pattern) {
            case 0 -> patternRandomScatter(pic, w, h, rnd);
            case 1 -> patternSymmetric(pic, w, h, rnd);
            case 2 -> patternSparseCluster(pic, w, h, rnd);
            default -> patternRandomRect(pic, w, h, rnd);
        }

        int filled = countFilled(pic, w, h);
        int minFill = Math.max(3, total / 10);
        if (filled < minFill) {
            List<Integer> empties = new ArrayList<>();
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++)
                    if (!pic[y][x]) empties.add(y * w + x);
            Collections.shuffle(empties, rnd);
            for (int i = 0; i < Math.min(minFill - filled, empties.size()); i++) {
                int idx = empties.get(i);
                pic[idx / w][idx % w] = true;
            }
            filled = minFill;
        }

        byte[] sol = new byte[total];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                sol[y * w + x] = (byte) (pic[y][x] ? 1 : 0);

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
        solution.putInt("W", w);
        solution.putInt("H", h);
        solution.put("rows", rows);
        solution.put("cols", cols);

        return new PuzzleResult(client, solution, Math.max(1, total));
    }

    private static void patternRandomScatter(boolean[][] pic, int w, int h, Random rnd) {
        int total = w * h;
        int target = total * 25 / 100 + rnd.nextInt(total * 30 / 100);
        for (int i = 0; i < target; i++) {
            int idx = rnd.nextInt(total);
            pic[idx / w][idx % w] = true;
        }
    }

    private static void patternSymmetric(boolean[][] pic, int w, int h, Random rnd) {
        int total = w * h;
        int target = total * 20 / 100 + rnd.nextInt(total * 25 / 100);
        int placed = 0;
        while (placed < target) {
            int y = rnd.nextInt(h);
            int x = rnd.nextInt(w);
            if (!pic[y][x]) {
                pic[y][x] = true;
                placed++;
            }
            int mx = w - 1 - x;
            int my = h - 1 - y;
            if (my >= 0 && my < h && mx >= 0 && mx < w && !pic[my][mx]) {
                pic[my][mx] = true;
                placed++;
            }
        }
    }

    private static void patternSparseCluster(boolean[][] pic, int w, int h, Random rnd) {
        int clusters = 2 + rnd.nextInt(4);
        for (int c = 0; c < clusters; c++) {
            int cx = rnd.nextInt(w);
            int cy = rnd.nextInt(h);
            int radius = 1 + rnd.nextInt(Math.max(1, Math.min(w, h) / 3));
            int cells = 2 + rnd.nextInt(5);
            List<int[]> frontier = new ArrayList<>();
            boolean[][] visited = new boolean[h][w];
            frontier.add(new int[]{cx, cy});
            visited[cy][cx] = true;
            pic[cy][cx] = true;

            int grown = 1;
            while (grown < cells && !frontier.isEmpty()) {
                int idx = rnd.nextInt(frontier.size());
                int[] cell = frontier.remove(idx);
                int ex = cell[0], ey = cell[1];
                int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                List<int[]> neighbors = new ArrayList<>();
                for (int[] d : dirs) {
                    int nx = ex + d[0], ny = ey + d[1];
                    if (nx >= 0 && ny >= 0 && nx < w && ny < h) {
                        if (!pic[ny][nx]) neighbors.add(new int[]{nx, ny});
                        if (!visited[ny][nx]) {
                            visited[ny][nx] = true;
                            frontier.add(new int[]{nx, ny});
                        }
                    }
                }
                if (!neighbors.isEmpty()) {
                    int[] chosen = neighbors.get(rnd.nextInt(neighbors.size()));
                    pic[chosen[1]][chosen[0]] = true;
                    grown++;
                }
            }
        }
    }

    private static void patternRandomRect(boolean[][] pic, int w, int h, Random rnd) {
        int rects = 2 + rnd.nextInt(4);
        for (int r = 0; r < rects; r++) {
            int rw = 1 + rnd.nextInt(Math.max(1, w / 2));
            int rh = 1 + rnd.nextInt(Math.max(1, h / 2));
            int rx = rnd.nextInt(w - rw + 1);
            int ry = rnd.nextInt(h - rh + 1);
            for (int y = ry; y < ry + rh; y++)
                for (int x = rx; x < rx + rw; x++)
                    pic[y][x] = true;
        }
    }

    private static int countFilled(boolean[][] pic, int w, int h) {
        int c = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (pic[y][x]) c++;
        return c;
    }

    private static ListTag buildHints(boolean[][] pic, boolean isRow) {
        ListTag root = new ListTag();
        int h = pic.length;
        int w = pic[0].length;
        int limit = isRow ? h : w;
        for (int i = 0; i < limit; i++) {
            root.add(lineHints(pic, i, isRow));
        }
        return root;
    }

    private static ListTag lineHints(boolean[][] pic, int idx, boolean isRow) {
        ListTag line = new ListTag();
        int len = isRow ? pic[idx].length : pic.length;
        int run = 0;
        for (int i = 0; i < len; i++) {
            boolean on = isRow ? pic[idx][i] : pic[i][idx];
            if (on) {
                run++;
            } else if (run > 0) {
                line.add(IntTag.valueOf(run));
                run = 0;
            }
        }
        if (run > 0) {
            line.add(IntTag.valueOf(run));
        }
        if (line.isEmpty()) {
            line.add(IntTag.valueOf(0));
        }
        return line;
    }
}