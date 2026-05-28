package com.example.agtmod.client.ray;

import com.example.agtmod.network.MathRayPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class MathRayEffectManager {
    public static final MathRayEffectManager INSTANCE = new MathRayEffectManager();

    private final List<MathRayEffect> effects = new ArrayList<>();

    private MathRayEffectManager() {}

    public static void handlePacket(MathRayPacket packet) {
        INSTANCE.add(packet);
    }

    public void add(MathRayPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (!mc.level.dimension().location().equals(packet.dimension())) {
            return;
        }
        Vec3 s = new Vec3(packet.startX(), packet.startY(), packet.startZ());
        Vec3 e = new Vec3(packet.endX(), packet.endY(), packet.endZ());
        effects.add(new MathRayEffect(s, e));
    }

    public void addCustom(Vec3 start, Vec3 end, int visibleTicks, int shrinkTicks, int startDelay) {
        effects.add(new MathRayEffect(start, end, visibleTicks, shrinkTicks, startDelay));
    }

    public Iterable<MathRayEffect> effects() {
        return effects;
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            effects.clear();
            return;
        }
        Iterator<MathRayEffect> it = effects.iterator();
        while (it.hasNext()) {
            MathRayEffect fx = it.next();
            fx.tick((net.minecraft.client.multiplayer.ClientLevel) mc.level);
            if (fx.isExpired()) {
                it.remove();
            }
        }
    }
}
