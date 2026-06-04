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
    /** 粒子间距（越小越密） */
    private static final double SPACING = 0.15;
    /** 粗线半径 */
    private static final double THICKNESS = 0.08;

    private PedestalConnectionParticles() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!mc.player.getMainHandItem().is(AgtModItems.THEOREM_PROVER.get())
                && !mc.player.getOffhandItem().is(AgtModItems.THEOREM_PROVER.get())) return;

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
            double dx = ex - sx, dy = ey - sy, dz = ez - sz;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            int steps = Math.max(1, (int) (dist / SPACING));

            // 构造两个正交向量用于环绕偏移，方向垂直于连线
            double nx, ny, nz;
            if (Math.abs(dx) < 0.01 && Math.abs(dz) < 0.01) {
                // 垂直方向的连线：用 X 轴作为法线
                nx = 1.0; ny = 0.0; nz = 0.0;
            } else {
                // 叉积 Y 轴得到水平法线
                double len = Math.sqrt(dx * dx + dz * dz);
                nx = -dz / len; ny = 0.0; nz = dx / len;
            }
            // 第二个正交向量：叉积连线方向 × 法线
            double mx = dy * nz - dz * ny;
            double my = dz * nx - dx * nz;
            double mz = dx * ny - dy * nx;
            double mLen = Math.sqrt(mx * mx + my * my + mz * mz);
            if (mLen > 0.01) {
                mx /= mLen; my /= mLen; mz /= mLen;
            } else {
                mx = 0.0; my = 1.0; mz = 0.0;
            }

            for (int i = 0; i < steps; i++) {
                double t = (double) i / steps;
                double px = sx + dx * t;
                double py = sy + dy * t;
                double pz = sz + dz * t;
                // 核心粒子
                mc.level.addParticle(ParticleTypes.END_ROD, px, py, pz, 0.0, 0.0, 0.0);
                // 环绕粒子：4个方向形成粗线效果
                double[][] offsets = {
                        { nx * THICKNESS, ny * THICKNESS, nz * THICKNESS },
                        { -nx * THICKNESS, -ny * THICKNESS, -nz * THICKNESS },
                        { mx * THICKNESS, my * THICKNESS, mz * THICKNESS },
                        { -mx * THICKNESS, -my * THICKNESS, -mz * THICKNESS }
                };
                for (double[] off : offsets) {
                    mc.level.addParticle(ParticleTypes.END_ROD,
                            px + off[0], py + off[1], pz + off[2],
                            0.0, 0.0, 0.0);
                }
            }
        }
    }
}
