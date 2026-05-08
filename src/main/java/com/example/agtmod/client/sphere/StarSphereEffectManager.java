package com.example.agtmod.client.sphere;

import com.example.agtmod.network.ExpandingStarSpherePacket;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class StarSphereEffectManager {
    public static final StarSphereEffectManager INSTANCE = new StarSphereEffectManager();

    private final List<StarSphereEffect> effects = new ArrayList<>();

    private StarSphereEffectManager() {}

    public void add(ExpandingStarSpherePacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        effects.add(new StarSphereEffect(
                packet.dimension(),
                packet.casterUuid(),
                packet.fallbackX(),
                packet.fallbackY(),
                packet.fallbackZ(),
                packet.maxRadius(),
                packet.expandTicks(),
                packet.holdTicks(),
                mc.level.getGameTime()
        ));
    }

    public Iterable<StarSphereEffect> getEffects() {
        return effects;
    }

    public void tickCleanup() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            effects.clear();
            return;
        }
        long now = mc.level.getGameTime();
        Iterator<StarSphereEffect> it = effects.iterator();
        while (it.hasNext()) {
            StarSphereEffect e = it.next();
            if (now > e.startGameTime() + e.totalTicks()) {
                it.remove();
            }
        }
    }
}
