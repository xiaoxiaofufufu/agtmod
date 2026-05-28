package com.example.agtmod.mathgame.validate;

import java.util.ArrayDeque;

public final class SlitherlinkValidation {
    private SlitherlinkValidation() {}

    public static boolean isSolved(int cellW, int cellH, int[] clues, byte[] hEdge, byte[] vEdge) {
        for (int y = 0; y < cellH; y++) {
            for (int x = 0; x < cellW; x++) {
                int clue = clues[y * cellW + x];
                if (clue < 0) continue;
                int count = 0;
                if (hEdge[y * cellW + x] != 0) count++;
                if (hEdge[(y + 1) * cellW + x] != 0) count++;
                if (vEdge[y * (cellW + 1) + x] != 0) count++;
                if (vEdge[y * (cellW + 1) + x + 1] != 0) count++;
                if (count != clue) return false;
            }
        }

        int vW = cellW + 1;
        int vH = cellH + 1;
        for (int vy = 0; vy < vH; vy++) {
            for (int vx = 0; vx < vW; vx++) {
                int deg = 0;
                if (vy > 0 && vEdge[(vy - 1) * vW + vx] != 0) deg++;
                if (vy < cellH && vEdge[vy * vW + vx] != 0) deg++;
                if (vx > 0 && hEdge[vy * cellW + vx - 1] != 0) deg++;
                if (vx < cellW && hEdge[vy * cellW + vx] != 0) deg++;
                if (deg != 0 && deg != 2) return false;
            }
        }

        int totalEdges = hEdge.length + vEdge.length;
        boolean[] edgeSeen = new boolean[totalEdges];

        int firstEdge = -1;
        for (int i = 0; i < hEdge.length; i++) {
            if (hEdge[i] != 0) { firstEdge = i; break; }
        }
        if (firstEdge < 0) {
            for (int i = 0; i < vEdge.length; i++) {
                if (vEdge[i] != 0) { firstEdge = hEdge.length + i; break; }
            }
        }
        if (firstEdge < 0) return false;

        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(firstEdge);
        edgeSeen[firstEdge] = true;
        int visitedEdges = 0;

        while (!q.isEmpty()) {
            int edgeIdx = q.poll();
            visitedEdges++;
            int[] ends = edgeEndpoints(edgeIdx, cellW, cellH, hEdge, vEdge);
            if (ends == null) continue;

            for (int endIdx = 0; endIdx < 2; endIdx++) {
                int vx = endIdx == 0 ? ends[0] : ends[2];
                int vy = endIdx == 0 ? ends[1] : ends[3];
                for (int dir = 0; dir < 4; dir++) {
                    int edgeKey;
                    if (dir == 0 && vy > 0) {
                        edgeKey = hEdge.length + (vy - 1) * vW + vx;
                    } else if (dir == 1 && vy < cellH) {
                        edgeKey = hEdge.length + vy * vW + vx;
                    } else if (dir == 2 && vx > 0) {
                        edgeKey = vy * cellW + vx - 1;
                    } else if (dir == 3 && vx < cellW) {
                        edgeKey = vy * cellW + vx;
                    } else {
                        continue;
                    }

                    int storeIdx;
                    if (edgeKey < hEdge.length) {
                        if (hEdge[edgeKey] == 0) continue;
                        storeIdx = edgeKey;
                    } else {
                        int vIdx = edgeKey - hEdge.length;
                        if (vIdx < 0 || vIdx >= vEdge.length || vEdge[vIdx] == 0) continue;
                        storeIdx = edgeKey;
                    }

                    if (!edgeSeen[storeIdx]) {
                        edgeSeen[storeIdx] = true;
                        q.add(storeIdx);
                    }
                }
            }
        }

        int totalDrawn = 0;
        for (byte b : hEdge) if (b != 0) totalDrawn++;
        for (byte b : vEdge) if (b != 0) totalDrawn++;
        return visitedEdges == totalDrawn;
    }

    private static int[] edgeEndpoints(int edgeIdx, int cellW, int cellH, byte[] hEdge, byte[] vEdge) {
        if (edgeIdx < hEdge.length) {
            int y = edgeIdx / cellW;
            int x = edgeIdx % cellW;
            return new int[]{x, y, x + 1, y};
        } else {
            int vIdx = edgeIdx - hEdge.length;
            int vW = cellW + 1;
            int y = vIdx / vW;
            int x = vIdx % vW;
            return new int[]{x, y, x, y + 1};
        }
    }
}