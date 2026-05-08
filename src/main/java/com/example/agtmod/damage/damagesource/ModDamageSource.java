package com.example.agtmod.damage.damagesource;

import com.example.agtmod.mixin.DamageResourcesAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class ModDamageSource extends DamageSource {


    public ModDamageSource(ResourceKey<DamageType> key, @Nullable Entity entity) {
        super(((DamageResourcesAccessor)entity.level().damageSources()).getDamageTypes().getHolderOrThrow(key),entity);
    }
}
