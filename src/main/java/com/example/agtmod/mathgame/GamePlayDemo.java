package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.gen.*;
import com.example.agtmod.mathgame.validate.*;
import net.minecraft.nbt.CompoundTag;

import java.util.Random;

public final class GamePlayDemo {

    public static void main(String[] args) {
        long seed = System.currentTimeMillis();
        System.out.println("Seed: " + seed);
        Random rnd = new Random(seed);

        for (MathematicianTier tier : MathematicianTier.values()) {
            System.out.println("\n========================================");
            System.out.println("  TIER: " + tier.name() + " (index=" + tier.getIndex() + ")");
            System.out.println("========================================");

            demoNurikabe(tier, rnd);
            demoAkari(tier, rnd);
            demoSlitherlink(tier, rnd);
            demoNonogram(tier, rnd);
            demoThreshold(tier, rnd);
        }
    }

    private static void demoNurikabe(MathematicianTier tier, Random rnd) {
        PuzzleResult r = NurikabeGenerator.generate(tier, rnd);
        CompoundTag sol = r.serverSolution();
        CompoundTag client = r.clientSpec();
        int w = client.getInt("W");
        int h = client.getInt("H");
        int[] clue = client.getIntArray("clue");
        byte[] solWall = sol.getByteArray("wall");

        System.out.println("\n[NURIKABE] " + w + "x" + h + " (满分单元: " + r.maxScore() + ")");
        System.out.println("玩家看到的盘面 (数字=岛屿大小, .=空地):");
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = clue[y * w + x];
                if (c > 0) System.out.print(String.format("%2d", c));
                else System.out.print(" .");
            }
            System.out.println();
        }

        System.out.println("正确答案 (█=墙, ·=岛):");
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                if (solWall[idx] != 0) System.out.print(" █");
                else if (clue[idx] > 0) System.out.print(String.format("%2d", clue[idx]));
                else System.out.print(" ·");
            }
            System.out.println();
        }

        verifySubmission("NURIKABE", MathGameType.NURIKABE, sol, "wall", solWall, w, h);
    }

    private static void demoAkari(MathematicianTier tier, Random rnd) {
        PuzzleResult r = AkariGenerator.generate(tier, rnd);
        CompoundTag sol = r.serverSolution();
        CompoundTag client = r.clientSpec();
        int w = client.getInt("W");
        int h = client.getInt("H");
        byte[] black = client.getByteArray("black");
        int[] pubClue = client.getIntArray("clue");
        byte[] solLamp = sol.getByteArray("lamp");

        System.out.println("\n[AKARI] " + w + "x" + h + " (满分单元: " + r.maxScore() + ")");
        System.out.println("玩家看到的盘面 (█=黑格 数字=提示, .=白格):");
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                if (black[idx] != 0) {
                    int c = pubClue[idx];
                    if (c >= 0) System.out.print(String.format("%2d", c));
                    else System.out.print(" █");
                } else {
                    System.out.print(" .");
                }
            }
            System.out.println();
        }

        System.out.println("正确答案 (*=放灯, .=无灯):");
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                if (solLamp[idx] != 0) System.out.print(" *");
                else if (black[idx] != 0) System.out.print(" █");
                else System.out.print(" .");
            }
            System.out.println();
        }

        verifySubmission("AKARI", MathGameType.AKARI, sol, "lamp", solLamp, w, h);
    }

    private static void demoSlitherlink(MathematicianTier tier, Random rnd) {
        PuzzleResult r = SlitherlinkGenerator.generate(tier, rnd);
        CompoundTag sol = r.serverSolution();
        CompoundTag client = r.clientSpec();
        int cellW = client.getInt("cellW");
        int cellH = client.getInt("cellH");
        // 注意：clue不在client tag里！它在solution tag里。
        // 玩家看到的是vertices上有数字...
        // 但实际上Slitherlink的clue是每个cell周围要画多少条边
        // 让我看看client tag里有什么
        int[] clues = client.getIntArray("clue");
        if (clues == null || clues.length == 0) {
            clues = sol.getIntArray("clue");
        }
        byte[] solHoriz = sol.getByteArray("hEdge");
        byte[] solVert = sol.getByteArray("vEdge");

        System.out.println("\n[SLITHERLINK] " + cellW + "x" + cellH + " cells (满分单元: " + r.maxScore() + ")");
        System.out.println("玩家看到的盘面 (数字=该格四条边的已画数量, -1=无提示):");

        boolean hasClues = false;
        for (int y = 0; y < cellH; y++) {
            for (int x = 0; x < cellW; x++) {
                if (clues != null && y * cellW + x < clues.length) {
                    int c = clues[y * cellW + x];
                    if (c >= 0) { hasClues = true; System.out.print(String.format(" %d", c)); }
                    else System.out.print(" ·");
                } else {
                    System.out.print(" ?");
                }
            }
            System.out.println();
        }
        if (!hasClues) {
            System.out.println("(无数字提示 — 所有格都没有clue!)");
        }

        System.out.println("正确答案 (横边=— 竖边=|):");
        for (int y = 0; y < cellH; y++) {
            for (int x = 0; x < cellW; x++) {
                if (solHoriz[y * cellW + x] != 0) System.out.print("+--");
                else System.out.print("+  ");
            }
            System.out.println("+");
            for (int x = 0; x < cellW; x++) {
                if (solVert[y * (cellW + 1) + x] != 0) System.out.print("|");
                else System.out.print(" ");
                if (clues != null && y * cellW + x < clues.length && clues[y * cellW + x] >= 0)
                    System.out.print(String.format("%2d", clues[y * cellW + x]));
                else
                    System.out.print("  ");
            }
            if (solVert[y * (cellW + 1) + cellW] != 0) System.out.print("|");
            System.out.println();
        }
        for (int x = 0; x < cellW; x++) {
            if (solHoriz[cellH * cellW + x] != 0) System.out.print("+--");
            else System.out.print("+  ");
        }
        System.out.println("+");

        CompoundTag pay = new CompoundTag();
        pay.putByteArray("hEdge", solHoriz);
        pay.putByteArray("vEdge", solVert);
        MathGameGrading.Grade grade = MathGameGrading.grade(MathGameType.SLITHERLINK, sol, pay);
        boolean valid = SlitherlinkValidation.isSolved(cellW, cellH, clues, solHoriz, solVert);
        System.out.println("  规则验证: " + valid + " | 满分: " + grade.isPerfect()
                + " (" + grade.achieved() + "/" + grade.max() + ")");
        if (!grade.isPerfect()) {
            System.out.println("  *** FAILED ***");
        }
    }

    private static void demoNonogram(MathematicianTier tier, Random rnd) {
        PuzzleResult r = NonogramGenerator.generate(tier, rnd);
        CompoundTag sol = r.serverSolution();
        CompoundTag client = r.clientSpec();
        int w = client.getInt("W");
        int h = client.getInt("H");
        byte[] solFill = sol.getByteArray("fill");

        System.out.println("\n[NONOGRAM] " + w + "x" + h + " (满分单元: " + r.maxScore() + ")");
        System.out.println("行提示:");
        net.minecraft.nbt.ListTag rowsList = (net.minecraft.nbt.ListTag) client.get("rows");
        for (int y = 0; y < h && rowsList != null && y < rowsList.size(); y++) {
            net.minecraft.nbt.ListTag row = (net.minecraft.nbt.ListTag) rowsList.get(y);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < row.size(); i++)
                sb.append(((net.minecraft.nbt.IntTag) row.get(i)).getAsInt()).append(" ");
            System.out.println("  行" + (y + 1) + ": [" + sb.toString().trim() + "]");
        }
        System.out.println("列提示:");
        net.minecraft.nbt.ListTag colsList = (net.minecraft.nbt.ListTag) client.get("cols");
        for (int x = 0; x < w && colsList != null && x < colsList.size(); x++) {
            net.minecraft.nbt.ListTag col = (net.minecraft.nbt.ListTag) colsList.get(x);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < col.size(); i++)
                sb.append(((net.minecraft.nbt.IntTag) col.get(i)).getAsInt()).append(" ");
            System.out.println("  列" + (x + 1) + ": [" + sb.toString().trim() + "]");
        }

        System.out.println("正确答案 (■=涂色, □=空白):");
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                System.out.print(solFill[y * w + x] != 0 ? " ■" : " □");
            }
            System.out.println();
        }

        verifySubmission("NONOGRAM", MathGameType.NONOGRAM, sol, "fill", solFill, w, h);
    }

    private static void demoThreshold(MathematicianTier tier, Random rnd) {
        PuzzleResult r = ThresholdGenerator.generate(tier, rnd);
        CompoundTag sol = r.serverSolution();
        CompoundTag client = r.clientSpec();
        int n = client.getInt("N");
        int[] mask = client.getIntArray("clueMask");
        int[] clueT = client.getIntArray("clueT");
        byte[] solBits = sol.getByteArray("bits");

        System.out.println("\n[THRESHOLD] " + n + "x" + n + " (满分单元: " + r.maxScore() + ")");
        System.out.println("玩家看到的盘面 (数字=邻居1的数量, T=提示格, .=普通格):");
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int idx = y * n + x;
                if (mask[idx] != 0) {
                    System.out.print(String.format("%2d", clueT[idx]));
                } else {
                    System.out.print(" .");
                }
            }
            System.out.println();
        }

        System.out.println("正确答案 (1=蓝, 0=黄):");
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int idx = y * n + x;
                int v = solBits[idx];
                if (mask[idx] != 0) System.out.print(String.format("[%d]", v));
                else System.out.print(" " + v);
            }
            System.out.println();
        }

        verifySubmission("THRESHOLD", MathGameType.THRESHOLD, sol, "bits", solBits, n, n);
    }

    private static void verifySubmission(String name, MathGameType type, CompoundTag sol,
                                          String key, byte[] answer, int w, int h) {
        CompoundTag pay = new CompoundTag();
        pay.putByteArray(key, answer);
        MathGameGrading.Grade grade = MathGameGrading.grade(type, sol, pay);

        boolean ruleValid = checkRuleValid(type, sol, answer, w, h);

        System.out.println("  规则验证: " + ruleValid + " | 满分: " + grade.isPerfect()
                + " (" + grade.achieved() + "/" + grade.max() + ")");
        if (!grade.isPerfect() || !ruleValid) {
            System.out.println("  *** " + name + " FAILED ***");
        }
    }

    private static boolean checkRuleValid(MathGameType type, CompoundTag sol, byte[] answer, int w, int h) {
        try {
            switch (type) {
                case NURIKABE: {
                    int[] clueFull = sol.getIntArray("clueFull");
                    boolean[] wall = new boolean[w * h];
                    for (int i = 0; i < w * h && i < answer.length; i++) wall[i] = answer[i] != 0;
                    return NurikabeValidation.isSolved(w, h, clueFull, wall);
                }
                case AKARI: {
                    byte[] black = sol.getByteArray("black");
                    int[] clue = sol.getIntArray("clue");
                    byte[] lamps = new byte[w * h];
                    int limit = Math.min(answer.length, w * h);
                    System.arraycopy(answer, 0, lamps, 0, limit);
                    return AkariValidation.isSolved(w, h, black, clue, lamps);
                }
                case NONOGRAM:
                    return NonogramValidation.isSolved(sol, answer);
                case THRESHOLD: {
                    int n = sol.getInt("N");
                    int[] clueMask = sol.getIntArray("clueMask");
                    int[] clueT = sol.getIntArray("clueT");
                    return ThresholdValidation.isSolved(n, clueMask, clueT, answer);
                }
                default:
                    return true;
            }
        } catch (Exception e) {
            return false;
        }
    }
}
