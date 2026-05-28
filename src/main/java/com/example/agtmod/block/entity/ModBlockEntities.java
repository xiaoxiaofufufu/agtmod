package com.example.agtmod.block.entity;

import com.example.agtmod.block.AgtModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.example.agtmod.ExampleMod.MODID;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

    public static final RegistryObject<BlockEntityType<TheoremPedestalBlockEntity>> THEOREM_PEDESTAL =
            BLOCK_ENTITIES.register("theorem_pedestal",
                    () -> BlockEntityType.Builder.of(
                            TheoremPedestalBlockEntity::new,
                            AgtModBlocks.THEOREM_PEDESTAL.get()
                    ).build(null));
}
