package com.example.agtmod.ability;

import com.example.agtmod.ExampleMod;
import net.minecraft.resources.ResourceLocation;

/**
 * 描述技能「客户端施法表现」与「服务端效果」的时间关系，映射 AoM {@link com.kurome.ageofmythology.model.Ability} 字段：
 * <ul>
 *   <li>{@link #animationDelayTicks()} → {@code animationDelay}，到点后执行 {@code animationConsumer}（发包播动画）</li>
 *   <li>{@link #effectDelayTicks()} → {@code delay}，到点后执行 {@code abilityConsumer}（射线/伤害等）</li>
 *   <li>{@link #animationDurationTicks()} → 写入 {@link com.example.agtmod.network.SkillCastAnimPacket}，客户端姿态时长</li>
 * </ul>
 */
public interface SkillCastPresentation {

    ResourceLocation animId();

    int animationDelayTicks();

    int effectDelayTicks();

    int animationDurationTicks();

    static SkillCastPresentation geometricRay() {
        return new SkillCastPresentation() {
            @Override
            public ResourceLocation animId() {
                return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "geometric_ray");
            }

            @Override
            public int animationDelayTicks() {
                return 0;
            }

            @Override
            public int effectDelayTicks() {
                return 8;
            }

            @Override
            public int animationDurationTicks() {
                return 14;
            }
        };
    }
}
