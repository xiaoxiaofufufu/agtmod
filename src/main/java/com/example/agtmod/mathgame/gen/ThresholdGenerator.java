package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;

import java.util.Random;

/**
 * 「阈阵平衡」草案：每格 0/1；部分提示格给出四邻中 1 的个数必须等于 T。
 * 参考解随机生成后抽取提示子集。
 */
public final class ThresholdGenerator {
    private ThresholdGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int n = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 9);
        byte[] sol = new byte[n * n];
        for (int i = 0; i < sol.length; i++) {
            sol[i] = (byte) (rnd.nextBoolean() ? 1 : 0);
        }
        int[] clueMask = new int[n * n];
        int[] clueT = new int[n * n];
        int hints = Math.max(3, n * n / 4);
        for (int h = 0; h < hints; h++) {
            int idx = rnd.nextInt(n * n);
            clueMask[idx] = 1;
            clueT[idx] = neighborOnes(sol, n, idx);
        }

        CompoundTag client = new CompoundTag();
        client.putString("game", "threshold");
        client.putInt("N", n);
        client.putIntArray("clueMask", clueMask);
        client.putIntArray("clueT", clueT);

        CompoundTag solution = new CompoundTag();
        solution.putByteArray("bits", sol);

        return new PuzzleResult(client, solution, Math.max(1, n * n));
    }

    private static int neighborOnes(byte[] g, int n, int i) {
        int x = i % n;
        int y = i / n;
        int s = 0;
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < n && ny < n) {
                s += g[ny * n + nx];
            }
        }
        return s;
    }
}
