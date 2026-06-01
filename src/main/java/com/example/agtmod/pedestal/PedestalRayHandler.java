package com.example.agtmod.pedestal;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.PedestalRayPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PedestalRayHandler {

    private static final int MAX_CHAIN_LENGTH = 9;
    private static final List<PendingCraft> PENDING = Collections.synchronizedList(new ArrayList<>());

    private record PendingCraft(int triggerTick, ServerLevel level,
                                List<TheoremPedestalBlockEntity> pedestals,
                                BlockPos pos, ItemStack result, ServerPlayer player) {}

    private PedestalRayHandler() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (PENDING.isEmpty()) return;
        MinecraftServer server = event.getServer();
        synchronized (PENDING) {
            Iterator<PendingCraft> it = PENDING.iterator();
            while (it.hasNext()) {
                PendingCraft pc = it.next();
                if (server.getTickCount() >= pc.triggerTick()) {
                    executeCraft(pc);
                    it.remove();
                }
            }
        }
    }

    public static void onRayHitBlock(ServerPlayer player, BlockPos hitPos) {
        Level level = player.level();
        if (!(level.getBlockEntity(hitPos) instanceof TheoremPedestalBlockEntity start)) return;
        if (!start.isChainStart()) {
            player.displayClientMessage(Component.literal("§c该基座不是起始基座，请先使用定理证明器标记起始基座"), true);
            return;
        }
        if (start.getLinkedTo() == null) {
            player.displayClientMessage(Component.literal("§c该基座未建立任何连接"), true);
            return;
        }

        List<BlockPos> chain = new ArrayList<>();
        chain.add(hitPos);
        Set<BlockPos> visited = new HashSet<>();
        visited.add(hitPos);

        BlockPos current = start.getLinkedTo();
        boolean loopValid = false;
        int steps = 0;

        while (current != null && steps < MAX_CHAIN_LENGTH) {
            steps++;
            if (visited.contains(current)) {
                if (current.equals(hitPos)) {
                    loopValid = true;
                }
                break;
            }
            chain.add(current);
            visited.add(current);

            BlockEntity be = level.getBlockEntity(current);
            if (be instanceof TheoremPedestalBlockEntity ped) {
                current = ped.getLinkedTo();
            } else {
                break;
            }
        }

        if (!loopValid) {
            player.displayClientMessage(Component.literal("§c射线路径未形成闭合回路"), true);
            return;
        }

        if (chain.size() < 3) {
            player.displayClientMessage(Component.literal("§c至少需要3个基座才能合成"), true);
            return;
        }

        List<ItemStack> inputs = new ArrayList<>();
        List<TheoremPedestalBlockEntity> pedestals = new ArrayList<>();
        for (BlockPos bp : chain) {
            BlockEntity be = level.getBlockEntity(bp);
            if (be instanceof TheoremPedestalBlockEntity ped && ped.hasItem()) {
                inputs.add(ped.getItem());
                pedestals.add(ped);
            }
        }

        if (inputs.size() != chain.size()) {
            player.displayClientMessage(Component.literal("§c每个基座都需要放置物品才能合成"), true);
            return;
        }

        ItemStack result = PedestalRecipes.getResult(inputs, chain.size());
        if (result.isEmpty()) {
            player.displayClientMessage(Component.literal("§c没有匹配的合成配方"), true);
            return;
        }

        sendChainRayPacket(player, chain);

        MinecraftServer server = player.getServer();
        int delayTicks = (chain.size() - 1) * PedestalRayPacket.STAGGER_DELAY
                + PedestalRayPacket.HOLD_TICKS;
        PENDING.add(new PendingCraft(
                server.getTickCount() + delayTicks,
                (ServerLevel) level, pedestals, hitPos, result, player));
    }

    private static void executeCraft(PendingCraft pc) {
        for (TheoremPedestalBlockEntity ped : pc.pedestals()) {
            ped.removeItem();
        }
        ItemEntity ie = new ItemEntity(pc.level(),
                pc.pos().getX() + 0.5, pc.pos().getY() + 1.5, pc.pos().getZ() + 0.5,
                pc.result());
        ie.setNoPickUpDelay();
        ie.setDeltaMovement(0, 0.15, 0);
        pc.level().addFreshEntity(ie);
        pc.player().displayClientMessage(Component.literal("§a§l证明完成！合成: §e" +
                pc.result().getHoverName().getString()), true);
    }

    private static void sendChainRayPacket(ServerPlayer player, List<BlockPos> chain) {
        double[] xs = new double[chain.size()];
        double[] ys = new double[chain.size()];
        double[] zs = new double[chain.size()];
        for (int i = 0; i < chain.size(); i++) {
            xs[i] = chain.get(i).getX() + 0.5;
            ys[i] = chain.get(i).getY() + 1.0;
            zs[i] = chain.get(i).getZ() + 0.5;
        }
        ModNetwork.broadcastPedestalRay(player, xs, ys, zs);
    }
}
