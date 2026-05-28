package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameDifficulty;
import net.minecraft.nbt.CompoundTag;

import java.util.*;

public final class SlitherlinkGenerator {
    private SlitherlinkGenerator() {}

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int MAX_RETRIES = 500;

    public static PuzzleResult generate(MathematicianTier tier, Random rnd) {
        int cells = Math.min(Math.max(MathGameDifficulty.slitherCellSide(tier), 4), 7);
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            byte[] hEdge = new byte[(cells + 1) * cells];
            byte[] vEdge = new byte[cells * (cells + 1)];

            List<int[]> path = generateHamiltonianPath(cells, rnd);
            if (path == null || path.size() < 4) continue;

            if (!edgesFromPath(cells, path, hEdge, vEdge)) continue;

            int[] clues = computeClues(cells, hEdge, vEdge);
            hideSomeClues(clues, rnd);

            CompoundTag client = new CompoundTag();
            client.putString("game", "slitherlink");
            client.putInt("cellW", cells);
            client.putInt("cellH", cells);
            client.putIntArray("clue", clues);

            CompoundTag sol = new CompoundTag();
            sol.putByteArray("hEdge", hEdge);
            sol.putByteArray("vEdge", vEdge);
            sol.putIntArray("clue", clues);
            sol.putInt("cellW", cells);
            sol.putInt("cellH", cells);

            int max = hEdge.length + vEdge.length;
            return new PuzzleResult(client, sol, Math.max(1, max));
        }

        return robustFallback(cells, rnd);
    }

    private static List<int[]> generateHamiltonianPath(int n, Random rnd) {
        List<int[]> vertices = new ArrayList<>();
        List<int[]> path = new ArrayList<>();
        boolean[][] visited = new boolean[n + 1][n + 1];

        int startX = rnd.nextInt(n + 1);
        int startY = rnd.nextInt(n + 1);
        path.add(new int[]{startX, startY});
        visited[startY][startX] = true;

        int targetLength = (n + 1) * (n + 1) / 5 + rnd.nextInt((n + 1) * (n + 1) / 3);
        targetLength = Math.max(8, Math.min(targetLength, (n + 1) * (n + 1) - 1));

        int maxSteps = targetLength * 10;
        while (path.size() < targetLength && maxSteps-- > 0) {
            int[] last = path.get(path.size() - 1);
            int x = last[0], y = last[1];
            int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            List<Integer> validDirs = new ArrayList<>();
            for (int d = 0; d < 4; d++) {
                int nx = x + moves[d][0];
                int ny = y + moves[d][1];
                if (nx >= 0 && ny >= 0 && nx <= n && ny <= n && !visited[ny][nx]) {
                    validDirs.add(d);
                }
            }
            if (validDirs.isEmpty()) break;
            int chosen = validDirs.get(rnd.nextInt(validDirs.size()));
            int nx = x + moves[chosen][0];
            int ny = y + moves[chosen][1];
            path.add(new int[]{nx, ny});
            visited[ny][nx] = true;
        }

        if (path.size() < 4) return null;

        int[] first = path.get(0);
        int[] last = path.get(path.size() - 1);
        int dx = Math.abs(first[0] - last[0]);
        int dy = Math.abs(first[1] - last[1]);
        if (dx + dy == 1) {
            path.add(first.clone());
        }

        return path;
    }

    private static boolean edgesFromPath(int n, List<int[]> path, byte[] hEdge, byte[] vEdge) {
        for (int i = 0; i < path.size() - 1; i++) {
            int[] a = path.get(i);
            int[] b = path.get(i + 1);
            int ax = a[0], ay = a[1];
            int bx = b[0], by = b[1];

            if (ay == by && Math.abs(ax - bx) == 1) {
                int hIdx = ay * n + Math.min(ax, bx);
                if (hIdx >= 0 && hIdx < hEdge.length) hEdge[hIdx] = 1;
            } else if (ax == bx && Math.abs(ay - by) == 1) {
                int vIdx = Math.min(ay, by) * (n + 1) + ax;
                if (vIdx >= 0 && vIdx < vEdge.length) vEdge[vIdx] = 1;
            } else {
                return false;
            }
        }

        int degree2Count = 0;
        for (int i = 0; i < (n + 1) * (n + 1); i++) {
            int deg = vertexDegree(n, i / (n + 1), i % (n + 1), hEdge, vEdge);
            if (deg != 0 && deg != 2) return false;
            if (deg == 2) degree2Count++;
        }

        if (degree2Count < 4) return false;

        return true;
    }

    private static int vertexDegree(int n, int vy, int vx, byte[] hEdge, byte[] vEdge) {
        int deg = 0;
        if (vy > 0 && vx <= n && vEdge[(vy - 1) * (n + 1) + vx] != 0) deg++;
        if (vy < n && vx <= n && vEdge[vy * (n + 1) + vx] != 0) deg++;
        if (vx > 0 && vy <= n && hEdge[vy * n + vx - 1] != 0) deg++;
        if (vx < n && vy <= n && hEdge[vy * n + vx] != 0) deg++;
        return deg;
    }

    private static int[] computeClues(int n, byte[] hE, byte[] vE) {
        int[] clues = new int[n * n];
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int count = 0;
                if (hE[y * n + x] != 0) count++;
                if (hE[(y + 1) * n + x] != 0) count++;
                if (vE[y * (n + 1) + x] != 0) count++;
                if (vE[y * (n + 1) + x + 1] != 0) count++;
                clues[y * n + x] = count;
            }
        }
        return clues;
    }

    private static void hideSomeClues(int[] clues, Random rnd) {
        int hideCount = clues.length / 3 + rnd.nextInt(clues.length / 3);
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < clues.length; i++) indices.add(i);
        Collections.shuffle(indices, rnd);
        for (int i = 0; i < Math.min(hideCount, indices.size()); i++) {
            int idx = indices.get(i);
            if (clues[idx] >= 0) clues[idx] = -1;
        }
    }

    private static PuzzleResult robustFallback(int cells, Random rnd) {
        int n = cells;
        byte[] hE = new byte[(n + 1) * n];
        byte[] vE = new byte[n * (n + 1)];

        int center = n / 2;
        int minY = rnd.nextInt(center);
        int maxY = n - 1 - rnd.nextInt(center);
        int minX = rnd.nextInt(center);
        int maxX = n - 1 - rnd.nextInt(center);

        for (int x = minX; x <= maxX; x++) {
            int idx = minY * n + x;
            if (idx >= 0 && idx < hE.length) hE[idx] = 1;
            idx = (maxY + 1) * n + x;
            if (idx >= 0 && idx < hE.length) hE[idx] = 1;
        }
        for (int y = minY; y <= maxY; y++) {
            int idx = y * (n + 1) + minX;
            if (idx >= 0 && idx < vE.length) vE[idx] = 1;
            idx = y * (n + 1) + maxX + 1;
            if (idx >= 0 && idx < vE.length) vE[idx] = 1;
        }

        int[] clues = computeClues(n, hE, vE);
        hideSomeClues(clues, rnd);

        CompoundTag client = new CompoundTag();
        client.putString("game", "slitherlink");
        client.putInt("cellW", n);
        client.putInt("cellH", n);
        client.putIntArray("clue", clues);

        CompoundTag sol = new CompoundTag();
        sol.putByteArray("hEdge", hE);
        sol.putByteArray("vEdge", vE);
        sol.putIntArray("clue", clues);
        sol.putInt("cellW", n);
        sol.putInt("cellH", n);

        return new PuzzleResult(client, sol, hE.length + vE.length);
    }
}