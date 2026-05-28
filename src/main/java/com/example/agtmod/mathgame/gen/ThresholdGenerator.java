package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;

import java.util.*;

public final class ThresholdGenerator {
    private ThresholdGenerator() {}

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int n = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 9);
        int total = n * n;

        byte[] sol = new byte[total];
        int targetOnes = total / 3 + rnd.nextInt(total / 3);
        List<Integer> allCells = new ArrayList<>();
        for (int i = 0; i < total; i++) allCells.add(i);
        Collections.shuffle(allCells, rnd);
        for (int i = 0; i < Math.min(targetOnes, allCells.size()); i++) {
            sol[allCells.get(i)] = 1;
        }

        int[] clueMask = new int[total];
        int[] clueT = new int[total];

        int hints = Math.max(3, total / 3 + rnd.nextInt(total / 4));

        Set<Integer> chosenHints = new HashSet<>();
        int attempts = 0;
        int maxAttempts = hints * 10;
        while (chosenHints.size() < hints && attempts < maxAttempts) {
            attempts++;
            int idx = rnd.nextInt(total);
            if (chosenHints.contains(idx)) continue;

            int t = neighborOnes(sol, n, idx);

            boolean useful = true;
            for (int existing : chosenHints) {
                if (Math.abs((idx % n) - (existing % n)) <= 1
                        && Math.abs((idx / n) - (existing / n)) <= 1
                        && clueT[existing] == t) {
                    useful = false;
                    break;
                }
            }
            if (!useful) continue;

            clueMask[idx] = 1;
            clueT[idx] = t;
            chosenHints.add(idx);
        }

        if (chosenHints.size() < 2) {
            for (int i = 0; i < total && chosenHints.size() < 3; i++) {
                if (clueMask[i] == 0) {
                    clueMask[i] = 1;
                    clueT[i] = neighborOnes(sol, n, i);
                    chosenHints.add(i);
                }
            }
        }

        CompoundTag client = new CompoundTag();
        client.putString("game", "threshold");
        client.putInt("N", n);
        client.putIntArray("clueMask", clueMask);
        client.putIntArray("clueT", clueT);

        CompoundTag solution = new CompoundTag();
        solution.putByteArray("bits", sol);
        solution.putInt("N", n);
        solution.putIntArray("clueMask", clueMask);
        solution.putIntArray("clueT", clueT);

        return new PuzzleResult(client, solution, Math.max(1, total));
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