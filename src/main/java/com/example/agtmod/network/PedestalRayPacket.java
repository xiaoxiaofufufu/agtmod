package com.example.agtmod.network;

import com.example.agtmod.client.ray.MathRayEffect;
import com.example.agtmod.client.ray.MathRayEffectManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PedestalRayPacket(double[] xs, double[] ys, double[] zs) {

    public static final int STAGGER_DELAY = 5;
    public static final int HOLD_TICKS = 40;
    public static final int SHRINK_TICKS = 20;

    public static void encode(PedestalRayPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.xs.length);
        for (int i = 0; i < msg.xs.length; i++) {
            buf.writeDouble(msg.xs[i]);
            buf.writeDouble(msg.ys[i]);
            buf.writeDouble(msg.zs[i]);
        }
    }

    public static PedestalRayPacket decode(FriendlyByteBuf buf) {
        int len = buf.readInt();
        double[] xs = new double[len];
        double[] ys = new double[len];
        double[] zs = new double[len];
        for (int i = 0; i < len; i++) {
            xs[i] = buf.readDouble();
            ys[i] = buf.readDouble();
            zs[i] = buf.readDouble();
        }
        return new PedestalRayPacket(xs, ys, zs);
    }

    public static void handle(PedestalRayPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            int n = msg.xs.length;
            for (int i = 0; i < n; i++) {
                int next = (i + 1) % n;
                Vec3 s = new Vec3(msg.xs[i], msg.ys[i], msg.zs[i]);
                Vec3 e = new Vec3(msg.xs[next], msg.ys[next], msg.zs[next]);
                int stagger = i * STAGGER_DELAY;
                int totalVisible = HOLD_TICKS + SHRINK_TICKS;
                MathRayEffectManager.INSTANCE.addCustom(
                        s, e, totalVisible, SHRINK_TICKS, stagger);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
