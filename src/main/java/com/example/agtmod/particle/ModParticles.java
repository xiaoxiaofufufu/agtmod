package com.example.agtmod.particle;

import com.example.agtmod.ExampleMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ExampleMod.MODID);

    // 注册自定义粒子类型
    public static final RegistryObject<SimpleParticleType> HURT_PARTICLE =
            PARTICLES.register("hurt_particle", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> RAY_MATH_PARTICLE =
            PARTICLES.register("ray_math_particle", () -> new SimpleParticleType(true));
}
