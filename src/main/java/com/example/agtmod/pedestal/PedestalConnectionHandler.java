package com.example.agtmod.pedestal;

import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PedestalConnectionHandler {

    private static final Map<UUID, BlockPos> SELECTED = new HashMap<>();
    private static final int SCAN_RANGE = 16;

    private PedestalConnectionHandler() {}

    public static void handleConnect(Player player, BlockPos pos, TheoremPedestalBlockEntity pedestal) {
        UUID id = player.getUUID();
        BlockPos selected = SELECTED.get(id);

        if (selected == null) {
            SELECTED.put(id, pos);
            player.displayClientMessage(Component.literal("§a已选择基座，请右击另一个基座建立连接"), true);
            return;
        }

        if (selected.equals(pos)) {
            pedestal.setChainStart(!pedestal.isChainStart());
            SELECTED.remove(id);
            player.displayClientMessage(Component.literal(
                    pedestal.isChainStart() ? "§e已标记为起始基座" : "§7已取消起始基座标记"), true);
            return;
        }

        Level level = player.level();
        if (!(level.getBlockEntity(selected) instanceof TheoremPedestalBlockEntity fromPedestal)) {
            SELECTED.remove(id);
            return;
        }

        BlockPos prevLink = fromPedestal.getLinkedTo();
        if (prevLink != null && prevLink.equals(pos)) {
            fromPedestal.setLinkedTo(null);
            fromPedestal.setChainStart(false);
            SELECTED.remove(id);
            player.displayClientMessage(Component.literal("§c已断开连接"), true);
            return;
        }

        if (prevLink != null) {
            player.displayClientMessage(Component.literal("§c该基座已经连接了另一个基座，请先蹲下右击断开"), true);
            SELECTED.remove(id);
            return;
        }

        fromPedestal.setLinkedTo(pos);
        if (!hasIncomingLink(level, selected) && !fromPedestal.isChainStart()) {
            fromPedestal.setChainStart(true);
        }
        SELECTED.remove(id);
        player.displayClientMessage(Component.literal("§a连接已建立: (" + selected.getX()
                + "," + selected.getY() + "," + selected.getZ() + ") → ("
                + pos.getX() + "," + pos.getY() + "," + pos.getZ() + ")"), true);
    }

    private static boolean hasIncomingLink(Level level, BlockPos pos) {
        for (BlockPos bp : BlockPos.betweenClosed(
                pos.offset(-SCAN_RANGE, -SCAN_RANGE, -SCAN_RANGE),
                pos.offset(SCAN_RANGE, SCAN_RANGE, SCAN_RANGE))) {
            if (bp.equals(pos)) continue;
            BlockEntity be = level.getBlockEntity(bp);
            if (be instanceof TheoremPedestalBlockEntity other) {
                BlockPos link = other.getLinkedTo();
                if (link != null && link.equals(pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void onPedestalRemoved(Level level, BlockPos pos) {
        for (BlockPos bp : BlockPos.betweenClosed(pos.offset(-16, -16, -16), pos.offset(16, 16, 16))) {
            if (level.getBlockEntity(bp) instanceof TheoremPedestalBlockEntity be) {
                BlockPos link = be.getLinkedTo();
                if (link != null && link.equals(pos)) {
                    be.setLinkedTo(null);
                }
            }
        }
    }

    public static void clearSelection(Player player) {
        SELECTED.remove(player.getUUID());
    }
}
