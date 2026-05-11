package com.example.agtmod.mathgame;

import net.minecraft.nbt.CompoundTag;

import java.util.Arrays;

public final class MathGameGrading {
    private MathGameGrading() {}

    public record Grade(int achieved, int max) {
        public int percent() {
            return max <= 0 ? 0 : (achieved * 100) / max;
        }
    }

    public static Grade grade(MathGameType type, CompoundTag solution, CompoundTag payload) {
        return switch (type) {
            case NURIKABE -> gradeBytes(solution.getByteArray("wall"), payload.getByteArray("wall"));
            case AKARI -> gradeBytes(solution.getByteArray("lamp"), payload.getByteArray("lamp"));
            case SLITHERLINK -> gradeSlitherlink(solution, payload);
            case NONOGRAM -> gradeBytes(solution.getByteArray("fill"), payload.getByteArray("fill"));
            case THRESHOLD -> gradeBytes(solution.getByteArray("bits"), payload.getByteArray("bits"));
        };
    }

    private static Grade gradeBytes(byte[] sol, byte[] play) {
        if (sol == null || sol.length == 0) {
            return new Grade(0, 1);
        }
        if (play == null || play.length != sol.length) {
            return new Grade(0, sol.length);
        }
        int ok = 0;
        for (int i = 0; i < sol.length; i++) {
            if (sol[i] == play[i]) {
                ok++;
            }
        }
        return new Grade(ok, sol.length);
    }

    private static Grade gradeSlitherlink(CompoundTag solution, CompoundTag payload) {
        byte[] sh = solution.getByteArray("hEdge");
        byte[] sv = solution.getByteArray("vEdge");
        byte[] ph = payload.getByteArray("hEdge");
        byte[] pv = payload.getByteArray("vEdge");
        int max = sh.length + sv.length;
        if (max == 0) {
            return new Grade(0, 1);
        }
        int ok = countMatch(sh, ph) + countMatch(sv, pv);
        return new Grade(ok, max);
    }

    private static int countMatch(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] == b[i]) {
                n++;
            }
        }
        return n;
    }
}
