package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;

/** 各档盘面尺度与限时（tick，20tick≈1s）。 */
public final class MathGameDifficulty {
    private MathGameDifficulty() {}

    /** 约 60～100 秒（20 tick/s） */
    public static int durationTicks(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> 30 * 20;
            case STUDENT -> 50 * 20;
            case SCHOLAR -> 55 * 20;
            case LAUREATE -> 60 * 20;
            case PARAGON -> 50 * 20;
        };
    }

    /** Nurikabe / Akari / Threshold 边长近似 */
    public static int gridSide(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> 6;
            case STUDENT -> 7;
            case SCHOLAR -> 6;
            case LAUREATE -> 8;
            case PARAGON -> 7;
        };
    }

    /** Slitherlink：单元格边长（点阵为 side+1） */
    public static int slitherCellSide(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> 4;
            case STUDENT -> 5;
            case SCHOLAR -> 5;
            case LAUREATE -> 6;
            case PARAGON -> 6;
        };
    }
}
