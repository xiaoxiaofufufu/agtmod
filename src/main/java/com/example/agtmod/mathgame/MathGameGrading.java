package com.example.agtmod.mathgame;

import com.example.agtmod.mathgame.validate.*;
import net.minecraft.nbt.CompoundTag;

public final class MathGameGrading {
    private MathGameGrading() {}

    public record Grade(int achieved, int max) {
        public int percent() {
            return max <= 0 ? 0 : (achieved * 100) / max;
        }

        public boolean isPerfect() {
            return max > 0 && achieved == max;
        }
    }

    public static Grade grade(MathGameType type, CompoundTag solution, CompoundTag payload) {
        return switch (type) {
            case NURIKABE -> gradeNurikabe(solution, payload);
            case AKARI -> gradeAkari(solution, payload);
            case SLITHERLINK -> gradeSlitherlink(solution, payload);
            case NONOGRAM -> gradeNonogram(solution, payload);
            case THRESHOLD -> gradeThreshold(solution, payload);
        };
    }

    private static Grade gradeNurikabe(CompoundTag sol, CompoundTag pay) {
        byte[] solWall = sol.getByteArray("wall");
        byte[] payWall = pay.getByteArray("wall");
        int max = solWall.length;
        if (max == 0) return new Grade(0, 1);

        int w = sol.getInt("W");
        int h = sol.getInt("H");
        int[] clueFull = sol.getIntArray("clueFull");
        if (w <= 0 || h <= 0 || clueFull.length != w * h) return gradeByBytes(solWall, payWall);

        if (payWall != null && payWall.length >= w * h) {
            boolean[] playerWall = new boolean[w * h];
            for (int i = 0; i < w * h; i++) playerWall[i] = payWall[i] != 0;
            if (NurikabeValidation.isSolved(w, h, clueFull, playerWall)) {
                return new Grade(max, max);
            }
        }

        return gradeByBytes(solWall, payWall);
    }

    private static Grade gradeAkari(CompoundTag sol, CompoundTag pay) {
        byte[] solLamp = sol.getByteArray("lamp");
        byte[] payLamp = pay.getByteArray("lamp");
        int max = solLamp.length;
        if (max == 0) return new Grade(0, 1);

        int w = sol.getInt("W");
        int h = sol.getInt("H");
        byte[] black = sol.getByteArray("black");
        int[] clue = sol.getIntArray("clue");
        if (w <= 0 || h <= 0 || black.length != w * h || clue.length != w * h) return gradeByBytes(solLamp, payLamp);

        byte[] lampCopy = new byte[w * h];
        if (payLamp != null) {
            int limit = Math.min(payLamp.length, w * h);
            System.arraycopy(payLamp, 0, lampCopy, 0, limit);
        }

        if (AkariValidation.isSolved(w, h, black, clue, lampCopy)) {
            return new Grade(max, max);
        }

        return gradeByBytes(solLamp, payLamp);
    }

    private static Grade gradeSlitherlink(CompoundTag sol, CompoundTag pay) {
        byte[] solHoriz = sol.getByteArray("hEdge");
        byte[] solVert = sol.getByteArray("vEdge");
        byte[] payHoriz = pay.getByteArray("hEdge");
        byte[] payVert = pay.getByteArray("vEdge");
        int total = solHoriz.length + solVert.length;
        if (total == 0) return new Grade(0, 1);

        int[] clues = sol.getIntArray("clue");
        int cellW = pay.getInt("cellW");
        int cellH = pay.getInt("cellH");
        if (cellW <= 0) cellW = sol.getInt("cellW");
        if (cellH <= 0) cellH = sol.getInt("cellH");

        if (cellW > 0 && cellH > 0 && clues != null && clues.length == cellW * cellH
                && payHoriz != null && payHoriz.length == (cellH + 1) * cellW
                && payVert != null && payVert.length == cellH * (cellW + 1)) {
            if (SlitherlinkValidation.isSolved(cellW, cellH, clues, payHoriz, payVert)) {
                return new Grade(total, total);
            }
        }

        int netH = countMatches(solHoriz, payHoriz);
        int netV = countMatches(solVert, payVert);
        return new Grade(Math.max(0, netH + netV), total);
    }

    private static Grade gradeNonogram(CompoundTag sol, CompoundTag pay) {
        byte[] solFill = sol.getByteArray("fill");
        byte[] payFill = pay.getByteArray("fill");
        int max = solFill.length;
        if (max == 0) return new Grade(0, 1);

        if (payFill != null && payFill.length >= max) {
            if (NonogramValidation.isSolved(sol, payFill)) {
                return new Grade(max, max);
            }
        }

        return gradeByBytes(solFill, payFill);
    }

    private static Grade gradeThreshold(CompoundTag sol, CompoundTag pay) {
        byte[] solBits = sol.getByteArray("bits");
        byte[] payBits = pay.getByteArray("bits");
        int max = solBits.length;
        if (max == 0) return new Grade(0, 1);

        int n = sol.getInt("N");
        int[] clueMask = sol.getIntArray("clueMask");
        int[] clueT = sol.getIntArray("clueT");
        if (n <= 0 || clueMask == null || clueT == null || clueMask.length != n * n || clueT.length != n * n)
            return gradeByBytes(solBits, payBits);

        if (payBits != null && payBits.length >= n * n) {
            if (ThresholdValidation.isSolved(n, clueMask, clueT, payBits)) {
                return new Grade(max, max);
            }
        }

        return gradeByBytes(solBits, payBits);
    }

    private static int countMatches(byte[] sol, byte[] play) {
        if (play == null || play.length != sol.length) return 0;
        int net = 0;
        for (int i = 0; i < sol.length; i++) {
            net += (sol[i] == play[i]) ? 1 : -1;
        }
        return net;
    }

    private static Grade gradeByBytes(byte[] sol, byte[] play) {
        if (sol == null || sol.length == 0) return new Grade(0, 1);
        if (play == null || play.length != sol.length) return new Grade(0, sol.length);
        if (isAllZero(play)) return new Grade(0, sol.length);
        int net = 0;
        for (int i = 0; i < sol.length; i++) {
            net += (sol[i] == play[i]) ? 1 : -1;
        }
        return new Grade(Math.max(0, net), sol.length);
    }

    private static boolean isAllZero(byte[] arr) {
        for (byte b : arr) if (b != 0) return false;
        return true;
    }
}