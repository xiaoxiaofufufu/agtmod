package com.example.agtmod.ability;

import com.example.agtmod.ExampleMod;
import net.minecraft.resources.ResourceLocation;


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
