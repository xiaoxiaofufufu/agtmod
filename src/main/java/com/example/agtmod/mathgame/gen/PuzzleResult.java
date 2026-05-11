package com.example.agtmod.mathgame.gen;

import net.minecraft.nbt.CompoundTag;

/** 客户端可见 spec + 仅服务端判题用 solution。 */
public record PuzzleResult(CompoundTag clientSpec, CompoundTag serverSolution, int maxScore) {}
