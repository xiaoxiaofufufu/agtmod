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
    /** 本题限时（tick），用于玩家在客户端点击「开始」后设置服务端截止时间 */
    public final int durationTicks;
    /**
     * 服务端截止时间（gameTime）。打开准备界面时尚未开始计时，为 {@link Long#MAX_VALUE}；
     * 收到客户端「开始答题」包后设为 getGameTime() + durationTicks。
     */
    public long deadlineGameTime;
    /** 是否已收到客户端「开始答题」，防止重复发包延长时限 */
    public boolean deadlineStarted;
    final CompoundTag serverSolution; // 不发给客户端

    public MathGameSession(
            UUID sessionId,
            UUID playerId,
            UUID mathematicianId,
            MathematicianTier tier,
            MathGameType gameType,
            long seed,
            int durationTicks,
            long deadlineGameTime,
            CompoundTag serverSolution
    ) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.mathematicianId = mathematicianId;
        this.tier = tier;
        this.gameType = gameType;
        this.seed = seed;
        this.durationTicks = durationTicks;
        this.deadlineGameTime = deadlineGameTime;
        this.serverSolution = serverSolution;
    }
}
