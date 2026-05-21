package com.example.agtmod.client.animation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 几何射线施法：双手朝视线方向前推（由 {@link com.example.agtmod.mixin.PlayerModelMixin} 写入姿态）。
 */
public final class GeometricRayCastAnimation {

    private static final Map<UUID, CastState> ACTIVE = new HashMap<>();

    private GeometricRayCastAnimation() {}

    public static void play(UUID casterId, int durationTicks) {
        ACTIVE.put(casterId, new CastState(0, Math.max(1, durationTicks)));
    }

    public static void clientTick() {
        Iterator<Map.Entry<UUID, CastState>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, CastState> entry = it.next();
            CastState state = entry.getValue();
            int age = state.age + 1;
            if (age > state.durationTicks) {
                it.remove();
            } else {
                entry.setValue(new CastState(age, state.durationTicks));
            }
        }
    }

    public static void applyPose(PlayerModel<?> model, UUID entityId, float angInTicks, LivingEntity entity) {
        CastState state = ACTIVE.get(entityId);
        int tickCount = entity.tickCount;
        if (state == null) {
            return;
        }
        int startTick = tickCount - state.age();

        float t = (angInTicks - startTick) / (float) state.durationTicks;
        float wave = Mth.sin(t * (float) Math.PI);
        float thrust = wave * wave;

        float armPitch = Mth.lerp(thrust, 0.0F, -1.55F);
        float armYaw = 0.42F * thrust;
        float armRoll = 0.12F * thrust;

        model.rightArm.xRot = armPitch;
        model.leftArm.xRot = armPitch;
        model.rightArm.yRot = -armYaw;
        model.leftArm.yRot = armYaw;
        model.rightArm.zRot = armRoll;
        model.leftArm.zRot = -armRoll;

//        model.body.xRot = 0.22F * thrust;
//        model.head.xRot = -0.12F * thrust;

        if (model.attackTime <= 0.0F) {
            model.rightArm.zRot += 0.05F * thrust;
        }
    }

    private record CastState(int age, int durationTicks) {}
}
