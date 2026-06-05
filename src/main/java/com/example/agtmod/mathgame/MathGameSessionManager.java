package com.example.agtmod.mathgame;

import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.mathgame.gen.MathGamePuzzleFactory;
import com.example.agtmod.mathgame.gen.PuzzleResult;
import com.example.agtmod.mathgame.trade.DraftPaperMerchant;
import com.example.agtmod.mathgame.trade.MathematicianTradeRewards;
import com.example.agtmod.network.MathGameBeginPacket;
import com.example.agtmod.network.MathGameResultPacket;
import com.example.agtmod.network.MathematicianHubActionPacket;
import com.example.agtmod.network.MathTradeResultPacket;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.OpenMathematicianHubPacket;
import com.example.agtmod.network.OpenMathGamePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MathGameSessionManager {

    private static final Map<UUID, MathGameSession> BY_SESSION = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> PLAYER_ACTIVE_SESSION = new ConcurrentHashMap<>();
    /** 右键数学家交互与商店有效距离（平方） */
    public static final double INTERACT_RADIUS_SQ = 7.0 * 7.0;

    private MathGameSessionManager() {}

    /** 右键数学家：打开枢纽界面（小游戏 / 草稿纸商店） */
    public static InteractionResult tryOpenMathematicianHub(Player player, MathematicianMob mob, InteractionHand hand) {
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

        ModNetwork.sendOpenMathematicianHub(serverPlayer, buildHubPacket(mob));
        return InteractionResult.SUCCESS;
    }

    private static OpenMathematicianHubPacket buildHubPacket(MathematicianMob mob) {
        return new OpenMathematicianHubPacket(mob.getUUID(), mob.getMathematicianTier().getIndex());
    }

    public static void handleHubAction(ServerPlayer player, MathematicianHubActionPacket packet) {
        MathematicianMob mob = findMathematicianNear(player, packet.mathematicianId());
        if (mob == null || !mob.isAlive()) {
            return;
        }
        if (player.distanceToSqr(mob) > INTERACT_RADIUS_SQ) {
            return;
        }
        if (packet.action() == MathematicianHubActionPacket.ACTION_GAME) {
            startMathGameSession(player, mob);
        } else if (packet.action() == MathematicianHubActionPacket.ACTION_SHOP) {
            DraftPaperMerchant merchant = new DraftPaperMerchant(mob);
            OptionalInt windowId =
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (cid, inventory, p) -> new MerchantMenu(cid, inventory, merchant),
                                    Component.translatable("agtmod.mathgame.shop.title")));
            if (windowId.isPresent()) {
                player.connection.send(
                        new ClientboundMerchantOffersPacket(
                                windowId.getAsInt(),
                                merchant.getOffers(),
                                1,
                                0,
                                merchant.showProgressBar(),
                                false));
            }
        } else if (packet.action() == MathematicianHubActionPacket.ACTION_BACK_HUB) {
            ModNetwork.sendOpenMathematicianHub(player, buildHubPacket(mob));
        }
    }

    /** 枢纽内选择「思维挑战」时创建会话并下发小游戏 */
    private static void startMathGameSession(ServerPlayer serverPlayer, MathematicianMob mob) {
        Level level = mob.level();
        UUID pid = serverPlayer.getUUID();
        if (PLAYER_ACTIVE_SESSION.containsKey(pid)) {
            serverPlayer.sendSystemMessage(Component.translatable("agtmod.mathgame.busy"), false);
            return;
        }

        MathematicianTier tier = mob.getMathematicianTier();
        MathGameType gameType = MathematicianTierGameRegistry.gameTypeFor(tier);
        long seed = level.random.nextLong();
        PuzzleResult puzzle = MathGamePuzzleFactory.build(gameType, tier, seed);
        UUID sessionId = UUID.randomUUID();
        int durationTicks = MathGameDifficulty.durationTicks(tier);
        long pendingDeadline = Long.MAX_VALUE;

        MathGameSession session = new MathGameSession(
                sessionId,
                pid,
                mob.getUUID(),
                tier,
                gameType,
                seed,
                durationTicks,
                pendingDeadline,
                puzzle.serverSolution().copy()
        );
        BY_SESSION.put(sessionId, session);
        PLAYER_ACTIVE_SESSION.put(pid, sessionId);
        mob.pushMathTradeSession();

        ModNetwork.sendOpenMathGame(
                serverPlayer,
                new OpenMathGamePacket(
                        sessionId,
                        mob.getUUID(),
                        tier.getIndex(),
                        gameType.ordinal(),
                        seed,
                        durationTicks,
                        puzzle.clientSpec().copy()));
    }

    /** 客户端点击「开始答题」：从此刻起在服务端记录限时截止时间 */
    public static void handleBegin(ServerPlayer player, MathGameBeginPacket packet) {
        MathGameSession session = BY_SESSION.get(packet.sessionId());
        if (session == null) {
            return;
        }
        if (!session.playerId.equals(player.getUUID())) {
            return;
        }
        if (session.deadlineStarted) {
            return;
        }
        session.deadlineStarted = true;
        session.deadlineGameTime = player.level().getGameTime() + session.durationTicks;
    }

    public static void handleResult(ServerPlayer player, MathGameResultPacket packet) {
        MathGameSession session = BY_SESSION.remove(packet.sessionId());
        if (session == null) {
            return;
        }
        PLAYER_ACTIVE_SESSION.remove(session.playerId);
        popMobTradeFreeze(player.level(), session.mathematicianId);

        if (!session.playerId.equals(player.getUUID())) {
            return;
        }
        if (packet.reason() == MathGameResultPacket.REASON_ABORT) {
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
        if (session.deadlineStarted
                && player.level().getGameTime() > session.deadlineGameTime
                && packet.reason() != MathGameResultPacket.REASON_TIMEOUT) {
            // 仍然评分宽松处理
        }

        CompoundTag pay = packet.payload();
        if (pay == null) {
            pay = new CompoundTag();
        }
        MathGameGrading.Grade grade = MathGameGrading.grade(session.gameType, session.serverSolution, pay.copy());
        int paperGranted = MathematicianTradeRewards.applyRewards(player, session.tier, grade);

        Component msg = paperGranted > 0
                ? Component.translatable(
                        "agtmod.mathgame.trade_result.perfect",
                        grade.achieved(),
                        grade.max(),
                        paperGranted)
                : Component.translatable(
                        "agtmod.mathgame.trade_result.imperfect",
                        grade.achieved(),
                        grade.max(),
                        grade.percent());
        sendTradeFeedback(player, msg);
    }

    /** 玩家死亡时强制释放其所有答题会话（关闭界面不发送网络包，服务器残留）。 */
    public static void clearSessionsForPlayer(ServerPlayer player) {
        UUID pid = player.getUUID();
        UUID sessionId = PLAYER_ACTIVE_SESSION.remove(pid);
        if (sessionId == null) {
            return;
        }
        MathGameSession session = BY_SESSION.remove(sessionId);
        if (session != null) {
            popMobTradeFreeze(player.level(), session.mathematicianId);
        }
    }

    public static void clearSessionsForMob(ServerLevel level, java.util.UUID mathematicianId) {
        BY_SESSION.entrySet().removeIf(e -> {
            if (e.getValue().mathematicianId.equals(mathematicianId)) {
                PLAYER_ACTIVE_SESSION.remove(e.getValue().playerId);
                return true;
            }
            return false;
        });
        Entity entity = level.getEntity(mathematicianId);
        if (entity instanceof MathematicianMob mob) {
            mob.clearMathTradeSessions();
        }
    }

    private static void popMobTradeFreeze(Level level, UUID mathematicianId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity entity = serverLevel.getEntity(mathematicianId);
        if (entity instanceof MathematicianMob mob) {
            mob.popMathTradeSession();
        }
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
