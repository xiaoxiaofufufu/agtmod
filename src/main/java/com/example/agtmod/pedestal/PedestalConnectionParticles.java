package com.example.agtmod.pedestal;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.example.agtmod.item.AgtModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PedestalConnectionParticles {

    private static final int SCAN_RANGE = 24;

    private PedestalConnectionParticles() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!mc.player.getMainHandItem().is(AgtModItems.THEOREM_PROVER.get())
                && !mc.player.getOffhandItem().is(AgtModItems.THEOREM_PROVER.get())) return;
        if (mc.level.getGameTime() % 3 != 0) return;

        BlockPos playerPos = mc.player.blockPosition();
        for (BlockPos bp : BlockPos.betweenClosed(
                playerPos.offset(-SCAN_RANGE, -SCAN_RANGE, -SCAN_RANGE),
                playerPos.offset(SCAN_RANGE, SCAN_RANGE, SCAN_RANGE))) {
            BlockEntity be = mc.level.getBlockEntity(bp);
            if (!(be instanceof TheoremPedestalBlockEntity pedestal)) continue;

            BlockPos linked = pedestal.getLinkedTo();
            if (linked == null) continue;

            double sx = bp.getX() + 0.5;
            double sy = bp.getY() + 1.0;
            double sz = bp.getZ() + 0.5;
            double ex = linked.getX() + 0.5;
            double ey = linked.getY() + 1.0;
            double ez = linked.getZ() + 0.5;

            double dist = Math.sqrt((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy) + (ez - sz) * (ez - sz));
            int steps = Math.max(1, (int) (dist / 1.5));
            for (int i = 0; i < steps; i++) {
                double t = mc.level.random.nextDouble();
                double px = sx + (ex - sx) * t;
                double py = sy + (ey - sy) * t;
                double pz = sz + (ez - sz) * t;
                mc.level.addParticle(ParticleTypes.WHITE_ASH,
                        px, py, pz, 0.0, 0.001, 0.0);
            }
        }
    }
}
