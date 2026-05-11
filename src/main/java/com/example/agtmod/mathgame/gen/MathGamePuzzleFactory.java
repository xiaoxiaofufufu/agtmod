package com.example.agtmod.mathgame.gen;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.MathGameType;

import java.util.Random;

public final class MathGamePuzzleFactory {
    private MathGamePuzzleFactory() {}

    public static PuzzleResult build(MathGameType type, MathematicianTier tier, long seed) {
        Random rnd = new Random(seed ^ type.ordinal() * 0x9E3779B97L ^ tier.ordinal());
        return switch (type) {
            case NURIKABE -> NurikabeGenerator.generate(tier, rnd);
            case AKARI -> AkariGenerator.generate(tier, rnd);
            case SLITHERLINK -> SlitherlinkGenerator.generate(tier, rnd);
            case NONOGRAM -> NonogramGenerator.generate(tier, rnd);
            case THRESHOLD -> ThresholdGenerator.generate(tier, rnd);
        };
    }
}
