package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;

public final class MathematicianTierGameRegistry {
    private MathematicianTierGameRegistry() {}

    public static MathGameType gameTypeFor(MathematicianTier tier) {
        return switch (tier) {
            case HOBBYIST -> MathGameType.NURIKABE;
            case STUDENT -> MathGameType.AKARI;
            case SCHOLAR -> MathGameType.SLITHERLINK;
            case LAUREATE -> MathGameType.NONOGRAM;
            case PARAGON -> MathGameType.THRESHOLD;
        };
    }
}
