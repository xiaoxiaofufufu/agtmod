package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;

import java.util.*;

public final class AkariGenerator {
    private AkariGenerator() {}

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int MAX_RETRIES = 500;

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int n = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 9);
        int total = n * n;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            int targetBlack = Math.max(2, total / 6 + rnd.nextInt(total / 6));

            byte[] black = new byte[total];
            byte[] lamps = new byte[total];
            int[] clue = new int[total];
            Arrays.fill(clue, -1);

            List<Integer> blackCandidates = new ArrayList<>();
            for (int i = 0; i < total; i++) blackCandidates.add(i);
            Collections.shuffle(blackCandidates, rnd);
            for (int i = 0; i < Math.min(targetBlack, blackCandidates.size()); i++) {
                black[blackCandidates.get(i)] = 1;
            }

            int targetLamps = Math.max(2, n / 2 + rnd.nextInt(n));
            if (!placeLampsWithBlack(n, black, lamps, targetLamps, rnd)) continue;

            boolean[] lit = new boolean[total];
            for (int i = 0; i < total; i++) {
                if (lamps[i] == 1) illuminateFrom(n, black, i, lit);
            }
            for (int i = 0; i < total; i++) {
                if (black[i] == 0 && !lit[i]) continue;
            }
            if (!allLit(total, black, lit)) continue;

            if (lampsConflict(n, black, lamps)) continue;

            for (int i = 0; i < total; i++) {
                if (black[i] == 1) {
                    clue[i] = countAdjacent(n, lamps, i);
                }
            }

            int blackCount = 0;
            for (byte b : black) if (b != 0) blackCount++;
            if (blackCount < 1) continue;

            int[] pubClue = new int[total];
            for (int i = 0; i < total; i++) pubClue[i] = (black[i] != 0) ? clue[i] : -1;

            CompoundTag client = new CompoundTag();
            client.putString("game", "akari");
            client.putInt("W", n);
            client.putInt("H", n);
            client.putByteArray("black", Arrays.copyOf(black, total));
            client.put("clue", new IntArrayTag(Arrays.copyOf(pubClue, total)));

            CompoundTag sol = new CompoundTag();
            sol.putByteArray("lamp", Arrays.copyOf(lamps, total));
            sol.putInt("W", n);
            sol.putInt("H", n);
            sol.putByteArray("black", Arrays.copyOf(black, total));
            sol.putIntArray("clue", Arrays.copyOf(clue, total));

            int max = 0;
            for (byte b : black) if (b == 0) max++;
            return new PuzzleResult(client, sol, Math.max(1, Math.max(max, total)));
        }

        return robustFallback(n, rnd);
    }

    private static boolean placeLampsWithBlack(int n, byte[] black, byte[] lamps, int target, Random rnd) {
        List<Integer> allWhite = new ArrayList<>();
        for (int i = 0; i < n * n; i++) {
            if (black[i] == 0) allWhite.add(i);
        }
        Collections.shuffle(allWhite, rnd);

        int placed = 0;
        boolean[] lit = new boolean[n * n];

        for (int cell : allWhite) {
            if (placed >= target) break;
            if (lamps[cell] != 0) continue;
            if (lit[cell]) continue;

            int x = cell % n;
            int y = cell / n;
            boolean blocked = false;
            for (int j = 0; j < n * n; j++) {
                if (lamps[j] != 1) continue;
                int jx = j % n;
                int jy = j / n;
                if (y == jy) {
                    boolean wallBetween = false;
                    int minX = Math.min(x, jx);
                    int maxX = Math.max(x, jx);
                    for (int cx = minX + 1; cx < maxX; cx++) {
                        if (black[y * n + cx] != 0) { wallBetween = true; break; }
                    }
                    if (!wallBetween) { blocked = true; break; }
                }
                if (x == jx) {
                    boolean wallBetween = false;
                    int minY = Math.min(y, jy);
                    int maxY = Math.max(y, jy);
                    for (int cy = minY + 1; cy < maxY; cy++) {
                        if (black[cy * n + x] != 0) { wallBetween = true; break; }
                    }
                    if (!wallBetween) { blocked = true; break; }
                }
            }
            if (blocked) continue;

            lamps[cell] = 1;
            placed++;
            illuminateFrom(n, black, cell, lit);
        }

        return placed >= 2 && allLit(n * n, black, lit);
    }

    private static boolean allLit(int total, byte[] black, boolean[] lit) {
        for (int i = 0; i < total; i++) {
            if (black[i] == 0 && !lit[i]) return false;
        }
        return true;
    }

    private static void illuminateFrom(int n, byte[] black, int lamp, boolean[] lit) {
        lit[lamp] = true;
        int x = lamp % n;
        int y = lamp / n;
        for (int[] d : DIRS) {
            int cx = x + d[0];
            int cy = y + d[1];
            while (cx >= 0 && cy >= 0 && cx < n && cy < n) {
                int ci = cy * n + cx;
                if (black[ci] == 1) break;
                lit[ci] = true;
                cx += d[0];
                cy += d[1];
            }
        }
    }

    private static boolean lampsConflict(int n, byte[] black, byte[] lamps) {
        for (int i = 0; i < n * n; i++) {
            if (lamps[i] != 1) continue;
            for (int j = i + 1; j < n * n; j++) {
                if (lamps[j] != 1) continue;
                if (sameLineVisible(n, black, i, j)) return true;
            }
        }
        return false;
    }

    private static boolean sameLineVisible(int n, byte[] black, int a, int b) {
        int ax = a % n, ay = a / n;
        int bx = b % n, by = b / n;
        if (ax != bx && ay != by) return false;
        int stepX = Integer.signum(bx - ax);
        int stepY = Integer.signum(by - ay);
        int cx = ax + stepX, cy = ay + stepY;
        while (cx != bx || cy != by) {
            if (cx < 0 || cy < 0 || cx >= n || cy >= n) return false;
            if (black[cy * n + cx] == 1) return false;
            cx += stepX;
            cy += stepY;
        }
        return true;
    }

    private static int countAdjacent(int n, byte[] lamps, int pos) {
        int x = pos % n;
        int y = pos / n;
        int count = 0;
        for (int[] d : DIRS) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && ny >= 0 && nx < n && ny < n && lamps[ny * n + nx] == 1) {
                count++;
            }
        }
        return count;
    }

    private static PuzzleResult robustFallback(int n, Random rnd) {
        int total = n * n;
        byte[] black = new byte[total];
        byte[] lamps = new byte[total];
        int[] clue = new int[total];
        Arrays.fill(clue, -1);

        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < total; i++) candidates.add(i);
        Collections.shuffle(candidates, rnd);
        int blackTarget = Math.max(2, total / 7);
        for (int i = 0; i < Math.min(blackTarget, candidates.size()); i++) {
            black[candidates.get(i)] = 1;
        }

        List<Integer> whites = new ArrayList<>();
        for (int i = 0; i < total; i++) if (black[i] == 0) whites.add(i);
        Collections.shuffle(whites, rnd);

        boolean[] lit = new boolean[total];
        int placedLamps = 0;
        for (int cell : whites) {
            if (placedLamps >= Math.max(2, n)) break;
            if (lit[cell]) continue;
            boolean blocked = lampsConflictSingle(n, black, lamps, cell);
            if (blocked) continue;
            lamps[cell] = 1;
            placedLamps++;
            illuminateFrom(n, black, cell, lit);
        }

        for (int cell : whites) {
            if (!lit[cell]) {
                lamps[cell] = 1;
                illuminateFrom(n, black, cell, lit);
            }
        }

        for (int i = 0; i < total; i++) {
            if (black[i] == 1) clue[i] = countAdjacent(n, lamps, i);
        }

        int[] pubClue = new int[total];
        for (int i = 0; i < total; i++) pubClue[i] = (black[i] != 0) ? clue[i] : -1;

        CompoundTag client = new CompoundTag();
        client.putString("game", "akari");
        client.putInt("W", n);
        client.putInt("H", n);
        client.putByteArray("black", Arrays.copyOf(black, total));
        client.put("clue", new IntArrayTag(Arrays.copyOf(pubClue, total)));

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("lamp", Arrays.copyOf(lamps, total));
        sol.putInt("W", n);
        sol.putInt("H", n);
        sol.putByteArray("black", Arrays.copyOf(black, total));
        sol.putIntArray("clue", Arrays.copyOf(clue, total));

        int max = 0;
        for (byte b : black) if (b == 0) max++;
        return new PuzzleResult(client, sol, Math.max(1, Math.max(max, total)));
    }

    private static boolean lampsConflictSingle(int n, byte[] black, byte[] lamps, int cell) {
        for (int j = 0; j < n * n; j++) {
            if (lamps[j] != 1) continue;
            if (sameLineVisible(n, black, cell, j)) return true;
        }
        return false;
    }
}