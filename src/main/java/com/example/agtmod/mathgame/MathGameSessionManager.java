package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.gen.MathGamePuzzleFactory;
import com.example.agtmod.mathgame.gen.PuzzleResult;
import com.example.agtmod.mathgame.trade.MathematicianTradeRewards;
import com.example.agtmod.network.MathGameResultPacket;
import com.example.agtmod.network.MathTradeResultPacket;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.OpenMathGamePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MathGameSessionManager {

    private static final Map<UUID, MathGameSession> BY_SESSION = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> PLAYER_ACTIVE_SESSION = new ConcurrentHashMap<>();
    private static final double INTERACT_RADIUS_SQ = 7.0 * 7.0;

    private MathGameSessionManager() {}

    public static InteractionResult tryInteractTrade(Player player, MathematicianMob mob, InteractionHand hand) {
        Level level = mob.level();
        if (level.isClientSide() || !(player instanceof ServerPlayer)) {
            return InteractionResult.PASS;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (!mob.isAlive()) {
            return InteractionResult.PASS;
        }
        if (player.distanceToSqr(mob) > INTERACT_RADIUS_SQ) {
            return InteractionResult.PASS;
        }
        UUID pid = player.getUUID();
        if (PLAYER_ACTIVE_SESSION.containsKey(pid)) {
            serverPlayer.sendSystemMessage(Component.translatable("agtmod.mathgame.busy"), false);
            return InteractionResult.CONSUME;
        }

        MathematicianTier tier = mob.getMathematicianTier();
        MathGameType gameType = MathematicianTierGameRegistry.gameTypeFor(tier);
        long seed = level.random.nextLong();
        PuzzleResult puzzle = MathGamePuzzleFactory.build(gameType, tier, seed);
        UUID sessionId = UUID.randomUUID();
        int durationTicks = MathGameDifficulty.durationTicks(tier);
        long deadline = level.getGameTime() + durationTicks;

        MathGameSession session = new MathGameSession(
                sessionId,
                pid,
                mob.getUUID(),
                tier,
                gameType,
                seed,
                deadline,
                puzzle.serverSolution().copy()
        );
        BY_SESSION.put(sessionId, session);
        PLAYER_ACTIVE_SESSION.put(pid, sessionId);

        ModNetwork.sendOpenMathGame(serverPlayer, new OpenMathGamePacket(
                sessionId,
                mob.getUUID(),
                tier.getIndex(),
                gameType.ordinal(),
                seed,
                durationTicks,
                puzzle.clientSpec().copy()
        ));
        return InteractionResult.SUCCESS;
    }

    public static void handleResult(ServerPlayer player, MathGameResultPacket packet) {
        MathGameSession session = BY_SESSION.remove(packet.sessionId());
        if (session == null) {
            return;
        }
        PLAYER_ACTIVE_SESSION.remove(session.playerId);
        if (!session.playerId.equals(player.getUUID())) {
            return;
        }
        MathematicianMob mob = findMathematicianNear(player, session.mathematicianId);
        if (mob == null || !mob.isAlive()) {
            return;
        }
        if (player.distanceToSqr(mob) > INTERACT_RADIUS_SQ) {
            sendTradeFeedback(player, Component.translatable("agtmod.mathgame.too_far"));
            return;
        }
        if (player.level().getGameTime() > session.deadlineGameTime && packet.reason() != MathGameResultPacket.REASON_TIMEOUT) {
            // 仍然评分宽松处理
        }

        CompoundTag pay = packet.payload();
        if (pay == null) {
            pay = new CompoundTag();
        }
        MathGameGrading.Grade grade = MathGameGrading.grade(session.gameType, session.serverSolution, pay.copy());
        MathematicianTradeRewards.applyRewards(player, session.tier, grade);

        Component msg = Component.translatable(
                "agtmod.mathgame.trade_result",
                grade.achieved(),
                grade.max(),
                grade.percent()
        );
        sendTradeFeedback(player, msg);
    }

    public static void clearSessionsForMob(java.util.UUID mathematicianId) {
        BY_SESSION.entrySet().removeIf(e -> {
            if (e.getValue().mathematicianId.equals(mathematicianId)) {
                PLAYER_ACTIVE_SESSION.remove(e.getValue().playerId);
                return true;
            }
            return false;
        });
    }

    private static void sendTradeFeedback(ServerPlayer player, Component line) {
        ModNetwork.sendMathTradeResult(player, new MathTradeResultPacket(line.getString()));
    }

    private static MathematicianMob findMathematicianNear(ServerPlayer player, UUID mobId) {
        AABB box = player.getBoundingBox().inflate(48.0);
        for (MathematicianMob m : player.level().getEntitiesOfClass(MathematicianMob.class, box)) {
            if (m.getUUID().equals(mobId)) {
                return m;
            }
        }
        return null;
    }
}
