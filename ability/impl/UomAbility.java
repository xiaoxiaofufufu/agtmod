package com.example.examplemod.ability.impl;

import com.example.examplemod.ability.UomAbilityConfig;
import com.kurome.ageofmythology.bettermorph.impl.BaseIdentity;
import com.kurome.ageofmythology.model.Ability;
import com.mega.uom.common.entity.boss.uom.UomWither;
import com.mega.uom.common.register.TargetRegister;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class UomAbility extends BaseIdentity<UomWither> {
    private static final UomAbility INSTANCE = new UomAbility();

    public static UomAbility getInstance() {return INSTANCE;}

    public static void registerAbility(HashMap<String, List<Ability>> abilityMap){
        abilityMap.put(((TargetRegister.UOM.get()).toString()), Arrays.asList(UomAbilityConfig.timeStop(),UomAbilityConfig.DreamZeroFlash()));
    }


}
