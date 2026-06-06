package com.example.agtmod.damage;


import com.example.agtmod.ExampleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class MathDamageSources {

    public static final ResourceKey<DamageType> MATH_DAMAGE;
    public static final ResourceKey<DamageType> MATH_REAL_DAMAGE;
    static {
        MATH_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "math_damage"));
        MATH_REAL_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "math_real_damage"));
    }


    public static DamageSource mathRealDamage(Level level) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(MATH_REAL_DAMAGE),
                null,
                null);
    }

}
