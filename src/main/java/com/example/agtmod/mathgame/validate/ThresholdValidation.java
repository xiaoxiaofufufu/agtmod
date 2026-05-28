package com.example.agtmod.mathgame.validate;

public final class ThresholdValidation {
    private ThresholdValidation() {}

    public static boolean isSolved(int n, int[] clueMask, int[] clueT, byte[] playerBits) {
        for (int i = 0; i < n * n; i++) {
            if (clueMask[i] != 0) {
                int expected = clueT[i];
                int actual = neighborSum(n, playerBits, i);
                if (actual != expected) return false;
            }
        }
        return true;
    }

    private static int neighborSum(int n, byte[] bits, int pos) {
        int x = pos % n;
        int y = pos / n;
        int sum = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < n && ny < n) {
                sum += bits[ny * n + nx];
            }
        }
        return sum;
    }
}