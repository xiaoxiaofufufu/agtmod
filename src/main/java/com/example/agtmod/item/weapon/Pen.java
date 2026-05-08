package com.example.agtmod.item.weapon;

import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.config.AgtModUuidConfig;
import com.example.agtmod.item.ModWeaponItem;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;

import static com.example.agtmod.enums.MobVariant.PEN;

public class Pen extends ModWeaponItem {

    public Pen(Tier tier, Item.Properties properties) {
        super(tier, properties);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
//        builder.put(Attributes.ATTACK_DAMAGE,new AttributeModifier(AgtModUuidConfig.getUUID(PEN.getSkullType()),"pen",7,AttributeModifier.Operation.ADDITION));
        builder.put(ModAttributes.MATH_DAMAGE.get(),new AttributeModifier(AgtModUuidConfig.getUUID(PEN.getSkullType()),"pen",3,AttributeModifier.Operation.ADDITION));
        builder.put(ModAttributes.MATH_REAL_DAMAGE.get(),new AttributeModifier(AgtModUuidConfig.getUUID(PEN.getSkullType()),"pen",100000,AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();

    }

    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        return false;
    }

}
