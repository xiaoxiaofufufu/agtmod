package com.example.agtmod.mixin;

import com.example.agtmod.ability.MathAbilityConfig;
import com.example.agtmod.item.math.DifferentialGeometry;
import com.example.agtmod.item.math.MathNote;
import com.example.agtmod.item.math.MathematicalLogic;
import com.kurome.ageofmythology.bettermorph.impl.PlayerAbility;
import com.kurome.ageofmythology.model.Ability;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;

@Mixin(PlayerAbility.class)
public class PlayerAbilityMixin {

    @Inject(method = "registerAbility", at = @At("TAIL"), remap = false)
    private static void registerAbilityMixin(HashMap<String, List<Ability>> ABILITY_MAP, CallbackInfo ci) {
        List<Ability> abilityList = ABILITY_MAP.get(EntityType.PLAYER.getDescriptionId());
        MathNote.appendAbility(abilityList);
        MathematicalLogic.appendAbility(abilityList);
        DifferentialGeometry.appendAbility(abilityList);
    }


}
