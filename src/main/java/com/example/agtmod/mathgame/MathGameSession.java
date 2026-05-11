package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianTier;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public final class MathGameSession {
    public final UUID sessionId;
    public final UUID playerId;
    public final UUID mathematicianId;
    public final MathematicianTier tier;
    public final MathGameType gameType;
    public final long seed;
    public final long deadlineGameTime;
    final CompoundTag serverSolution; // 不发给客户端

    public MathGameSession(
            UUID sessionId,
            UUID playerId,
            UUID mathematicianId,
            MathematicianTier tier,
            MathGameType gameType,
            long seed,
            long deadlineGameTime,
            CompoundTag serverSolution
    ) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.mathematicianId = mathematicianId;
        this.tier = tier;
        this.gameType = gameType;
        this.seed = seed;
        this.deadlineGameTime = deadlineGameTime;
        this.serverSolution = serverSolution;
    }
}
