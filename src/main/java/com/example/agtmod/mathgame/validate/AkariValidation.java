package com.example.agtmod.mathgame.validate;

public final class AkariValidation {
    private AkariValidation() {}

    public static boolean isSolved(int w, int h, byte[] black, int[] clue, byte[] playerLamps) {
        for (int i = 0; i < w * h; i++) {
            if (black[i] == 1) {
                int expected = clue[i];
                if (expected < 0 || expected > 4) continue;
                int actual = countAdjacentLamps(w, h, playerLamps, i);
                if (actual != expected) return false;
            }
        }
        if (!allWhiteIlluminated(w, h, black, playerLamps)) return false;
        if (lampsConflict(w, h, black, playerLamps)) return false;
        return true;
    }

    private static boolean allWhiteIlluminated(int w, int h, byte[] black, byte[] lamps) {
        boolean[] lit = new boolean[w * h];
        for (int i = 0; i < w * h; i++) {
            if (lamps[i] == 1) illuminateFrom(w, h, black, i, lit);
        }
        for (int i = 0; i < w * h; i++) {
            if (black[i] == 0 && !lit[i]) return false;
        }
        return true;
    }

    private static void illuminateFrom(int w, int h, byte[] black, int lamp, boolean[] lit) {
        lit[lamp] = true;
        int x = lamp % w;
        int y = lamp / w;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            int cx = x + d[0];
            int cy = y + d[1];
            while (cx >= 0 && cy >= 0 && cx < w && cy < h) {
                int ci = cy * w + cx;
                if (black[ci] == 1) break;
                lit[ci] = true;
                cx += d[0];
                cy += d[1];
            }
        }
    }

    private static boolean lampsConflict(int w, int h, byte[] black, byte[] lamps) {
        for (int i = 0; i < w * h; i++) {
            if (lamps[i] != 1) continue;
            for (int j = i + 1; j < w * h; j++) {
                if (lamps[j] != 1) continue;
                if (sameLineVisible(w, h, black, i, j)) return true;
            }
        }
        return false;
    }

    private static boolean sameLineVisible(int w, int h, byte[] black, int a, int b) {
        int ax = a % w, ay = a / w;
        int bx = b % w, by = b / w;
        if (ax != bx && ay != by) return false;
        int stepX = Integer.signum(bx - ax);
        int stepY = Integer.signum(by - ay);
        int cx = ax + stepX, cy = ay + stepY;
        while (cx != bx || cy != by) {
            if (cx < 0 || cy < 0 || cx >= w || cy >= h) return false;
            if (black[cy * w + cx] == 1) return false;
            cx += stepX;
            cy += stepY;
        }
        return true;
    }

    private static int countAdjacentLamps(int w, int h, byte[] lamps, int pos) {
        int count = 0;
        int x = pos % w;
        int y = pos / w;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < w && ny < h && lamps[ny * w + nx] == 1) {
                count++;
            }
        }
        return count;
    }
}