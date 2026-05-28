package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;

import java.util.*;

public final class NurikabeGenerator {
    private NurikabeGenerator() {}

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int MAX_RETRIES = 100;

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int n = Math.min(Math.max(MathGameDifficulty.gridSide(tier), 5), 9);
        int total = n * n;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            boolean[] isWall = new boolean[total];
            for (int i = 0; i < total; i++) {
                int x = i % n, y = i / n;
                isWall[i] = (x % 2 == 1 || y % 2 == 1);
            }

            List<int[]> mergeCandidates = new ArrayList<>();
            for (int y = 0; y < n; y += 2) {
                for (int x = 0; x < n; x += 2) {
                    if (x + 2 < n) {
                        mergeCandidates.add(new int[]{y * n + x, y * n + x + 2, y * n + x + 1});
                    }
                    if (y + 2 < n) {
                        mergeCandidates.add(new int[]{y * n + x, (y + 2) * n + x, (y + 1) * n + x});
                    }
                }
            }

            Collections.shuffle(mergeCandidates, rnd);
            int maxMerges = Math.max(1, mergeCandidates.size() / 4 + rnd.nextInt(mergeCandidates.size() / 2 + 1));
            int doneMerges = 0;
            Set<Integer> usedCells = new HashSet<>();

            for (int[] merge : mergeCandidates) {
                if (doneMerges >= maxMerges) break;
                if (usedCells.contains(merge[0]) || usedCells.contains(merge[1])) continue;

                boolean[] trial = isWall.clone();
                trial[merge[2]] = false;
                if (!seaConnected(n, trial)) continue;

                usedCells.add(merge[0]);
                usedCells.add(merge[1]);
                isWall[merge[2]] = false;
                doneMerges++;
            }

            int[] compId = new int[total];
            Arrays.fill(compId, -1);
            List<Integer> compFirst = new ArrayList<>();
            List<Integer> compSizes = new ArrayList<>();
            int compCount = 0;

            boolean[] visited = new boolean[total];
            for (int i = 0; i < total; i++) {
                if (!isWall[i] && !visited[i]) {
                    int size = 0;
                    ArrayDeque<Integer> q = new ArrayDeque<>();
                    q.add(i);
                    visited[i] = true;
                    while (!q.isEmpty()) {
                        int cur = q.poll();
                        size++;
                        compId[cur] = compCount;
                        int cx = cur % n, cy = cur / n;
                        for (int[] d : DIRS) {
                            int nx = cx + d[0], ny = cy + d[1];
                            if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
                            int ni = ny * n + nx;
                            if (!isWall[ni] && !visited[ni]) {
                                visited[ni] = true;
                                q.add(ni);
                            }
                        }
                    }
                    compFirst.add(i);
                    compSizes.add(size);
                    compCount++;
                }
            }

            if (compCount < 2) continue;

            if (!seaConnected(n, isWall)) continue;

            if (hasSquare2x2Wall(n, isWall)) continue;

            int[] clue = new int[total];
            Arrays.fill(clue, -1);
            for (int c = 0; c < compCount; c++) {
                clue[compFirst.get(c)] = compSizes.get(c);
            }

            int[] pubClue = new int[total];
            for (int i = 0; i < total; i++) pubClue[i] = (clue[i] > 0) ? clue[i] : 0;

            byte[] wallBytes = new byte[total];
            for (int i = 0; i < total; i++) wallBytes[i] = (byte) (isWall[i] ? 1 : 0);

            CompoundTag client = new CompoundTag();
            client.putString("game", "nurikabe");
            client.putInt("W", n);
            client.putInt("H", n);
            client.put("clue", new IntArrayTag(pubClue));

            CompoundTag sol = new CompoundTag();
            sol.putByteArray("wall", wallBytes);
            sol.putIntArray("clueFull", Arrays.copyOf(clue, total));
            sol.putInt("W", n);
            sol.putInt("H", n);

            int max = 0;
            for (int c : pubClue) if (c <= 0) max++;
            if (max == 0) continue;

            return new PuzzleResult(client, sol, Math.max(1, max));
        }

        return safeFallback(n);
    }

    private static PuzzleResult safeFallback(int n) {
        int total = n * n;
        boolean[] isWall = new boolean[total];
        int[] clue = new int[total];
        Arrays.fill(clue, -1);

        for (int i = 0; i < total; i++) {
            int x = i % n, y = i / n;
            isWall[i] = (x % 2 == 1 || y % 2 == 1);
        }

        boolean[] visited = new boolean[total];
        for (int i = 0; i < total; i++) {
            if (!isWall[i] && !visited[i]) {
                int first = i;
                int size = 0;
                ArrayDeque<Integer> q = new ArrayDeque<>();
                q.add(i);
                visited[i] = true;
                while (!q.isEmpty()) {
                    int cur = q.poll();
                    size++;
                    int cx = cur % n, cy = cur / n;
                    for (int[] d : DIRS) {
                        int nx = cx + d[0], ny = cy + d[1];
                        if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
                        int ni = ny * n + nx;
                        if (!isWall[ni] && !visited[ni]) {
                            visited[ni] = true;
                            q.add(ni);
                        }
                    }
                }
                clue[first] = size;
            }
        }

        int[] pubClue = new int[total];
        for (int i = 0; i < total; i++) pubClue[i] = (clue[i] > 0) ? clue[i] : 0;

        byte[] wallBytes = new byte[total];
        for (int i = 0; i < total; i++) wallBytes[i] = (byte) (isWall[i] ? 1 : 0);

        CompoundTag client = new CompoundTag();
        client.putString("game", "nurikabe");
        client.putInt("W", n);
        client.putInt("H", n);
        client.put("clue", new IntArrayTag(pubClue));

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("wall", wallBytes);
        sol.putIntArray("clueFull", Arrays.copyOf(clue, total));
        sol.putInt("W", n);
        sol.putInt("H", n);

        int max = 0;
        for (int c : pubClue) if (c <= 0) max++;
        return new PuzzleResult(client, sol, Math.max(1, max));
    }

    private static boolean seaConnected(int n, boolean[] isWall) {
        int total = n * n;
        int firstWall = -1;
        for (int i = 0; i < total; i++) {
            if (isWall[i]) { firstWall = i; break; }
        }
        if (firstWall < 0) return false;

        boolean[] seen = new boolean[total];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(firstWall);
        seen[firstWall] = true;
        int wallCount = 0;
        while (!q.isEmpty()) {
            int cur = q.poll();
            wallCount++;
            int x = cur % n, y = cur / n;
            for (int[] d : DIRS) {
                int nx = x + d[0], ny = y + d[1];
                if (nx < 0 || ny < 0 || nx >= n || ny >= n) continue;
                int ni = ny * n + nx;
                if (isWall[ni] && !seen[ni]) {
                    seen[ni] = true;
                    q.add(ni);
                }
            }
        }
        int totalWalls = 0;
        for (boolean w : isWall) if (w) totalWalls++;
        return wallCount == totalWalls;
    }

    private static boolean hasSquare2x2Wall(int n, boolean[] isWall) {
        for (int y = 0; y < n - 1; y++) {
            for (int x = 0; x < n - 1; x++) {
                int i = y * n + x;
                if (isWall[i] && isWall[i + 1] && isWall[i + n] && isWall[i + n + 1]) return true;
            }
        }
        return false;
    }
}
