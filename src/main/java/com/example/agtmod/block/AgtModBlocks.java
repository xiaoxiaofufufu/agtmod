package com.example.agtmod.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.example.agtmod.ExampleMod.MODID;

public class AgtModBlocks {

    public static DeferredRegister<Block> MODBLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);

    public static RegistryObject<Block> THEOREM_PEDESTAL =
            MODBLOCKS.register("theorem_pedestal", TheoremPedestalBlock::new);



}
