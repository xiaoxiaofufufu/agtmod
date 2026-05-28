package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.gen.*;
import com.example.agtmod.mathgame.validate.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayDeque;
import java.util.Random;

public final class GameVerification {
    private static int passed;
    private static int failed;
    private static int total;

    public static void main(String[] args) {
        total = 0;
        passed = 0;
        failed = 0;

        System.out.println("=== Math Game Verification Suite ===");
        System.out.println();

        verifyAllGames();

        System.out.println();
        System.out.println("=== RESULTS: " + passed + "/" + total + " passed, " + failed + " failed ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void verifyAllGames() {
        MathematicianTier[] tiers = MathematicianTier.values();
        int seedsPerGame = 50;

        for (MathematicianTier tier : tiers) {
            for (int s = 0; s < seedsPerGame; s++) {
                Random rnd = new Random(1000L * tier.ordinal() + s);

                verifyNurikabe(tier, rnd);
                verifyAkari(tier, rnd);
                verifySlitherlink(tier, rnd);
                verifyNonogram(tier, rnd);
                verifyThreshold(tier, rnd);
            }
        }
    }

    private static void verifyNurikabe(MathematicianTier tier, Random rnd) {
        total++;
        try {
            PuzzleResult result = NurikabeGenerator.generate(tier, rnd);
            CompoundTag sol = result.serverSolution();

            byte[] wallBytes = sol.getByteArray("wall");
            int w = sol.getInt("W");
            int h = sol.getInt("H");
            int[] clueFull = sol.getIntArray("clueFull");

            boolean[] wallBool = new boolean[w * h];
            for (int i = 0; i < w * h; i++) wallBool[i] = wallBytes[i] != 0;

            boolean valid = NurikabeValidation.isSolved(w, h, clueFull, wallBool);

            MathGameGrading.Grade grade = MathGameGrading.grade(
                    MathGameType.NURIKABE, sol, makePayload("wall", wallBytes));

            if (valid && grade.isPerfect()) {
                passed++;
            } else {
                failed++;
                System.out.println("NURIKABE FAIL tier=" + tier + " valid=" + valid
                        + " perfect=" + grade.isPerfect() + " achieved=" + grade.achieved()
                        + "/" + grade.max());
            }
        } catch (Exception e) {
            failed++;
            System.out.println("NURIKABE EXCEPTION tier=" + tier + ": " + e);
            e.printStackTrace();
        }
    }

    private static void verifyAkari(MathematicianTier tier, Random rnd) {
        total++;
        try {
            PuzzleResult result = AkariGenerator.generate(tier, rnd);
            CompoundTag sol = result.serverSolution();

            byte[] lampBytes = sol.getByteArray("lamp");
            int w = sol.getInt("W");
            int h = sol.getInt("H");
            byte[] black = sol.getByteArray("black");
            int[] clue = sol.getIntArray("clue");

            byte[] lampCopy = new byte[w * h];
            System.arraycopy(lampBytes, 0, lampCopy, 0, Math.min(lampBytes.length, w * h));

            boolean valid = AkariValidation.isSolved(w, h, black, clue, lampCopy);

            MathGameGrading.Grade grade = MathGameGrading.grade(
                    MathGameType.AKARI, sol, makePayload("lamp", lampBytes));

            if (valid && grade.isPerfect()) {
                passed++;
            } else {
                failed++;
                System.out.println("AKARI FAIL tier=" + tier + " valid=" + valid
                        + " perfect=" + grade.isPerfect() + " achieved=" + grade.achieved()
                        + "/" + grade.max());
            }
        } catch (Exception e) {
            failed++;
            System.out.println("AKARI EXCEPTION tier=" + tier + ": " + e);
            e.printStackTrace();
        }
    }

    private static void verifySlitherlink(MathematicianTier tier, Random rnd) {
        total++;
        try {
            PuzzleResult result = SlitherlinkGenerator.generate(tier, rnd);
            CompoundTag sol = result.serverSolution();

            byte[] hEdge = sol.getByteArray("hEdge");
            byte[] vEdge = sol.getByteArray("vEdge");
            int[] clues = sol.getIntArray("clue");
            int cellW = sol.getInt("cellW");
            int cellH = sol.getInt("cellH");

            boolean valid = SlitherlinkValidation.isSolved(cellW, cellH, clues, hEdge, vEdge);

            CompoundTag pay = new CompoundTag();
            pay.putByteArray("hEdge", hEdge);
            pay.putByteArray("vEdge", vEdge);

            MathGameGrading.Grade grade = MathGameGrading.grade(
                    MathGameType.SLITHERLINK, sol, pay);

            if (valid && grade.isPerfect()) {
                passed++;
            } else {
                failed++;
                System.out.println("SLITHERLINK FAIL tier=" + tier + " valid=" + valid
                        + " perfect=" + grade.isPerfect() + " achieved=" + grade.achieved()
                        + "/" + grade.max() + " cellW=" + cellW + " clueLen=" + clues.length);
            }
        } catch (Exception e) {
            failed++;
            System.out.println("SLITHERLINK EXCEPTION tier=" + tier + ": " + e);
            e.printStackTrace();
        }
    }

    private static void verifyNonogram(MathematicianTier tier, Random rnd) {
        total++;
        try {
            PuzzleResult result = NonogramGenerator.generate(tier, rnd);
            CompoundTag sol = result.serverSolution();

            byte[] fill = sol.getByteArray("fill");

            boolean valid = NonogramValidation.isSolved(sol, fill);

            MathGameGrading.Grade grade = MathGameGrading.grade(
                    MathGameType.NONOGRAM, sol, makePayload("fill", fill));

            if (valid && grade.isPerfect()) {
                passed++;
            } else {
                failed++;
                System.out.println("NONOGRAM FAIL tier=" + tier + " valid=" + valid
                        + " perfect=" + grade.isPerfect() + " achieved=" + grade.achieved()
                        + "/" + grade.max() + " W=" + sol.getInt("W") + " H=" + sol.getInt("H")
                        + " hasRows=" + (sol.get("rows") != null)
                        + " hasCols=" + (sol.get("cols") != null));
            }
        } catch (Exception e) {
            failed++;
            System.out.println("NONOGRAM EXCEPTION tier=" + tier + ": " + e);
            e.printStackTrace();
        }
    }

    private static void verifyThreshold(MathematicianTier tier, Random rnd) {
        total++;
        try {
            PuzzleResult result = ThresholdGenerator.generate(tier, rnd);
            CompoundTag sol = result.serverSolution();

            byte[] bits = sol.getByteArray("bits");
            int n = sol.getInt("N");
            int[] clueMask = sol.getIntArray("clueMask");
            int[] clueT = sol.getIntArray("clueT");

            boolean valid = ThresholdValidation.isSolved(n, clueMask, clueT, bits);

            MathGameGrading.Grade grade = MathGameGrading.grade(
                    MathGameType.THRESHOLD, sol, makePayload("bits", bits));

            if (valid && grade.isPerfect()) {
                passed++;
            } else {
                failed++;
                System.out.println("THRESHOLD FAIL tier=" + tier + " valid=" + valid
                        + " perfect=" + grade.isPerfect() + " achieved=" + grade.achieved()
                        + "/" + grade.max() + " n=" + n);
            }
        } catch (Exception e) {
            failed++;
            System.out.println("THRESHOLD EXCEPTION tier=" + tier + ": " + e);
            e.printStackTrace();
        }
    }

    private static CompoundTag makePayload(String key, byte[] data) {
        CompoundTag p = new CompoundTag();
        p.putByteArray(key, data);
        return p;
    }
}