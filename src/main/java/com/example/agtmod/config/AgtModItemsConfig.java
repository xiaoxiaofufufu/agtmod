package com.example.agtmod.config;

import com.example.agtmod.attribute.ModAttributes;
import com.kurome.ageofmythology.item.AOMAttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AgtModItemsConfig {




    public static AOMAttributeModifier getKnowledgePointModifier(String skullName, double count, AttributeModifier.Operation operation){
        return AOMAttributeModifier.create_op(ModAttributes.KNOWLEDGE_POINT.get(), AgtModUuidConfig.getUUID(skullName),"agtmod:knowledge_point",() -> count,operation);
    }

    public static AOMAttributeModifier getKnowledgeComprehensionModifier(String skullName, double count, AttributeModifier.Operation operation){
        return AOMAttributeModifier.create_op(ModAttributes.KNOWLEDGE_COMPREHENSION.get(), AgtModUuidConfig.getUUID(skullName),"agtmod:knowledge_comprehension",() -> count,operation);
    }

    public static AOMAttributeModifier getConstructOfGeometryModifier(String skullName, double count, AttributeModifier.Operation operation){
        return AOMAttributeModifier.create_op(ModAttributes.CONSTRUCT_OF_GEOMETRY.get(), AgtModUuidConfig.getUUID(skullName),"agtmod:construct_of_geometry",() -> count,operation);
    }

}
