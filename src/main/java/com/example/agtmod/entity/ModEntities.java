package com.example.agtmod.entity;

import com.example.agtmod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ExampleMod.MODID);

    public static final RegistryObject<EntityType<MathematicianMob>> MATHEMATICIAN =
            ENTITY_TYPES.register(
                    "mathematician",
                    () -> EntityType.Builder.of(MathematicianMob::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .clientTrackingRange(10)
                            .build(ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "mathematician").toString()));

    private ModEntities() {}

    @Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEntityAttributes {
        private ModEntityAttributes() {}

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(MATHEMATICIAN.get(), MathematicianMob.createAttributes().build());
        }
    }
}
