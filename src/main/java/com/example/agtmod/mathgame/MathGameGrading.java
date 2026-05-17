package com.example.agtmod.mathgame;

import net.minecraft.nbt.CompoundTag;

public final class MathGameGrading {
    private MathGameGrading() {}

    /**
     * @param achieved 结算分：每个格子（数回为每条边）与标准答案一致 +1，不一致 −1，再与 0 取较大值
     * @param max      满分单元数（总格子数或总边数），用于折算比例与奖励
     */
    public record Grade(int achieved, int max) {
        public int percent() {
            return max <= 0 ? 0 : (achieved * 100) / max;
        }

        /** 每个计分单元均与标准答案一致（{@code achieved == max} 且满分大于 0）。 */
        public boolean isPerfect() {
            return max > 0 && achieved == max;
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
        int net = 0;
        for (int i = 0; i < sol.length; i++) {
            net += (sol[i] == play[i]) ? 1 : -1;
        }
        return new Grade(Math.max(0, net), sol.length);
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
        int net = netSignedEdges(sh, ph) + netSignedEdges(sv, pv);
        return new Grade(Math.max(0, net), max);
    }

    /** 每条边：与答案一致 +1，否则 −1；提交数组长度不对时按全部错误计（强烈负向 net，再被 max(0,·) 截断为 0） */
    private static int netSignedEdges(byte[] sol, byte[] play) {
        if (sol == null) {
            return 0;
        }
        if (play == null || play.length != sol.length) {
            return -sol.length;
        }
        int net = 0;
        for (int i = 0; i < sol.length; i++) {
            net += (sol[i] == play[i]) ? 1 : -1;
        }
        return net;
    }
}
