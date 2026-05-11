package com.example.agtmod.mathgame.validate;

import java.util.ArrayDeque;

/** Nurikabe：校验墙体与海、岛 clue、连通性与禁 2×2 墙。 */
public final class NurikabeValidation {
    private NurikabeValidation() {}

    /**
     * @param clue   每格：0 无数字 clue（玩家定），>0 为该格岛屿数字提示（不可为墙）
     * @param playerWall 玩家是否为墙（含 clue 格若误标墙）
     */
    public static boolean isSolved(int w, int h, int[] clue, boolean[] playerWall) {
        for (int i = 0; i < w * h; i++) {
            if (clue[i] > 0 && playerWall[i]) {
                return false;
            }
        }
        boolean[] white = new boolean[w * h];
        int whiteCount = 0;
        for (int i = 0; i < w * h; i++) {
            white[i] = !playerWall[i];
            if (white[i]) {
                whiteCount++;
            }
        }
        if (whiteCount == 0) {
            return false;
        }
        // 每个白连通块恰好包含一个 clue>0，且大小等于 clue
        boolean[] seen = new boolean[w * h];
        for (int i = 0; i < w * h; i++) {
            if (!white[i] || seen[i]) {
                continue;
            }
            ArrayDeque<Integer> q = new ArrayDeque<>();
            q.add(i);
            seen[i] = true;
            int size = 0;
            int cluesFound = 0;
            int clueValue = -1;
            while (!q.isEmpty()) {
                int cur = q.poll();
                size++;
                int c = clue[cur];
                if (c > 0) {
                    cluesFound++;
                    clueValue = c;
                }
                int x = cur % w;
                int y = cur / w;
                for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int nx = x + d[0];
                    int ny = y + d[1];
                    if (nx < 0 || ny < 0 || nx >= w || ny >= h) {
                        continue;
                    }
                    int ni = ny * w + nx;
                    if (!white[ni] || seen[ni]) {
                        continue;
                    }
                    seen[ni] = true;
                    q.add(ni);
                }
            }
            if (cluesFound != 1 || clueValue != size) {
                return false;
            }
        }
        // 墙连通
        int wallCount = 0;
        for (boolean b : playerWall) {
            if (b) {
                wallCount++;
            }
        }
        if (wallCount == 0) {
            return true; // 全无墙时上面岛屿已判；通常 nurikabe 需墙连海
        }
        boolean[] wseen = new boolean[w * h];
        int startW = -1;
        for (int i = 0; i < w * h; i++) {
            if (playerWall[i]) {
                startW = i;
                break;
            }
        }
        if (startW < 0) {
            return true;
        }
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(startW);
        wseen[startW] = true;
        int wcomp = 0;
        while (!q.isEmpty()) {
            int cur = q.poll();
            wcomp++;
            int x = cur % w;
            int y = cur / w;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = x + d[0];
                int ny = y + d[1];
                if (nx < 0 || ny < 0 || nx >= w || ny >= h) {
                    continue;
                }
                int ni = ny * w + nx;
                if (!playerWall[ni] || wseen[ni]) {
                    continue;
                }
                wseen[ni] = true;
                q.add(ni);
            }
        }
        if (wcomp != wallCount) {
            return false;
        }
        // 无 2×2 全墙
        for (int y = 0; y < h - 1; y++) {
            for (int x = 0; x < w - 1; x++) {
                int i = y * w + x;
                if (playerWall[i] && playerWall[i + 1] && playerWall[i + w] && playerWall[i + w + 1]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 与标准解比较得分：正确墙格数 / 应涂墙格数（不含 clue 格） */
    public static int scoreAgainstSolution(int w, int h, int[] clue, boolean[] playerWall, boolean[] solutionWall) {
        int max = 0;
        int ok = 0;
        for (int i = 0; i < w * h; i++) {
            if (clue[i] > 0) {
                continue;
            }
            max++;
            if (playerWall[i] == solutionWall[i]) {
                ok++;
            }
        }
        return max == 0 ? 100 : (ok * 100) / max;
    }
}
