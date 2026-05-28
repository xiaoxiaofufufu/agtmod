package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.gen.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.Random;

public final class PuzzlePrint {
    public static void main(String[] args) {
        long seed = 20240520L;
        Random rnd = new Random(seed);
        MathematicianTier tier = MathematicianTier.SCHOLAR;
        System.out.println("seed=" + seed + " tier=" + tier + " idx=" + tier.getIndex());

        printNurikabe(tier, rnd);
        printAkari(tier, rnd);
        printSlitherlink(tier, rnd);
        printNonogram(tier, rnd);
        printThreshold(tier, rnd);
    }

    static void printNurikabe(MathematicianTier tier, Random rnd) {
        PuzzleResult r = NurikabeGenerator.generate(tier, rnd);
        CompoundTag c = r.clientSpec();
        CompoundTag s = r.serverSolution();
        int w = c.getInt("W"), h = c.getInt("H");
        int[] clue = c.getIntArray("clue");
        byte[] wall = s.getByteArray("wall");

        System.out.println("\n=== NURIKABE " + w + "x" + h + " ===");
        System.out.println("=== PLAYER SEES (number=island size, .=empty) ===");
        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < w; x++) {
                int v = clue[y * w + x];
                if (v > 0) sb.append(String.format("%2d", v));
                else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
        System.out.println("=== ANSWER (W=wall, #=clue_island, .=white_island_cell) ===");
        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (wall[i] != 0) sb.append(" W");
                else if (clue[i] > 0) sb.append(String.format("%2d", clue[i]));
                else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
    }

    static void printAkari(MathematicianTier tier, Random rnd) {
        PuzzleResult r = AkariGenerator.generate(tier, rnd);
        CompoundTag c = r.clientSpec();
        CompoundTag s = r.serverSolution();
        int w = c.getInt("W"), h = c.getInt("H");
        byte[] black = c.getByteArray("black");
        int[] clue = c.getIntArray("clue");
        byte[] lamp = s.getByteArray("lamp");

        System.out.println("\n=== AKARI " + w + "x" + h + " ===");
        System.out.println("=== PLAYER SEES (B=black_with_number, b=black_no_number, .=white) ===");
        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (black[i] != 0) {
                    int cl = clue[i];
                    if (cl >= 0) sb.append(String.format("B%1d", cl));
                    else sb.append(" B");
                } else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
        System.out.println("=== ANSWER (*=lamp, .=no_lamp, B=black) ===");
        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (black[i] != 0) sb.append(" B");
                else if (lamp[i] != 0) sb.append(" *");
                else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
    }

    static void printSlitherlink(MathematicianTier tier, Random rnd) {
        PuzzleResult r = SlitherlinkGenerator.generate(tier, rnd);
        CompoundTag s = r.serverSolution();
        int cellW = s.getInt("cellW");
        int cellH = s.getInt("cellH");
        int[] clues = s.getIntArray("clue");
        byte[] hE = s.getByteArray("hEdge");
        byte[] vE = s.getByteArray("vEdge");

        System.out.println("\n=== SLITHERLINK " + cellW + "x" + cellH + " cells ===");
        System.out.println("=== PLAYER SEES (per-cell clue: how many of 4 edges drawn, -1=none) ===");
        for (int y = 0; y < cellH; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < cellW; x++) {
                int cl = clues[y * cellW + x];
                if (cl >= 0) sb.append(String.format("%2d", cl));
                else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
        System.out.println("=== ANSWER (grid with edges) ===");
        for (int y = 0; y < cellH; y++) {
            // top edges
            StringBuilder top = new StringBuilder();
            for (int x = 0; x < cellW; x++) {
                top.append("+");
                top.append(hE[y * cellW + x] != 0 ? "--" : "  ");
            }
            top.append("+");
            System.out.println(top.toString());
            // vertical edges + cell content
            StringBuilder mid = new StringBuilder();
            for (int x = 0; x < cellW; x++) {
                mid.append(vE[y * (cellW + 1) + x] != 0 ? "|" : " ");
                int cl = clues[y * cellW + x];
                if (cl >= 0) mid.append(String.format("%2d", cl));
                else mid.append("  ");
            }
            mid.append(vE[y * (cellW + 1) + cellW] != 0 ? "|" : " ");
            System.out.println(mid.toString());
        }
        // bottom edges
        StringBuilder bot = new StringBuilder();
        for (int x = 0; x < cellW; x++) {
            bot.append("+");
            bot.append(hE[cellH * cellW + x] != 0 ? "--" : "  ");
        }
        bot.append("+");
        System.out.println(bot.toString());
    }

    static void printNonogram(MathematicianTier tier, Random rnd) {
        PuzzleResult r = NonogramGenerator.generate(tier, rnd);
        CompoundTag c = r.clientSpec();
        CompoundTag s = r.serverSolution();
        int w = c.getInt("W"), h = c.getInt("H");
        byte[] fill = s.getByteArray("fill");

        System.out.println("\n=== NONOGRAM " + w + "x" + h + " ===");
        System.out.print("Rows: ");
        ListTag rows = (ListTag) c.get("rows");
        for (int y = 0; y < h && rows != null && y < rows.size(); y++) {
            ListTag row = (ListTag) rows.get(y);
            StringBuilder sb = new StringBuilder("R" + (y + 1) + ":[");
            for (int i = 0; i < row.size(); i++)
                sb.append(((net.minecraft.nbt.IntTag) row.get(i)).getAsInt()).append(i + 1 < row.size() ? "," : "");
            sb.append("] ");
            if (y < 5 || y >= h - 1) System.out.print(sb.toString());
            else if (y == 5) System.out.print("... ");
        }
        System.out.println();
        System.out.print("Cols: ");
        ListTag cols = (ListTag) c.get("cols");
        for (int x = 0; x < w && cols != null && x < cols.size(); x++) {
            ListTag col = (ListTag) cols.get(x);
            StringBuilder sb = new StringBuilder("C" + (x + 1) + ":[");
            for (int i = 0; i < col.size(); i++)
                sb.append(((net.minecraft.nbt.IntTag) col.get(i)).getAsInt()).append(i + 1 < col.size() ? "," : "");
            sb.append("] ");
            System.out.print(sb.toString());
        }
        System.out.println();
        System.out.println("=== ANSWER (F=filled .=empty) ===");
        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < w; x++) {
                sb.append(fill[y * w + x] != 0 ? " F" : " .");
            }
            System.out.println(sb.toString());
        }
    }

    static void printThreshold(MathematicianTier tier, Random rnd) {
        PuzzleResult r = ThresholdGenerator.generate(tier, rnd);
        CompoundTag c = r.clientSpec();
        CompoundTag s = r.serverSolution();
        int n = c.getInt("N");
        int[] mask = c.getIntArray("clueMask");
        int[] clueT = c.getIntArray("clueT");
        byte[] bits = s.getByteArray("bits");

        System.out.println("\n=== THRESHOLD " + n + "x" + n + " ===");
        System.out.println("=== PLAYER SEES (number=neighbors target, .=no_hint) ===");
        for (int y = 0; y < n; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < n; x++) {
                int i = y * n + x;
                if (mask[i] != 0) sb.append(String.format("%2d", clueT[i]));
                else sb.append(" .");
            }
            System.out.println(sb.toString());
        }
        System.out.println("=== ANSWER (1/0 per cell, []=hint_cell) ===");
        for (int y = 0; y < n; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < n; x++) {
                int i = y * n + x;
                if (mask[i] != 0) sb.append(String.format("[%d]", bits[i]));
                else sb.append(" " + bits[i]);
            }
            System.out.println(sb.toString());
        }
    }
}
