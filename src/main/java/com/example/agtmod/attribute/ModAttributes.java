package com.example.agtmod.attribute;

import com.example.agtmod.ExampleMod;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, ExampleMod.MODID);
    public static String ATTRIBUTES_NAME = "attributes.agtmod.%s";
    public static double ATTRIBUTES_MIN_VALUES = -2.147483647E9;
    public static double ATTRIBUTES_MAX_VALUES = 2.147483647E9;
    public static final RegistryObject<Attribute> KNOWLEDGE_POINT = ATTRIBUTES.register("knowledge_point", () -> new RangedAttribute(ATTRIBUTES_NAME.formatted("knowledge_point"),0.0,ATTRIBUTES_MIN_VALUES,ATTRIBUTES_MAX_VALUES));
    public static final RegistryObject<Attribute> KNOWLEDGE_COMPREHENSION = ATTRIBUTES.register("knowledge_comprehension", () -> new RangedAttribute(ATTRIBUTES_NAME.formatted("knowledge_comprehension"),1.0,ATTRIBUTES_MIN_VALUES,ATTRIBUTES_MAX_VALUES));
    public static final RegistryObject<Attribute> CONSTRUCT_OF_GEOMETRY = ATTRIBUTES.register("construct_of_geometry",() -> new RangedAttribute(ATTRIBUTES_NAME.formatted("construct_of_geometry"),1.0,ATTRIBUTES_MIN_VALUES,ATTRIBUTES_MAX_VALUES));
    public static final RegistryObject<Attribute> MATH_DAMAGE = ATTRIBUTES.register("math_damage",() -> new RangedAttribute(ATTRIBUTES_NAME.formatted("math_damage"),0.0,0,ATTRIBUTES_MAX_VALUES));
    public static final RegistryObject<Attribute> MATH_REAL_DAMAGE = ATTRIBUTES.register("math_real_damage",() -> new RangedAttribute(ATTRIBUTES_NAME.formatted("math_real_damage"),0,0,ATTRIBUTES_MAX_VALUES));
    public static final RegistryObject<Attribute> DEDUCTION_OF_DAMAGE = ATTRIBUTES.register("deduction_of_damage",() -> new RangedAttribute(ATTRIBUTES_NAME.formatted("deduction_of_damage"),0.0,0.0,0.99));

}