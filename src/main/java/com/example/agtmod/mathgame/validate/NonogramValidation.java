package com.example.agtmod.mathgame.validate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public final class NonogramValidation {
    private NonogramValidation() {}

    public static boolean isSolved(CompoundTag sol, byte[] playerFill) {
        int w = sol.getInt("W");
        int h = sol.getInt("H");
        if (w <= 0 || h <= 0 || playerFill.length < w * h) return false;

        ListTag rowsSol = (ListTag) sol.get("rows");
        ListTag colsSol = (ListTag) sol.get("cols");
        if (rowsSol == null || colsSol == null) return false;

        List<List<Integer>> rowHints = parseHints(rowsSol);
        List<List<Integer>> colHints = parseHints(colsSol);
        if (rowHints.size() != h || colHints.size() != w) return false;

        for (int y = 0; y < h; y++) {
            List<Integer> expected = rowHints.get(y);
            List<Integer> actual = computeRunLengths(playerFill, w, y, true);
            if (!expected.equals(actual)) return false;
        }

        for (int x = 0; x < w; x++) {
            List<Integer> expected = colHints.get(x);
            List<Integer> actual = computeRunLengths(playerFill, w, x, false);
            if (!expected.equals(actual)) return false;
        }

        return true;
    }

    private static List<Integer> computeRunLengths(byte[] fill, int w, int idx, boolean isRow) {
        List<Integer> runs = new ArrayList<>();
        int run = 0;
        int len = isRow ? w : fill.length / w;
        for (int i = 0; i < len; i++) {
            boolean on = isRow ? (fill[idx * w + i] != 0) : (fill[i * w + idx] != 0);
            if (on) {
                run++;
            } else if (run > 0) {
                runs.add(run);
                run = 0;
            }
        }
        if (run > 0) runs.add(run);
        if (runs.isEmpty()) runs.add(0);
        return runs;
    }

    private static List<List<Integer>> parseHints(ListTag root) {
        List<List<Integer>> result = new ArrayList<>();
        for (int i = 0; i < root.size(); i++) {
            ListTag line = (ListTag) root.get(i);
            List<Integer> hints = new ArrayList<>();
            for (Tag t : line) {
                hints.add(((net.minecraft.nbt.IntTag) t).getAsInt());
            }
            result.add(hints);
        }
        return result;
    }
}